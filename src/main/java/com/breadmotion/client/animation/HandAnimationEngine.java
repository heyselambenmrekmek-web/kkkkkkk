package com.breadmotion.client.animation;

import com.breadmotion.client.config.BreadMotionConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/** Frame-independent first-person hand animation calculations for Minecraft 26.3. */
public final class HandAnimationEngine {
    private static final Map<InteractionHand, SwitchMemory> SWITCHES = new EnumMap<>(InteractionHand.class);
    private static float lastMovementSampleAge = Float.NaN;
    private static float landingStartedAt = -1000.0F;
    private static boolean wasOnGround = true;
    private static float sampledVerticalVelocity;
    private static boolean sampledOnGround = true;

    static {
        SWITCHES.put(InteractionHand.MAIN_HAND, new SwitchMemory());
        SWITCHES.put(InteractionHand.OFF_HAND, new SwitchMemory());
    }

    private HandAnimationEngine() {
    }

    public static void apply(PlayerRenderState playerState,
                             float partialTicks,
                             InteractionHand hand,
                             ItemStack itemStack,
                             PoseStack poseStack) {
        if (!BreadMotionConfig.enabled || playerState == null || poseStack == null) {
            return;
        }

        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null || itemStack == null || itemStack.isEmpty()) {
            return;
        }

        float strength = BreadMotionConfig.intensity;
        boolean rightArm = (hand == InteractionHand.MAIN_HAND) == (avatar.mainArm == HumanoidArm.RIGHT);
        float side = rightArm ? 1.0F : -1.0F;
        float age = avatar.ageInTicks + partialTicks;

        if (BreadMotionConfig.itemPoses) {
            applyItemPose(ItemPoseResolver.resolve(itemStack), side, strength, poseStack);
        }

        if (BreadMotionConfig.walkingMotion) {
            applyWalking(avatar, side, strength, poseStack);
            applyAirAndLanding(avatar, age, strength, poseStack);
        }

        if (BreadMotionConfig.idleMotion) {
            applyIdle(avatar, age, side, strength, poseStack);
        }

        if (BreadMotionConfig.useMotion && avatar.isUsingItem && avatar.useItemHand == hand) {
            applyUseMotion(avatar, age, strength, itemStack, poseStack);
        }

        applySwitchMotion(hand, itemStack, age, strength, poseStack);
    }

    private static void applyItemPose(ItemPose pose, float side, float strength, PoseStack stack) {
        if (pose == ItemPose.DEFAULT) {
            return;
        }
        stack.translate(pose.x() * strength, pose.y() * strength, pose.z() * strength);
        stack.rotateDegrees(Axis.XP, pose.pitch() * strength);
        stack.rotateDegrees(Axis.YP, pose.yaw() * side * strength);
        stack.rotateDegrees(Axis.ZP, pose.roll() * side * strength);
    }

    private static void applyWalking(AvatarRenderState avatar, float side, float strength, PoseStack stack) {
        float speed = clamp(avatar.walkAnimationSpeed, 0.0F, 1.35F);
        if (speed < 0.015F) {
            return;
        }

        float phase = avatar.walkAnimationPos;
        float primary = (float) Math.sin(phase) * speed;
        float secondary = (float) Math.cos(phase * 2.0F) * speed;
        float crouchScale = avatar.isCrouching ? 0.52F : 1.0F;
        float swimScale = avatar.isVisuallySwimming ? 0.35F : 1.0F;
        float motionScale = strength * crouchScale * swimScale;

        stack.translate(
                side * primary * 0.010F * motionScale,
                (Math.abs(secondary) * 0.012F - 0.003F) * motionScale,
                -Math.abs(primary) * 0.006F * motionScale
        );
        stack.rotateDegrees(Axis.XP, primary * 2.6F * motionScale);
        stack.rotateDegrees(Axis.ZP, side * primary * 2.1F * motionScale);
        stack.rotateDegrees(Axis.YP, side * secondary * 1.1F * motionScale);
    }

    private static void applyIdle(AvatarRenderState avatar, float age, float side,
                                  float strength, PoseStack stack) {
        float movement = clamp(avatar.walkAnimationSpeed * 1.5F, 0.0F, 1.0F);
        float stillness = 1.0F - movement;
        if (stillness <= 0.01F) {
            return;
        }

        float breath = (float) Math.sin(age * 0.085F) * stillness * strength;
        float sway = (float) Math.sin(age * 0.047F + (side > 0 ? 0.0F : 1.3F))
                * stillness * strength;
        stack.translate(0.0F, breath * 0.0035F, sway * 0.0018F);
        stack.rotateDegrees(Axis.ZP, sway * 0.45F);
    }

    private static void applyAirAndLanding(AvatarRenderState avatar, float age,
                                           float strength, PoseStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        if (Float.isNaN(lastMovementSampleAge) || Math.abs(age - lastMovementSampleAge) > 0.0001F) {
            sampledOnGround = player.onGround();
            sampledVerticalVelocity = (float) player.getDeltaMovement().y;
            if (sampledOnGround && !wasOnGround) {
                landingStartedAt = age;
            }
            wasOnGround = sampledOnGround;
            lastMovementSampleAge = age;
        }

        if (!sampledOnGround) {
            float vertical = clamp(sampledVerticalVelocity, -0.55F, 0.55F);
            stack.translate(0.0F, -0.010F - vertical * 0.010F, 0.004F);
            stack.rotateDegrees(Axis.XP, (2.0F - vertical * 8.0F) * strength);
            return;
        }

        float sinceLanding = Math.max(0.0F, age - landingStartedAt);
        float landing = (float) Math.exp(-sinceLanding * 0.85F);
        if (landing > 0.008F) {
            stack.translate(0.0F, -0.018F * landing * strength, -0.008F * landing * strength);
            stack.rotateDegrees(Axis.XP, 6.5F * landing * strength);
        }
    }

    private static void applyUseMotion(AvatarRenderState avatar, float age, float strength,
                                       ItemStack itemStack, PoseStack stack) {
        String animation = itemStack.getUseAnimation().name();
        float useTicks = avatar.ticksUsingItem;

        if ("EAT".equals(animation)) {
            float nibble = (float) Math.sin((useTicks + 0.15F) * 2.25F);
            stack.translate(0.0F, Math.max(0.0F, nibble) * 0.010F * strength,
                    -Math.max(0.0F, nibble) * 0.009F * strength);
            stack.rotateDegrees(Axis.XP, -Math.max(0.0F, nibble) * 3.0F * strength);
        } else if ("DRINK".equals(animation)) {
            float lift = smoothStep(clamp(useTicks / 5.0F, 0.0F, 1.0F));
            float pulse = (float) Math.sin(age * 0.45F) * 0.5F + 0.5F;
            stack.translate(0.0F, (0.012F + pulse * 0.003F) * lift * strength,
                    -0.012F * lift * strength);
            stack.rotateDegrees(Axis.XP, -7.0F * lift * strength);
        } else if ("BRUSH".equals(animation)) {
            float brush = (float) Math.sin(age * 1.15F);
            stack.translate(0.0F, brush * 0.0035F * strength, 0.0F);
            stack.rotateDegrees(Axis.XP, brush * 2.0F * strength);
        } else if ("SPYGLASS".equals(animation)) {
            stack.translate(0.0F, 0.010F * strength, -0.014F * strength);
            stack.rotateDegrees(Axis.XP, -5.5F * strength);
        }
    }

    private static void applySwitchMotion(InteractionHand hand, ItemStack itemStack,
                                          float age, float strength, PoseStack stack) {
        SwitchMemory memory = SWITCHES.get(hand);
        if (memory == null) {
            return;
        }

        String nextKey = itemStack.getItem().getDescriptionId();
        if (!nextKey.equals(memory.itemKey)) {
            memory.itemKey = nextKey;
            memory.changedAtAge = age;
        }

        float elapsed = Math.max(0.0F, age - memory.changedAtAge);
        float remaining = 1.0F - smoothStep(clamp(elapsed / 5.0F, 0.0F, 1.0F));
        if (remaining <= 0.001F) {
            return;
        }

        float pulse = remaining * strength;
        stack.translate(0.0F, -0.010F * pulse, -0.022F * pulse);
        stack.rotateDegrees(Axis.XP, 5.0F * pulse);
    }

    private static float smoothStep(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static final class SwitchMemory {
        private String itemKey = "";
        private float changedAtAge = -1000.0F;
    }
}
