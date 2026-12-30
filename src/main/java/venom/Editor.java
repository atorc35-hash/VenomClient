package venom;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class Editor extends GuiScreen {
    private int sel = -1, dx, dy;

    @Override
    public void initGui() {
        buttonList.clear();
        buttonList.add(new GuiButton(0, width / 2 - 60, height - 60, 120, 20, "Resetar posições"));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        Config.resetarPosicoes();
    }

    private int w(int i) { return Hud.I.largura(i) * Config.tam[i] / 10; }
    private int h(int i) { return Hud.I.altura(i) * Config.tam[i] / 10; }

    @Override
    public void drawScreen(int mx, int my, float t) {
        drawCenteredString(fontRendererObj, "Arraste os itens", width / 2, height / 2, 0xFFFFFF);
        for (int i = 0; i < 4; i++) {
            if (!Config.on[i]) continue;
            Hud.I.elemento(i, true);
            int x = Config.x[i], y = Config.y[i], cor = i == sel ? 0xFF39FF14 : 0x80FFFFFF;
            drawHorizontalLine(x - 1, x + w(i), y - 1, cor);
            drawHorizontalLine(x - 1, x + w(i), y + h(i), cor);
            drawVerticalLine(x - 1, y - 1, y + h(i), cor);
            drawVerticalLine(x + w(i), y - 1, y + h(i), cor);
        }
        super.drawScreen(mx, my, t);
    }

    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        super.mouseClicked(mx, my, botao);
        if (botao != 0) return;
        for (int i = 0; i < 4; i++) {
            if (Config.on[i] && mx >= Config.x[i] && mx < Config.x[i] + w(i) && my >= Config.y[i] && my < Config.y[i] + h(i)) {
                sel = i;
                dx = mx - Config.x[i];
                dy = my - Config.y[i];
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int botao, long tempo) {
        if (sel < 0) return;
        Config.x[sel] = Math.max(0, Math.min(width - w(sel), mx - dx));
        Config.y[sel] = Math.max(0, Math.min(height - h(sel), my - dy));
    }

    @Override
    protected void mouseReleased(int mx, int my, int estado) {
        super.mouseReleased(mx, my, estado);
        sel = -1;
    }

    @Override
    public void onGuiClosed() {
        Config.salvar();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}