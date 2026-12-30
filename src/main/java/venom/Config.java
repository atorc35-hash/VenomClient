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
    public static final int[] CORES = {0xFFFFFF, 0x39FF14, 0xFF4040, 0x40C4FF, 0xFFD700, 0xFF55FF};

    // HUD: 0 = FPS, 1 = CPS, 2 = Teclas
    public static final int[] x = {4, 4, 4}, y = {4, 16, 28}, cor = {0, 0, 0}, tam = {100, 100, 100};
    public static final boolean[] fundo = {false, false, true};

    private static File arquivo() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/venom.properties");
    }

    public static void resetar() {
        for (int i = 0; i < 3; i++) {
            x[i] = 4;
            cor[i] = 0;
            tam[i] = 100;
            fundo[i] = i == 2;
        }
        y[0] = 4;
        y[1] = 16;
        y[2] = 28;
    }

    public static void carregar() {
        try (InputStream in = new FileInputStream(arquivo())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < on.length; i++) on[i] = Boolean.parseBoolean(p.getProperty("m" + i, "true"));
            for (int i = 0; i < 3; i++) {
                x[i] = Integer.parseInt(p.getProperty("x" + i, "" + x[i]));
                y[i] = Integer.parseInt(p.getProperty("y" + i, "" + y[i]));
                cor[i] = Integer.parseInt(p.getProperty("c" + i, "0")) % CORES.length;
                tam[i] = Integer.parseInt(p.getProperty("t" + i, "100"));
                fundo[i] = Boolean.parseBoolean(p.getProperty("f" + i, "" + fundo[i]));
            }
        } catch (Exception ignorado) {
            // primeira vez: usa o padrão
        }
    }

    public static void salvar() {
        try (OutputStream out = new FileOutputStream(arquivo())) {
            Properties p = new Properties();
            for (int i = 0; i < on.length; i++) p.setProperty("m" + i, "" + on[i]);
            for (int i = 0; i < 3; i++) {
                p.setProperty("x" + i, "" + x[i]);
                p.setProperty("y" + i, "" + y[i]);
                p.setProperty("c" + i, "" + cor[i]);
                p.setProperty("t" + i, "" + tam[i]);
                p.setProperty("f" + i, "" + fundo[i]);
            }
            p.store(out, "Venom Client");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}