package venom;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;
import net.minecraft.client.Minecraft;

public class Config {
    public static final int FPS = 0, CPS = 1, TECLAS = 2, SPRINT = 3, MOBS = 4;
    public static final String[] NOMES = {"FPS", "CPS", "Teclas", "Sprint auto", "Ocultar mobs longe"};
    public static final boolean[] on = {true, true, true, true, true};

    private static File arquivo() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/venom.properties");
    }

    public static void carregar() {
        try (InputStream in = new FileInputStream(arquivo())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < on.length; i++) on[i] = Boolean.parseBoolean(p.getProperty("m" + i, "true"));
        } catch (Exception ignorado) {
            // primeira vez: usa o padrão
        }
    }

    public static void salvar() {
        try (OutputStream out = new FileOutputStream(arquivo())) {
            Properties p = new Properties();
            for (int i = 0; i < on.length; i++) p.setProperty("m" + i, String.valueOf(on[i]));
            p.store(out, "Venom Client");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
