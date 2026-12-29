package com.meuclient;

import java.io.IOException;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class Menu extends GuiScreen {
    private Modulos.Mod arrastando;
    private int dx, dy;

    private int bx(int i) { return width / 2 - 125 + (i % 2) * 130; }
    private int by(int i) { return height / 2 - 60 + (i / 2) * 22; }

    @Override
    public void drawScreen(int mx, int my, float t) {
        drawDefaultBackground();
        for (Modulos.Mod m : Modulos.lista) if (m.ligado && m.hud) m.desenhar();
        drawCenteredString(fontRendererObj, "MeuClient", width / 2, height / 2 - 80, 0x55FFFF);
        for (int i = 0; i < Modulos.lista.size(); i++) {
            Modulos.Mod m = Modulos.lista.get(i);
            drawRect(bx(i), by(i), bx(i) + 120, by(i) + 18, m.ligado ? 0xC02E9E4F : 0xC0333333);
            drawCenteredString(fontRendererObj, m.nome, bx(i) + 60, by(i) + 5, -1);
        }
        drawCenteredString(fontRendererObj, "Arraste os itens do HUD para mover", width / 2, height - 20, 0xAAAAAA);
    }

    @Override
    protected void mouseClicked(int mx, int my, int botao) throws IOException {
        if (botao != 0) return;
        for (int i = 0; i < Modulos.lista.size(); i++) {
            if (mx >= bx(i) && mx < bx(i) + 120 && my >= by(i) && my < by(i) + 18) {
                Modulos.lista.get(i).ligado ^= true;
                return;
            }
        }
        for (Modulos.Mod m : Modulos.lista) {
            if (m.ligado && m.hud && mx >= m.x && mx < m.x + m.w && my >= m.y && my < m.y + m.h) {
                arrastando = m; dx = mx - m.x; dy = my - m.y;
                return;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mx, int my, int botao, long tempo) {
        if (arrastando != null) { arrastando.x = mx - dx; arrastando.y = my - dy; }
    }

    @Override
    protected void mouseReleased(int mx, int my, int estado) { arrastando = null; }

    @Override
    protected void keyTyped(char c, int tecla) throws IOException {
        if (tecla == Keyboard.KEY_RSHIFT) mc.displayGuiScreen(null);
        else super.keyTyped(c, tecla);
    }

    @Override
    public void onGuiClosed() { Modulos.salvar(); }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
