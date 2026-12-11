package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractCurse;
import io.github.theonilsson.contracts.contract.CurseInstance;
import io.github.theonilsson.contracts.init.ContractsCurses;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ContractsPlayerComponent implements AutoSyncedComponent {

	public static final ComponentKey<ContractsPlayerComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("contract-player"), ContractsPlayerComponent.class);
	private static final UUID MAX_HEALTH_LOSS_ID = UUID.fromString("81c85985-bc98-42f5-a425-179b8c8d323f");

	private float maxHealthLoss = 0.0f;
	private final List<CurseInstance> curses = new ArrayList<>();
	private final List<Arm> removedArms = new ArrayList<>();
	private final PlayerEntity player;
	private boolean isScientist = false;

	public ContractsPlayerComponent(PlayerEntity player) {
		this.player = player;
	}

	@Override
	public void readFromNbt(NbtCompound tag) {
		maxHealthLoss = tag.getFloat("maxHealthLoss");

		curses.clear();
		NbtList cursesList = tag.getList("curses", NbtElement.COMPOUND_TYPE);
		for (NbtElement element : cursesList) {
			NbtCompound curseCompound = (NbtCompound) element;
			ContractCurse curse = ContractsCurses.INSTANCE.get(new Identifier(curseCompound.getString("id")));
			if (curse != null) {
				curses.add(new CurseInstance(curse));
			}
		}

		removedArms.clear();
		NbtList removedArmsList = tag.getList("removedArms", NbtElement.STRING_TYPE);
		for (NbtElement element : removedArmsList) {
			try {
				removedArms.add(Arm.valueOf(element.asString()));
			} catch (IllegalArgumentException e) {
				Contracts.LOGGER.error("Couldn't find arm with name {}", element.asString());
			}
		}

		isScientist = tag.getBoolean("isScientist");
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		tag.putFloat("maxHealthLoss", maxHealthLoss);

		NbtList cursesList = new NbtList();
		for (CurseInstance curseInstance : curses) {
			NbtCompound curseCompound = new NbtCompound();
			curseCompound.put("id", NbtString.of(curseInstance.getCurse().getId().toString()));
			cursesList.add(curseCompound);
		}
		tag.put("curses", cursesList);

		NbtList removedArmsList = new NbtList();
		for (Arm arm : removedArms) {
			removedArmsList.add(NbtString.of(arm.name()));
		}
		tag.put("removedArms", removedArmsList);

		tag.putBoolean("isScientist", isScientist);
	}

	public void applyMaxHealthLoss() {
		if (player == null) return;
		EntityAttributeInstance instance = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
		if (instance == null) return;

		instance.removeModifier(MAX_HEALTH_LOSS_ID);
		if (maxHealthLoss > 0f) {
			instance.addPersistentModifier(new EntityAttributeModifier(
				MAX_HEALTH_LOSS_ID, "Max Health Loss", -maxHealthLoss,
				EntityAttributeModifier.Operation.ADDITION));
		}
	}

	public void setMaxHealthLoss(float maxHealthLoss) {
		this.maxHealthLoss = maxHealthLoss;
	}

	public float getMaxHealthLoss() {
		return maxHealthLoss;
	}

	public void tickCurses() {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		for (CurseInstance curseInstance : curses) {
			curseInstance.getCurse().tick(serverPlayer);
		}
	}

	public void reapplyCurses() {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		for (CurseInstance curseInstance : curses) {
			curseInstance.getCurse().reapply(serverPlayer);
		}
	}

	public void addCurse(CurseInstance curseInstance) {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		curseInstance.getCurse().apply(serverPlayer);
		curses.add(curseInstance);
	}

	public void removeCurse(CurseInstance curseInstance) {
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		if (curses.contains(curseInstance)) {
			curseInstance.getCurse().remove(serverPlayer);
			curses.remove(curseInstance);
		}
	}

	public List<CurseInstance> getCurses() {
		return curses;
	}

	public void clearCurses() {
		curses.clear();
	}

	public List<Arm> getRemovedArms() {
		return removedArms;
	}

	public void addRemovedArm(Arm arm) {
		removedArms.add(arm);
	}

	public void clearRemovedArms() {
		removedArms.clear();
	}

	public boolean isScientist() {
		return isScientist;
	}

	public void setScientist(boolean isScientist) {
		this.isScientist = isScientist;
	}
}
