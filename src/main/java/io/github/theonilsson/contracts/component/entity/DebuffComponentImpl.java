package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DebuffComponentImpl implements DebuffComponent, AutoSyncedComponent {

	private static final UUID MODIFIER_UUID = UUID.fromString("8d6a39a7-4bfd-47b1-b9a2-ae5c8f6410b9");

	private final PlayerEntity player;

	private final List<Arm> arms = new ArrayList<>();
	private int maxHpLost = 0;

	public DebuffComponentImpl(PlayerEntity player) {
		this.player = player;
	}

	@Override
	public void readFromNbt(NbtCompound tag) {
		arms.clear();
		for (NbtElement element : tag.getList("arms", NbtElement.STRING_TYPE)) {
			String arm = element.asString();
			arms.add(Arm.valueOf(arm));
		}
		maxHpLost = tag.getInt("maxHpLost");
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		NbtList list = new NbtList();
		for (Arm arm : arms) {
			list.add(NbtString.of(arm.toString()));
		}
		tag.put("arms", list);
		tag.putInt("maxHpLost", maxHpLost);
	}

	@Override
	public boolean isArmRemoved(Arm arm) {
		return arms.contains(arm);
	}

	@Override
	public boolean isArmRemoved(Hand hand) {
		Arm arm = hand == Hand.MAIN_HAND
			? player.getMainArm()
			: player.getMainArm().getOpposite();

		return arm == Arm.LEFT
			? isArmRemoved(Arm.LEFT)
			: isArmRemoved(Arm.RIGHT);
	}

	@Override
	public void setArmRemoved(Arm arm) {
		if (!arms.contains(arm)) arms.add(arm);
	}

	@Override
	public void setArmRemoved(Arm arm, boolean removed) {
		if (removed && !arms.contains(arm)) arms.add(arm);
		else arms.remove(arm);
	}

	@Override
	public int maxHpLost() {
		return maxHpLost;
	}

	@Override
	public void addMaxHpLost(int loss) {
		maxHpLost += loss;
	}

	@Override
	public void resetMaxHpLost() {
		maxHpLost = 0;
	}

	@Override
	public void applyHpLoss() {
		EntityAttributeInstance inst = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (inst == null) return;

		EntityAttributeModifier current = inst.getModifier(MODIFIER_UUID);
		if (current == null || current.getValue() != -maxHpLost) {
			inst.removeModifier(MODIFIER_UUID);
			inst.addTemporaryModifier(new EntityAttributeModifier(
				MODIFIER_UUID, "maxHpLoss", -maxHpLost, EntityAttributeModifier.Operation.ADDITION));
		}

		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}
}
