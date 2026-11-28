package ui.gui;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JTextFieldDateEditor;
import connectDB.ConnectDB;
import dao.*;
import entity.*;
import event.*;
import entity.Phong;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import static ui.gui.UITheme.*;

// =================================================================================
// <<< PANEL NỘI DUNG 6: CHECK-IN / CHECK-OUT (ĐÃ SỬA LỖI) >>>
// =================================================================================
public class PanelCheckInCheckOut extends JPanel {

    // --- Định dạng ---
    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0 đ");

    // --- UI Components ---
    private JToggleButton btnToggleCheckIn, btnToggleCheckOut;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JDateChooser dateChooser;
    private JTable table;
    private DefaultTableModel tableModel;
    private TableColumn ngayColumn;
    private JLabel lblDaChon;
    private JButton btnMainAction;
    private JButton btnHistory;
    private JCheckBox chkSelectAll;
    private JLabel titleLabel;

    private Frame ownerFrame;

    // --- Controller ---
    private EventCheckInCheckOut controller;

    // highlight-start
    // === SỬA LỖI 1: Sửa Constructor (Hàm khởi tạo) ===
    public PanelCheckInCheckOut(Frame owner, NhanVien nv, EventDatPhong datPhongController) {
        this.ownerFrame = owner;

        // --- 1. Khởi tạo Giao diện ---
        setLayout(new BorderLayout(0, 15));
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createControlsAndTablePanel(), BorderLayout.CENTER);

        // --- 2. Khởi tạo Controller ---
        this.controller = new EventCheckInCheckOut(this, nv, datPhongController);
        this.controller.initController();
        this.controller.loadData();
    }

    public void refreshData() {
        if (controller != null) {
            controller.loadData();
        }
    }

    // highlight-end

    public void setBookingInfo(String maPhieu, String phong, String tenKhach) {
        if (lblMaPhieu != null)
            lblMaPhieu.setText(maPhieu);
        if (lblPhong != null)
            lblPhong.setText(phong);
        if (lblTenKhach != null)
            lblTenKhach.setText(tenKhach);
    }

    /**
     * TẠO HEADER (Gộp Title, Toggles, History)
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(0, 15));
        header.setOpaque(false);
        header.add(createTitlePanel(), BorderLayout.NORTH);
        header.add(createToggleAndHistoryPanel(), BorderLayout.CENTER);
        return header;
    }

    /**
     * Helper: Tạo Panel Tiêu đề
     */
    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);

        titleLabel = new JLabel("Check In / Check Out"); // <-- LƯU BIẾN
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel subtitle = new JLabel("Quản lý check-in và check-out khách hàng");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(COLOR_TEXT_MUTED);

        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);
        return titlePanel;
    }

    /**
     * Helper: Tạo Panel Hàng 2 (Toggles và History)
     */
    private JPanel createToggleAndHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(createTogglePanel(), BorderLayout.WEST);
        panel.add(createHistoryButtonPanel(), BorderLayout.EAST);
        return panel;
    }

    /**
     * Helper: Tạo Panel 2 nút Toggle (Đã chỉnh sửa giao diện)
     */
    private JPanel createTogglePanel() {
        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0)); // Khoảng cách giữa 2 nút là 15
        togglePanel.setOpaque(false);

        // Icon Unicode:
        // Check In: ➔] (Mũi tên vào)
        // Check Out: [➔ (Mũi tên ra)

        btnToggleCheckIn = new JToggleButton("➔]  Check In");
        btnToggleCheckOut = new JToggleButton("[➔  Check Out");

        // Nhóm nút để chỉ chọn được 1 trong 2
        ButtonGroup toggleGroup = new ButtonGroup();
        toggleGroup.add(btnToggleCheckIn);
        toggleGroup.add(btnToggleCheckOut);

        // Style mặc định ban đầu
        styleToggleButton(btnToggleCheckIn, true); // Mặc định chọn Check In
        styleToggleButton(btnToggleCheckOut, false);

        btnToggleCheckIn.setSelected(true);

        togglePanel.add(btnToggleCheckIn);
        togglePanel.add(btnToggleCheckOut);
        return togglePanel;
    }

    /**
     * Helper: Tạo Panel nút History
     */
    private JPanel createHistoryButtonPanel() {
        JPanel rightButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightButtonsPanel.setOpaque(false);
        btnHistory = new JButton("<html>&#x21BB; Lịch sử Check Out</html>"); // Icon Refresh
        btnHistory.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnHistory.setBackground(COLOR_WHITE);
        btnHistory.setForeground(Color.BLACK);
        btnHistory.setFocusPainted(false);
        btnHistory.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER),
                new EmptyBorder(8, 15, 8, 15)));
        btnHistory.setCursor(new Cursor(Cursor.HAND_CURSOR));
        rightButtonsPanel.add(btnHistory);
        return rightButtonsPanel;
    }

    // Trong class PanelCheckInCheckOut của GUI_NhanVienLeTan.java

    /**
     * Style cho Toggle Button (Đã sửa lỗi màu nền)
     */
    public void styleToggleButton(JToggleButton btn, boolean active) {
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // --- QUAN TRỌNG: Bắt buộc phải có 2 dòng này để màu nền hiển thị đúng ---
        btn.setOpaque(true); // Cho phép tô màu nền
        btn.setContentAreaFilled(true); // Tô màu toàn bộ vùng nội dung

        if (active) {
            // Trạng thái ĐANG CHỌN: Nền xanh đậm, chữ trắng, không viền
            btn.setBackground(ACCENT_BLUE); // Sử dụng màu xanh chủ đạo (ACCENT_BLUE)
            btn.setForeground(Color.WHITE);
            // Dùng EmptyBorder để tạo padding và loại bỏ viền nét
            btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        } else {
            // Trạng thái KHÔNG CHỌN: Nền trắng, chữ đen, viền xám
            btn.setBackground(COLOR_WHITE);
            btn.setForeground(Color.BLACK);
            // Viền xám mỏng + padding bên trong
            btn.setBorder(new CompoundBorder(
                    new LineBorder(CARD_BORDER),
                    new EmptyBorder(7, 19, 7, 19)));
        }
    }

    /**
     * Tạo Panel chứa (Controls, Actions, Table)
     */
    private JPanel createControlsAndTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);

        btnMainAction = new JButton("Check In (0)");
        btnMainAction.setBackground(ACCENT_BLUE);
        btnMainAction.setForeground(Color.BLACK);
        btnMainAction.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnMainAction.setBorder(new EmptyBorder(10, 25, 10, 25));
        btnMainAction.setEnabled(false);

        panel.add(createControlsPanel(), BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout(0, 0));
        tableWrapper.setOpaque(false);
        tableWrapper.add(createTableActionsPanel(), BorderLayout.NORTH);
        tableWrapper.add(createTablePanel(), BorderLayout.CENTER);

        panel.add(tableWrapper, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Tạo Panel Controls: [Search Group] + [Date & Action]
     * Search Group = [Thanh tìm kiếm có viền] + [Nút Tìm nằm ngoài]
     */
    private JPanel createControlsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 0)); // Tăng khoảng cách giữa 2 cụm lớn
        panel.setOpaque(false);

        // =================================================================
        // 1. CỤM TÌM KIẾM (BÊN TRÁI)
        // =================================================================

        // a. Tạo khung chứa Icon + Text Field (Cái này sẽ có viền)
        JPanel txtWrapper = new JPanel(new BorderLayout(8, 0));
        txtWrapper.setOpaque(true);
        txtWrapper.setBackground(COLOR_WHITE);
        txtWrapper.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER),
                new EmptyBorder(5, 10, 5, 10)));

        JLabel searchIcon = new JLabel("<html>&#x1F50D;</html>");
        searchIcon.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchIcon.setForeground(COLOR_TEXT_MUTED);

        txtSearch = new JTextField(" Tìm theo tên, phòng, SĐT, email...");
        txtSearch.setForeground(Color.GRAY);
        txtSearch.setBorder(null);
        txtSearch.setOpaque(false);
        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSearch.getText().equals(" Tìm theo tên, phòng, SĐT, email...")) {
                    txtSearch.setText("");
                    txtSearch.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    txtSearch.setText(" Tìm theo tên, phòng, SĐT, email...");
                    txtSearch.setForeground(Color.GRAY);
                }
            }
        });

        txtWrapper.add(searchIcon, BorderLayout.WEST);
        txtWrapper.add(txtSearch, BorderLayout.CENTER);

        // b. Tạo Nút Tìm (Nằm độc lập)
        btnSearch = new JButton("Tìm");
        btnSearch.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSearch.setBackground(ACCENT_BLUE);
        btnSearch.setForeground(Color.WHITE);
        // --- THÊM CÁC DÒNG NÀY ĐỂ HIỆN MÀU ---
        btnSearch.setOpaque(true); // Bắt buộc hiển thị màu nền
        btnSearch.setContentAreaFilled(true); // Cho phép tô màu vùng nội dung
        btnSearch.setBorderPainted(false); // Bỏ viền mặc định để nút trông phẳng và đẹp hơn
        btnSearch.setFocusPainted(false); // Bỏ viền khi click
        btnSearch.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Tạo padding cho nút để trông đầy đặn hơn
        btnSearch.setBorder(new EmptyBorder(8, 20, 8, 20));

        // c. Tạo Panel nhóm: Chứa [txtWrapper] và [btnSearch]
        JPanel searchGroup = new JPanel(new BorderLayout(5, 0)); // 5px khoảng cách giữa thanh và nút
        searchGroup.setOpaque(false);
        searchGroup.add(txtWrapper, BorderLayout.CENTER); // Thanh tìm kiếm giãn hết cỡ
        searchGroup.add(btnSearch, BorderLayout.EAST); // Nút nằm bên phải

        // Thêm cụm tìm kiếm vào bên trái (CENTER của layout cha để nó đẩy cụm kia sang
        // phải)
        panel.add(searchGroup, BorderLayout.CENTER);

        // =================================================================
        // 2. CỤM NGÀY & NÚT HÀNH ĐỘNG (BÊN PHẢI)
        // =================================================================
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        dateChooser = new JDateChooser();
        dateChooser.setDate(null);
        dateChooser.setDateFormatString("dd/MM/yyyy");
        dateChooser.setPreferredSize(new Dimension(140, 42)); // Chỉnh chiều cao cho khớp nút tìm
        dateChooser.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Config lịch (Giữ nguyên code cũ)
        try {
            com.toedter.calendar.JCalendar calendar = dateChooser.getJCalendar();
            calendar.setTodayButtonVisible(true);
            calendar.setTodayButtonText("Hôm nay");
            calendar.setNullDateButtonVisible(true);
            calendar.setNullDateButtonText("Xóa");
            JPanel footer = (JPanel) calendar.getComponent(1);
            Component todayButton = footer.getComponent(0);
            Component nullButton = footer.getComponent(1);
            footer.removeAll();
            footer.setLayout(new BorderLayout());
            footer.add(nullButton, BorderLayout.WEST);
            footer.add(todayButton, BorderLayout.EAST);
        } catch (Exception e) {
            e.printStackTrace();
        }

        JTextFieldDateEditor editor = (JTextFieldDateEditor) dateChooser.getDateEditor();
        editor.setBorder(new CompoundBorder(new LineBorder(CARD_BORDER), new EmptyBorder(10, 10, 10, 10)));
        editor.setEditable(false);
        String placeholder = " nn/mm/yyyy";
        editor.setText(placeholder);
        editor.setForeground(Color.GRAY);
        dateChooser.addPropertyChangeListener("date", evt -> {
            if (evt.getNewValue() == null) {
                editor.setText(placeholder);
                editor.setForeground(Color.GRAY);
            } else {
                editor.setForeground(Color.BLACK);
            }
        });

        rightPanel.add(dateChooser);
        rightPanel.add(btnMainAction); // Nút Check In/Check Out to bự

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    // Panel cho "Chọn tất cả"
    private JPanel createTableActionsPanel() {
        JPanel filterActionPanel = new JPanel(new BorderLayout(10, 0));
        filterActionPanel.setOpaque(false);
        filterActionPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterLeft.setOpaque(false);
        chkSelectAll = new JCheckBox("Chọn tất cả (0)");
        chkSelectAll.setOpaque(false);
        lblDaChon = new JLabel("Đã chọn: 0");
        JLabel separator = new JLabel("|");
        separator.setForeground(COLOR_TEXT_MUTED);
        filterLeft.add(chkSelectAll);
        filterLeft.add(separator);
        filterLeft.add(lblDaChon);
        filterActionPanel.add(filterLeft, BorderLayout.WEST);
        return filterActionPanel;
    }

    private JScrollPane createTablePanel() {
        // Tên cột hiển thị (Check-in/Check-out dùng chung cấu trúc)
        String[] columnNames = { "", "MÃ ĐP", "KHÁCH HÀNG", "PHÒNG", "LOẠI PHÒNG", "THỜI GIAN", "KHÁCH", "LIÊN HỆ",
                "TẠM TÍNH", "NGÀY TRẢ", "MÃ KH" };

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0)
                    return Boolean.class;
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Chỉ cho phép check box
            }
        };

        table = new JTable(tableModel);

        // --- GIAO DIỆN HIỆN ĐẠI ---
        table.setRowHeight(65); // Dòng cao thoáng
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 230, 230)); // Kẻ ngang mờ
        table.setIntercellSpacing(new Dimension(0, 0));

        // Header Style
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setOpaque(false);
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setForeground(new Color(100, 100, 100));
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        table.getTableHeader().setDefaultRenderer(new ModernHeaderRenderer());

        // --- CẤU HÌNH CỘT ---
        TableColumnModel tcm = table.getColumnModel();

        // Cột 0: Checkbox
        tcm.getColumn(0).setMaxWidth(40);
        tcm.getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSel,
                    boolean hasFoc, int row, int col) {
                JCheckBox cb = new JCheckBox();
                cb.setHorizontalAlignment(JLabel.CENTER);
                cb.setSelected(value != null && (boolean) value);
                cb.setBackground(isSel ? new Color(235, 243, 255) : Color.WHITE);
                cb.setOpaque(true);
                return cb;
            }
        });

        // Cột 1: Mã ĐP (Xanh dương)
        tcm.getColumn(1).setPreferredWidth(90);
        tcm.getColumn(1).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_ID));

        // Cột 2: Khách hàng (Icon người)
        // Cột 2: Khách hàng (Icon người)
        tcm.getColumn(2).setPreferredWidth(220); // Độ rộng mong muốn
        tcm.getColumn(2).setMinWidth(220); // BẮT BUỘC: Không được nhỏ hơn 220px
        tcm.getColumn(2).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_ICON_TEXT, "👤"));

        // Cột 3: Phòng (Icon giường)
        tcm.getColumn(3).setPreferredWidth(80);
        tcm.getColumn(3).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_ICON_TEXT, "🛏"));

        // Cột 4: Loại phòng (Text thường)
        tcm.getColumn(4).setPreferredWidth(120);
        tcm.getColumn(4).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_TEXT));

        // Cột 5: Thời gian (Icon lịch)
        ngayColumn = tcm.getColumn(5); // Lưu tham chiếu để đổi tên header
        tcm.getColumn(5).setPreferredWidth(110);
        tcm.getColumn(5).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_ICON_TEXT, "📅"));

        // Cột 6: Số khách (Icon nhóm)
        tcm.getColumn(6).setPreferredWidth(70);
        tcm.getColumn(6).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_ICON_TEXT, "👥"));

        // Cột 7: Liên hệ (2 dòng: SĐT + Email)
        tcm.getColumn(7).setPreferredWidth(200);
        tcm.getColumn(7).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_CONTACT));

        // Cột 8: Tiền (Đậm, căn phải)
        tcm.getColumn(8).setPreferredWidth(120);
        tcm.getColumn(8).setCellRenderer(new ModernCellRenderer(ModernCellRenderer.TYPE_MONEY));

        // Ẩn cột dữ liệu phụ (Ngày trả thực, Mã KH)
        tcm.getColumn(9).setMinWidth(0);
        tcm.getColumn(9).setMaxWidth(0);
        tcm.getColumn(10).setMinWidth(0);
        tcm.getColumn(10).setMaxWidth(0);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(new Color(230, 230, 230)));
        return scrollPane;
    }

    // --- CÁC CLASS RENDERER GIAO DIỆN HIỆN ĐẠI ---

    // Renderer cho Header bảng (Đã căn chỉnh lại cột Tiền)
    private static class ModernHeaderRenderer extends DefaultTableCellRenderer {
        public ModernHeaderRenderer() {
            setOpaque(true);
            setBackground(new Color(248, 249, 250)); // Nền xám nhạt
            setForeground(new Color(100, 100, 100)); // Chữ xám đậm
            setFont(new Font("Segoe UI", Font.BOLD, 12));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            String text = (value != null) ? value.toString().toUpperCase() : "";
            setText(text);

            // Tạo viền kẻ dưới mờ chung cho tất cả
            Border bottomLine = new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220));

            // Xử lý căn lề và padding riêng cho từng cột
            if (col == 8) { // Cột TẠM TÍNH
                setHorizontalAlignment(JLabel.RIGHT);
                // --- QUAN TRỌNG: Padding phải 30px để khớp với dữ liệu bên dưới ---
                setBorder(new CompoundBorder(bottomLine, new EmptyBorder(0, 10, 0, 30)));
            } else if (col == 0 || col == 6) { // Cột Checkbox & Số khách
                setHorizontalAlignment(JLabel.CENTER);
                setBorder(new CompoundBorder(bottomLine, new EmptyBorder(0, 10, 0, 10)));
            } else { // Các cột còn lại (Tên, Phòng...)
                setHorizontalAlignment(JLabel.LEFT);
                setBorder(new CompoundBorder(bottomLine, new EmptyBorder(0, 10, 0, 10)));
            }

            return this;
        }
    }

    // 2. Renderer Cell Đa năng (Đã chỉnh sửa Padding và Căn lề)
    private static class ModernCellRenderer extends DefaultTableCellRenderer {
        public static final int TYPE_TEXT = 0;
        public static final int TYPE_ID = 1;
        public static final int TYPE_ICON_TEXT = 2;
        public static final int TYPE_CONTACT = 3;
        public static final int TYPE_MONEY = 4;

        private int type;
        private String iconSymbol;

        public ModernCellRenderer(int type) {
            this(type, "");
        }

        public ModernCellRenderer(int type, String iconSymbol) {
            this.type = type;
            this.iconSymbol = iconSymbol;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String text = (value != null) ? value.toString() : "";

            // 1. Xử lý màu nền
            if (!isSelected) {
                setBackground(Color.WHITE);
                setForeground(new Color(33, 37, 41));
            } else {
                setBackground(new Color(235, 243, 255));
                setForeground(Color.BLACK);
            }

            // 2. Căn giữa chiều dọc cho TẤT CẢ các cột (Giúp tên liền mạch, nằm giữa dòng)
            setVerticalAlignment(JLabel.CENTER);

            // 3. Reset Border mặc định (Padding trái 10px, Phải 10px)
            setBorder(new EmptyBorder(0, 10, 0, 10));

            // 4. Xử lý riêng từng loại
            switch (type) {
                case TYPE_ID:
                    setText("<html><b style='color: rgb(13, 110, 253)'>" + text + "</b></html>");
                    setHorizontalAlignment(JLabel.LEFT);
                    break;

                case TYPE_ICON_TEXT:
                    // SỬA ĐỔI: Dùng thẻ <nobr> bao quanh toàn bộ nội dung
                    // Thẻ này ép buộc nội dung luôn nằm trên 1 dòng
                    setText("<html><nobr>" +
                            "<span style='color: gray; font-size: 14px'>" + iconSymbol + "</span>" +
                            "&nbsp;&nbsp;" + text +
                            "</nobr></html>");
                    setHorizontalAlignment(JLabel.LEFT);
                    break;

                case TYPE_CONTACT:
                    String[] parts = text.split("\n");
                    String p1 = parts.length > 0 ? parts[0] : text;
                    String p2 = parts.length > 1 ? parts[1] : "";
                    setText("<html><div style='margin-bottom: 2px'>📞 " + p1
                            + "</div><div style='color: gray; font-size:10px'>✉ " + p2 + "</div></html>");
                    setHorizontalAlignment(JLabel.LEFT);
                    break;

                case TYPE_MONEY:
                    setText("<html><b>" + text + "</b></html>");
                    setHorizontalAlignment(JLabel.RIGHT);

                    // --- CHỈNH SỬA QUAN TRỌNG: PADDING PHẢI CHO TIỀN ---
                    // Tham số: (Trên, Trái, Dưới, Phải) -> Phải 30px để không sát lề
                    setBorder(new EmptyBorder(0, 10, 0, 30));
                    break;

                default: // TYPE_TEXT
                    setText(text);
                    setHorizontalAlignment(JLabel.LEFT);
                    setForeground(Color.GRAY);
                    break;
            }
            return this;
        }
    }

    /**
     * Cập nhật tiêu đề của cột NGÀY (Cột 3)
     */
    public void setNgayColumnHeader(String text) {
        if (ngayColumn != null) {
            ngayColumn.setHeaderValue(text);
            if (table != null && table.getTableHeader() != null) {
                table.getTableHeader().repaint();
            }
        }
    }

    // --- CÁC GETTER ---
    public JToggleButton getBtnToggleCheckIn() {
        return btnToggleCheckIn;
    }

    public JToggleButton getBtnToggleCheckOut() {
        return btnToggleCheckOut;
    }

    public JTextField getTxtSearch() {
        return txtSearch;
    }

    public JButton getBtnSearch() {
        return btnSearch;
    }

    public JDateChooser getDateChooser() {
        return dateChooser;
    }

    public JTable getTable() {
        return table;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JButton getBtnMainAction() {
        return btnMainAction;
    }

    public JButton getBtnHistory() {
        return btnHistory;
    }

    public JCheckBox getChkSelectAll() {
        return chkSelectAll;
    }

    public Frame getOwnerFrame() {
        return ownerFrame;
    }

    // --- CÁC SETTER ---
    public void setLblDaChonText(String text) {
        lblDaChon.setText(text);
    }

    public void setBtnMainActionState(String text, boolean enabled) {
        btnMainAction.setText(text);
        btnMainAction.setEnabled(enabled);
    }

    public void updateMainActionButtonColor(boolean isCheckInMode) {
        if (isCheckInMode) {
            btnMainAction.setBackground(ACCENT_BLUE);
            btnMainAction.setForeground(Color.BLACK);
        } else {
            btnMainAction.setBackground(COLOR_ORANGE);
            btnMainAction.setForeground(Color.BLACK);
        }
    }

    // --- CÁC LỚP RENDERER ---

    // highlight-start
    // *** SỬA LỖI 2: Thêm 'public' ***
    public static class CustomerInfo {
        public String name, phone;

        public CustomerInfo(String name, String phone) {
            this.name = name;
            this.phone = phone;
        }
    }

    public static class ContactInfo {
        public String phone, email;

        public ContactInfo(String phone, String email) {
            this.phone = phone;
            this.email = email;
        }
    }
    // highlight-end

    private static class CustomerCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            // highlight-start
            // *** SỬA LỖI 3: 'panel' might not have been initialized ***
            if (value instanceof CustomerInfo) {
                CustomerInfo info = (CustomerInfo) value;
                JPanel panel = new JPanel(); // <-- Khai báo và khởi tạo bên trong
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                JLabel nameLabel = new JLabel(info.name);
                nameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
                panel.add(nameLabel);
                panel.setBorder(new EmptyBorder(10, 5, 10, 5));
                return panel; // <-- Trả về bên trong 'if'
            }
            // Trả về mặc định nếu không phải CustomerInfo
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            // highlight-end
        }
    }

    private static class HtmlIconRenderer extends DefaultTableCellRenderer {
        private String iconHtml;

        // Thêm tham số alignment vào constructor
        public HtmlIconRenderer(String htmlEntity, int alignment) {
            super();
            this.iconHtml = "<html><span style='font-family: SansSerif; font-size: 11pt; color: #6c757d;'>"
                    + htmlEntity + "</span>&nbsp;&nbsp;";
            setHorizontalAlignment(alignment); // Thiết lập căn lề
        }

        // Giữ lại constructor cũ nếu cần (mặc định Left)
        public HtmlIconRenderer(String htmlEntity) {
            this(htmlEntity, JLabel.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            setBorder(new MatteBorder(0, 0, 1, 0, CARD_BORDER));
            return c;
        }
    }

    private static class ContactCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            // highlight-start
            // *** SỬA LỖI 3: 'panel' might not have been initialized ***
            if (value instanceof ContactInfo) {
                ContactInfo info = (ContactInfo) value;
                JPanel panel = new JPanel(); // <-- Khai báo và khởi tạo bên trong
                panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
                panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

                JLabel phoneLabel = new JLabel("<html>&#x1F4DE; " + info.phone + "</html>");
                JLabel emailLabel = new JLabel("<html>&#x1F4E7; " + info.email + "</html>");
                phoneLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
                emailLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

                panel.add(phoneLabel);
                panel.add(emailLabel);
                panel.setBorder(new EmptyBorder(5, 5, 5, 5));
                return panel; // <-- Trả về bên trong 'if'
            }
            // Trả về mặc định nếu không phải ContactInfo
            return super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            // highlight-end
        }
    }

    private static class MoneyCellRenderer extends DefaultTableCellRenderer {
        public MoneyCellRenderer() {
            super();
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public void setValue(Object value) {
            if (value instanceof Number) {
                setText(MONEY_FORMAT.format(value));
            } else {
                super.setValue(value);
            }
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, CARD_BORDER), new EmptyBorder(0, 0, 0, 10)));
        }
    }

    private static class BooleanCellRenderer extends JCheckBox implements TableCellRenderer {
        public BooleanCellRenderer() {
            super();
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
            setBorder(new MatteBorder(0, 0, 1, 0, CARD_BORDER));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            setSelected((Boolean) value);
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        public HeaderRenderer() {
            super();
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
            setBackground(new Color(248, 249, 250));
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setForeground(COLOR_TEXT_MUTED);
            setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, CARD_BORDER), new EmptyBorder(0, 5, 0, 5)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            String headerText = (value == null) ? "" : value.toString().toUpperCase();
            Component c = super.getTableCellRendererComponent(table, headerText, isSelected, hasFocus, row, col);

            if (col == 0) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }
            if (col == 4 || col == 6) {
                setHorizontalAlignment(SwingConstants.CENTER);
            }
            if (col == 8) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            }

            return c;
        }
    }

    /**
     * LỚP JDIALOG (SỬA LẠI ĐỂ NHẬN 11 THAM SỐ)
     */
    public static class CheckInCustomerDialog extends JDialog {
        private boolean confirmed = false;
        // Fields for user input
        private JTextField txtName, txtCCCD, txtSDT, txtEmail, txtAddress;

        // SỬA: Thêm cccd, diaChi
        public CheckInCustomerDialog(Frame owner, int currentIndex, int totalCount,
                String maPhieu, String phongInfo, String thoiGian,
                String soKhach, String customerName,
                String sdt, String email, String cccd, String diaChi) {

            super(owner, "Xác nhận thông tin khách hàng", true);
            setSize(600, 700);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());
            JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
            mainPanel.setBackground(Color.WHITE);
            mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

            mainPanel.add(createDialogHeader(currentIndex, totalCount, maPhieu), BorderLayout.NORTH);
            mainPanel.add(createDialogInfoBox(maPhieu, phongInfo, thoiGian, soKhach), BorderLayout.CENTER);
            mainPanel.add(createDialogForm(customerName, sdt, email, cccd, diaChi), BorderLayout.SOUTH);

            add(mainPanel, BorderLayout.CENTER);
        }

        private JPanel createDialogHeader(int currentIndex, int totalCount, String maPhieu) {
            JPanel header = new JPanel(new BorderLayout(0, 10));
            header.setOpaque(false);
            JLabel title = new JLabel("Xác nhận thông tin khách hàng");
            title.setFont(new Font("SansSerif", Font.BOLD, 18));
            JLabel subtext = new JLabel(
                    String.format("Khách %d / %d - Mã Đặt phòng: %s", currentIndex, totalCount, maPhieu));
            subtext.setFont(new Font("SansSerif", Font.PLAIN, 12));
            subtext.setForeground(COLOR_TEXT_MUTED);
            JProgressBar progressBar = new JProgressBar(0, totalCount);
            progressBar.setValue(currentIndex);
            progressBar.setPreferredSize(new Dimension(0, 6));
            header.add(title, BorderLayout.NORTH);
            header.add(subtext, BorderLayout.CENTER);
            header.add(progressBar, BorderLayout.SOUTH);
            return header;
        }

        private JPanel createDialogInfoBox(String maPhieu, String phongInfo, String thoiGian, String soKhach) {
            JPanel infoPanel = new JPanel(new BorderLayout(0, 15));
            infoPanel.setOpaque(false);
            Color infoBg = new Color(248, 249, 255);
            JPanel box = new JPanel(new GridLayout(2, 2, 20, 10));
            box.setOpaque(true);
            box.setBackground(infoBg);
            box.setBorder(new CompoundBorder(
                    new LineBorder(new Color(222, 226, 240)),
                    new EmptyBorder(15, 15, 15, 15)));
            box.add(createDialogInfoPair("Mã đặt phòng:", maPhieu));
            box.add(createDialogInfoPair("Phòng:", phongInfo));
            box.add(createDialogInfoPair("Thời gian:", thoiGian));
            box.add(createDialogInfoPair("Số khách:", soKhach + " người"));
            infoPanel.add(box, BorderLayout.NORTH);
            return infoPanel;
        }

        private JPanel createDialogForm(String customerName, String sdt, String email, String cccd, String diaChi) {
            JPanel formWrapper = new JPanel(new BorderLayout(0, 15));
            formWrapper.setOpaque(false);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 5, 8, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.WEST;
            int y = 0;
            gbc.gridx = 0;
            gbc.gridy = y++;
            gbc.gridwidth = 4;
            JLabel info = new JLabel("<html><b>ⓘ</b> Vui lòng kiểm tra và cập nhật thông tin khách hàng</html>");
            info.setForeground(ACCENT_BLUE);
            formPanel.add(info, gbc);
            gbc.gridwidth = 1;

            gbc.gridx = 0;
            gbc.gridy = y++;
            gbc.gridwidth = 4;
            txtName = createTextField(customerName);
            formPanel.add(createDialogFormPairWithField("Họ và tên *", txtName), gbc);

            gbc.gridx = 0;
            gbc.gridy = y++;
            gbc.gridwidth = 4;
            txtCCCD = createTextField(cccd);
            formPanel.add(createDialogFormPairWithField("CMND / CCCD *", txtCCCD), gbc);

            gbc.gridx = 0;
            gbc.gridy = y;
            gbc.gridwidth = 2;
            gbc.weightx = 0.5;
            txtSDT = createTextField(sdt);
            formPanel.add(createDialogFormPairWithField("Số điện thoại *", txtSDT), gbc);

            gbc.gridx = 2;
            gbc.gridy = y++;
            gbc.gridwidth = 2;
            gbc.weightx = 0.5;
            txtEmail = createTextField(email);
            formPanel.add(createDialogFormPairWithField("Email *", txtEmail), gbc);
            gbc.gridwidth = 1;
            gbc.weightx = 0;

            gbc.gridx = 0;
            gbc.gridy = y++;
            gbc.gridwidth = 4;
            txtAddress = createTextField(diaChi);
            formPanel.add(createDialogFormPairWithField("Địa chỉ *", txtAddress), gbc);

            formWrapper.add(formPanel, BorderLayout.CENTER);
            formWrapper.add(createDialogFooter(), BorderLayout.SOUTH);
            return formWrapper;
        }

        private JTextField createTextField(String value) {
            JTextField txt = new JTextField(value);
            txt.setBorder(new CompoundBorder(
                    new LineBorder(CARD_BORDER),
                    new EmptyBorder(8, 8, 8, 8)));
            return txt;
        }

        private JPanel createDialogFormPairWithField(String label, JTextField txtField) {
            JPanel panel = new JPanel(new BorderLayout(0, 3));
            panel.setOpaque(false);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            panel.add(lbl, BorderLayout.NORTH);
            panel.add(txtField, BorderLayout.CENTER);
            return panel;
        }

        private JPanel createDialogFormPair(String label, String value) {
            JPanel panel = new JPanel(new BorderLayout(0, 3));
            panel.setOpaque(false);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            JTextField txt = new JTextField(value);
            txt.setBorder(new CompoundBorder(
                    new LineBorder(CARD_BORDER),
                    new EmptyBorder(8, 8, 8, 8)));
            panel.add(lbl, BorderLayout.NORTH);
            panel.add(txt, BorderLayout.CENTER);
            return panel;
        }

        private JPanel createDialogInfoPair(String label, String value) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setOpaque(false);
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lbl.setForeground(COLOR_TEXT_MUTED);
            JLabel val = new JLabel(value);
            val.setFont(new Font("SansSerif", Font.BOLD, 14));
            panel.add(lbl);
            panel.add(val);
            return panel;
        }

        private JPanel createDialogFooter() {
            JPanel footer = new JPanel(new BorderLayout(10, 0));
            footer.setOpaque(false);
            footer.setBorder(new CompoundBorder(
                    new MatteBorder(1, 0, 0, 0, CARD_BORDER),
                    new EmptyBorder(10, 0, 0, 0)));
            JButton btnBack = new JButton("← Quay lại");
            btnBack.setFont(new Font("SansSerif", Font.PLAIN, 12));
            btnBack.setForeground(Color.BLACK);
            btnBack.setOpaque(false);
            btnBack.setContentAreaFilled(false);
            btnBack.setBorderPainted(false);
            btnBack.setEnabled(false);
            JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            rightButtons.setOpaque(false);
            JButton btnCancel = new JButton("Hủy");
            styleDialogButton(btnCancel, COLOR_WHITE, Color.BLACK);
            btnCancel.addActionListener(e -> dispose());
            JButton btnConfirm = new JButton("Tiếp theo →");
            styleDialogButton(btnConfirm, ACCENT_BLUE, Color.WHITE);
            btnConfirm.addActionListener(e -> {
                confirmed = true;
                dispose();
            });
            rightButtons.add(btnCancel);
            rightButtons.add(btnConfirm);
            footer.add(btnBack, BorderLayout.WEST);
            footer.add(rightButtons, BorderLayout.EAST);
            return footer;
        }

        private void styleDialogButton(JButton btn, Color bg, Color fg) {
            btn.setBackground(bg);
            btn.setForeground(fg);
            btn.setFont(new Font("SansSerif", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorder(new CompoundBorder(
                    new LineBorder(bg == COLOR_WHITE ? CARD_BORDER : bg.darker()),
                    new EmptyBorder(8, 15, 8, 15)));
        }

        public boolean isConfirmed() {
            return confirmed;
        }

        public String getCustomerName() {
            return txtName.getText();
        }

        public String getCCCD() {
            return txtCCCD.getText();
        }

        public String getPhone() {
            return txtSDT.getText();
        }

        public String getEmail() {
            return txtEmail.getText();
        }

        public String getAddress() {
            return txtAddress.getText();
        }
    }

    private JLabel lblMaPhieu;
    private JLabel lblPhong;
    private JLabel lblTenKhach;

    public void loadCheckInToday(List<String> maPhieuList) {

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String inSql = maPhieuList.stream()
                .map(x -> "?")
                .collect(Collectors.joining(","));

        String sql = """
                SELECT pdp.maPhieu,
                pdp.maKH,
                kh.hoTen,
                kh.sdt,
                kh.email,
                kh.cccd,
                kh.diaChi,
                p.maPhong,
                lp.tenLoaiPhong,
                pdp.ngayNhanPhong,
                pdp.ngayTraPhong,
                p.giaTienMotDem,
                p.soChua,
                CASE
                    WHEN DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong) <= 0
                    THEN 1
                    ELSE DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong)
                END AS soDem
                FROM PhieuDatPhong pdp
                JOIN KhachHang kh ON pdp.maKH = kh.maKH
                JOIN Phong p ON pdp.maPhong = p.maPhong
                JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong
                WHERE pdp.maPhieu IN (%s)
                """.formatted(inSql);

        try (var con = ConnectDB.getConnection();
                var ps = con.prepareStatement(sql)) {

            for (int i = 0; i < maPhieuList.size(); i++) {
                ps.setString(i + 1, maPhieuList.get(i));
            }

            var rs = ps.executeQuery();

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("ngayNhanPhong");
                String ngayNhan = ts != null ? ts.toLocalDateTime().format(dtf) : "";

                int soDem = Math.max(rs.getInt("soDem"), 1);
                long tamTinh = (long) rs.getInt("giaTienMotDem") * soDem;

                model.addRow(new Object[] {
                        false, // 0 checkbox
                        rs.getString("maPhieu"), // 1
                        rs.getString("hoTen"), // 2
                        rs.getString("maPhong"), // 3
                        rs.getString("tenLoaiPhong"), // 4
                        ngayNhan, // 5
                        rs.getInt("soChua"), // 6
                        rs.getString("sdt") + "\n" + rs.getString("email"), // 7
                        String.format("%,d đ", tamTinh), // 8
                        rs.getTimestamp("ngayTraPhong"), // 9 (ẨN)
                        rs.getString("maKH") // 10 (ẨN)
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi load check-in: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isCheckOutMode = true;

    private void switchToCheckOutUI() {

        isCheckOutMode = true;

        // Toggle button
        btnToggleCheckIn.setSelected(false);
        btnToggleCheckOut.setSelected(true);

        styleToggleButton(btnToggleCheckIn, false);
        styleToggleButton(btnToggleCheckOut, true);

        // Title
        titleLabel.setText("Check Out");

        // Cột ngày
        setNgayColumnHeader("Ngày trả");

        // Nút hành động chính
        btnMainAction.setText("Check Out (0)");
        btnMainAction.setEnabled(false);
        updateMainActionButtonColor(false); // false = CheckOut
    }

    public void loadCheckOutToday(List<String> maPhieuList) {

        // 1️⃣ Chuyển UI sang CHECK OUT
        switchToCheckOutUI();
        // 2️⃣ ÉP CONTROLLER SANG CHECK OUT ❗
        controller.forceCheckOutMode();

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // 2️⃣ Tạo IN (?, ?, ?)
        String inSql = maPhieuList.stream()
                .map(x -> "?")
                .collect(Collectors.joining(","));

        // 3️⃣ SQL: chỉ lấy khách CHECK-OUT HÔM NAY
        String sql = """
                SELECT pdp.maPhieu,
                       kh.hoTen,
                       p.maPhong,
                       lp.tenLoaiPhong,
                       pdp.ngayTraPhong,
                       p.soChua,
                       kh.sdt,
                       kh.email,
                       p.giaTienMotDem,
                       CASE
                           WHEN DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong) <= 0
                           THEN 1
                           ELSE DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong)
                       END AS soDem
                FROM PhieuDatPhong pdp
                JOIN KhachHang kh ON pdp.maKH = kh.maKH
                JOIN Phong p ON pdp.maPhong = p.maPhong
                JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong
                WHERE pdp.maPhieu IN (%s)
                """.formatted(inSql);

        try (var con = ConnectDB.getConnection();
                var ps = con.prepareStatement(sql)) {

            // 4️⃣ Gán tham số IN
            for (int i = 0; i < maPhieuList.size(); i++) {
                ps.setString(i + 1, maPhieuList.get(i));
            }

            var rs = ps.executeQuery();

            while (rs.next()) {

                Timestamp tsTra = rs.getTimestamp("ngayTraPhong");
                String ngayTra = tsTra != null
                        ? tsTra.toLocalDateTime().format(dtf)
                        : "";

                int soDem = Math.max(rs.getInt("soDem"), 1);
                long tongTien = (long) rs.getInt("giaTienMotDem") * soDem;

                model.addRow(new Object[] {
                        false, // checkbox
                        rs.getString("maPhieu"),
                        rs.getString("hoTen"),
                        rs.getString("maPhong"),
                        rs.getString("tenLoaiPhong"),
                        ngayTra, // 👉 NGÀY TRẢ
                        rs.getInt("soChua"),
                        rs.getString("sdt") + "\n" + rs.getString("email"),
                        String.format("%,d đ", tongTien)
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi load check-out hôm nay: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

}
