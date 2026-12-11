package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.entity.AirshipEntity;
import io.github.theonilsson.contracts.entity.AirshipPartEntity;
import io.github.theonilsson.contracts.entity.BrutusDaggerEntity;
import io.github.theonilsson.contracts.entity.SyringeProjectileEntity;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.registry.Registry;

public class ContractsEntities implements Register<EntityType<?>> {

	public static final ContractsEntities INSTANCE = new ContractsEntities();

	@SuppressWarnings("unchecked")
	public static final EntityType<SyringeProjectileEntity> SYRINGE_PROJECTILE =
		(EntityType<SyringeProjectileEntity>) INSTANCE.register("syringe_projectile", EntityType.Builder
		.<SyringeProjectileEntity>create(SyringeProjectileEntity::new, SpawnGroup.MISC)
		.setDimensions(0.25f, 0.25f)
		.maxTrackingRange(4)
		.trackingTickInterval(10)
		.build("syringe_projectile"));

	@SuppressWarnings("unchecked")
	public static final EntityType<AirshipEntity> AIRSHIP =
		(EntityType<AirshipEntity>) INSTANCE.register("airship", EntityType.Builder
		.<AirshipEntity>create(AirshipEntity::new, SpawnGroup.MISC)
		.maxTrackingRange(10)
		.setDimensions(31f, 16f)
		.build("airship"));

	@SuppressWarnings("unchecked")
	public static final EntityType<AirshipPartEntity> AIRSHIP_PART =
		(EntityType<AirshipPartEntity>) INSTANCE.register("airship_part", EntityType.Builder
			.<AirshipPartEntity>create(AirshipPartEntity::new, SpawnGroup.MISC)
			.setDimensions(4.4f, 4.0f)
			.maxTrackingRange(10)
			.trackingTickInterval(1)
			.disableSummon()
			.build("airship_part"));

	@SuppressWarnings("unchecked")
	public static final EntityType<BrutusDaggerEntity> BRUTUS_DAGGER =
		(EntityType<BrutusDaggerEntity>) INSTANCE.register("brutus", EntityType.Builder
			.<BrutusDaggerEntity>create(BrutusDaggerEntity::new, SpawnGroup.MISC)
			.setDimensions(0.5f, 0.5f)
			.maxTrackingRange(10)
			.build("brutus"));

	private ContractsEntities() {}

	@Override
	public Registry<EntityType<?>> registry() {
		return Registry.ENTITY_TYPE;
	}

	public void init() {
		Contracts.LOGGER.info("Registering entities for {}", Contracts.MOD_ID);
	}
}
