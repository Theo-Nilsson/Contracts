package io.github.theonilsson.contracts.client.screen.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.theonilsson.contracts.contract.consequences.ContractConsequence;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;

public class ConsequenceButton extends ButtonWidget {

	private static final int TEXTURE_SIZE = 16;

	private final ContractConsequence consequence;

	public ConsequenceButton(int x, int y, int size, ContractConsequence consequence, ButtonWidget.PressAction onPress) {
		super(x, y, size, size, consequence.getDescription(), onPress);
		this.consequence = consequence;
	}

	public ContractConsequence getConsequence() {
		return consequence;
	}

	@Override
	public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float delta) {
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, consequence.getIcon());
		RenderSystem.setShaderColor(1f, 1f, 1f, this.alpha);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		drawTexture(matrices, x, y, width, height,
			0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);

		if (isHoveredOrFocused()) {
			fill(matrices, x, y, x + width, y + height, 0x40FFFFFF);
			fill(matrices, x, y, x + width, y + 1, 0xFFFFFFFF);
			fill(matrices, x, y + height - 1, x + width, y + height, 0xFFFFFFFF);
			fill(matrices, x, y, x + 1, y + height, 0xFFFFFFFF);
			fill(matrices, x + width - 1, y, x + width, y + height, 0xFFFFFFFF);
		}

		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
	}
}
