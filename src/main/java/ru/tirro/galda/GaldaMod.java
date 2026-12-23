package ru.tirro.galda;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(GaldaMod.MODID)
public class GaldaMod {
    public static final String MODID = "galda";
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<net.minecraft.world.item.Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
public static final RegistryObject<SoundEvent> GOLD_THROW = SOUNDS.register("gold_throw", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "gold_throw")));

    public static final RegistryObject<EntityType<GaldaEntity>> GALDA =
            ENTITIES.register("galda", () -> EntityType.Builder
                    .of(GaldaEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(10)
                    .build("galda"));

    public static final RegistryObject<EntityType<GoldIngotProjectile>> GOLD_INGOT_PROJECTILE =
            ENTITIES.register("gold_ingot_projectile", () -> EntityType.Builder
                    .<GoldIngotProjectile>of(GoldIngotProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10)
                    .build("gold_ingot_projectile"));

    public static final RegistryObject<Item> GALDA_SPAWN_EGG =
            ITEMS.register("galda_spawn_egg", () ->
                    new ForgeSpawnEggItem(GALDA, 0xD99B1B, 0x242120,
                            new net.minecraft.world.item.Item.Properties()));

    public GaldaMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        bus.addListener(this::addAttributes);
        bus.addListener(this::addCreative);
    }
    private void addAttributes(EntityAttributeCreationEvent event) {
        event.put(GALDA.get(), GaldaEntity.createAttributes().build());
    }
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(GALDA_SPAWN_EGG);
    }
}
