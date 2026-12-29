package com.meuclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "meuclient", name = "MeuClient", version = "1.0", clientSideOnly = true)
public class Client {
    private final KeyBinding menu = new KeyBinding("Abrir menu", Keyboard.KEY_RSHIFT, "MeuClient");
    private final KeyBinding zoom = new KeyBinding("Zoom", Keyboard.KEY_C, "MeuClient");

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        ClientRegistry.registerKeyBinding(menu);
        ClientRegistry.registerKeyBinding(zoom);
        Modulos.carregar();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void tecla(InputEvent.KeyInputEvent e) {
        if (menu.isPressed()) Minecraft.getMinecraft().displayGuiScreen(new Menu());
    }

    @SubscribeEvent
    public void tick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.START) Modulos.tick(zoom.isKeyDown());
    }

    @SubscribeEvent
    public void clique(MouseEvent e) {
        if (e.buttonstate && e.button == 0) Modulos.esquerdo.add(System.currentTimeMillis());
        if (e.buttonstate && e.button == 1) Modulos.direito.add(System.currentTimeMillis());
    }

    @SubscribeEvent
    public void desenhar(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (e.type != RenderGameOverlayEvent.ElementType.TEXT || mc.thePlayer == null) return;
        if (mc.currentScreen instanceof Menu || mc.gameSettings.showDebugInfo) return;
        for (Modulos.Mod m : Modulos.lista) if (m.ligado && m.hud) m.desenhar();
    }
}
