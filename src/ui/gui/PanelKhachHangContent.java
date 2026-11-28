package ui.gui;

import dao.*;
import entity.*;
import event.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import static ui.gui.UITheme.*;

public class PanelKhachHangContent extends JPanel {
    private List<entity.KhachHang> customers; // Danh sách gốc
    private List<entity.KhachHang> filteredCustomers; // Sau khi lọc / tìm kiếm
    private JPanel listPanel;
    private JTextField searchField;
    private JComboBox<String> cbTier;
    private KhachHang_DAO dao;
    private JPanel summaryPanel;
    private JLabel lblTongKH, lblTieuDung, lblDanhGia;
    private JLabel lblStandard, lblPlatinum, lblGold, lblSilver, lblBronze;
    private EventKhachHang controller;

    public PanelKhachHangContent() {
        dao = new KhachHang_DAO();

        // highlight-start
        // *** SỬA LỖI: BỌC LẠI BẰNG TRY-CATCH ***
        try {
            customers = dao.getAllKhachHang(); // <-- Dòng 1828
        } catch (SQLException e) {
            e.printStackTrace();
            // Hiển thị lỗi cho người dùng
            JOptionPane.showMessageDialog(this,
                    "Lỗi nghiêm trọng: Không thể tải danh sách khách hàng.\n" + e.getMessage(), "Lỗi CSDL",
                    JOptionPane.ERROR_MESSAGE);
            customers = new ArrayList<>(); // Khởi tạo danh sách rỗng để tránh lỗi NullPointer sau này
        }
        // *** KẾT THÚC SỬA LỖI ***

        filteredCustomers = new ArrayList<>(customers);
        controller = new EventKhachHang(this, dao); // khởi tạo controller
        setLayout(new BorderLayout());
        setBackground(UITheme.MAIN_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        refreshCustomerList();
        refreshStats();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Quản lý Khách hàng");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel createMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);

        content.add(createCustomerListPanel(), BorderLayout.CENTER);
        content.add(createSummarySection(), BorderLayout.SOUTH);

        return content;
    }

    // ===== DANH SÁCH KHÁCH HÀNG =====
    private JPanel createCustomerListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        panel.add(createSearchFilterPanel(), BorderLayout.NORTH);

        // listPanel được khởi tạo trong createCustomerScrollPanel
        JScrollPane scrollPane = createCustomerScrollPanel();
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // tìm kiếm
    private JPanel createSearchFilterPanel() {
        // Note: Thanh tìm kiếm và ComboBox Lọc
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        // Không khai báo lại biến cục bộ
        searchField = new JTextField(""); // <-- dùng biến instance

        String placeholder = " Tìm kiếm theo mã NV, họ tên, số điện thoại, email, CCCD...";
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

        // Sự kiện gõ chữ để lọc tự động
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilters();
            }
        });

        searchField.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER),
                new EmptyBorder(6, 8, 6, 8)));

        searchPanel.add(searchField, BorderLayout.CENTER);
        return searchPanel;
    }

    private void applyFilters() {
        String tempKeyword = searchField.getText().trim().toLowerCase();
        String placeholder = "Tìm kiếm theo mã nv, họ tên, số điện thoại, email, cccd...";
        final String keyword = tempKeyword.equals(placeholder.toLowerCase()) ? "" : tempKeyword;

        // ✔ FIX NPE: cbTier có thể đang null
        final String type = (cbTier != null)
                ? cbTier.getSelectedItem().toString()
                : "Tất cả";

        filteredCustomers = customers.stream()
                .filter(e -> {
                    boolean matchType = "Tất cả".equals(type)
                            || Objects.equals(e.getHangThanhVien(), type);

                    boolean matchKeyword = keyword.isEmpty()
                            || (e.getMaKH() != null && e.getMaKH().toLowerCase().contains(keyword))
                            || (e.getTenKH() != null && e.getTenKH().toLowerCase().contains(keyword))
                            || (e.getSoDT() != null && e.getSoDT().contains(keyword))
                            || (e.getEmail() != null && e.getEmail().toLowerCase().contains(keyword))
                            || (e.getCCCD() != null && e.getCCCD().contains(keyword));

                    return matchType && matchKeyword;
                })
                .collect(Collectors.toList());

        refreshCustomerList();
    }

    private JScrollPane createCustomerScrollPanel() {
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.MAIN_BG);
        scrollPane.setPreferredSize(new Dimension(0, 350));
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);

        return scrollPane;
    }

    private void refreshCustomerList() {
        // Xóa tất cả card cũ
        listPanel.removeAll();

        // Thêm card cho từng khách hàng trong danh sách đã lọc
        for (KhachHang kh : filteredCustomers) {
            listPanel.add(createCustomerCard(kh));
            listPanel.add(Box.createVerticalStrut(8)); // khoảng cách giữa các card
        }

        // Refresh UI
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createCustomerCard(KhachHang kh) {
        String name = (kh.getTenKH() != null) ? kh.getTenKH() : "N/A";
        String phone = (kh.getSoDT() != null) ? kh.getSoDT() : "N/A";
        String email = (kh.getEmail() != null) ? kh.getEmail() : "N/A";
        String cccd = (kh.getCCCD() != null) ? kh.getCCCD() : "N/A";
        int stayCount = kh.getSoLanLuuTru();
        String lastStay = (kh.getNgayLuuTruGanNhat() != null) ? kh.getNgayLuuTruGanNhat().toString()
                : "Chưa lưu trú";
        String totalSpend = formatCurrency(kh.getTongChiTieu());
        String tier = (kh.getHangThanhVien() != null) ? kh.getHangThanhVien() : "Standard"; // (Không cần nữa)
        double rating = kh.getDanhGiaTrungBinh();

        // Tạo card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
        card.setBackground(UITheme.COLOR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(10, 15, 10, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // --- Avatar ---
        JPanel avatarPanel = new JPanel(new GridBagLayout());
        avatarPanel.setOpaque(false);
        avatarPanel.setPreferredSize(new Dimension(60, 60));
        JLabel avatar = new JLabel(getInitials(name), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int diameter = Math.min(getWidth(), getHeight());
                g2.setColor(new Color(108, 99, 255));
                g2.fillOval(0, 0, diameter, diameter);
                FontMetrics fm = g2.getFontMetrics(getFont());
                int x = (diameter - fm.stringWidth(getText())) / 2;
                int y = (diameter + fm.getAscent()) / 2 - 2;
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        avatar.setFont(new Font("SansSerif", Font.BOLD, 14));
        avatar.setPreferredSize(new Dimension(45, 45));
        avatarPanel.add(avatar);
        card.add(avatarPanel);

        // --- Info ---
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel phoneLabel = new JLabel(phone);
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        phoneLabel.setForeground(UITheme.COLOR_TEXT_MUTED);
        infoPanel.add(nameLabel);
        infoPanel.add(phoneLabel);
        infoPanel.setPreferredSize(new Dimension(180, 40));
        card.add(infoPanel);

        // --- Các thông tin khác ---
        card.add(createVerticalInfoPanel(email, cccd, 160));
        card.add(createVerticalInfoPanel(stayCount + " lần lưu trú", "Lần cuối: " + lastStay, 130));
        JLabel ratingLabel = new JLabel(
                "<html><span style='color:#FFD700;font-size:13px;'>★</span> " + String.format("%.1f/5", rating)
                        + "</html>");
        card.add(createVerticalInfoPanel(totalSpend, ratingLabel, 120));

        JLabel vipLabel = new JLabel(tier, SwingConstants.CENTER);
        vipLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        vipLabel.setForeground(Color.WHITE);
        vipLabel.setOpaque(true);
        vipLabel.setBackground(getTierColor(tier)); // liên quan màu theo hạng
        vipLabel.setBorder(new EmptyBorder(4, 10, 4, 10));
        vipLabel.setPreferredSize(new Dimension(80, 25));

        JPanel vipPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        vipPanel.setOpaque(false);
        vipPanel.add(vipLabel);

        card.add(vipPanel);

        // Thêm một khoảng trống thay thế để giữ layout
        card.add(Box.createHorizontalStrut(80));
        // highlight-end

        // --- Nút chức năng ---
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        right.setOpaque(false);
        JButton edit = new JButton("✎");
        JButton delete = new JButton("🗑");
        edit.setForeground(Color.blue);
        delete.setForeground(Color.red);
        for (JButton b : new JButton[] { edit, delete }) {
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setContentAreaFilled(false);
            b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 10));
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        // === Gọi 2 nút xoá sửa (ĐÃ THÊM TRY-CATCH) ===
        edit.addActionListener(ae -> {
            try {
                controller.handleEditKhachHang(kh);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi CSDL khi mở form sửa: " + e.getMessage(), "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        delete.addActionListener(ae -> {
            try {
                controller.handleDeleteKhachHang(kh);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi CSDL khi xóa: " + e.getMessage(), "Lỗi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        right.add(edit);
        right.add(delete);
        card.add(right);

        return card;
    }

    private String formatCurrency(double money) {
        NumberFormat formatter = NumberFormat.getInstance(new Locale("vi", "VN"));
        return formatter.format(money) + " đ";
    }

    private JPanel createVerticalInfoPanel(Object top, Object bottom, int width) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(width, 40));

        if (top instanceof String) {
            p.add(new JLabel((String) top));
        } else if (top instanceof JLabel) {
            p.add((JLabel) top);
        }
        if (bottom instanceof String) {
            p.add(new JLabel((String) bottom));
        } else if (bottom instanceof JLabel) {
            p.add((JLabel) bottom);
        }
        return p;
    }

    // Logic lấy màu cho hạng thành viên
    // Lấy màu theo hạng VIP, an toàn với null
    private Color getTierColor(String tier) {
        if (tier == null)
            return Color.GRAY;
        switch (tier) {
            case "Platinum":
                return new Color(162, 126, 251);
            case "Gold":
                return new Color(237, 207, 79, 239);
            case "Silver":
                return new Color(177, 170, 170);
            case "Bronze":
                return new Color(255, 191, 110);
            case "Standard":
                return new Color(99, 132, 244);
            default:
                return Color.GRAY;
        }
    }

    // Lấy chữ cái đầu làm avatar
    private String getInitials(String name) {
        String[] parts = name.split(" ");
        String initials = "";
        for (String p : parts) {
            if (!p.isEmpty())
                initials += p.charAt(0);
        }
        return initials.length() > 2 ? initials.substring(initials.length() - 2) : initials;
    }

    // ===== PHẦN THÊM KHÁCH HÀNG + TỔNG KẾT =====
    private JPanel createSummarySection() {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);

        // Tiêu đề + nút thêm
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Thêm khách hàng mới");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);

        JButton btnAdd = new JButton("+ Thêm khách hàng");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(UITheme.ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(new EmptyBorder(8, 15, 8, 15));
        header.add(btnAdd, BorderLayout.EAST);

        // === Sự kiện: Thêm nhân viên ===
        btnAdd.addActionListener(e -> {
            try {
                controller.handleAddKhachHang();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        container.add(header, BorderLayout.NORTH);

        // Thẻ thống kê có cuộn
        summaryPanel = createSummaryPanel(); // lưu tham chiếu
        JScrollPane scrollSummary = new JScrollPane(summaryPanel);
        scrollSummary.setBorder(null);
        scrollSummary.setPreferredSize(new Dimension(0, 200));
        scrollSummary.getViewport().setBackground(UITheme.MAIN_BG);
        scrollSummary.getVerticalScrollBar().setUnitIncrement(15);
        container.add(scrollSummary, BorderLayout.CENTER);

        return container;
    }

    private JPanel createSummaryPanel() {
        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new GridLayout(2, 3, 15, 15)); // 2 dòng: tổng quan + hạng

        // ====== DÒNG 1: TỔNG QUAN ======
        lblTongKH = new JLabel("0", SwingConstants.CENTER);
        lblTieuDung = new JLabel("0 đ", SwingConstants.CENTER);
        lblDanhGia = new JLabel("0", SwingConstants.CENTER);

        summary.add(createSummaryCard(lblTongKH, "Khách hàng", UITheme.ACCENT_BLUE));
        summary.add(createSummaryCard(lblTieuDung, "Tổng chi tiêu", new Color(60, 179, 113)));
        summary.add(createSummaryCard(lblDanhGia, "Đánh giá trung bình", new Color(255, 215, 0)));

        // ====== DÒNG 2: HẠNG THÀNH VIÊN ======
        lblStandard = new JLabel("0", SwingConstants.CENTER);
        lblPlatinum = new JLabel("0", SwingConstants.CENTER);
        lblGold = new JLabel("0", SwingConstants.CENTER);
        lblSilver = new JLabel("0", SwingConstants.CENTER);
        lblBronze = new JLabel("0", SwingConstants.CENTER);

        summary.add(createSummaryCard(lblStandard, "Standard", new Color(99, 132, 244)));
        summary.add(createSummaryCard(lblPlatinum, "Platinum", new Color(162, 126, 251)));
        summary.add(createSummaryCard(lblGold, "Gold", new Color(237, 207, 79)));
        summary.add(createSummaryCard(lblSilver, "Silver", new Color(177, 170, 170)));
        summary.add(createSummaryCard(lblBronze, "Bronze", new Color(255, 191, 110)));

        return summary;
    }

    private void refreshStats() {
        lblTongKH.setText(String.valueOf(dao.countAllKhachHang()));
        lblTieuDung.setText(
                NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(dao.sumTongChiTieu()) + " đ");
        lblDanhGia.setText(String.format("%.1f", dao.avgDanhGia()));
        lblStandard.setText(String.valueOf(dao.countKhachHangByTier("Standard")));
        lblPlatinum.setText(String.valueOf(dao.countKhachHangByTier("Platinum")));
        lblGold.setText(String.valueOf(dao.countKhachHangByTier("Gold")));
        lblSilver.setText(String.valueOf(dao.countKhachHangByTier("Silver")));
        lblBronze.setText(String.valueOf(dao.countKhachHangByTier("Bronze")));
    }

    private JPanel createSummaryCard(JLabel valueLabel, String label, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UITheme.COLOR_WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(color), new EmptyBorder(10, 10, 10, 10)));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);

        JLabel labelLabel = new JLabel(label, SwingConstants.CENTER);
        labelLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelLabel.setForeground(Color.GRAY);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(labelLabel, BorderLayout.SOUTH);

        return card;
    }

    public void reloadData() throws SQLException {
        customers = dao.getAllKhachHang();
        filteredCustomers = new ArrayList<>(customers);
        applyFilters();
        refreshCustomerList();
        refreshStats();
    }
}
