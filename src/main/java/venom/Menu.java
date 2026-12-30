package venom;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

public class Menu extends GuiScreen {
    private static final int W = 104, H = 30, TOTAL = 7;

    private int x(int i) { return width / 2 - W - 3 + (i % 2) * (W + 6); }
    private int y(int i) { return height / 2 - 64 + (i / 2) * (H + 6); }

    @Override
    public void drawScreen(int mx, int my, float t) {
        int cx = width / 2, topo = height / 2 - 92;
        drawRect(cx - 115, topo, cx + 115, topo + 174, 0xE0101014);
        drawRect(cx - 115, topo, cx + 115, topo + 2, 0xFF39FF14);
        drawCenteredString(fontRendererObj, "VENOM CLIENT", cx, topo + 10, 0x39FF14);

        for (int i = 0; i < TOTAL; i++) {
            int x = x(i), y = y(i);
            boolean modulo = i < Config.on.length;
            boolean ligado = modulo && Config.on[i];
            boolean sobre = mx >= x && mx < x + W && my >= y && my < y + H;

            String nome = modulo ? Config.NOMES[i] : i == 5 ? "Vídeo leve" : "Editar HUD";
            String estado = modulo ? (ligado ? "LIGADO" : "DESLIGADO") : i == 5 ? "APLICAR" : "ABRIR";

            drawRect(x, y, x + W, y + H, sobre ? 0xFF2A2A32 : 0xFF1C1C22);
            drawRect(x, y, x + 3, y + H, ligado ? 0xFF39FF14 : 0xFF55555F);
            drawCenteredString(fontRendererObj, nome, x + W / 2, y + 6, 0xFFFFFF);
            drawCenteredString(fontRendererObj, estado, x + W / 2, y + 18, ligado ? 0x39FF14 : 0x999999);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        if (botao != 0) return;
        for (int i = 0; i < TOTAL; i++) {
            if (mx < x(i) || mx >= x(i) + W || my < y(i) || my >= y(i) + H) continue;
            if (i < Config.on.length) Config.on[i] = !Config.on[i];
            else if (i == 5) videoLeve();
            else mc.displayGuiScreen(new Editor());
            return;
        }
    }

    private void videoLeve() {
        GameSettings g = mc.gameSettings;
        g.fancyGraphics = false;
        g.clouds = 0;
        g.particleSetting = 2;
        g.ambientOcclusion = 0;
        g.entityShadows = false;
        g.useVbo = true;
        g.saveOptions();
        mc.renderGlobal.loadRenderers();
    }

    @Override
    protected void keyTyped(char c, int tecla) throws IOException {
        if (tecla == 1 || tecla == Venom.abrir.getKeyCode()) mc.displayGuiScreen(null);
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