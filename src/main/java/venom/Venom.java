package venom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "venom", name = "Venom Client", version = "0.2", clientSideOnly = true)
public class Venom {
    private final Minecraft mc = Minecraft.getMinecraft();
    private int ultimoFps = -1;
    private String texto = "";

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Hud());
        GameSettings g = mc.gameSettings;
        g.fancyGraphics = false;
        g.clouds = 0;
        g.particleSetting = 2;
        g.ambientOcclusion = 0;
        g.entityShadows = false;
        g.useVbo = true;
        g.saveOptions();
    }

    // Não desenha mobs a mais de 32 blocos (jogadores continuam visíveis)
    @SubscribeEvent
    public void mobs(RenderLivingEvent.Pre e) {
        if (mc.thePlayer == null || e.entity instanceof EntityPlayer || e.entity instanceof EntityArmorStand) return;
        if (e.entity.getDistanceSqToEntity(mc.thePlayer) > 1024) e.setCanceled(true);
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