package venom;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class Opcoes extends GuiScreen {
    private final int m;
    private GuiTextField campo, campo2;
    private int yCampo;

    public Opcoes(int modulo) {
        m = modulo;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        campo = campo2 = null;
        int cx = width / 2, y = 30;

        buttonList.add(new GuiButton(0, cx - 100, y, 20, 20, "-"));
        buttonList.add(new GuiButton(1, cx + 80, y, 20, 20, "+"));
        buttonList.add(new GuiButton(2, cx - 100, y + 22, 20, 20, "-"));
        buttonList.add(new GuiButton(3, cx + 80, y + 22, 20, 20, "+"));
        buttonList.add(new GuiButton(4, cx - 100, y + 44, 200, 20, "Mudar cor"));
        y += 66;

        if (m == Config.CPS) {
            String[] modos = {"os dois", "esquerdo", "direito"};
            buttonList.add(new GuiButton(5, cx - 100, y, 200, 20, "Cliques: " + modos[Config.cpsModo]));
            y += 22;
        }
        if (m == Config.TECLAS) {
            buttonList.add(new GuiButton(6, cx - 100, y, 200, 20, "Mouse: " + (Config.mouse ? "sim" : "não")));
            buttonList.add(new GuiButton(7, cx - 100, y + 22, 200, 20, "Espaço: " + (Config.espaco ? "sim" : "não")));
            y += 44;
        }

        yCampo = y + 2;
        if (m == Config.FPS || m == Config.CPS) campo = novoCampo(yCampo + 10, Config.txt[m]);
        if (m == Config.SPRINT) {
            campo = novoCampo(yCampo + 10, Config.txt[2]);
            campo2 = novoCampo(yCampo + 40, Config.txt[3]);
        }
        if (campo != null) y += campo2 != null ? 64 : 34;

        buttonList.add(new GuiButton(9, cx - 50, y + 4, 100, 20, "Voltar"));
    }

    private GuiTextField novoCampo(int y, String valor) {
        GuiTextField f = new GuiTextField(0, fontRendererObj, width / 2 - 99, y, 198, 16);
        f.setMaxStringLength(32);
        f.setText(valor);
        return f;
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id == 0) Config.tam[m] = Math.max(5, Config.tam[m] - 1);
        if (b.id == 1) Config.tam[m] = Math.min(20, Config.tam[m] + 1);
        if (b.id == 2) Config.alfa[m] = Math.max(0, Config.alfa[m] - 1);
        if (b.id == 3) Config.alfa[m] = Math.min(10, Config.alfa[m] + 1);
        if (b.id == 4) Config.cor[m] = (Config.cor[m] + 1) % Config.CORES.length;
        if (b.id == 5) Config.cpsModo = (Config.cpsModo + 1) % 3;
        if (b.id == 6) Config.mouse = !Config.mouse;
        if (b.id == 7) Config.espaco = !Config.espaco;
        Hud.I.mudou();
        if (b.id == 9) mc.displayGuiScreen(new Menu());
        else if (b.id >= 5) initGui();
    }

    @Override
    public void drawScreen(int mx, int my, float t) {
        int cx = width / 2;
        drawRect(cx - 115, 8, cx + 115, height - 8, 0xC0101014);
        drawCenteredString(fontRendererObj, Config.NOMES[m], cx, 16, 0x39FF14);
        drawCenteredString(fontRendererObj, "Tamanho: " + Config.tam[m] / 10f, cx, 36, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Fundo: " + Config.alfa[m] / 10f, cx, 58, 0xFFFFFF);

        if (campo != null) {
            String dica = m == Config.FPS ? "Texto ({fps} = número)"
                    : m == Config.CPS ? "Texto ({cps} = número)" : "Texto correndo";
            drawString(fontRendererObj, dica, cx - 99, yCampo, 0xAAAAAA);
            campo.drawTextBox();
        }
        if (campo2 != null) {
            drawString(fontRendererObj, "Texto parado (vazio = esconde)", cx - 99, yCampo + 30, 0xAAAAAA);
            campo2.drawTextBox();
        }
        super.drawScreen(mx, my, t);
    }

    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        super.mouseClicked(mx, my, botao);
        if (campo != null) campo.mouseClicked(mx, my, botao);
        if (campo2 != null) campo2.mouseClicked(mx, my, botao);
    }

    @Override
    protected void keyTyped(char c, int tecla) throws IOException {
        if (tecla == 1) {
            mc.displayGuiScreen(new Menu());
            return;
        }
        if (campo != null && campo.textboxKeyTyped(c, tecla))
            Config.txt[m == Config.SPRINT ? 2 : m] = campo.getText();
        if (campo2 != null && campo2.textboxKeyTyped(c, tecla))
            Config.txt[3] = campo2.getText();
        Hud.I.mudou();
    }

    @Override
    public void updateScreen() {
        if (campo != null) campo.updateCursorCounter();
        if (campo2 != null) campo2.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        Config.salvar();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
