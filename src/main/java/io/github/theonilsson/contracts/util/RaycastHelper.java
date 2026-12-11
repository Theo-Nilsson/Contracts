package io.github.theonilsson.contracts.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;
import java.util.function.Predicate;

public class RaycastHelper {

	@Nullable
	public static EntityHitResult raycast(Entity source, double maxDistance, Predicate<Entity> filter) {
		Vec3d start = source.getCameraPosVec(1.0F);
		Vec3d direction = source.getRotationVec(1.0F);
		Vec3d end = start.add(direction.multiply(maxDistance));

		Box searchBox = source.getBoundingBox()
			.stretch(direction.multiply(maxDistance))
			.expand(1.0d, 1.0d, 1.0d);

		return ProjectileUtil.raycast(
			source,
			start,
			end,
			searchBox,
			target -> !target.isSpectator() && target.collides() && filter.test(target),
			maxDistance * maxDistance
		);
	}
}
