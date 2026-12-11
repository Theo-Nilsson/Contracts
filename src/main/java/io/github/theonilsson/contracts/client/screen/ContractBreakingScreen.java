package io.github.theonilsson.contracts.client.screen;

import io.github.theonilsson.contracts.client.screen.widget.ConsequenceButton;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.PacketByteBufs;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

import java.util.List;

public class ContractBreakingScreen extends Screen {

	private static final int BUTTON_SIZE = 32;
	private static final int GAP = 8;

	private final List<ContractConsequence> consequences;
	private final Hand hand;

	public ContractBreakingScreen(List<ContractConsequence> consequences, Hand hand) {
		super(Text.literal("Choose a consequence"));
		this.consequences = consequences;
		this.hand = hand;
	}

	@Override
	protected void init() {
		int columns = Math.max(1, Math.min(consequences.size(), (width - 40) / (BUTTON_SIZE + GAP)));
		int rows = (consequences.size() + columns - 1) / columns;

		int gridW = columns * BUTTON_SIZE + (columns - 1) * GAP;
		int gridH = rows * BUTTON_SIZE + (rows - 1) * GAP;
		int startX = (width - gridW) / 2;
		int startY = (height - gridH) / 2;

		for (int i = 0; i < consequences.size(); i++) {
			ContractConsequence consequence = consequences.get(i);
			int x = startX + (i % columns) * (BUTTON_SIZE + GAP);
			int y = startY + (i / columns) * (BUTTON_SIZE + GAP);

			addDrawableChild(new ConsequenceButton(x, y, BUTTON_SIZE, consequence, button -> {
				MinecraftClient client = MinecraftClient.getInstance();
				ConsequenceButton consequenceButton = (ConsequenceButton) button;
				PacketByteBuf buf = PacketByteBufs.create();
				buf.writeIdentifier(ContractsConsequences.INSTANCE.registry().getId(consequenceButton.getConsequence()));
				buf.writeEnumConstant(hand);
				ClientPlayNetworking.send(ContractsPackets.APPLY_CONSEQUENCE_ID, buf);

				PacketByteBuf buf2 = PacketByteBufs.create();
				buf2.writeEnumConstant(hand);
				ClientPlayNetworking.send(ContractsPackets.SHRINK_ITEM_STACK_ID, buf2);

				if (client.player != null) {
					client.gameRenderer.showFloatingItem(client.player.getStackInHand(hand));
				}

				client.setScreen(null);
			}));
		}
	}

	@Override
	public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
		renderBackground(matrices);
		drawCenteredText(matrices, textRenderer, title, width / 2, 20, 0xFFFFFF);
		super.render(matrices, mouseX, mouseY, delta); // draws the buttons

		// tooltip for whichever button is hovered
		for (var child : children()) {
			if (child instanceof ConsequenceButton b && b.isHoveredOrFocused()) {
				renderTooltip(matrices, b.getConsequence().getDescription(), mouseX, mouseY);
				break;
			}
		}
	}
}
