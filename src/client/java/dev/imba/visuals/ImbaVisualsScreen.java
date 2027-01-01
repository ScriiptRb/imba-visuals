package dev.imba.visuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ImbaVisualsScreen extends Screen {
    private static final int[] ACCENTS = {0xFF8DE7D5, 0xFF8DBBFF, 0xFFC49AFF, 0xFFFFB18B, 0xFFFF91B8, 0xFFB4E58C};
    private static final String[] CATEGORIES = {"Главная", "Интерфейс", "О проекте"};
    private static final String[] SETTINGS = {
        "Компактное меню", "Цвет акцента", "Подсказки", "Статусная строка",
        "Прозрачность", "Масштаб меню", "Скруглённые карточки", "Плотность карточек", "Fullbright", "HUD", "Координаты", "Target ESP", "Сердца последней цели", "Цвет неба",
        "MiniMap", "NameProtect", "FakePlayer", "Swing Animation", "Optimization"
    };
    private static final String[] DESCRIPTIONS = {
        "Уменьшает размеры окна меню",
        "Переключает цветовую тему",
        "Показывает подсказки управления",
        "Показывает версию и горячую клавишу",
        "Меняет прозрачность стеклянной панели",
        "Меняет размер интерфейса",
        "Переключает стиль карточек",
        "Меняет расстояние между карточками",
        "Максимальная яркость мира (клиентская настройка)",
        "Показывает FPS и состояние модулей",
        "Добавляет координаты игрока в HUD",
        "Показывает оставшиеся сердца последнего атакованного игрока",
        "Меняет цвет неба в мире",
        "Мини-карта: игроки вокруг и направление взгляда",
        "Мини-карта: игроки вокруг и направление взгляда",
        "Локальное скрытие имени в элементах мода",
        "Локальный визуальный маркер тестового игрока",
        "Переключатель режима анимации взмаха",
        "Снижает нагрузку от декоративных элементов мода"
    };

    private static boolean compactMode;
    private static boolean showHints = true;
    private static boolean showStatus = true;
    private static boolean roundedCards = true;
    private static boolean denseCards;
    private static int accentIndex;
    private static int opacityIndex = 2;
    private static int scaleIndex = 1;

    private static final int[] OPACITIES = {0xB0, 0xC8, 0xE0, 0xF2};
    private static final float[] SCALES = {0.88F, 1.0F, 1.08F, 1.16F};

    private int selectedCategory;
    private int selectedSetting = -1;
    private int scrollOffset;
    private String search = "";
    private boolean settingsOpen;

    private int menuX, menuY, menuW, menuH, sideW, contentX, contentW;

    public ImbaVisualsScreen() {
        super(Component.literal("IMBA Visuals"));
    }

    private int accent() { return ACCENTS[Math.floorMod(accentIndex, ACCENTS.length)]; }
    private int panel() { return (OPACITIES[opacityIndex] << 24) | 0x101A29; }
    private int card() { return (OPACITIES[opacityIndex] - 18 << 24) | 0x26364A; }

    private void layout() {
        float scale = SCALES[scaleIndex];
        int baseW = compactMode ? 560 : 650;
        int baseH = compactMode ? 340 : 390;
        menuW = Math.min((int)(baseW * scale), this.width - 16);
        menuH = Math.min((int)(baseH * scale), this.height - 16);
        menuX = (this.width - menuW) / 2;
        menuY = (this.height - menuH) / 2;
        sideW = 142;
        contentX = menuX + sideW + 22;
        contentW = menuW - sideW - 40;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        layout();
        g.fill(0, 0, width, height, 0x68050A12);
        g.fill(menuX - 2, menuY - 2, menuX + menuW + 2, menuY + menuH + 2, 0x668DE7D5);
        g.fill(menuX, menuY, menuX + menuW, menuY + menuH, panel());
        g.fill(menuX + 1, menuY + 1, menuX + menuW - 1, menuY + 3, 0x99FFFFFF);
        g.fill(menuX + sideW, menuY + 5, menuX + sideW + 1, menuY + menuH - 5, 0x447DE7D5);

        drawSidebar(g);
        drawTopbar(g, mouseX, mouseY);
        if (selectedCategory == 0) drawHome(g);
        else if (selectedCategory == 1) drawSettingsList(g, mouseX, mouseY);
        else drawAbout(g);

        if (settingsOpen && selectedSetting >= 0) drawSettingsPanel(g);
    }

    private void drawSidebar(GuiGraphicsExtractor g) {
        g.fill(menuX + 1, menuY + 4, menuX + sideW, menuY + menuH - 1, 0xC90A111D);
        g.fill(menuX + 17, menuY + 17, menuX + 45, menuY + 45, accent());
        g.fill(menuX + 19, menuY + 19, menuX + 43, menuY + 43, 0xFF182A3A);
        g.text(font, "I", menuX + 28, menuY + 25, accent());
        g.text(font, "IMBA", menuX + 53, menuY + 19, 0xFFF3F7FC);
        g.text(font, "VISUALS", menuX + 53, menuY + 33, accent());

        for (int i = 0; i < CATEGORIES.length; i++) {
            int yy = menuY + 70 + i * 36;
            boolean active = selectedCategory == i;
            if (active) {
                g.fill(menuX + 10, yy - 5, menuX + sideW - 10, yy + 23, 0xB13B5368);
                g.fill(menuX + 10, yy - 5, menuX + 13, yy + 23, accent());
            }
            g.text(font, CATEGORIES[i], menuX + 23, yy + 4, active ? 0xFFF3F7FC : 0xFF9AABBE);
        }
        if (showStatus) {
            g.fill(menuX + 14, menuY + menuH - 48, menuX + sideW - 14, menuY + menuH - 47, 0x335D7388);
            g.text(font, "FABRIC  •  26.2", menuX + 17, menuY + menuH - 36, 0xFF91A7BA);
            g.text(font, "RIGHT SHIFT", menuX + 17, menuY + menuH - 22, accent());
        }
    }

    private void drawTopbar(GuiGraphicsExtractor g, int mx, int my) {
        String title = CATEGORIES[selectedCategory];
        g.text(font, title, contentX, menuY + 17, 0xFFF2F6FB);
        g.text(font, selectedCategory == 1 ? "Настройки интерфейса и поведения меню" : "IMBA Visuals • Fabric client", contentX, menuY + 32, 0xFF9AABBE);
        if (selectedCategory == 1) {
            int sx = menuX + menuW - 166, sy = menuY + 13;
            g.fill(sx, sy, sx + 148, sy + 25, 0xA92C3B50);
            g.text(font, search.isEmpty() ? "Поиск настроек..." : search, sx + 9, sy + 8, search.isEmpty() ? 0xFF91A2B4 : 0xFFF4F7FA);
        } else {
            int bx = menuX + menuW - 42, by = menuY + 14;
            g.fill(bx, by, bx + 25, by + 23, mx >= bx && mx <= bx + 25 && my >= by && my <= by + 23 ? accent() : 0xA92C3B50);
            g.text(font, "×", bx + 9, by + 6, 0xFFF5F8FC);
        }
        g.fill(contentX, menuY + 52, menuX + menuW - 17, menuY + 53, 0x335D7388);
    }

    private void drawHome(GuiGraphicsExtractor g) {
        int y = menuY + 72;
        int gap = 12;
        int cw = (contentW - gap) / 2;
        homeCard(g, contentX, y, cw, 94, "НАСТРОЙКИ", "Персонализируй меню IMBA", "8 параметров интерфейса");
        homeCard(g, contentX + cw + gap, y, cw, 94, "УПРАВЛЕНИЕ", "Открытие меню", "Right Shift");
        homeCard(g, contentX, y + 108, cw, 94, "ТЕМА", "Текущий акцентный цвет", "Цвет " + (accentIndex + 1) + " / " + ACCENTS.length);
        homeCard(g, contentX + cw + gap, y + 108, cw, 94, "СОВМЕСТИМОСТЬ", "Клиентская часть Fabric", "Minecraft 26.2");
        g.text(font, "Открой «Интерфейс», чтобы изменить параметры.", contentX, menuY + menuH - 31, 0xFF9AABBE);
    }

    private void homeCard(GuiGraphicsExtractor g, int x, int y, int w, int h, String title, String desc, String foot) {
        drawCard(g, x, y, w, h, false);
        g.text(font, title, x + 13, y + 14, accent());
        g.text(font, desc, x + 13, y + 39, 0xFFF0F4F9);
        g.text(font, foot, x + 13, y + 66, 0xFF9AABBE);
    }

    private void drawSettingsList(GuiGraphicsExtractor g, int mx, int my) {
        int visible = 6;
        int count = 0;
        for (int i = 0; i < SETTINGS.length; i++) {
            if (matches(i)) count++;
        }
        scrollOffset = Math.max(0, Math.min(scrollOffset, Math.max(0, count - visible)));
        int index = 0;
        int cardW = (contentW - 12) / 2;
        int rowGap = denseCards ? 66 : 78;
        for (int i = 0; i < SETTINGS.length; i++) {
            if (!matches(i)) continue;
            if (index >= scrollOffset && index < scrollOffset + visible) {
                int visibleIndex = index - scrollOffset;
                int col = visibleIndex % 2;
                int row = visibleIndex / 2;
                int bx = contentX + col * (cardW + 12);
                int by = menuY + 66 + row * rowGap;
                boolean hover = mx >= bx && mx <= bx + cardW && my >= by && my <= by + 58;
                drawCard(g, bx, by, cardW, 58, hover);
                g.text(font, SETTINGS[i], bx + 10, by + 9, 0xFFF1F5FA);
                if (showHints) g.text(font, DESCRIPTIONS[i], bx + 10, by + 27, 0xFF9AABBE);
                String value = valueOf(i);
                g.text(font, value, bx + 10, by + 43, accent());
                g.fill(bx + cardW - 34, by + 10, bx + cardW - 10, by + 22, isEnabled(i) ? 0xFF398D80 : 0xFF465365);
                g.fill(bx + (isEnabled(i) ? cardW - 22 : cardW - 33), by + 12, bx + (isEnabled(i) ? cardW - 13 : cardW - 24), by + 20, 0xFFF4F7FB);
            }
            index++;
        }
        if (count == 0) g.text(font, "Ничего не найдено. Измени запрос.", contentX, menuY + 92, 0xFF9AABBE);
        int trackX = menuX + menuW - 13, trackY = menuY + 68, trackH = menuH - 124;
        g.fill(trackX, trackY, trackX + 4, trackY + trackH, 0x553F566B);
        int maxScroll = Math.max(0, count - visible);
        int thumbH = Math.max(22, trackH * visible / Math.max(visible, count));
        int thumbY = trackY + (maxScroll == 0 ? 0 : (trackH - thumbH) * scrollOffset / maxScroll);
        g.fill(trackX - 2, thumbY, trackX + 6, thumbY + thumbH, accent());
        int upY = menuY + menuH - 49, downY = menuY + menuH - 25;
        g.fill(trackX - 5, upY, trackX + 9, upY + 18, 0xAA2C3B50);
        g.fill(trackX - 5, downY, trackX + 9, downY + 18, 0xAA2C3B50);
        g.text(font, "˄", trackX - 1, upY + 4, 0xFFF3F7FC);
        g.text(font, "˅", trackX - 1, downY + 4, 0xFFF3F7FC);
        if (showHints) g.text(font, "ЛКМ — быстро изменить  •  ПКМ — подробные настройки", contentX, menuY + menuH - 25, 0xFF9AABBE);
    }

    private boolean matches(int index) {
        if (search.isEmpty()) return true;
        String q = search.toLowerCase(java.util.Locale.ROOT);
        return SETTINGS[index].toLowerCase(java.util.Locale.ROOT).contains(q)
            || DESCRIPTIONS[index].toLowerCase(java.util.Locale.ROOT).contains(q);
    }

    private String valueOf(int i) {
        return switch (i) {
            case 0 -> compactMode ? "Включено" : "Выключено";
            case 1 -> "Цвет " + (accentIndex + 1);
            case 2 -> showHints ? "Включено" : "Выключено";
            case 3 -> showStatus ? "Включено" : "Выключено";
            case 4 -> new String[]{"Низкая", "Средняя", "Высокая", "Максимальная"}[opacityIndex];
            case 5 -> new String[]{"88%", "100%", "108%", "116%"}[scaleIndex];
            case 6 -> roundedCards ? "Включено" : "Выключено";
            case 7 -> denseCards ? "Плотно" : "Свободно";
            case 8 -> ImbaVisualsClient.isFullbright() ? "Включено" : "Выключено";
            case 9 -> ImbaVisualsClient.isHudEnabled() ? "Включено" : "Выключено";
            case 10 -> ImbaVisualsClient.isCoordinatesEnabled() ? "Включено" : "Выключено";
            case 11 -> ImbaVisualsClient.isTargetEspEnabled() ? "Включено" : "Выключено";
            case 12 -> ImbaVisualsClient.isTargetHealthEnabled() ? "Включено" : "Выключено";
            case 13 -> ImbaVisualsClient.isSkyColorEnabled() ? "Включено" : "Выключено";
            case 14 -> ImbaVisualsClient.isMiniMapEnabled() ? "Включено" : "Выключено";
            case 15 -> ImbaVisualsClient.isNameProtectEnabled() ? "Включено" : "Выключено";
            case 16 -> ImbaVisualsClient.isFakePlayerEnabled() ? "Включено" : "Выключено";
            case 17 -> ImbaVisualsClient.isSwingAnimationEnabled() ? "Включено" : "Выключено";
            case 18 -> ImbaVisualsClient.isOptimizationEnabled() ? "Включено" : "Выключено";
            default -> "";
        };
    }

    private boolean isEnabled(int i) {
        return switch (i) {
            case 0 -> compactMode;
            case 1 -> true;
            case 2 -> showHints;
            case 3 -> showStatus;
            case 4 -> opacityIndex >= 2;
            case 5 -> scaleIndex == 1;
            case 6 -> roundedCards;
            case 7 -> denseCards;
            case 8 -> ImbaVisualsClient.isFullbright();
            case 9 -> ImbaVisualsClient.isHudEnabled();
            case 10 -> ImbaVisualsClient.isCoordinatesEnabled();
            case 11 -> ImbaVisualsClient.isTargetEspEnabled();
            case 12 -> ImbaVisualsClient.isTargetHealthEnabled();
            case 13 -> ImbaVisualsClient.isSkyColorEnabled();
            case 14 -> ImbaVisualsClient.isMiniMapEnabled();
            case 15 -> ImbaVisualsClient.isNameProtectEnabled();
            case 16 -> ImbaVisualsClient.isFakePlayerEnabled();
            case 17 -> ImbaVisualsClient.isSwingAnimationEnabled();
            case 18 -> ImbaVisualsClient.isOptimizationEnabled();
            default -> false;
        };
    }

    private void activate(int i) {
        switch (i) {
            case 0 -> compactMode = !compactMode;
            case 1 -> accentIndex = (accentIndex + 1) % ACCENTS.length;
            case 2 -> showHints = !showHints;
            case 3 -> showStatus = !showStatus;
            case 4 -> opacityIndex = (opacityIndex + 1) % OPACITIES.length;
            case 5 -> scaleIndex = (scaleIndex + 1) % SCALES.length;
            case 6 -> roundedCards = !roundedCards;
            case 7 -> denseCards = !denseCards;
            case 8 -> ImbaVisualsClient.toggleFullbright();
            case 9 -> ImbaVisualsClient.toggleHud();
            case 10 -> ImbaVisualsClient.toggleCoordinates();
            case 11 -> ImbaVisualsClient.toggleTargetEsp();
            case 12 -> ImbaVisualsClient.toggleTargetHealth();
            case 13 -> ImbaVisualsClient.cycleSkyColor();
            case 14 -> ImbaVisualsClient.toggleMiniMap();
            case 15 -> ImbaVisualsClient.toggleNameProtect();
            case 16 -> ImbaVisualsClient.toggleFakePlayer();
            case 17 -> ImbaVisualsClient.toggleSwingAnimation();
            case 18 -> ImbaVisualsClient.toggleOptimization();
            default -> { }
        }
    }

    private void drawSettingsPanel(GuiGraphicsExtractor g) {
        int sw = Math.min(330, menuW - 36), sh = 230;
        int sx = menuX + (menuW - sw) / 2, sy = menuY + (menuH - sh) / 2;
        g.fill(menuX + 1, menuY + 1, menuX + menuW - 1, menuY + menuH - 1, 0x88040A12);
        g.fill(sx - 2, sy - 2, sx + sw + 2, sy + sh + 2, accent());
        g.fill(sx, sy, sx + sw, sy + sh, 0xF0182433);
        g.text(font, "НАСТРОЙКА", sx + 16, sy + 15, accent());
        g.text(font, SETTINGS[selectedSetting], sx + 16, sy + 37, 0xFFF3F7FC);
        g.text(font, DESCRIPTIONS[selectedSetting], sx + 16, sy + 62, 0xFF9AABBE);
        g.fill(sx + 16, sy + 91, sx + sw - 16, sy + 92, 0x335D7388);
        g.text(font, "Текущее значение", sx + 16, sy + 108, 0xFF9AABBE);
        g.text(font, valueOf(selectedSetting), sx + 16, sy + 132, 0xFFF3F7FC);
        g.fill(sx + 16, sy + 160, sx + sw - 16, sy + 190, 0xB13B5368);
        g.text(font, "Нажми здесь, чтобы изменить", sx + 28, sy + 171, 0xFFF3F7FC);
        g.text(font, "ЛКМ — изменить   •   ПКМ — закрыть", sx + 16, sy + 211, 0xFF9AABBE);
    }

    private void drawAbout(GuiGraphicsExtractor g) {
        drawCard(g, contentX, menuY + 72, contentW, 115, false);
        g.text(font, "IMBA VISUALS", contentX + 15, menuY + 91, accent());
        g.text(font, "Клиентский мод для Fabric 26.2", contentX + 15, menuY + 117, 0xFFF2F6FB);
        g.text(font, "Меню открывается клавишей Right Shift.", contentX + 15, menuY + 143, 0xFF9AABBE);
        g.text(font, "Новые игровые визуалы будут добавляться после проверки.", contentX + 15, menuY + 164, 0xFF9AABBE);
    }

    private void drawCard(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean hover) {
        int fill = hover ? 0xD0445B70 : card();
        if (roundedCards) {
            g.fill(x + 4, y, x + w - 4, y + h, fill);
            g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
            g.fill(x, y + 4, x + w, y + h - 4, fill);
        } else {
            g.fill(x, y, x + w, y + h, fill);
        }
        g.fill(x + 7, y + 1, x + w - 7, y + 2, 0x44FFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        layout();
        int button = event.button();
        int mx = (int)event.x(), my = (int)event.y();
        if (settingsOpen) {
            int sw = Math.min(330, menuW - 36), sh = 230;
            int sx = menuX + (menuW - sw) / 2, sy = menuY + (menuH - sh) / 2;
            if (button == 1 || mx < sx || mx > sx + sw || my < sy || my > sy + sh) {
                settingsOpen = false;
                return true;
            }
            if (my >= sy + 155 && my <= sy + 195) activate(selectedSetting);
            return true;
        }
        if (selectedCategory != 1 && mx >= menuX + menuW - 48 && my >= menuY + 8 && my <= menuY + 48) {
            onClose();
            return true;
        }
        if (mx >= menuX && mx <= menuX + sideW && my >= menuY + 65 && my <= menuY + 65 + CATEGORIES.length * 36) {
            selectedCategory = Math.max(0, Math.min(CATEGORIES.length - 1, (my - menuY - 65) / 36));
            scrollOffset = 0;
            return true;
        }
        if (selectedCategory == 1) {
            int sx = menuX + menuW - 166, sy = menuY + 13;
            if (mx >= sx && mx <= sx + 148 && my >= sy && my <= sy + 25) return true;
            int visible = 6, index = 0, cardW = (contentW - 12) / 2, rowGap = denseCards ? 66 : 78;
            for (int i = 0; i < SETTINGS.length; i++) {
                if (!matches(i)) continue;
                if (index >= scrollOffset && index < scrollOffset + visible) {
                    int vi = index - scrollOffset, col = vi % 2, row = vi / 2;
                    int bx = contentX + col * (cardW + 12), by = menuY + 66 + row * rowGap;
                    if (mx >= bx && mx <= bx + cardW && my >= by && my <= by + 58) {
                        selectedSetting = i;
                        if (button == 1) settingsOpen = true;
                        else if (button == 0) activate(i);
                        return true;
                    }
                }
                index++;
            }
        }
        if (selectedCategory == 0 && mx >= contentX && my >= menuY + 72 && my <= menuY + 286) {
            selectedCategory = 1;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        String typed = event.codepointAsString();
        if (selectedCategory == 1 && !settingsOpen && event.isAllowedChatCharacter()) {
            search += typed;
            scrollOffset = 0;
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (settingsOpen) settingsOpen = false;
            else onClose();
            return true;
        }
        if (selectedCategory == 1 && !settingsOpen) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                scrollOffset = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER) {
                search = "";
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (selectedCategory == 1 && !settingsOpen) {
            int count = 0;
            for (int i = 0; i < SETTINGS.length; i++) if (matches(i)) count++;
            scrollOffset = Math.max(0, Math.min(Math.max(0, count - 6), scrollOffset - (int)Math.signum(verticalAmount) * 2));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
