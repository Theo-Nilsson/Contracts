package io.github.theonilsson.contracts.registry;

import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public interface ConditionalRegister<T> extends Register<T> {

	boolean shouldRegister();

	@Nullable
	@Override
	default T register(String id, T t) {
		if (!shouldRegister()) return null;
		return Register.super.register(id, t);
	}

	@Nullable
	@Override
	default T register(Identifier id, T t) {
		if (!shouldRegister()) return null;
		return Register.super.register(id, t);
	}
}
