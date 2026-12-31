package dev.imba.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ImbaVisualsClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("imba_visuals", "main"));
    private static KeyMapping openMenu;
    private static KeyMapping zoomKey;
    private static KeyMapping fullbrightKey;
    private static KeyMapping hudKey;
    private static KeyMapping coordinatesKey;
    private static KeyMapping targetEspKey;

    private static boolean fullbright;
    private static boolean hudEnabled = true;
    private static boolean coordinatesEnabled = true;
    private static boolean zoomActive;
    private static boolean targetEspEnabled;
    private static double previousGamma = 1.0;
    private static int previousFov = 70;

    public static boolean isFullbright() { return fullbright; }
    public static boolean isHudEnabled() { return hudEnabled; }
    public static boolean isCoordinatesEnabled() { return coordinatesEnabled; }
    public static boolean isTargetEspEnabled() { return targetEspEnabled; }
    public static void toggleTargetEsp() { targetEspEnabled = !targetEspEnabled; }

    public static void toggleFullbright() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return;
        if (!fullbright) {
            previousGamma = client.options.gamma().get();
            client.options.gamma().set(16.0);
            fullbright = true;
        } else {
            client.options.gamma().set(previousGamma);
            fullbright = false;
        }
    }

    public static void toggleHud() { hudEnabled = !hudEnabled; }
    public static void toggleCoordinates() { coordinatesEnabled = !coordinatesEnabled; }

    @Override
    public void onInitializeClient() {
        openMenu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.open_menu", GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        zoomKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.zoom", GLFW.GLFW_KEY_C, CATEGORY));
        fullbrightKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.fullbright", GLFW.GLFW_KEY_F6, CATEGORY));
        hudKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.hud", GLFW.GLFW_KEY_F7, CATEGORY));
        coordinatesKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.coordinates", GLFW.GLFW_KEY_F8, CATEGORY));
        targetEspKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.target_esp", GLFW.GLFW_KEY_F9, CATEGORY));

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("imba_visuals", "status_hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!hudEnabled || client.player == null || client.gui.screen() != null) return;
                    int y = 8;
                    graphics.fill(7, 6, 148, coordinatesEnabled ? 48 : 34, 0x880A1420);
                    graphics.text(client.font, "IMBA  |  " + client.getFps() + " FPS", 12, y, 0xFF91E8D8);
                    graphics.text(client.font, "Zoom: " + (zoomActive ? "ON" : "OFF")
                            + "  Fullbright: " + (fullbright ? "ON" : "OFF"), 12, y + 12, 0xFFEAF2F8);
                    if (coordinatesEnabled) {
                        graphics.text(client.font, String.format(java.util.Locale.ROOT,
                                "XYZ: %.1f  %.1f  %.1f",
                                client.player.getX(), client.player.getY(), client.player.getZ()),
                                12, y + 24, 0xFFB7C7D6);
                    }
                    if (targetEspEnabled && client.level != null) {
                        net.minecraft.world.entity.player.Player target = client.level.players().stream()
                                .filter(p -> p != client.player && p.isAlive() && client.player.hasLineOfSight(p))
                                .filter(p -> client.player.distanceTo(p) <= 32.0F)
                                .min(java.util.Comparator.comparingDouble(client.player::distanceTo))
                                .orElse(null);
                        int ty = coordinatesEnabled ? y + 38 : y + 24;
                        if (target != null) {
                            graphics.fill(7, ty - 3, 190, ty + 22, 0xAA14283A);
                            graphics.text(client.font, "TARGET  " + target.getName().getString(), 12, ty, 0xFFFFB38A);
                            graphics.text(client.font, String.format(java.util.Locale.ROOT, "%.1f blocks", client.player.distanceTo(target)),
                                    12, ty + 11, 0xFFEAF2F8);
                        }
                    }
                });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.gui.screen() instanceof ImbaVisualsScreen) {
                    client.gui.setScreen(null);
                } else {
                    client.gui.setScreen(new ImbaVisualsScreen());
                }
            }

            while (fullbrightKey.consumeClick()) toggleFullbright();
            while (hudKey.consumeClick()) toggleHud();
            while (coordinatesKey.consumeClick()) toggleCoordinates();
            while (targetEspKey.consumeClick()) toggleTargetEsp();

            boolean wantsZoom = zoomKey.isDown() && client.player != null && client.gui.screen() == null;
            if (wantsZoom && !zoomActive) {
                previousFov = client.options.fov().get();
                zoomActive = true;
            }
            if (wantsZoom) {
                client.options.fov().set(30);
            } else if (zoomActive) {
                client.options.fov().set(previousFov);
                zoomActive = false;
            }
        });
    }
}
