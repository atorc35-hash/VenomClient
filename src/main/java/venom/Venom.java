package venom;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "venom", name = "Venom Client", version = "0.1", clientSideOnly = true)
public class Venom {
    private final Minecraft mc = Minecraft.getMinecraft();
    private int ultimoFps = -1;
    private String texto = "";

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void hud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.TEXT || mc.gameSettings.showDebugInfo) return;
        int fps = Minecraft.getDebugFPS();
        if (fps != ultimoFps) {
            ultimoFps = fps;
            texto = "Venom | " + fps + " FPS";
        }
        mc.fontRendererObj.drawStringWithShadow(texto, 4, 4, 0xFFFFFF);
    }
}
