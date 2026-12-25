package com.betterweapons;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.Map;

/** More shields, knives, and tridents that stab like a spear. */
@Mod(BetterWeapons.MODID)
public final class BetterWeapons {
    public static final String MODID = "betterweapons";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final Map<ShieldKind, RegistryObject<Item>> SHIELDS = new EnumMap<>(ShieldKind.class);
    public static final Map<KnifeKind, RegistryObject<Item>> KNIVES = new EnumMap<>(KnifeKind.class);
    static {
        for (KnifeKind kind : KnifeKind.values()) {
            String name = kind.id() + "_knife";
            KNIVES.put(kind, ITEMS.register(name, () -> new KnifeItem(kind, new Item.Properties().setId(ITEMS.key(name)))));
        }
        for (ShieldKind kind : ShieldKind.values()) {
            String name = kind.id() + "_shield";
            SHIELDS.put(kind, ITEMS.register(name, () -> new MoreShieldItem(kind, new Item.Properties().setId(ITEMS.key(name)))));
        }
    }

    public BetterWeapons(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModBusGroup());
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        BuildCreativeModeTabContentsEvent.BUS.addListener(BetterWeapons::addCreative);
        RegisterEvent.getBus(context.getModBusGroup()).addListener(event -> {
            if (event.getRegistryKey().equals(Registries.ITEM)) BetterTrident.register();
        });
        KnifeItem.register();
        ShieldPowers.register();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.COMBAT) return;
        KNIVES.values().forEach(event::accept);
        SHIELDS.values().forEach(event::accept);
    }
}
