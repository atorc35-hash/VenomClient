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
    private final Minecraft mc = Minecraft.getMinecraft();
    private final long[] esq = new long[40], dir = new long[40];
    private int iEsq, iDir, cpsE = -1, cpsD = -1, fps = -1;
    private String cps = "CPS 0 | 0", textoFps = "Venom | 0 FPS";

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
        for (int i = 0; i < 3; i++) if (Config.on[i]) elemento(i);
    }

    public int largura(int i) {
        if (i == Config.TECLAS) return 64;
        return mc.fontRendererObj.getStringWidth(i == Config.FPS ? textoFps : cps) + 4;
    }

    public int altura(int i) {
        return i == Config.TECLAS ? 64 : 12;
    }

    public void elemento(int i) {
        atualizar(i);
        float s = Config.tam[i] / 100f;
        int cor = Config.CORES[Config.cor[i]];

        GlStateManager.pushMatrix();
        GlStateManager.translate(Config.x[i], Config.y[i], 0);
        GlStateManager.scale(s, s, 1);

        if (i == Config.TECLAS) {
            tecla("W", 22, 0, 20, mc.gameSettings.keyBindForward, cor);
            tecla("A", 0, 22, 20, mc.gameSettings.keyBindLeft, cor);
            tecla("S", 22, 22, 20, mc.gameSettings.keyBindBack, cor);
            tecla("D", 44, 22, 20, mc.gameSettings.keyBindRight, cor);
            tecla("PULO", 0, 44, 64, mc.gameSettings.keyBindJump, cor);
        } else {
            if (Config.fundo[i]) Gui.drawRect(0, 0, largura(i), 12, 0x80000000);
            mc.fontRendererObj.drawStringWithShadow(i == Config.FPS ? textoFps : cps, 2, 2, cor);
        }
        GlStateManager.popMatrix();
    }

    private void atualizar(int i) {
        if (i == Config.FPS) {
            int f = Minecraft.getDebugFPS();
            if (f != fps) {
                fps = f;
                textoFps = "Venom | " + f + " FPS";
            }
        } else if (i == Config.CPS) {
            long agora = System.currentTimeMillis();
            int a = contar(esq, agora), b = contar(dir, agora);
            if (a != cpsE || b != cpsD) {
                cpsE = a;
                cpsD = b;
                cps = "CPS " + a + " | " + b;
            }
        }
    }

    private int contar(long[] cliques, long agora) {
        int n = 0;
        for (long t : cliques) if (agora - t < 1000) n++;
        return n;
    }

    private void tecla(String nome, int x, int y, int largura, KeyBinding k, int cor) {
        boolean on = k.isKeyDown();
        if (on) Gui.drawRect(x, y, x + largura, y + 20, 0xB0000000 | cor);
        else if (Config.fundo[Config.TECLAS]) Gui.drawRect(x, y, x + largura, y + 20, 0x80000000);
        mc.fontRendererObj.drawString(nome, x + (largura - mc.fontRendererObj.getStringWidth(nome)) / 2, y + 6, on ? 0x000000 : cor);
    }
}