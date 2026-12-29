package com.muayfight;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(MuayFight.ID)
public class MuayFight {
    public static final String ID = "muayfight";

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Item> MUAYTHAI = item("muaythai", Style.MUAYTHAI);
    public static final RegistryObject<Item> JABS = item("jabs", Style.JABS);
    public static final RegistryObject<Item> ROUNDHOUSE = item("roundhouse_kicks", Style.ROUNDHOUSE);
    public static final RegistryObject<Item> GAZELLE = item("gazelle_punch", Style.GAZELLE);

    public static final RegistryObject<Item> KURE = item("kurestyle", Style.KURE);

    public static final RegistryObject<Item> JAWBREAKER = item("jawbreaker", Style.JAW);

    public static final RegistryObject<Item> TAEKWONDO = item("takewondostyle", Style.TAEKWONDO);

    public static final RegistryObject<MobEffect> STUN = EFFECTS.register("stun", StunEffect::new);

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.muayfight"))
                .icon(() -> new ItemStack(MUAYTHAI.get()))
                .displayItems((params, out) -> {
                    out.accept(MUAYTHAI.get());
                    out.accept(JABS.get());
                    out.accept(ROUNDHOUSE.get());
                    out.accept(GAZELLE.get());
                    out.accept(KURE.get());
                    out.accept(JAWBREAKER.get());
                    out.accept(TAEKWONDO.get());
                })
                .build());
    }

    private static RegistryObject<Item> item(String name, Style style) {
        return ITEMS.register(name, () -> new FightItem(style));
    }

    public MuayFight() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        EFFECTS.register(bus);
        TABS.register(bus);
        Network.register();
    }
}
