package io.github.theonilsson.contracts.client.render;

import io.github.theonilsson.contracts.entity.SyringeProjectileEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class SyringeProjectileRenderer extends FlyingItemEntityRenderer<SyringeProjectileEntity> {
	public SyringeProjectileRenderer(EntityRendererFactory.Context context) {
		super(context);
	}
}
