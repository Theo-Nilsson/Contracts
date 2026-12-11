package io.github.theonilsson.contracts.registry;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.jetbrains.annotations.Nullable;

public interface Register<T> {

	Registry<T> registry();

	default T register(String id, T t) {
		return this.register(Contracts.id(id), t);
	}

	default T register(Identifier id, T t) {
		return Registry.register(registry(), id, t);
	}

	@Nullable
	default T get(Identifier id) {
		return registry().get(id);
	}
}
