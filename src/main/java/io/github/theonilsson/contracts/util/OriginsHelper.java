package io.github.theonilsson.contracts.util;

import io.github.apace100.origins.component.OriginComponent;
import io.github.apace100.origins.origin.OriginLayer;
import io.github.apace100.origins.origin.OriginLayers;
import io.github.apace100.origins.origin.OriginRegistry;
import io.github.apace100.origins.registry.ModComponents;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;

public class OriginsHelper {

	public static void setSecondaryOrigin(LivingEntity entity, Identifier originId) {
		OriginComponent comp = ModComponents.ORIGIN.getNullable(entity);
		if (comp == null) return;
		OriginLayer layer;
		try {
			layer = OriginLayers.getLayer(Contracts.id("secondary"));
		} catch (Exception ignored) {
			Contracts.LOGGER.error("Could not get secondary layer from id: {}", originId.toString());
			return;
		}
		if (!comp.hasOrigin(layer)) {
			comp.setOrigin(layer, OriginRegistry.get(originId));
			ModComponents.ORIGIN.sync(entity);
		}
	}
}
