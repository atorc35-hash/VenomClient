package venom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "venom", name = "Venom Client", version = "0.3", clientSideOnly = true)
public class Venom {
    public static final KeyBinding abrir = new KeyBinding("Abrir Mod Menu", Keyboard.KEY_RSHIFT, "Venom Client");
    private final Minecraft mc = Minecraft.getMinecraft();

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        Config.carregar();
        ClientRegistry.registerKeyBinding(abrir);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new Hud());
    }

    @SubscribeEvent
    public void tecla(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && abrir.isPressed() && mc.currentScreen == null)
            mc.displayGuiScreen(new Menu());
    }

    @SubscribeEvent
    public void mobs(RenderLivingEvent.Pre e) {
        if (!Config.on[Config.MOBS] || mc.thePlayer == null
                || e.entity instanceof EntityPlayer || e.entity instanceof EntityArmorStand) return;
        if (e.entity.getDistanceSqToEntity(mc.thePlayer) > 1024) e.setCanceled(true);
    }
}