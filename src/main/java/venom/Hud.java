package venom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Hud {
    public static final Hud I = new Hud();
    private final Minecraft mc = Minecraft.getMinecraft();
    private final long[] esq = new long[40], dir = new long[40];
    private int iEsq, iDir, cpsE = -1, cpsD = -1, fps = -1;
    private String textoCps = "", textoFps = "";

    public void mudou() {
        fps = cpsE = cpsD = -1;
    }

    @SubscribeEvent
    public void clique(MouseEvent e) {
        if (!e.buttonstate) return;
        if (e.button == 0) esq[iEsq++ % 40] = System.currentTimeMillis();
        if (e.button == 1) dir[iDir++ % 40] = System.currentTimeMillis();
    }

    @SubscribeEvent
    public void sprint(TickEvent.ClientTickEvent e) {
        if (Config.on[Config.SPRINT] && e.phase == TickEvent.Phase.START && mc.thePlayer != null && mc.currentScreen == null)
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
    }

    @SubscribeEvent
    public void desenhar(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.TEXT || mc.gameSettings.showDebugInfo
                || mc.currentScreen instanceof Editor) return;
        for (int i = 0; i < 4; i++) if (Config.on[i]) elemento(i, false);
    }

    private String texto(int i, boolean editando) {
        if (i == Config.FPS) {
            int f = Minecraft.getDebugFPS();
            if (f != fps) {
                fps = f;
                textoFps = Config.txt[0].replace("{fps}", "" + f);
            }
            return textoFps;
        }
        if (i == Config.CPS) {
            long agora = System.currentTimeMillis();
            int a = contar(esq, agora), b = contar(dir, agora);
            if (a != cpsE || b != cpsD) {
                cpsE = a;
                cpsD = b;
                String n = Config.cpsModo == 1 ? "" + a : Config.cpsModo == 2 ? "" + b : a + " | " + b;
                textoCps = Config.txt[1].replace("{cps}", n);
            }
            return textoCps;
        }
        boolean correndo = editando || (mc.thePlayer != null && mc.thePlayer.isSprinting());
        return Config.txt[correndo ? 2 : 3];
    }

    public int largura(int i) {
        return i == Config.TECLAS ? 64 : mc.fontRendererObj.getStringWidth(texto(i, true)) + 6;
    }

    public int altura(int i) {
        if (i != Config.TECLAS) return 12;
        return 42 + (Config.mouse ? 22 : 0) + (Config.espaco ? 16 : 0);
    }

    public void elemento(int i, boolean editando) {
        String s = i == Config.TECLAS ? null : texto(i, editando);
        if (s != null && s.isEmpty()) return;
        float t = Config.tam[i] / 10f;

        GlStateManager.pushMatrix();
        GlStateManager.translate(Config.x[i], Config.y[i], 0);
        GlStateManager.scale(t, t, 1);

        if (s == null) teclas();
        else {
            fundo(0, 0, mc.fontRendererObj.getStringWidth(s) + 6, 12, Config.alfa[i]);
            mc.fontRendererObj.drawStringWithShadow(s, 3, 2, Config.CORES[Config.cor[i]]);
        }
        GlStateManager.popMatrix();
    }

    private void teclas() {
        tecla("W", 22, 0, 20, 20, mc.gameSettings.keyBindForward);
        tecla("A", 0, 22, 20, 20, mc.gameSettings.keyBindLeft);
        tecla("S", 22, 22, 20, 20, mc.gameSettings.keyBindBack);
        tecla("D", 44, 22, 20, 20, mc.gameSettings.keyBindRight);
        int yy = 44;
        if (Config.mouse) {
            tecla("LMB", 0, yy, 31, 20, mc.gameSettings.keyBindAttack);
            tecla("RMB", 33, yy, 31, 20, mc.gameSettings.keyBindUseItem);
            yy += 22;
        }
        if (Config.espaco) tecla("---", 0, yy, 64, 14, mc.gameSettings.keyBindJump);
    }

    private void fundo(int x, int y, int w, int h, int alfa) {
        if (alfa > 0) Gui.drawRect(x, y, x + w, y + h, (alfa * 255 / 10) << 24);
    }

    private void tecla(String nome, int x, int y, int w, int h, KeyBinding k) {
        boolean on = k.isKeyDown();
        int cor = Config.CORES[Config.cor[Config.TECLAS]];
        if (on) Gui.drawRect(x, y, x + w, y + h, 0xC0000000 | cor);
        else fundo(x, y, w, h, Config.alfa[Config.TECLAS]);
        mc.fontRendererObj.drawString(nome, x + (w - mc.fontRendererObj.getStringWidth(nome)) / 2, y + (h - 7) / 2, on ? 0x000000 : cor);
    }

    private int contar(long[] cliques, long agora) {
        int n = 0;
        for (long t : cliques) if (agora - t < 1000) n++;
        return n;
    }
}