package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.entity.EntityType;
import net.minecraft.tag.TagKey;
import net.minecraft.util.registry.Registry;

public class ContractsEntityTags {

	public static final TagKey<EntityType<?>> RITUAL_TRIBUTES = register("ritual_tribute");

	private static TagKey<EntityType<?>> register(String id) {
		return TagKey.of(Registry.ENTITY_TYPE_KEY, Contracts.id(id));
	}
}
