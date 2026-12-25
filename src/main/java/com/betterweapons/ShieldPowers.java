package com.betterweapons;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** What the shields do while you block. What an axe does to them is in ShieldKind. */
final class ShieldPowers {
    private ShieldPowers() {}

    /** Shields that an axe can't turn off in this tick. */
    private static final List<ItemStack> STRONG = new ArrayList<>();

    static void register() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> {
            STRONG.forEach(MoreShieldItem::makeNormal);
            STRONG.clear();
        });
        ShieldBlockEvent.BUS.addListener((Consumer<ShieldBlockEvent>) ShieldPowers::onBlock);
        LivingAttackEvent.BUS.addListener((Predicate<LivingAttackEvent>) ShieldPowers::onAttack);
    }

    private static void onBlock(ShieldBlockEvent event) {
        LivingEntity blocker = event.getEntity();
        if (!(blocker.level() instanceof ServerLevel level) || !(event.getBlockedWith().getItem() instanceof MoreShieldItem shield) || event.getBlockedDamage() <= 0.0F) return;
        Entity direct = event.getDamageSource().getDirectEntity();
        if (shield.kind.isStrong() && direct instanceof LivingEntity enemy && enemy.getSecondsToDisableBlocking() > 0.0F && level.getRandom().nextDouble() < Config.AXE_CHANCE.get()) {
            ItemStack stack = event.getBlockedWith();
            MoreShieldItem.makeStrong(stack);
            STRONG.add(stack);
            Vec3 c = blocker.getEyePosition().add(blocker.getLookAngle());
            level.sendParticles(ParticleTypes.CRIT, c.x, c.y - 0.4, c.z, 15, 0.2, 0.2, 0.2, 0.3);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.4F, 1.8F);
        }
        switch (shield.kind) {
            case IRON -> {
                if (!(direct instanceof LivingEntity enemy)) return;
                double push = Config.IRON_PUSH.get() * (1.0 - enemy.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                Vec3 way = enemy.position().subtract(blocker.position()).multiply(1.0, 0.0, 1.0).normalize();
                enemy.setDeltaMovement(way.x * push, 0.35 * Math.min(1.0, push), way.z * push);
                enemy.hurtMarked = true;
                puff(level, enemy);
            }
            case SPIKE -> {
                // never answer spikes with spikes, two players would hurt each other forever
                if (!(direct instanceof LivingEntity enemy) || event.getDamageSource().is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)) return;
                enemy.hurtServer(level, level.damageSources().thorns(blocker), Config.SPIKES.get().floatValue());
                Vec3 c = enemy.getBoundingBox().getCenter();
                level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 12, 0.3, 0.4, 0.3, 0.3);
            }
            case ENDER -> {
                if (direct instanceof AbstractArrow arrow && !(arrow instanceof ThrownTrident)) sendBack(level, blocker, arrow);
            }
            default -> { }
        }
    }

    private static void puff(ServerLevel level, LivingEntity enemy) {
        Vec3 c = enemy.getBoundingBox().getCenter();
        level.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 8, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, c.x, c.y, c.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    /** The old arrow disappears, and a new one flies to whoever has shot it. */
    private static void sendBack(ServerLevel level, LivingEntity blocker, AbstractArrow old) {
        Entity shooter = old.getOwner();
        Vec3 from = blocker.getEyePosition().add(blocker.getLookAngle().scale(0.6)), way;
        double speed = Math.max(1.6, old.getDeltaMovement().length());
        if (shooter != null && shooter.isAlive() && shooter != blocker) {
            Vec3 to = shooter.getBoundingBox().getCenter();
            double far = to.subtract(from).horizontalDistance();
            way = to.subtract(from).add(0.0, far * far * 0.025 / (speed * speed), 0.0); // a bit higher, because arrows fall
        } else {
            way = old.getDeltaMovement().reverse();
        }
        Arrow arrow = new Arrow(level, blocker, new ItemStack(Items.ARROW), null);
        arrow.setPos(from.x, from.y, from.z);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setBaseDamage(2.0 * Config.ENDER_ARROWS.get());
        arrow.shoot(way.x, way.y, way.z, (float) speed, 0.0F);
        level.addFreshEntity(arrow);
        old.discard();
        level.sendParticles(ParticleTypes.PORTAL, from.x, from.y, from.z, 25, 0.3, 0.3, 0.3, 0.4);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.4F);
    }

    /** Lightning and fire go through every normal shield. True = no damage at all. */
    private static boolean onAttack(LivingAttackEvent event) {
        LivingEntity blocker = event.getEntity();
        if (!blocker.isBlocking() || !(blocker.getUseItem().getItem() instanceof MoreShieldItem shield)) return false;
        DamageSource source = event.getSource();
        boolean stops = shield.kind == ShieldKind.COPPER && source.is(DamageTypeTags.IS_LIGHTNING)
                || shield.kind == ShieldKind.NETHERITE && source.is(DamageTypeTags.IS_FIRE) && !source.is(DamageTypeTags.IS_PROJECTILE);
        if (!stops) return false;
        if (blocker.level() instanceof ServerLevel level && blocker.tickCount % 10 == 0 | shield.kind == ShieldKind.COPPER) {
            blocker.getUseItem().hurtAndBreak(1, blocker, blocker.getUsedItemHand().asEquipmentSlot());
            level.playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(), SoundEvents.SHIELD_BLOCK.value(), SoundSource.PLAYERS, 0.6F, 1.2F);
        }
        blocker.clearFire();
        if (shield.kind == ShieldKind.COPPER) blocker.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 160)); // the lightning also makes fire around him
        return true;
    }
}
