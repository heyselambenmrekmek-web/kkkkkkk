package com.breadmotion.client.animation;

import net.minecraft.world.item.ItemStack;

/**
 * Resolves original Bread Motion poses by vanilla item class and use-animation type.
 * It intentionally handles everyday/utility items only; all other items keep vanilla rendering.
 */
public final class ItemPoseResolver {
    private ItemPoseResolver() {
    }

    public static ItemPose resolve(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemPose.DEFAULT;
        }

        String itemClass = stack.getItem().getClass().getSimpleName();
        String useAnimation = stack.getUseAnimation().name();

        if ("EAT".equals(useAnimation)) {
            return ItemPose.FOOD;
        }
        if ("DRINK".equals(useAnimation)) {
            return ItemPose.DRINK;
        }
        if ("BRUSH".equals(useAnimation) || itemClass.contains("Brush")) {
            return ItemPose.BRUSH;
        }
        if ("SPYGLASS".equals(useAnimation) || itemClass.contains("Spyglass")) {
            return ItemPose.SPYGLASS;
        }
        if (itemClass.contains("BlockItem")) {
            return ItemPose.BLOCK;
        }
        if (itemClass.contains("Pickaxe")) {
            return ItemPose.PICKAXE;
        }
        if (itemClass.contains("Shovel")) {
            return ItemPose.SHOVEL;
        }
        if (itemClass.contains("Hoe")) {
            return ItemPose.HOE;
        }
        if (itemClass.contains("Shears")) {
            return ItemPose.SHEARS;
        }
        if (itemClass.contains("Bucket")) {
            return ItemPose.BUCKET;
        }
        if (itemClass.contains("Map")) {
            return ItemPose.MAP;
        }
        if (itemClass.contains("FishingRod")) {
            return ItemPose.FISHING_ROD;
        }

        return ItemPose.DEFAULT;
    }
}
