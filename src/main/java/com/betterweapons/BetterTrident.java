package com.betterweapons;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;

import java.util.Optional;

/**
 * Left-click with a trident is a stab, the same as with a spear: it reaches far and goes through everybody in one line.
 * A spear can't hit enemies that are closer than 2 blocks. The trident can. Throwing it doesn't change.
 */
final class BetterTrident {
    private BetterTrident() {}

    /** A normal hit reaches 3 blocks, a spear 4.5. */
    private static final float REACH = 4.5F, CREATIVE_REACH = 6.5F, DAMAGE = 8.0F;

    /** Called while items are registered. The game asks for the components later, and ours come after the ones of the normal trident. */
    static void register() {
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace("trident")), (components, registries, key) -> {
            components.set(DataComponents.ATTACK_RANGE, new AttackRange(0.0F, REACH, 0.0F, CREATIVE_REACH, 0.125F, 0.5F)); // the first 0 = no blind spot
            // a player without a weapon has 1 damage and 4 attack speed. The normal trident has 9 damage
            components.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, DAMAGE - 1.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .build());
            components.set(DataComponents.PIERCING_WEAPON, new PiercingWeapon(true, false, sound("item.spear.attack"), sound("item.spear.hit")));
            components.set(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 18));
            components.set(DataComponents.MINIMUM_ATTACK_CHARGE, 1.0F);
        });
    }

    private static Optional<Holder<SoundEvent>> sound(String name) {
        return BuiltInRegistries.SOUND_EVENT.get(Identifier.withDefaultNamespace(name)).map(holder -> holder);
    }
}
