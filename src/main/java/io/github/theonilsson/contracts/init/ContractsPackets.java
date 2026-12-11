package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.util.Identifier;

public class ContractsPackets {

	public static final Identifier APPLY_CONSEQUENCE_ID = Contracts.id("apply_consequence");
	public static final Identifier BREAK_CONTRACT_ID = Contracts.id("break_contract");
	public static final Identifier SHRINK_ITEM_STACK_ID = Contracts.id("shrink_item_stack");
	public static final Identifier SIGN_CONTRACT_ID = Contracts.id("sign_contract");
	public static final Identifier OPEN_CONTRACT_SCREEN_ID = Contracts.id("open_contract_screen");
	public static final Identifier OPEN_CONTRACT_BREAK_SCREEN_ID = Contracts.id("open_contract_break_screen");
	public static final Identifier SHOW_CONTRACT_FLASH_ID = Contracts.id("show_contract_flash");
	public static final Identifier CREATIVE_BIND_ID = Contracts.id("creative_bind");
}
