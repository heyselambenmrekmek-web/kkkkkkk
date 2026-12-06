package com.breadmotion.client.animation;

/** Procedural offsets for the hand and the item held by it. All distances are in model units. */
public record ItemPose(
        float x,
        float y,
        float z,
        float pitch,
        float yaw,
        float roll
) {
    public static final ItemPose DEFAULT = new ItemPose(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

    public static final ItemPose BLOCK = new ItemPose(0.000F, -0.012F, -0.018F, -3.5F, 0.0F, 0.0F);
    public static final ItemPose FOOD = new ItemPose(0.000F, 0.012F, -0.028F, -8.0F, 0.0F, 3.0F);
    public static final ItemPose DRINK = new ItemPose(0.000F, 0.018F, -0.035F, -12.0F, 0.0F, 1.5F);
    public static final ItemPose PICKAXE = new ItemPose(0.000F, -0.006F, -0.022F, -5.5F, 0.0F, 4.5F);
    public static final ItemPose SHOVEL = new ItemPose(0.000F, -0.002F, -0.024F, -7.0F, 0.0F, 2.5F);
    public static final ItemPose HOE = new ItemPose(0.000F, -0.005F, -0.020F, -3.5F, 0.0F, -3.5F);
    public static final ItemPose SHEARS = new ItemPose(0.000F, -0.003F, -0.016F, -2.0F, 0.0F, -5.0F);
    public static final ItemPose BRUSH = new ItemPose(0.000F, -0.004F, -0.014F, -2.5F, 0.0F, 2.0F);
    public static final ItemPose BUCKET = new ItemPose(0.000F, 0.006F, -0.026F, -7.0F, 0.0F, 0.0F);
    public static final ItemPose MAP = new ItemPose(0.000F, -0.018F, -0.012F, 2.0F, 0.0F, 0.0F);
    public static final ItemPose FISHING_ROD = new ItemPose(0.000F, -0.002F, -0.023F, -4.0F, 0.0F, 2.0F);
    public static final ItemPose SPYGLASS = new ItemPose(0.000F, 0.020F, -0.038F, -10.0F, 0.0F, 0.0F);
}
