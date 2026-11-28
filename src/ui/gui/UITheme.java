package ui.gui;

import java.awt.Color;

/**
 * Bảng màu dùng chung cho toàn bộ giao diện (trước đây nằm trong GUI_NhanVienLeTan).
 * Dùng: {@code import static ui.gui.UITheme.*;} hoặc {@code UITheme.ACCENT_BLUE}.
 */
public final class UITheme {

    private UITheme() {
    }

    public static final Color SIDEBAR_BG = new Color(240, 248, 255);
    public static final Color MAIN_BG = new Color(242, 245, 250);
    public static final Color CARD_BORDER = new Color(222, 226, 230);
    public static final Color ACCENT_BLUE = new Color(24, 90, 219);
    public static final Color COLOR_WHITE = Color.WHITE;
    public static final Color COLOR_GREEN = new Color(50, 168, 82);
    public static final Color COLOR_RED = new Color(217, 30, 24);
    public static final Color COLOR_ORANGE = new Color(245, 124, 0);
    public static final Color COLOR_TEXT_MUTED = new Color(108, 117, 125);
    public static final Color COLOR_DISABLED_BG = new Color(220, 220, 220);
    public static final Color COLOR_SELECTED = new Color(138, 43, 226); // Màu tím khi chọn
    public static final Color COLOR_DISABLED_FG = new Color(150, 150, 150); // Chữ xám
    public static final Color COLOR_DISABLED_BORDER = new Color(180, 180, 180);
    public static final Color COLOR_AVATAR_BG = new Color(230, 230, 255);
    public static final Color STAT_BG_1 = new Color(218, 240, 255);
    public static final Color STAT_BG_2 = new Color(230, 235, 255);
    public static final Color STAT_BG_3 = new Color(255, 235, 240);

    public static final Color STATUS_GREEN_BG = new Color(225, 255, 230);
    public static final Color STATUS_GREEN_FG = new Color(30, 150, 50);
    public static final Color STATUS_RED_BG = new Color(255, 225, 225);
    public static final Color STATUS_RED_FG = new Color(180, 50, 50);
    public static final Color STATUS_ORANGE_BG = new Color(255, 240, 220);
    public static final Color STATUS_ORANGE_FG = new Color(245, 124, 0);
    public static final Color STATUS_YELLOW_BG = new Color(255, 250, 225);
    public static final Color STATUS_YELLOW_FG = new Color(180, 150, 0);
}
