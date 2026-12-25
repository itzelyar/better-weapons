package com.betterweapons;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/betterweapons-common.toml */
public final class Config {
    private Config() {}

    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.DoubleValue BACKSTAB = B
            .comment("Knives: a hit from behind does so many times the damage. 1.0 = no bonus")
            .defineInRange("knifeFromBehind", 2.0, 1.0, 100.0);
    public static final ForgeConfigSpec.DoubleValue SPIKES = B
            .comment("Spike shield: damage for whoever hits it")
            .defineInRange("spikeShieldDamage", 4.0, 0.0, 1000.0);
    public static final ForgeConfigSpec.DoubleValue IRON_PUSH = B
            .comment("Iron shield: how far it pushes enemies back. 0.4 = a normal hit")
            .defineInRange("ironShieldPush", 1.2, 0.0, 10.0);
    public static final ForgeConfigSpec.DoubleValue ENDER_ARROWS = B
            .comment("Ender shield: damage of the arrows it sends back. 1.0 = the same as before")
            .defineInRange("enderShieldArrowDamage", 1.5, 0.0, 100.0);

    public static final ForgeConfigSpec.DoubleValue AXE_CHANCE = B
            .comment("Diamond and netherite shield: chance that an axe doesn't turn them off. 0.1 = 10%")
            .defineInRange("strongShieldChance", 0.1, 0.0, 1.0);

    public static final ForgeConfigSpec SPEC = B.build();
}
