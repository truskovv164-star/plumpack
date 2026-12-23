package dev.plumpack.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * PlumPack's client ClickGUI.
 *
 * The GUI is intentionally drawn with DrawContext rather than vanilla buttons:
 * this keeps the AMOLED design consistent while mouse and keyboard navigation
 * are handled explicitly below.
 */
public final class PlumPackScreen extends Screen {
    private static final int BACKGROUND = 0xFF050507;
    private static final int WINDOW = 0xFF0B0B0F;
    private static final int SIDEBAR = 0xFF09090C;
    private static final int CARD = 0xFF111116;
    private static final int CARD_HOVER = 0xFF191920;
    private static final int BORDER = 0xFF282830;
    private static final int TEXT = 0xFFF4F4F7;
    private static final int MUTED = 0xFF858590;
    private static final int GREEN = 0xFF65D6A0;

    private static final String[] TABS = {"Обзор", "Модули", "Визуал", "Настройки"};
    private static final String[] TAB_HINTS = {"⌂", "◇", "◈", "⚙"};

    private int selectedTab;
    private boolean cyanAccent;
    private boolean compactCards;
    private boolean hoverEffects = true;
    private boolean showHints = true;
    private int uiScale = 1;

    private int left;
    private int top;
    private int panelWidth;
    private int panelHeight;
    private int sidebarWidth;
    private int contentX;
    private int contentWidth;

    public PlumPackScreen() {
        super(Text.literal("PlumPack ClickGUI"));
    }

    private int accent() {
        return cyanAccent ? 0xFF63D8E8 : 0xFFB36BFF;
    }

    private void calculateLayout() {
        float scale = uiScale == 0 ? 0.92f : uiScale == 2 ? 1.08f : 1.0f;
        panelWidth = Math.min(width - 20, Math.round(570 * scale));
        panelHeight = Math.min(height - 20, Math.round(360 * scale));
        panelWidth = Math.max(300, panelWidth);
        panelHeight = Math.max(220, panelHeight);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        sidebarWidth = Math.min(148, Math.max(112, panelWidth / 4));
        contentX = left + sidebarWidth + 18;
        contentWidth = right() - contentX - 18;
    }

    private int right() {
        return left + panelWidth;
    }

    private int bottom() {
        return top + panelHeight;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        calculateLayout();

        // Avoid the vanilla blur pass: it can conflict with other blur users.
        context.fill(0, 0, width, height, BACKGROUND);
        context.fill(left, top, right(), bottom(), WINDOW);
        context.fill(left, top, right(), top + 1, BORDER);
        context.fill(left, bottom() - 1, right(), bottom(), BORDER);
        context.fill(left, top, left + 1, bottom(), BORDER);
        context.fill(right() - 1, top, right(), bottom(), BORDER);
        context.fill(left + 1, top + 1, left + sidebarWidth, bottom() - 1, SIDEBAR);
        context.fill(left + sidebarWidth, top + 1, left + sidebarWidth + 1, bottom() - 1, BORDER);

        int accent = accent();
        context.fill(left + 17, top + 17, left + 20, top + 43, accent);
        context.drawText(textRenderer, "PLUMPACK", left + 29, top + 19, TEXT, false);
        context.drawText(textRenderer, "CLIENT  /  1.21.11", left + 29, top + 32, MUTED, false);

        int navY = top + 65;
        for (int i = 0; i < TABS.length; i++) {
            int y = navY + i * 39;
            boolean selected = selectedTab == i;
            boolean hovered = inside(mouseX, mouseY, left + 10, y, sidebarWidth - 20, 32);
            int fill = selected ? 0xFF20172A : (hoverEffects && hovered ? CARD_HOVER : SIDEBAR);
            context.fill(left + 10, y, left + sidebarWidth - 10, y + 32, fill);
            if (selected) {
                context.fill(left + 10, y + 5, left + 12, y + 27, accent);
            }
            context.drawText(textRenderer, TAB_HINTS[i], left + 20, y + 10, selected ? accent : MUTED, false);
            context.drawText(textRenderer, TABS[i], left + 40, y + 10, selected ? TEXT : MUTED, false);
        }

        int footerY = bottom() - 31;
        context.drawText(textRenderer, "PLUM BUILD  0.1.0", left + 17, footerY, MUTED, false);
        context.drawText(textRenderer, "●", left + sidebarWidth - 24, footerY, GREEN, false);

        renderPage(context, mouseX, mouseY, accent);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderPage(DrawContext context, int mouseX, int mouseY, int accent) {
        int x = contentX;
        int y = top + 22;
        context.drawText(textRenderer, TABS[selectedTab].toUpperCase(), x, y, TEXT, false);
        context.drawText(textRenderer, "Настрой интерфейс PlumPack под себя", x, y + 16, MUTED, false);
        context.fill(x, y + 35, x + contentWidth, y + 36, BORDER);

        switch (selectedTab) {
            case 0 -> renderOverview(context, x, y + 51, accent, mouseX, mouseY);
            case 1 -> renderModules(context, x, y + 51, accent, mouseX, mouseY);
            case 2 -> renderVisual(context, x, y + 51, accent, mouseX, mouseY);
            case 3 -> renderSettings(context, x, y + 51, accent, mouseX, mouseY);
            default -> { }
        }
    }

    private void renderOverview(DrawContext c, int x, int y, int accent, int mx, int my) {
        int gap = 9;
        int cardW = (contentWidth - gap) / 2;
        int cardH = compactCards ? 57 : 68;
        drawCard(c, x, y, cardW, cardH, "ВЕРСИЯ", "Minecraft 1.21.11", accent, mx, my);
        drawCard(c, x + cardW + gap, y, cardW, cardH, "ТЕМА", cyanAccent ? "AMOLED Cyan" : "AMOLED Purple", accent, mx, my);
        int y2 = y + cardH + 10;
        drawCard(c, x, y2, cardW, cardH, "РАЗДЕЛЫ", "4 страницы GUI", accent, mx, my);
        drawCard(c, x + cardW + gap, y2, cardW, cardH, "СОСТОЯНИЕ", "Интерфейс активен", accent, mx, my);
        int infoY = y2 + cardH + 17;
        c.drawText(textRenderer, "БЫСТРЫЙ СТАРТ", x, infoY, accent, false);
        c.drawText(textRenderer, "Выбери раздел слева — вкладки переключаются", x, infoY + 17, TEXT, false);
        c.drawText(textRenderer, "мышью или клавишами 1–4.", x, infoY + 30, MUTED, false);
        if (showHints) {
            c.drawText(textRenderer, "Right Shift — открыть GUI   •   Esc — закрыть", x, infoY + 51, MUTED, false);
        }
    }

    private void renderModules(DrawContext c, int x, int y, int accent, int mx, int my) {
        c.drawText(textRenderer, "ФУНКЦИИ КЛИЕНТА", x, y, accent, false);
        c.drawText(textRenderer, "Панель модулей готова к подключению логики.", x, y + 16, MUTED, false);
        int gap = 9;
        int cardW = (contentWidth - gap) / 2;
        int cardH = compactCards ? 54 : 63;
        String[][] modules = {
                {"Оптимизация рендера", "В разработке"},
                {"Контроль частиц", "В разработке"},
                {"HUD и индикаторы", "В разработке"},
                {"Косметика интерфейса", "Доступно"}
        };
        for (int i = 0; i < modules.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int cx = x + col * (cardW + gap);
            int cy = y + 42 + row * (cardH + 9);
            boolean hovered = inside(mx, my, cx, cy, cardW, cardH);
            c.fill(cx, cy, cx + cardW, cy + cardH, hoverEffects && hovered ? CARD_HOVER : CARD);
            c.fill(cx, cy, cx + 2, cy + cardH, i == 3 ? accent : BORDER);
            c.drawText(textRenderer, modules[i][0], cx + 11, cy + 12, TEXT, false);
            c.drawText(textRenderer, modules[i][1], cx + 11, cy + 32, i == 3 ? GREEN : MUTED, false);
        }
        c.drawText(textRenderer, "Важно: пока эти карточки не включают игровые эффекты.", x, y + 42 + 2 * (cardH + 9) + 8, MUTED, false);
    }

    private void renderVisual(DrawContext c, int x, int y, int accent, int mx, int my) {
        c.drawText(textRenderer, "ВНЕШНИЙ ВИД", x, y, accent, false);
        drawSetting(c, x, y + 27, "Цвет акцента", cyanAccent ? "CYAN" : "PURPLE", true, mx, my, accent);
        drawSetting(c, x, y + 72, "Компактные карточки", compactCards ? "ВКЛ" : "ВЫКЛ", compactCards, mx, my, accent);
        drawSetting(c, x, y + 117, "Эффект наведения", hoverEffects ? "ВКЛ" : "ВЫКЛ", hoverEffects, mx, my, accent);
        c.drawText(textRenderer, "Изменения применяются сразу.", x, y + 169, MUTED, false);
    }

    private void renderSettings(DrawContext c, int x, int y, int accent, int mx, int my) {
        c.drawText(textRenderer, "ПОВЕДЕНИЕ GUI", x, y, accent, false);
        drawSetting(c, x, y + 27, "Подсказки интерфейса", showHints ? "ВКЛ" : "ВЫКЛ", showHints, mx, my, accent);
        String scaleName = uiScale == 0 ? "90%" : uiScale == 2 ? "110%" : "100%";
        drawSetting(c, x, y + 72, "Размер окна", scaleName, false, mx, my, accent);
        if (showHints) {
            c.drawText(textRenderer, "Нажми на строку, чтобы изменить параметр.", x, y + 132, MUTED, false);
            c.drawText(textRenderer, "Клавиши 1–4 быстро переключают страницы.", x, y + 148, MUTED, false);
        }
    }

    private void drawCard(DrawContext c, int x, int y, int w, int h, String title, String value, int accent, int mx, int my) {
        boolean hovered = inside(mx, my, x, y, w, h);
        c.fill(x, y, x + w, y + h, hoverEffects && hovered ? CARD_HOVER : CARD);
        c.fill(x, y, x + 2, y + h, accent);
        c.drawText(textRenderer, title, x + 11, y + 11, MUTED, false);
        c.drawText(textRenderer, value, x + 11, y + 32, TEXT, false);
    }

    private void drawSetting(DrawContext c, int x, int y, String label, String value, boolean enabled, int mx, int my, int accent) {
        int h = 36;
        boolean hovered = inside(mx, my, x, y, contentWidth, h);
        c.fill(x, y, x + contentWidth, y + h, hoverEffects && hovered ? CARD_HOVER : CARD);
        c.drawText(textRenderer, label, x + 11, y + 12, TEXT, false);
        c.drawText(textRenderer, value, x + contentWidth - textRenderer.getWidth(value) - 13, y + 12, enabled ? accent : MUTED, false);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        calculateLayout();

        int navY = top + 65;
        for (int i = 0; i < TABS.length; i++) {
            int y = navY + i * 39;
            if (inside(mouseX, mouseY, left + 10, y, sidebarWidth - 20, 32)) {
                selectedTab = i;
                return true;
            }
        }

        int x = contentX;
        int y = top + 22 + 51;
        if (selectedTab == 2) {
            if (inside(mouseX, mouseY, x, y + 27, contentWidth, 36)) {
                cyanAccent = !cyanAccent;
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 72, contentWidth, 36)) {
                compactCards = !compactCards;
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 117, contentWidth, 36)) {
                hoverEffects = !hoverEffects;
                return true;
            }
        } else if (selectedTab == 3) {
            if (inside(mouseX, mouseY, x, y + 27, contentWidth, 36)) {
                showHints = !showHints;
                return true;
            }
            if (inside(mouseX, mouseY, x, y + 72, contentWidth, 36)) {
                uiScale = (uiScale + 1) % 3;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= 49 && keyCode <= 52) {
            selectedTab = keyCode - 49;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
