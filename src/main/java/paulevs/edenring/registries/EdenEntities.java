package paulevs.edenring.registries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.Heightmap.Types;

import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.betterx.bclib.api.v2.spawning.SpawnRuleBuilder;

import paulevs.edenring.EdenRing;
import paulevs.edenring.config.Configs;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.entities.LilWormEntity;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.entities.LightningRayEntity;

public class EdenEntities {
	private static final ResourceLocation LIL_WORM_ID = EdenRing.makeID("lil_worm");
    public static final EntityType<LilWormEntity> LIL_WORM = EntityType.Builder.<LilWormEntity>of(LilWormEntity::new, MobCategory.CREATURE).sized(0.5F, 0.2F).build(LIL_WORM_ID.toString());
    private static final ResourceLocation DISKWING_ID = EdenRing.makeID("diskwing");
	private static final ResourceLocation LIGHTNING_RAY_ID = EdenRing.makeID("lightning_ray");
	private static final ResourceLocation LIMPHIUM_PAINTING_ID = EdenRing.makeID("limphium_painting");

	// Living //
	public static final EntityType<DiskwingEntity> DISKWING = build("diskwing", MobCategory.AMBIENT, 0.9F, 0.25F, DiskwingEntity::new);

	// Technical //
	public static final EntityType<LightningRayEntity> LIGHTNING_RAY = build("lightning_ray", MobCategory.MISC, 1.0F, 1.0F, LightningRayEntity::new);
	public static final EntityType<EdenPainting> LIMPHIUM_PAINTING = EntityType.Builder
			.<EdenPainting>of((EntityFactory<EdenPainting>) EdenPainting::new, MobCategory.MISC)
			.noSummon()
			.sized(0.5F, 0.5F)
			.clientTrackingRange(10)
			.updateInterval(Integer.MAX_VALUE)
			.build(LIMPHIUM_PAINTING_ID.toString());

	private static boolean spawnEggsRegistered;
	private static boolean spawnRulesRegistered;

	public static void init() {
		setupSpawnRules();
	}

	public static void onRegister(RegisterEvent event) {
		if (!event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
			return;
		}
		event.register(Registries.ENTITY_TYPE, helper -> {
			helper.register(DISKWING_ID, DISKWING);
			helper.register(LIL_WORM_ID, LIL_WORM);
            helper.register(LIGHTNING_RAY_ID, LIGHTNING_RAY);
			helper.register(LIMPHIUM_PAINTING_ID, LIMPHIUM_PAINTING);
			setupSpawnRules();
		});
	}

	public static void onRegisterAttributes(EntityAttributeCreationEvent event) {
        event.put(LIL_WORM, LilWormEntity.createMobAttributes().build());
		event.put(DISKWING, DiskwingEntity.createMobAttributes().build());
	}

	public static void registerSpawnEggs() {
		if (spawnEggsRegistered) {
			return;
		}
		spawnEggsRegistered = true;
        EdenItems.REGISTRY.registerEgg("spawn_egg_lil_worm", new net.neoforged.neoforge.common.DeferredSpawnEggItem(() -> LIL_WORM, 0xE2C98D, 0x78674F, new net.minecraft.world.item.Item.Properties()));
		if (isDiskwingEnabled()) {
			EdenItems.REGISTRY.registerEgg("spawn_egg_diskwing", new net.neoforged.neoforge.common.DeferredSpawnEggItem(() -> DISKWING, 0x5b3e52, 0x978090, new net.minecraft.world.item.Item.Properties()));
		}
	}

	private static <T extends Entity> EntityType<T> build(
			String name,
			MobCategory group,
			float width,
			float height,
			EntityFactory<T> entity
	) {
		var builder = EntityType.Builder.of(entity, group).sized(width, height);
        if (group == MobCategory.MISC) builder.noSummon();
        return builder.build(EdenRing.makeID(name).toString());
	}

	private static void setupSpawnRules() {
		if (spawnRulesRegistered) {
			return;
		}
		SpawnRuleBuilder.start(LIL_WORM).buildOnGround(Types.MOTION_BLOCKING_NO_LEAVES);
        var rules = SpawnRuleBuilder.start(DISKWING);
        if (isDiskwingEnabled()) rules.maxNearby(8);
        else rules.preventSpawn();
        rules.buildNoRestrictions(Types.MOTION_BLOCKING);
		spawnRulesRegistered = true;
	}

	private static boolean isDiskwingEnabled() {
		return Configs.ENTITY_CONFIG.getBooleanRoot("diskwing", true);
	}
}

