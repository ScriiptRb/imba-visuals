package dev.imba.visuals;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ImbaVisualsScreen extends Screen {
    private static final int GLASS = 0xC9161D2B;
    private static final int GLASS_DEEP = 0xD90C1320;
    private static final int GLASS_CARD = 0xA92B394B;
    private static final int GLASS_HOVER = 0xC0445A70;
    private static final int EDGE = 0x668FE8E2;
    private static final int ACCENT = 0xFF91F0E2;
    private static final int WHITE = 0xFFF3F8FC;
    private static final int MUTED = 0xFF9BAEC0;

    private static final String[] TABS = {"Обзор", "Визуалы", "Игрок", "Мир", "HUD", "Производительность", "Настройки"};
    private static final String[][] MODULES = {
        {"Панель Liquid Glass", "Анимированный интерфейс", "Подсветка предметов", "Контур сущностей", "Свечение блоков", "Цветные облака", "Частицы окружения", "Туман и атмосфера", "Плавная камера", "Кинематографичная камера", "Покачивание предмета", "Анимация взмаха", "Анимация рук", "Эффект попадания", "Траектория частиц", "Подсветка дропа", "Подсветка сундуков", "Контур руды", "Цвет неба", "Цвет воды"},
        {"Поза игрока", "Индикатор брони", "Прочность предмета", "Индикатор эффектов", "Панель экипировки", "Информация о руке", "Анимация смены слота", "Быстрая смена слота", "Подсказка предмета", "Компактный инвентарь", "Подсветка пустых слотов", "Подсветка редких предметов", "Счётчик тотемов", "Счётчик стрел", "Счётчик еды", "Индикатор опыта", "Индикатор здоровья", "Индикатор голода", "Индикатор дыхания", "Индикатор скорости"},
        {"Компас", "Координаты", "Направление взгляда", "Биом на экране", "Время мира", "Погода", "Высота Y", "Информация о блоке", "Подсказка блока", "Радиус чанков", "Границы чанков", "Сетка мира", "Маркер дома", "Маркер смерти", "Метки друзей", "Мини-карта HUD", "Путь до метки", "Цветовые зоны", "Инфо о сущности", "Инфо о жидкости"},
        {"Редактор HUD", "FPS счётчик", "График FPS", "Время кадра", "CPS счётчик", "Пинг HUD", "Координаты HUD", "Кейстроки", "Индикатор мыши", "Прицел", "Кастомный прицел", "Броня HUD", "Эффекты HUD", "Список модулей", "Уведомления", "Часы HUD", "Скорость игрока", "Память Java", "Счётчик предметов", "Режим скриншота"},
        {"Низкие частицы", "Упрощённые облака", "Быстрый HUD", "Снижение анимаций", "Оптимизация меню", "Скрыть туман", "Снижение вспышек", "Профиль Low-End", "Монитор памяти", "График кадров", "Индикатор лагов", "Автопрофиль графики", "Тихие уведомления", "Компактные эффекты", "Упрощённая погода", "Ограничение частиц", "Плавная прокрутка", "Быстрое открытие меню", "Профиль сбалансированный", "Профиль качество"},
        {"Тема интерфейса", "Цвет акцента", "Прозрачность стекла", "Сила блика", "Скорость анимаций", "Скругление карточек", "Масштаб интерфейса", "Положение меню", "Звуки интерфейса", "Подсказки модулей", "Поиск модулей", "Горячие клавиши", "Профили настроек", "Сохранить профиль", "Сбросить профиль", "Экспорт настроек", "Импорт настроек", "Режим для Pojav", "Сенсорное управление", "О программе"}
    };

    private final boolean[][] enabled = new boolean[MODULES.length][20];
    private int selectedTab = 0;\n    private int pageIndex = 0;
    private int selectedModule = -1;
    private int accentIndex = 0;
    private boolean settingsOpen = false;
    private boolean compactMode = false;

    public ImbaVisualsScreen() {
        super(Component.literal("IMBA Visuals — Liquid Glass"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int w = Math.min(690, this.width - 24);
        int h = Math.min(430, this.height - 24);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int side = 150;

        // Layered translucent surfaces emulate a soft liquid-glass finish.
        g.fill(0, 0, this.width, this.height, 0x35101824);
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, EDGE);
        g.fill(x, y, x + w, y + h, GLASS);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, 0x88E6FFFF);
        g.fill(x + 1, y + 4, x + side, y + h - 1, GLASS_DEEP);
        g.fill(x + side, y + 4, x + side + 1, y + h - 4, 0x447FE6DE);

        // Soft glass highlights.
        g.fill(x + 12, y + 10, x + w - 12, y + 11, 0x25FFFFFF);
        g.fill(x + 12, y + 11, x + 13, y + 48, 0x20FFFFFF);
        g.fill(x + w - 16, y + 14, x + w - 15, y + h - 16, 0x18FFFFFF);

        g.fill(x + 18, y + 18, x + 47, y + 47, ACCENT);
        g.fill(x + 20, y + 20, x + 45, y + 45, 0xFF1A3440);
        g.text(this.font, "I", x + 29, y + 27, ACCENT);
        g.text(this.font, "IMBA", x + 56, y + 20, WHITE);
        g.text(this.font, "LIQUID GLASS", x + 56, y + 34, ACCENT);
        g.text(this.font, "26.2  •  FABRIC", x + 17, y + h - 26, MUTED);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 68 + i * 39;
            boolean active = selectedTab == i;
            if (active) {
                g.fill(x + 10, ty - 6, x + side - 10, ty + 23, 0xB33B5967);
                g.fill(x + 10, ty - 6, x + 13, ty + 23, ACCENT);
                g.fill(x + side - 13, ty - 3, x + side - 12, ty + 20, 0x5591F0E2);
            }
            g.text(this.font, TABS[i], x + 23, ty + 3, active ? WHITE : MUTED);
        }

        int contentX = x + side + 22;
        g.text(this.font, selectedTab == 0 ? "Добро пожаловать" : TABS[selectedTab], contentX, y + 20, WHITE);
        g.text(this.font, selectedTab == 0 ? "Стеклянный интерфейс • персональная настройка" : "ПКМ по карточке — открыть параметры модуля", contentX, y + 35, MUTED);

        if (selectedTab == 0) {
            drawOverview(g, x, y, w, h, contentX);
        } else {
            drawModules(g, x, y, w, contentX, mouseX, mouseY);
        }

        if (settingsOpen && selectedModule >= 0) {
            drawSettings(g, x, y, w, h);
        }
    }

    private void drawOverview(GuiGraphicsExtractor g, int x, int y, int w, int h, int cx) {
        int cardW = (w - 150 - 58) / 2;
        String[] titles = {"Визуальные модули", "Настройка интерфейса", "Управление", "Производительность"};
        String[] desc = {"Большая коллекция эффектов и HUD", "Стекло, цвет, прозрачность и анимации", "ПКМ — параметры • ЛКМ — включить", "Отдельные профили для слабых устройств"};
        for (int i = 0; i < 4; i++) {
            int col = i % 2;
            int row = i / 2;
            int bx = cx + col * (cardW + 12);
            int by = y + 66 + row * 104;
            glassCard(g, bx, by, cardW, 88, false);
            g.text(this.font, titles[i], bx + 13, by + 15, WHITE);
            g.text(this.font, desc[i], bx + 13, by + 34, MUTED);
            g.text(this.font, i == 0 ? "100+ идей и параметров" : i == 1 ? "Liquid Glass" : i == 2 ? "Right Shift" : "Low-End режим", bx + 13, by + 61, ACCENT);
        }
        g.text(this.font, "Выбери раздел слева, чтобы открыть модули.", cx, y + h - 38, MUTED);
    }

    private void drawModules(GuiGraphicsExtractor g, int x, int y, int w, int cx, int mx, int my) {
        int cardW = (w - 150 - 58) / 2;
        for (int i = 0; i < 8; i++) {
            int col = i % 2;
            int row = i / 2;
            int index = i;
            int bx = cx + col * (cardW + 12);
            int by = y + 62 + row * 76;
            boolean hover = mx >= bx && mx <= bx + cardW && my >= by && my <= by + 64;
            glassCard(g, bx, by, cardW, 64, hover);
            int moduleIndex = pageIndex * 8 + index;\n            String name = MODULES[selectedTab - 1][moduleIndex];
            g.text(this.font, name, bx + 12, by + 12, WHITE);
            g.text(this.font, "ПКМ: настройки", bx + 12, by + 32, MUTED);
            boolean on = enabled[selectedTab - 1][moduleIndex];
            g.fill(bx + cardW - 49, by + 13, bx + cardW - 14, by + 31, on ? 0xFF3B8F83 : 0xFF4A5666);
            g.fill(bx + (on ? cardW - 27 : cardW - 46), by + 15, bx + (on ? cardW - 16 : cardW - 35), by + 29, WHITE);
            g.text(this.font, on ? "ON" : "OFF", bx + cardW - 47, by + 42, on ? ACCENT : MUTED);
        }
        g.text(this.font, "Страница " + (pageIndex + 1) + "/3   •   " + (pageIndex * 8 + 1) + "–" + Math.min(20, pageIndex * 8 + 8) + " из 20", cx, y + 386, MUTED);\n        g.text(this.font, "‹", x + w - 76, y + 386, pageIndex > 0 ? ACCENT : MUTED);\n        g.text(this.font, "›", x + w - 40, y + 386, pageIndex < 2 ? ACCENT : MUTED);
    }

    private void drawSettings(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        int sw = Math.min(300, w - 34);
        int sh = 220;
        int sx = x + (w - sw) / 2;
        int sy = y + (h - sh) / 2;
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0x77050A12);
        g.fill(sx - 2, sy - 2, sx + sw + 2, sy + sh + 2, EDGE);
        g.fill(sx, sy, sx + sw, sy + sh, 0xF01B2938);
        g.fill(sx + 2, sy + 2, sx + sw - 2, sy + 4, 0xA9E9FFFF);
        g.text(this.font, "ПАРАМЕТРЫ МОДУЛЯ", sx + 16, sy + 15, ACCENT);
        g.text(this.font, MODULES[selectedTab - 1][selectedModule], sx + 16, sy + 34, WHITE);
        g.text(this.font, "Основные настройки", sx + 16, sy + 66, MUTED);
        g.text(this.font, "Включить модуль: " + (enabled[selectedTab - 1][selectedModule] ? "ДА" : "НЕТ"), sx + 16, sy + 91, WHITE);
        g.text(this.font, "Режим отображения: стандартный", sx + 16, sy + 119, WHITE);
        g.text(this.font, "Интенсивность: 50%", sx + 16, sy + 147, WHITE);
        g.text(this.font, "Цвет: акцент темы", sx + 16, sy + 175, WHITE);
        g.text(this.font, "ЛКМ по строке — изменить • ПКМ — закрыть", sx + 16, sy + 201, MUTED);
    }

    private void glassCard(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean hover) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0x447DE3DA);
        g.fill(x, y, x + w, y + h, hover ? GLASS_HOVER : GLASS_CARD);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, 0x44FFFFFF);
        g.fill(x + 2, y + 3, x + 3, y + h - 2, 0x22FFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int button = event.button();
        double mx = event.x();
        double my = event.y();
        int w = Math.min(690, this.width - 24);
        int h = Math.min(430, this.height - 24);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int side = 150;

        if (settingsOpen) {
            int sw = Math.min(300, w - 34);
            int sh = 220;
            int sx = x + (w - sw) / 2;
            int sy = y + (h - sh) / 2;
            if (button == 1 || mx < sx || mx > sx + sw || my < sy || my > sy + sh) {
                settingsOpen = false;
                return true;
            }
            if (my >= sy + 82 && my <= sy + 108) {
                enabled[selectedTab - 1][selectedModule] = !enabled[selectedTab - 1][selectedModule];
                return true;
            }
            if (my >= sy + 112 && my <= sy + 190) {
                accentIndex = (accentIndex + 1) % 6;
                return true;
            }
            return true;
        }

        if (mx >= x && mx <= x + side && my >= y + 62 && my < y + 62 + TABS.length * 39) {
            selectedTab = Math.min(TABS.length - 1, Math.max(0, (int) ((my - (y + 62)) / 39)));
            selectedModule = -1;
            return true;
        }

        if (selectedTab > 0 && mx >= x + side + 15) {
            int cardW = (w - 150 - 58) / 2;
            for (int i = 0; i < 8; i++) {
                int col = i % 2;
                int row = i / 2;
                int bx = x + side + 22 + col * (cardW + 12);
                int by = y + 62 + row * 76;
                if (mx >= bx && mx <= bx + cardW && my >= by && my <= by + 64) {
                    selectedModule = i;
                    if (button == 1) {
                        settingsOpen = true;
                    } else if (button == 0) {
                        enabled[selectedTab - 1][selectedModule] = !enabled[selectedTab - 1][selectedModule];
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
