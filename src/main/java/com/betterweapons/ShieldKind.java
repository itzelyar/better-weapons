package com.betterweapons;

import net.minecraft.world.item.ToolMaterial;

/** The normal shield has 336 durability, and an axe turns it off for 5 seconds. */
public enum ShieldKind {
    //        durability, how long an axe turns it off (1 = 5 seconds, 0 = never), repaired with
    COPPER(   250,  1.0F, ToolMaterial.COPPER),
    GOLDEN(   180,  0.2F, ToolMaterial.GOLD),
    IRON(     500,  1.0F, ToolMaterial.IRON),
    DIAMOND(  1000, 0.0F, ToolMaterial.DIAMOND),
    NETHERITE(1500, 0.0F, ToolMaterial.NETHERITE),
    SPIKE(    450,  1.0F, ToolMaterial.IRON),
    ENDER(    600,  1.0F, ToolMaterial.IRON);

    public final int durability;
    public final float axe;
    public final ToolMaterial material;

    ShieldKind(int durability, float axe, ToolMaterial material) {
        this.durability = durability;
        this.axe = axe;
        this.material = material;
    }

    public String id() { return this.name().toLowerCase(java.util.Locale.ROOT); }
}
