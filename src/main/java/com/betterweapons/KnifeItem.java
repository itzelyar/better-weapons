package com.betterweapons;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.function.Consumer;

/** A knife: fast, but you have to be very close. A hit from behind does double damage. */
public class KnifeItem extends Item {
    public static final float SPEED = 2.3F, RANGE = 1.5F;

    public KnifeItem(KnifeKind kind, Item.Properties properties) {
        super(properties(kind, properties));
    }

    private static Item.Properties properties(KnifeKind kind, Item.Properties p) {
        if (kind == KnifeKind.NETHERITE) p = p.fireResistant();
        return p.durability(kind.material.durability())
                .enchantable(kind.material.enchantmentValue())
                .repairable(kind.material.repairItems())
                // a player without a weapon has 1 damage and 4 attack speed, and the item changes that
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, kind.damage - 1.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, SPEED - 4.0F, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                        .build())
                .component(DataComponents.ATTACK_RANGE, new AttackRange(0.0F, RANGE, 0.0F, RANGE, 0.0F, 1.0F))
                .component(DataComponents.WEAPON, new Weapon(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.betterweapons.knife").withStyle(s -> s.withColor(0xFF7070)));
        tooltip.accept(Component.translatable("tooltip.betterweapons.range", String.valueOf(RANGE)).withStyle(s -> s.withColor(0xAAAAAA)));
    }

    // ------------------------------------------------------------------ from behind

    static void register() {
        LivingHurtEvent.BUS.addListener((Consumer<LivingHurtEvent>) KnifeItem::onHurt);
    }

    private static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof LivingEntity attacker)) return;
        if (event.getSource().getDirectEntity() != attacker || !(attacker.getMainHandItem().getItem() instanceof KnifeItem)) return;
        if (!isBehind(attacker, victim) || Config.BACKSTAB.get() <= 1.0) return;
        event.setAmount((float) (event.getAmount() * Config.BACKSTAB.get()));
        Vec3 c = victim.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 20, 0.3, 0.4, 0.3, 0.4);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    /** Does the victim look away from the attacker? 60 degrees to each side count as behind. */
    private static boolean isBehind(LivingEntity attacker, LivingEntity victim) {
        double yaw = Math.toRadians(victim.yBodyRot);
        Vec3 look = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw)), way = victim.position().subtract(attacker.position()).multiply(1.0, 0.0, 1.0);
        return way.length() > 0.01 && way.normalize().dot(look) > 0.5;
    }
}
