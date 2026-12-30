package venom;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class Editor extends GuiScreen {
    private final Hud hud = new Hud();
    private int sel = 0, dx, dy;
    private boolean arrastando;

    @Override
    public void initGui() {
        int cx = width / 2, y = height - 60;
        buttonList.clear();
        buttonList.add(new GuiButton(0, cx - 110, y, 30, 20, "-"));
        buttonList.add(new GuiButton(1, cx - 76, y, 30, 20, "+"));
        buttonList.add(new GuiButton(2, cx - 42, y, 40, 20, "Cor"));
        buttonList.add(new GuiButton(3, cx + 2, y, 50, 20, "Fundo"));
        buttonList.add(new GuiButton(4, cx + 56, y, 55, 20, "Resetar"));
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id == 0) Config.tam[sel] = Math.max(50, Config.tam[sel] - 10);
        if (b.id == 1) Config.tam[sel] = Math.min(200, Config.tam[sel] + 10);
        if (b.id == 2) Config.cor[sel] = (Config.cor[sel] + 1) % Config.CORES.length;
        if (b.id == 3) Config.fundo[sel] = !Config.fundo[sel];
        if (b.id == 4) Config.resetar();
    }

    private int w(int i) { return hud.largura(i) * Config.tam[i] / 100; }
    private int h(int i) { return hud.altura(i) * Config.tam[i] / 100; }

    @Override
    public void drawScreen(int mx, int my, float t) {
        drawCenteredString(fontRendererObj, "Arraste os itens. Toque em um para editar.", width / 2, height / 2, 0xFFFFFF);
        for (int i = 0; i < 3; i++) {
            if (!Config.on[i]) continue;
            hud.elemento(i);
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
        for (int i = 0; i < 3; i++) {
            if (Config.on[i] && mx >= Config.x[i] && mx < Config.x[i] + w(i) && my >= Config.y[i] && my < Config.y[i] + h(i)) {
                sel = i;
                dx = mx - Config.x[i];
                dy = my - Config.y[i];
                arrastando = true;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int botao, long tempo) {
        if (!arrastando) return;
        Config.x[sel] = Math.max(0, Math.min(width - w(sel), mx - dx));
        Config.y[sel] = Math.max(0, Math.min(height - h(sel), my - dy));
    }

    @Override
    protected void mouseReleased(int mx, int my, int estado) {
        super.mouseReleased(mx, my, estado);
        arrastando = false;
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
