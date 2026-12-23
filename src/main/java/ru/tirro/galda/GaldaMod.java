package ru.tirro.galda;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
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
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    public static final RegistryObject<SoundEvent> GOLD_THROW =
            SOUNDS.register("gold_throw", () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(MODID, "gold_throw")));

    public static final RegistryObject<EntityType<GaldaEntity>> GALDA =
            ENTITIES.register("galda", () -> EntityType.Builder
                    .of(GaldaEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("galda"));

    public static final RegistryObject<EntityType<GoldIngotProjectile>> GOLD_INGOT_PROJECTILE =
            ENTITIES.register("gold_ingot_projectile", () -> EntityType.Builder
                    .<GoldIngotProjectile>of(GoldIngotProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build("gold_ingot_projectile"));

    public static final RegistryObject<SpawnEggItem> GALDA_SPAWN_EGG =
            ITEMS.register("galda_spawn_egg", () -> new SpawnEggItem(
                    GALDA.get(), 0xD99B18, 0x242126, new Item.Properties()));

    // Powerful custom sword with high attack damage.
    public static final RegistryObject<Item> ULTRA_GOLD_SWORD =
            ITEMS.register("ultra_gold_sword", () -> new SwordItem(
                    Tiers.GOLD, 12, -2.0F,
                    new Item.Properties().stacksTo(1).fireResistant()));

    public GaldaMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        SOUNDS.register(modBus);
        modBus.addListener(this::addAttributes);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::registerSpawnPlacements);
    }

    private void addAttributes(EntityAttributeCreationEvent event) {
        event.put(GALDA.get(), GaldaEntity.createAttributes().build());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(GALDA_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ULTRA_GOLD_SWORD);
        }
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(
                GALDA.get(),
                SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE
        );
    }
}
