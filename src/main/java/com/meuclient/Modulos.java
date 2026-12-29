package com.meuclient;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class Modulos {
    static final Minecraft mc = Minecraft.getMinecraft();
    public static final List<Mod> lista = new ArrayList<Mod>();
    public static final List<Long> esquerdo = new ArrayList<Long>();
    public static final List<Long> direito = new ArrayList<Long>();

    public static class Mod {
        public final String nome;
        public final boolean hud;
        public boolean ligado;
        public int x, y, w = 60, h = 11;

        Mod(String nome, boolean hud, int x, int y) {
            this.nome = nome; this.hud = hud; this.x = x; this.y = y;
            lista.add(this);
        }
        String texto() { return nome; }
        void desenhar() {
            String t = texto();
            w = mc.fontRendererObj.getStringWidth(t) + 4;
            Gui.drawRect(x, y, x + w, y + h, 0x80000000);
            mc.fontRendererObj.drawStringWithShadow(t, x + 2, y + 2, -1);
        }
    }

    static final Mod FPS = new Mod("FPS", true, 2, 2) {
        String texto() { return "FPS: " + Minecraft.getDebugFPS(); }
    };
    static final Mod CPS = new Mod("CPS", true, 2, 15) {
        String texto() { return "CPS: " + cps(esquerdo) + " | " + cps(direito); }
    };
    static final Mod PING = new Mod("Ping", true, 2, 28) {
        String texto() {
            NetworkPlayerInfo i = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            return "Ping: " + (i == null ? 0 : i.getResponseTime()) + " ms";
        }
    };
    static final Mod COORDS = new Mod("Coordenadas", true, 2, 41) {
        String texto() {
            return String.format("X: %.0f Y: %.0f Z: %.0f", mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
        }
    };
    static final Mod DIRECAO = new Mod("Direção", true, 2, 54) {
        String texto() { return "Olhando: " + mc.thePlayer.getHorizontalFacing().getName(); }
    };
    static final Mod RELOGIO = new Mod("Relógio", true, 2, 67) {
        String texto() { return new SimpleDateFormat("HH:mm").format(new Date()); }
    };
    static final Mod TECLAS = new Mod("Keystrokes", true, 2, 82) {
        void desenhar() {
            w = 62; h = 62;
            tecla("W", mc.gameSettings.keyBindForward, x + 21, y, 20);
            tecla("A", mc.gameSettings.keyBindLeft, x, y + 21, 20);
            tecla("S", mc.gameSettings.keyBindBack, x + 21, y + 21, 20);
            tecla("D", mc.gameSettings.keyBindRight, x + 42, y + 21, 20);
            tecla("LMB", mc.gameSettings.keyBindAttack, x, y + 42, 30);
            tecla("RMB", mc.gameSettings.keyBindUseItem, x + 32, y + 42, 30);
        }
    };
    static final Mod ARMADURA = new Mod("Armadura", true, 150, 2) {
        void desenhar() {
            w = 50; h = 72;
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = 0; i < 4; i++) {
                ItemStack s = mc.thePlayer.inventory.armorInventory[3 - i];
                if (s == null) continue;
                mc.getRenderItem().renderItemAndEffectIntoGUI(s, x, y + i * 18);
                if (s.isItemStackDamageable())
                    mc.fontRendererObj.drawStringWithShadow("" + (s.getMaxDamage() - s.getItemDamage()), x + 20, y + i * 18 + 4, -1);
            }
            RenderHelper.disableStandardItemLighting();
        }
    };
    static final Mod POCOES = new Mod("Poções", true, 210, 2) {
        void desenhar() {
            w = 110; h = 11;
            int linha = 0;
            for (PotionEffect p : mc.thePlayer.getActivePotionEffects()) {
                String t = I18n.format(p.getEffectName()) + " " + (p.getAmplifier() + 1) + " " + Potion.getDurationString(p);
                mc.fontRendererObj.drawStringWithShadow(t, x, y + linha++ * 11, -1);
            }
            h = Math.max(11, linha * 11);
        }
    };
    static final Mod SPRINT = new Mod("ToggleSprint", false, 0, 0);
    static final Mod BRILHO = new Mod("Fullbright", false, 0, 0);
    static final Mod ZOOM = new Mod("Zoom (C)", false, 0, 0);

    private static float gamaAntiga, fovAntigo;
    private static boolean brilhando, zoomando, correndo, suaveAntigo;

    static int cps(List<Long> l) {
        long limite = System.currentTimeMillis() - 1000;
        for (Iterator<Long> i = l.iterator(); i.hasNext();) if (i.next() < limite) i.remove();
        return l.size();
    }

    static void tecla(String t, KeyBinding k, int x, int y, int w) {
        boolean p = k.isKeyDown();
        Gui.drawRect(x, y, x + w, y + 20, p ? 0xB0FFFFFF : 0x80000000);
        mc.fontRendererObj.drawString(t, x + (w - mc.fontRendererObj.getStringWidth(t)) / 2, y + 6, p ? 0x000000 : 0xFFFFFF);
    }

    static void tick(boolean teclaZoom) {
        int sprint = mc.gameSettings.keyBindSprint.getKeyCode();
        if (SPRINT.ligado && mc.currentScreen == null) {
            KeyBinding.setKeyBindState(sprint, true);
            correndo = true;
        } else if (correndo) {
            KeyBinding.setKeyBindState(sprint, false);
            correndo = false;
        }

        if (BRILHO.ligado) {
            if (!brilhando) { gamaAntiga = mc.gameSettings.gammaSetting; brilhando = true; }
            mc.gameSettings.gammaSetting = 100F;
        } else if (brilhando) {
            mc.gameSettings.gammaSetting = gamaAntiga; brilhando = false;
        }

        boolean z = ZOOM.ligado && teclaZoom && mc.currentScreen == null;
        if (z && !zoomando) {
            fovAntigo = mc.gameSettings.fovSetting;
            suaveAntigo = mc.gameSettings.smoothCamera;
            mc.gameSettings.fovSetting = 30F;
            mc.gameSettings.smoothCamera = true;
        } else if (!z && zoomando) {
            mc.gameSettings.fovSetting = fovAntigo;
            mc.gameSettings.smoothCamera = suaveAntigo;
        }
        zoomando = z;
    }

    static File arquivo() { return new File(mc.mcDataDir, "meuclient.properties"); }

    static void carregar() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(arquivo())) { p.load(in); } catch (IOException e) { return; }
        for (Mod m : lista) {
            String v = p.getProperty(m.nome);
            if (v == null) continue;
            String[] s = v.split(",");
            m.ligado = Boolean.parseBoolean(s[0]);
            m.x = Integer.parseInt(s[1]);
            m.y = Integer.parseInt(s[2]);
        }
    }

    static void salvar() {
        Properties p = new Properties();
        for (Mod m : lista) p.setProperty(m.nome, m.ligado + "," + m.x + "," + m.y);
        try (OutputStream out = new FileOutputStream(arquivo())) { p.store(out, "MeuClient"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
