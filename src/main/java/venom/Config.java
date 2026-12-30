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
    public static final String[] NOMES = {"FPS", "CPS", "Teclas", "Sprint auto", "Ocultar mobs"};
    public static final boolean[] on = {true, true, true, true, true};
    public static final int[] CORES = {0xFFFFFF, 0x39FF14, 0xFF4040, 0x40C4FF, 0xFFD700, 0xFF55FF};

    // tam: 10 = 1.0 | alfa: 0 a 10 = 0.0 a 1.0
    public static final int[] x = {4, 4, 4, 4}, y = {4, 16, 28, 118};
    public static final int[] cor = {0, 0, 0, 0}, tam = {10, 10, 10, 10}, alfa = {0, 0, 5, 0};
    // 0 = FPS, 1 = CPS, 2 = correndo, 3 = parado
    public static final String[] txt = {"{fps} FPS", "CPS {cps}", "Correndo", ""};
    public static int cpsModo = 0; // 0 = os dois, 1 = esquerdo, 2 = direito
    public static boolean mouse = true, espaco = true;

    private static File arquivo() {
        return new File(Minecraft.getMinecraft().mcDataDir, "config/venom.properties");
    }

    public static void resetarPosicoes() {
        for (int i = 0; i < 4; i++) x[i] = 4;
        y[0] = 4;
        y[1] = 16;
        y[2] = 28;
        y[3] = 118;
    }

    private static int num(Properties p, String chave, int padrao, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(chave, "" + padrao))));
        } catch (NumberFormatException e) {
            return padrao;
        }
    }

    public static void carregar() {
        try (InputStream in = new FileInputStream(arquivo())) {
            Properties p = new Properties();
            p.load(in);
            for (int i = 0; i < on.length; i++) on[i] = Boolean.parseBoolean(p.getProperty("m" + i, "true"));
            for (int i = 0; i < 4; i++) {
                x[i] = num(p, "x" + i, x[i], 0, 4000);
                y[i] = num(p, "y" + i, y[i], 0, 4000);
                cor[i] = num(p, "c" + i, cor[i], 0, CORES.length - 1);
                tam[i] = num(p, "s" + i, tam[i], 5, 20);
                alfa[i] = num(p, "a" + i, alfa[i], 0, 10);
                txt[i] = p.getProperty("txt" + i, txt[i]);
            }
            cpsModo = num(p, "modo", 0, 0, 2);
            mouse = Boolean.parseBoolean(p.getProperty("mouse", "true"));
            espaco = Boolean.parseBoolean(p.getProperty("espaco", "true"));
        } catch (Exception ignorado) {
            // primeira vez: usa o padrão
        }
    }

    public static void salvar() {
        try (OutputStream out = new FileOutputStream(arquivo())) {
            Properties p = new Properties();
            for (int i = 0; i < on.length; i++) p.setProperty("m" + i, "" + on[i]);
            for (int i = 0; i < 4; i++) {
                p.setProperty("x" + i, "" + x[i]);
                p.setProperty("y" + i, "" + y[i]);
                p.setProperty("c" + i, "" + cor[i]);
                p.setProperty("s" + i, "" + tam[i]);
                p.setProperty("a" + i, "" + alfa[i]);
                p.setProperty("txt" + i, txt[i]);
            }
            p.setProperty("modo", "" + cpsModo);
            p.setProperty("mouse", "" + mouse);
            p.setProperty("espaco", "" + espaco);
            p.store(out, "Venom Client");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}