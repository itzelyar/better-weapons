package com.betterweapons;

import net.minecraft.world.item.ToolMaterial;

/** A knife does half the damage of the sword. */
public enum KnifeKind {
    WOODEN(ToolMaterial.WOOD, 2.0F),
    STONE(ToolMaterial.STONE, 2.5F),
    COPPER(ToolMaterial.COPPER, 2.5F),
    IRON(ToolMaterial.IRON, 3.0F),
    GOLDEN(ToolMaterial.GOLD, 2.0F),
    DIAMOND(ToolMaterial.DIAMOND, 3.5F),
    NETHERITE(ToolMaterial.NETHERITE, 4.0F);

    public final ToolMaterial material;
    public final float damage;

    KnifeKind(ToolMaterial material, float damage) {
        this.material = material;
        this.damage = damage;
    }

    public String id() { return this.name().toLowerCase(java.util.Locale.ROOT); }
}
