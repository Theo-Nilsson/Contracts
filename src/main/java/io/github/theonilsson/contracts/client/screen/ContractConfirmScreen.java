package io.github.theonilsson.contracts.client.screen;

import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.PacketByteBufs;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

public class ContractConfirmScreen extends Screen {

	private final Hand hand;

	public ContractConfirmScreen(Hand hand) {
		super(Text.literal("Sign Contract?"));
		this.hand = hand;
	}

	@Override
	protected void init() {
		super.init();

		int centerX = this.width / 2;
		int centerY = this.height / 2;

		this.addDrawableChild(
			new ButtonWidget(
				centerX - 105,
				centerY,
				100,
				20,
				Text.literal("Sign"),
				button -> {
					PacketByteBuf buf = PacketByteBufs.create();
					buf.writeEnumConstant(hand);
					ClientPlayNetworking.send(ContractsPackets.SIGN_CONTRACT_ID, buf);
					MinecraftClient.getInstance().setScreen(null);
				}
			)
		);

		this.addDrawableChild(
			new ButtonWidget(
				centerX + 5,
				centerY,
				100,
				20,
				Text.literal("Cancel"),
				button -> MinecraftClient.getInstance().setScreen(null)
			)
		);
	}

	@Override
	public void render(
		MatrixStack matrices,
		int mouseX,
		int mouseY,
		float delta
	) {
		this.renderBackground(matrices);

		drawCenteredText(
			matrices,
			this.textRenderer,
			Text.literal("Are you sure you want to sign this contract?"),
			this.width / 2,
			this.height / 2 - 30,
			0xFFFFFF
		);

		super.render(matrices, mouseX, mouseY, delta);
	}
}
