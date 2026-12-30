package io.github.theonilsson.contracts.register;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public interface Register<T> {

	Registry<T> registry();

	default boolean shouldRegister() { return true; }

	default T register(Identifier id, T obj) {
		if (shouldRegister()) {
			return Registry.register(registry(), id, obj);
		}
		Contracts.LOGGER.info("Object '{}' not registered due to shouldRegister condition not being met.", id);
		return obj;
	}

	default void init() {
		Contracts.LOGGER.info("Registering {} for {}.", registry().getKey().getValue().getNamespace(), Contracts.MOD_ID);
	}
}
