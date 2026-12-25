package com.betterweapons;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** A shield that works like the normal one, plus what ShieldPowers does. */
public class MoreShieldItem extends ShieldItem {
    public final ShieldKind kind;

    public MoreShieldItem(ShieldKind kind, Item.Properties properties) {
        super(properties(kind, properties));
        this.kind = kind;
    }

    private static Item.Properties properties(ShieldKind kind, Item.Properties p) {
        if (kind == ShieldKind.NETHERITE) p = p.fireResistant();
        return p.durability(kind.durability)
                .repairable(kind.material.repairItems())
                .equippableUnswappable(EquipmentSlot.OFFHAND)
                .component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
                .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                        0.25F,
                        kind.axe,
                        List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                        new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                        Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                        Optional.of(SoundEvents.SHIELD_BLOCK),
                        Optional.of(SoundEvents.SHIELD_BREAK)));
    }

    /** Only for this one hit: an axe can't turn the shield off. ShieldPowers calls makeNormal in the same tick. */
    static void makeStrong(ItemStack stack) {
        BlocksAttacks now = stack.get(DataComponents.BLOCKS_ATTACKS);
        if (now != null) stack.set(DataComponents.BLOCKS_ATTACKS, new BlocksAttacks(now.blockDelaySeconds(), 0.0F, now.damageReductions(), now.itemDamage(), now.bypassedBy(), now.blockSound(), now.disableSound()));
    }

    static void makeNormal(ItemStack stack) {
        BlocksAttacks normal = stack.getItem().components().get(DataComponents.BLOCKS_ATTACKS);
        if (normal != null) stack.set(DataComponents.BLOCKS_ATTACKS, normal);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        if (this.kind != ShieldKind.DIAMOND) tooltip.accept(Component.translatable("tooltip.betterweapons.shield." + this.kind.id()).withStyle(s -> s.withColor(0x7FD4FF)));
        if (this.kind.isStrong()) tooltip.accept(Component.translatable("tooltip.betterweapons.shield.strong", Math.round(Config.AXE_CHANCE.get() * 100.0)).withStyle(s -> s.withColor(0x7FD4FF)));
    }
}
