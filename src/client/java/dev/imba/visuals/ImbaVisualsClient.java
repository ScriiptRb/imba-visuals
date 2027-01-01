package dev.imba.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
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
    private static KeyMapping targetHealthKey;

    private static boolean fullbright;
    private static boolean hudEnabled = true;
    private static boolean coordinatesEnabled = true;
    private static boolean zoomActive;
    private static boolean targetEspEnabled;
    private static boolean targetHealthEnabled = true;
    private static boolean skyColorEnabled;
    private static int skyColorIndex;
    private static boolean miniMapEnabled;
    private static boolean nameProtectEnabled;
    private static boolean fakePlayerEnabled;
    private static boolean swingAnimationEnabled;
    private static boolean optimizationEnabled;
    private static double miniMapZoom = 2.0;

    public static boolean isMiniMapEnabled() { return miniMapEnabled; }
    public static void toggleMiniMap() { miniMapEnabled = !miniMapEnabled; }
    public static boolean isNameProtectEnabled() { return nameProtectEnabled; }
    public static void toggleNameProtect() { nameProtectEnabled = !nameProtectEnabled; }
    public static boolean isFakePlayerEnabled() { return fakePlayerEnabled; }
    public static void toggleFakePlayer() { fakePlayerEnabled = !fakePlayerEnabled; }
    public static boolean isSwingAnimationEnabled() { return swingAnimationEnabled; }
    public static void toggleSwingAnimation() { swingAnimationEnabled = !swingAnimationEnabled; }
    public static boolean isOptimizationEnabled() { return optimizationEnabled; }
    public static void toggleOptimization() { optimizationEnabled = !optimizationEnabled; }

    private static final int[][] SKY_COLORS = {{90, 170, 255}, {170, 110, 255}, {255, 120, 150}, {90, 220, 180}, {255, 190, 90}, {235, 245, 255}};
    private static double previousGamma = 1.0;
    private static int previousFov = 70;

    public static boolean isFullbright() { return fullbright; }
    public static boolean isHudEnabled() { return hudEnabled; }
    public static boolean isCoordinatesEnabled() { return coordinatesEnabled; }
    public static boolean isTargetEspEnabled() { return targetEspEnabled; }
    public static void toggleTargetEsp() { targetEspEnabled = !targetEspEnabled; }
    public static boolean isTargetHealthEnabled() { return targetHealthEnabled; }
    public static void toggleTargetHealth() { targetHealthEnabled = !targetHealthEnabled; }
    public static boolean isSkyColorEnabled() { return skyColorEnabled; }
    public static void toggleSkyColor() { skyColorEnabled = !skyColorEnabled; }
    public static void cycleSkyColor() { skyColorIndex = (skyColorIndex + 1) % SKY_COLORS.length; skyColorEnabled = true; }
    public static net.minecraft.world.phys.Vec3 getSkyColor() { int[] rgb = SKY_COLORS[skyColorIndex]; return new net.minecraft.world.phys.Vec3(rgb[0] / 255.0, rgb[1] / 255.0, rgb[2] / 255.0); }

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
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("visual").executes(context -> {
                    Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen(new ImbaVisualsScreen()));
                    return 1;
                })));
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
        targetHealthKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.imba_visuals.target_health", GLFW.GLFW_KEY_F10, CATEGORY));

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
                    if (targetHealthEnabled && client.player.getLastHurtMob() instanceof net.minecraft.world.entity.player.Player attacked && attacked.isAlive()) {
                        int hearts = Math.max(0, Math.min(10, (int)Math.ceil(attacked.getHealth() / 2.0F)));
                        String heartLine = "♥".repeat(hearts) + "♡".repeat(10 - hearts);
                        int hy = coordinatesEnabled ? y + 38 : y + 24;
                        graphics.fill(7, hy - 3, 210, hy + 22, 0xAA14283A);
                        graphics.text(client.font, "ПОСЛЕДНЯЯ ЦЕЛЬ  " + attacked.getName().getString(), 12, hy, 0xFFFFB38A);
                        graphics.text(client.font, heartLine + "  " + String.format(java.util.Locale.ROOT, "%.1f/%.1f HP", attacked.getHealth(), attacked.getMaxHealth()), 12, hy + 11, 0xFFFF8FA8);
                    }
                    if (miniMapEnabled && client.level != null && client.player != null) {
                        int mapSize = 92;
                        int mapX = client.getWindow().getGuiScaledWidth() - mapSize - 12;
                        int mapY = 12;
                        graphics.fill(mapX - 3, mapY - 3, mapX + mapSize + 3, mapY + mapSize + 3, 0xAA111827);
                        graphics.fill(mapX, mapY, mapX + mapSize, mapY + mapSize, 0xBB263449);
                        graphics.fill(mapX + mapSize / 2 - 1, mapY + 5, mapX + mapSize / 2 + 1, mapY + mapSize - 5, 0x557DE7D5);
                        graphics.fill(mapX + 5, mapY + mapSize / 2 - 1, mapX + mapSize - 5, mapY + mapSize / 2 + 1, 0x557DE7D5);
                        graphics.fill(mapX + mapSize / 2 - 3, mapY + mapSize / 2 - 3, mapX + mapSize / 2 + 3, mapY + mapSize / 2 + 3, 0xFF8DE7D5);
                        for (net.minecraft.world.entity.player.Player other : client.level.players()) {
                            if (other == client.player || !other.isAlive()) continue;
                            double dx = other.getX() - client.player.getX();
                            double dz = other.getZ() - client.player.getZ();
                            double angle = Math.toRadians(-client.player.getYRot());
                            double rx = (dx * Math.cos(angle) - dz * Math.sin(angle)) / miniMapZoom;
                            double rz = (dx * Math.sin(angle) + dz * Math.cos(angle)) / miniMapZoom;
                            int px = mapX + mapSize / 2 + (int)Math.round(rx);
                            int py = mapY + mapSize / 2 + (int)Math.round(rz);
                            if (px >= mapX + 3 && px < mapX + mapSize - 3 && py >= mapY + 3 && py < mapY + mapSize - 3) {
                                graphics.fill(px - 2, py - 2, px + 3, py + 3, 0xFFFF8FA8);
                            }
                        }
                        graphics.text(client.font, "N", mapX + mapSize / 2 - 3, mapY + 3, 0xFFEAF2F8);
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
                            graphics.text(client.font, "TARGET  " + (nameProtectEnabled ? "Protected" : target.getName().getString()), 12, ty, 0xFFFFB38A);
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
            while (targetHealthKey.consumeClick()) toggleTargetHealth();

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
