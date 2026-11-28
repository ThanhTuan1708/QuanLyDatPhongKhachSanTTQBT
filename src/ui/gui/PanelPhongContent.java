package ui.gui;

import dao.*;
import entity.*;
import event.*;
import entity.Phong;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import static ui.gui.UITheme.*;

// =================================================================================
// PANEL NỘI DUNG 4: QUẢN LÝ PHÒNG (ĐÃ THÊM TÍNH NĂNG MỚI)
// =================================================================================
public class PanelPhongContent extends JPanel {
    private EventPhong controller;
    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> typeFilter;
    private JPanel listPanel; // Panel chứa các thẻ phòng
    private JButton btnAdd;
    private JPanel schemaContentPanel;

    // highlight-start
    private EventDatPhong datPhongController; // <-- Thêm biến này

    // *** SỬA: Cập nhật constructor ***
    public PanelPhongContent() {
        this.datPhongController = datPhongController; // <-- Lưu lại
        // highlight-end
        setLayout(new BorderLayout());
        setBackground(UITheme.MAIN_BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // highlight-start
        // *** SỬA: Truyền datPhongController vào EventPhong ***
        this.controller = new EventPhong(this, datPhongController);
        // highlight-end

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        controller.loadPhongData();
        controller.initListeners();
    }

    public JButton getBtnAdd() {
        return btnAdd;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JComboBox<String> getStatusFilter() {
        return statusFilter;
    }

    public JComboBox<String> getTypeFilter() {
        return typeFilter;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        JLabel title = new JLabel("Quản lý Phòng");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel createMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        content.add(createSearchFilterBar(), BorderLayout.NORTH);
        content.add(createRoomListPanel(), BorderLayout.CENTER);
        content.add(createRoomSchemaPanelWrapper(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel createSearchFilterBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        searchField = new JTextField("");
        String placeholder = " Tìm kiếm phòng...";
        Color placeholderColor = Color.GRAY;
        Color defaultColor = UIManager.getColor("TextField.foreground");
        searchField.setText(placeholder);
        searchField.setForeground(placeholderColor);
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(placeholder)) {
                    searchField.setText("");
                    searchField.setForeground(defaultColor);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText(placeholder);
                    searchField.setForeground(placeholderColor);
                }
            }
        });
        searchField.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(5, 8, 5, 8)));
        bar.add(searchField, BorderLayout.CENTER);
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);
        statusFilter = new JComboBox<>(new String[] { "Tất cả trạng thái" });
        typeFilter = new JComboBox<>(new String[] { "Tất cả loại" });
        filterPanel.add(statusFilter);
        filterPanel.add(typeFilter);
        bar.add(filterPanel, BorderLayout.EAST);
        bar.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
        return bar;
    }

    private JScrollPane createRoomListPanel() {
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.MAIN_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.setPreferredSize(new Dimension(0, 450));
        return scrollPane;
    }

    private JPanel createDetailRoomCard(Phong p) {
        String num = p.getMaPhong();
        String type = p.getLoaiPhong().getTenLoaiPhong();
        String moTa = p.getMoTa() != null && !p.getMoTa().isEmpty() ? p.getMoTa() : "Không có mô tả";
        String specs = moTa + " • " + p.getSoChua() + " người";
        String price = String.format("%,.0f ₫", p.getGiaTienMotDem());
        String status = p.getTrangThaiPhong().getTenTrangThai();

        // SỬA: Dùng GridBagLayout thay vì GridLayout để chia tỷ lệ cột linh hoạt
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.COLOR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(10, 10, 10, 10))); // Giảm padding viền 1 chút

        // Thiết lập kích thước: Chiều ngang tự co giãn, chiều cao cố định
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setMinimumSize(new Dimension(0, 80));
        card.setPreferredSize(new Dimension(0, 80));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; // Giãn full ô
        gbc.insets = new Insets(0, 5, 0, 5); // Khoảng cách giữa các cột

        // --- Cột 1: Số phòng (Chiếm 15%) ---
        JPanel col1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        col1.setOpaque(false);
        JLabel icon = new JLabel();
        icon.setPreferredSize(new Dimension(32, 32));
        icon.setOpaque(true);
        icon.setBackground(new Color(175, 170, 255));

        JPanel numPanel = new JPanel();
        numPanel.setLayout(new BoxLayout(numPanel, BoxLayout.Y_AXIS));
        numPanel.setOpaque(false);
        JLabel numLabel = new JLabel(num);
        numLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel floorLabel = new JLabel(type);
        floorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        floorLabel.setForeground(UITheme.COLOR_TEXT_MUTED);
        numPanel.add(numLabel);
        numPanel.add(floorLabel);

        col1.add(icon);
        col1.add(numPanel);

        gbc.gridx = 0;
        gbc.weightx = 0.15; // Trọng số 15%
        card.add(col1, gbc);

        // --- Cột 2: Mô tả & Số người (Chiếm 45% - Rộng nhất) ---
        JPanel col2 = new JPanel();
        col2.setLayout(new BoxLayout(col2, BoxLayout.Y_AXIS));
        col2.setOpaque(false);
        JLabel typeLabel = new JLabel(specs);
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Giảm font xíu nếu tên dài
        col2.add(typeLabel);

        gbc.gridx = 1;
        gbc.weightx = 0.45; // Trọng số 45% (Ưu tiên giãn phần này)
        card.add(col2, gbc);

        // --- Cột 3: Giá tiền (Chiếm 15%) ---
        JPanel col3 = new JPanel();
        col3.setLayout(new BoxLayout(col3, BoxLayout.Y_AXIS));
        col3.setOpaque(false);
        JLabel priceLabel = new JLabel(price);
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel perNight = new JLabel("/ đêm");
        perNight.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        perNight.setForeground(UITheme.COLOR_TEXT_MUTED);
        col3.add(priceLabel);
        col3.add(perNight);

        gbc.gridx = 2;
        gbc.weightx = 0.15;
        card.add(col3, gbc);

        // --- Cột 4: Trạng thái (Chiếm 15%) ---
        JPanel col4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        col4.setOpaque(false);
        JLabel statusLabel = new JLabel(status, SwingConstants.CENTER);
        StatusColors colors = getStatusColors(status);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(colors.bg);
        statusLabel.setForeground(colors.fg);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        // statusLabel.setPreferredSize(new Dimension(80, 25)); // Bỏ cố định size để tự co giãn
        col4.add(statusLabel);

        gbc.gridx = 3;
        gbc.weightx = 0.15;
        card.add(col4, gbc);

        // --- Cột 5: Hành động (Chiếm 10% hoặc vừa đủ nội dung) ---
        JPanel col5 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0)); // FlowLayout Right
        col5.setOpaque(false);

        JButton edit = new JButton("✎");
        JButton delete = new JButton("🗑");
        edit.setForeground(Color.BLUE);
        delete.setForeground(Color.RED);

        styleSmallButton(edit);
        styleSmallButton(delete);

        edit.addActionListener(e -> controller.handleShowEditForm(p));
        delete.addActionListener(e -> controller.handleDeletePhong(p));

        col5.add(edit);
        col5.add(delete);

        gbc.gridx = 4;
        gbc.weightx = 0.0; // Không giãn cột này, chỉ lấy kích thước vừa đủ nút
        gbc.fill = GridBagConstraints.VERTICAL; // Chỉ giãn chiều dọc
        card.add(col5, gbc);

        return card;
    }

    // --- THÊM CLASS NÀY VÀO ĐỂ FIX LỖI ---
    private static class StatusColors {
        Color bg;
        Color fg;

        StatusColors(Color bg, Color fg) {
            this.bg = bg;
            this.fg = fg;
        }
    }

    // Logic lấy màu trạng thái
    private StatusColors getStatusColors(String status) {
        switch (status) {
            case "Sẵn sàng":
                return new StatusColors(UITheme.STATUS_GREEN_BG, UITheme.STATUS_GREEN_FG);
            case "Đã thuê":
                return new StatusColors(UITheme.STATUS_RED_BG, UITheme.STATUS_RED_FG);
            case "Bảo trì":
                return new StatusColors(UITheme.STATUS_ORANGE_BG, UITheme.STATUS_ORANGE_FG);
            case "Đang dọn":
                return new StatusColors(UITheme.STATUS_YELLOW_BG, UITheme.STATUS_YELLOW_FG);
            default:
                return new StatusColors(new Color(240, 240, 240), UITheme.COLOR_TEXT_MUTED);
        }
    }

    // Helper làm đẹp nút nhỏ gọn
    private void styleSmallButton(JButton b) {
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        if (b.getBackground() == null || b.getBackground() instanceof javax.swing.plaf.UIResource) {
            b.setContentAreaFilled(false);
        } else {
            b.setContentAreaFilled(true); // Nếu có màu nền (nút Sẵn sàng) thì tô màu
        }
        b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14)); // Icon to hơn chút
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(2, 5, 2, 5)); // Padding nhỏ gọn
        b.setPreferredSize(new Dimension(35, 30)); // Kích thước cố định nhỏ
    }

    private JPanel createRoomSchemaPanelWrapper() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 15));
        wrapper.setOpaque(false);
        wrapper.add(createRoomSchemaPanelHeader(), BorderLayout.NORTH);
        wrapper.add(createRoomSchemaPanel(), BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createRoomSchemaPanelHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(10, 0, 0, 0));
        JLabel title = new JLabel("Sơ đồ phòng");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);
        btnAdd = new JButton("+ Thêm phòng");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(UITheme.ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(new EmptyBorder(8, 15, 8, 15));
        header.add(btnAdd, BorderLayout.EAST);
        return header;
    }

    private JScrollPane createRoomSchemaPanel() {
        schemaContentPanel = new JPanel();
        // Xếp theo chiều dọc (Tầng 1 ở trên, Tầng 2 ở dưới...)
        schemaContentPanel.setLayout(new BoxLayout(schemaContentPanel, BoxLayout.Y_AXIS));
        schemaContentPanel.setOpaque(false);
        schemaContentPanel.setBorder(new EmptyBorder(0, 0, 0, 0));

        JScrollPane scroll = new JScrollPane(schemaContentPanel);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(UITheme.MAIN_BG);
        scroll.setBorder(null);

        scroll.getVerticalScrollBar().setUnitIncrement(25);

        // Tăng chiều cao để nhìn thấy nhiều tầng hơn
        scroll.setPreferredSize(new Dimension(Integer.MAX_VALUE, 250));
        return scroll;
    }

    public void populateRoomSchema(List<Phong> allRooms) {
        schemaContentPanel.removeAll();

        if (allRooms != null && !allRooms.isEmpty()) {
            Map<Integer, List<Phong>> roomsByFloor = new TreeMap<>();

            for (Phong p : allRooms) {
                int floorNum = 1;
                try {
                    String digits = p.getMaPhong().replaceAll("[^0-9]", "");
                    if (!digits.isEmpty()) {
                        int roomNum = Integer.parseInt(digits);
                        floorNum = roomNum / 100;
                        if (floorNum == 0) floorNum = 1;
                    }
                } catch (Exception e) {
                    floorNum = 999;
                }
                roomsByFloor.computeIfAbsent(floorNum, k -> new ArrayList<>()).add(p);
            }

            for (Map.Entry<Integer, List<Phong>> entry : roomsByFloor.entrySet()) {
                int tang = entry.getKey();
                List<Phong> dsPhongTang = entry.getValue();

                JPanel floorPanel = new JPanel(new BorderLayout(0, 10));
                floorPanel.setOpaque(false);
                floorPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

                String tenTang = (tang == 999) ? "KHU VỰC KHÁC" : "TẦNG " + tang;
                JLabel lblTang = new JLabel(tenTang);
                lblTang.setFont(new Font("Segoe UI", Font.BOLD, 16));
                lblTang.setForeground(new Color(0, 102, 204));
                lblTang.setBorder(new EmptyBorder(0, 5, 5, 0));

                JPanel roomsGrid = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
                roomsGrid.setOpaque(false);

                for (Phong p : dsPhongTang) {
                    // Xác định màu sắc dựa trên trạng thái
                    String tt = p.getTrangThaiPhong().getTenTrangThai();
                    Color bg;
                    if (tt.equals("Sẵn sàng")) {
                        bg = new Color(215, 250, 220); // <--- MÀU XANH TƯƠI (Fresh Green)
                    } else if (tt.equals("Đã thuê") || tt.equals("Đã đặt")) {
                        bg = UITheme.STATUS_RED_BG.darker();
                    } else if (tt.equals("Bảo trì")) {
                        bg = UITheme.STATUS_ORANGE_BG.darker();
                    } else if (tt.equals("Đang dọn")) {
                        bg = UITheme.STATUS_YELLOW_BG.darker();
                    } else {
                        bg = Color.GRAY;
                    }

                    // --- GỌI HÀM TẠO THẺ MỚI (Truyền đối tượng p) ---
                    roomsGrid.add(createSchemaCard(p, bg));
                }

                floorPanel.add(lblTang, BorderLayout.NORTH);
                floorPanel.add(roomsGrid, BorderLayout.CENTER);

                schemaContentPanel.add(floorPanel);
                schemaContentPanel.add(new JSeparator());
            }
        } else {
            schemaContentPanel.add(new JLabel("Chưa có dữ liệu phòng."));
        }

        schemaContentPanel.revalidate();
        schemaContentPanel.repaint();
    }

    // Sửa tham số đầu vào: Nhận Phong p thay vì String lẻ tẻ
    private JPanel createSchemaCard(Phong p, Color color) {
        // Lấy thông tin từ đối tượng Phong
        String num = p.getMaPhong();
        String type = p.getLoaiPhong().getTenLoaiPhong();
        String capacity = String.valueOf(p.getSoChua());
        String price = String.format("%.1fM", p.getGiaTienMotDem() / 1000000.0);

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(150, 100));
        card.setBackground(color);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER, 1),
                new EmptyBorder(10, 10, 10, 10)));

        // --- THÊM: Biến thẻ thành nút bấm ---
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Nhấn để cập nhật trạng thái phòng " + num);

        // GẮN SỰ KIỆN CLICK -> Gọi hàm xử lý
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleSchemaCardClick(p); // Gọi hàm xử lý đổi trạng thái
            }

            // Hiệu ứng hover viền cho đẹp
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                        new LineBorder(Color.BLUE, 2), // Viền xanh khi di chuột vào
                        new EmptyBorder(9, 9, 9, 9)));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(new CompoundBorder(
                        new LineBorder(UITheme.CARD_BORDER, 1),
                        new EmptyBorder(10, 10, 10, 10)));
            }
        });

        // Header: Số phòng + Chấm tròn
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel numLabel = new JLabel(num);
        numLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        numLabel.setForeground(Color.BLACK);

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("SansSerif", Font.BOLD, 18));
        String status = p.getTrangThaiPhong().getTenTrangThai();
        if (status.equals("Sẵn sàng")) {
            dot.setForeground(new Color(0, 180, 60)); // Xanh lá đậm (Nổi trên nền nhạt)
        }
        // --------------------------

        else if (status.equals("Đã thuê") || status.equals("Đã đặt")) {
            dot.setForeground(Color.RED);
        } else if (status.equals("Đang dọn")) {
            dot.setForeground(new Color(220, 180, 0));
        } else if (status.equals("Bảo trì")) {
            dot.setForeground(new Color(200, 100, 0));
        } else {
            dot.setForeground(Color.GRAY);
        }

        header.add(numLabel, BorderLayout.WEST);
        header.add(dot, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        // Body: Loại phòng
        JLabel typeLabel = new JLabel(type);
        typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        typeLabel.setForeground(Color.DARK_GRAY);
        card.add(typeLabel, BorderLayout.CENTER);

        // Footer: Số người + Giá
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel capLabel = new JLabel("<html><span style='font-size:10px;'>👤</span> " + capacity + "</html>");
        capLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel priceLabel = new JLabel(price);
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        priceLabel.setForeground(new Color(60, 60, 60));

        footer.add(capLabel, BorderLayout.WEST);
        footer.add(priceLabel, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    private void handleSchemaCardClick(Phong p) {
        String currentStatus = p.getTrangThaiPhong().getTenTrangThai();

        // 1. Chặn sửa nếu phòng đang có khách
        if (currentStatus.equals("Đã thuê") || currentStatus.equals("Đã đặt")) {
            JOptionPane.showMessageDialog(this,
                    "Phòng " + p.getMaPhong() + " đang có khách/đặt trước.\nKhông thể đổi trạng thái thủ công.",
                    "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Danh sách trạng thái có thể chọn
        String[] options = {"Sẵn sàng", "Đang dọn", "Bảo trì"};

        // 3. Hiển thị hộp thoại chọn
        String newStatus = (String) JOptionPane.showInputDialog(
                this,
                "Cập nhật trạng thái cho phòng " + p.getMaPhong() + ":",
                "Cập nhật nhanh",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                currentStatus // Chọn sẵn trạng thái hiện tại
        );

        // 4. Nếu người dùng chọn và khác trạng thái cũ -> Gọi Controller
        if (newStatus != null && !newStatus.equals(currentStatus)) {
            if (controller != null) {
                controller.handleUpdateRoomStatus(p, newStatus);
            }
        }
    }

    // 4. Helper: Tạo thẻ nhỏ cho sơ đồ (Dựa trên dữ liệu thật)
    private JPanel createDynamicSchemaCard(Phong p) {
        // Lấy màu dựa trên trạng thái
        String status = p.getTrangThaiPhong().getTenTrangThai();
        StatusColors colors = getStatusColors(status);
        Color headerColor;

        if(status.equals("Sẵn sàng")) {
            headerColor = new Color(185, 245, 200); // Xanh rêu
        } else if(status.equals("Đã thuê")) {
            headerColor = new Color(180, 140, 140); // Đỏ nhạt
        } else if(status.equals("Bảo trì")) {
            headerColor = new Color(180, 170, 140); // Cam đất
        } else if(status.equals("Đang dọn")) {
            // SỬA: Thay màu Xám cũ (160,160,160) thành MÀU VÀNG
            headerColor = new Color(240, 200, 80);  // Vàng Gold rõ nét
        } else {
            headerColor = Color.GRAY;
        }

        String priceStr = String.format("%.1fM", p.getGiaTienMotDem() / 1000000.0); // 1.2M

        JPanel card = new JPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(140, 90)); // Kích thước cố định cho đẹp
        card.setBackground(headerColor);
        card.setBorder(new LineBorder(new Color(0,0,0,20), 1)); // Viền mờ

        // Phần trên: Số phòng + Chấm tròn trạng thái
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(8, 10, 0, 10));

        JLabel numLabel = new JLabel(p.getMaPhong());
        numLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        numLabel.setForeground(new Color(40,40,40));

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("SansSerif", Font.BOLD, 14));
        // Chấm xanh lá nếu sẵn sàng, đỏ nếu bận
        dot.setForeground(status.equals("Sẵn sàng") ? new Color(0, 180, 0) : new Color(200, 50, 50));

        header.add(numLabel, BorderLayout.WEST);
        header.add(dot, BorderLayout.EAST);

        // Phần giữa: Loại phòng
        JLabel typeLabel = new JLabel(p.getLoaiPhong().getTenLoaiPhong());
        typeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        typeLabel.setForeground(new Color(60,60,60));
        typeLabel.setBorder(new EmptyBorder(2, 10, 0, 0));

        // Phần dưới: Số người + Giá
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 10, 8, 10));

        JLabel capLabel = new JLabel("<html>👤 " + p.getSoChua() + "</html>");
        capLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        capLabel.setForeground(new Color(40,40,40));

        JLabel priceLabel = new JLabel(priceStr);
        priceLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        priceLabel.setForeground(new Color(40,40,40));

        footer.add(capLabel, BorderLayout.WEST);
        footer.add(priceLabel, BorderLayout.EAST);

        card.add(header, BorderLayout.NORTH);
        card.add(typeLabel, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);

        return card;
    }

    public void populatePhongList(List<Phong> dsPhong) {
        listPanel.removeAll();
        if (dsPhong == null || dsPhong.isEmpty()) {
            listPanel.add(new JLabel("Không tìm thấy phòng nào."));
        } else {
            for (Phong p : dsPhong) {
                JPanel card = createDetailRoomCard(p);
                listPanel.add(card);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();

        populateRoomSchema(dsPhong);
    }
}
