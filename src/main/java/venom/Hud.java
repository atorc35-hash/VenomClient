package venom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class Hud {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final long[] esq = new long[40], dir = new long[40];
    private int iEsq, iDir, cpsE = -1, cpsD = -1, fps = -1;
    private String cps = "", textoFps = "";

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
        if (e.type != RenderGameOverlayEvent.ElementType.TEXT || mc.gameSettings.showDebugInfo) return;

        if (Config.on[Config.FPS]) {
            int f = Minecraft.getDebugFPS();
            if (f != fps) {
                fps = f;
                textoFps = "Venom | " + f + " FPS";
            }
            mc.fontRendererObj.drawStringWithShadow(textoFps, 4, 4, 0xFFFFFF);
        }

        if (Config.on[Config.CPS]) {
            long agora = System.currentTimeMillis();
            int a = contar(esq, agora), b = contar(dir, agora);
            if (a != cpsE || b != cpsD) {
                cpsE = a;
                cpsD = b;
                cps = "CPS " + a + " | " + b;
            }
            mc.fontRendererObj.drawStringWithShadow(cps, 4, 16, 0xFFFFFF);
        }

        if (Config.on[Config.TECLAS]) {
            tecla("W", 26, 28, 20, mc.gameSettings.keyBindForward);
            tecla("A", 4, 50, 20, mc.gameSettings.keyBindLeft);
            tecla("S", 26, 50, 20, mc.gameSettings.keyBindBack);
            tecla("D", 48, 50, 20, mc.gameSettings.keyBindRight);
            tecla("PULO", 4, 72, 64, mc.gameSettings.keyBindJump);
        }
    }

    private int contar(long[] cliques, long agora) {
        int n = 0;
        for (long t : cliques) if (agora - t < 1000) n++;
        return n;
    }

    private void tecla(String nome, int x, int y, int largura, KeyBinding k) {
        boolean on = k.isKeyDown();
        Gui.drawRect(x, y, x + largura, y + 20, on ? 0xB0FFFFFF : 0x80000000);
        mc.fontRendererObj.drawString(nome, x + (largura - mc.fontRendererObj.getStringWidth(nome)) / 2, y + 6, on ? 0x000000 : 0xFFFFFF);
    }
}