package lori.flab.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FlabScreen extends Screen {

    public FlabScreen() {
        super(Component.literal("Configuração"));
    }

    @Override
    protected void init() {
        super.init();

        int larguraBotao = 150;
        int alturaBotao = 20;

        int x = (this.width - larguraBotao) / 2;
        int y = (this.height - alturaBotao) / 2;

        Button botaoFechar = Button.builder(Component.literal("Fechar"), btn -> {
            this.onClose();
        }).bounds(x, y, larguraBotao, alturaBotao).build();

        this.addRenderableWidget(botaoFechar);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {

        super.render(graphics, mouseX, mouseY, partialTick);

        graphics.drawCenteredString(
            this.font,
            Component.literal("Feel Like a Boss - Menu Principal"),
            this.width / 2,
            (this.height / 2) - 30,
            0xFFFFFFFF
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}