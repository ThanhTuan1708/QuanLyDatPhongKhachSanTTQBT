package ui.gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import dao.KhuyenMai_DAO;
import entity.KhuyenMai;
import event.EventKhuyenMai;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import static ui.gui.PanelThongKeContent.ACCENT_BLUE;
import static ui.gui.PanelThongKeContent.CARD_BORDER;
import static ui.gui.PanelThongKeContent.MAIN_BG;
import static ui.gui.UITheme.*;

public class PanelKhuyenMaiContent extends JPanel {
    private List<KhuyenMai> promotions;
    private List<KhuyenMai> filteredPromotions;
    private JPanel listPanel;
    private JTextField searchField;
    private JComboBox<String> cbStatus;
    private KhuyenMai_DAO dao;
    private EventKhuyenMai controller;
    private JLabel lblHoatDong, lblHetHan, lblTongLuot;

    public PanelKhuyenMaiContent() throws SQLException {
        dao = new KhuyenMai_DAO();
        promotions = dao.getAllKhuyenMai();
        filteredPromotions = new ArrayList<>(promotions);
        controller = new EventKhuyenMai(this, dao);

        setLayout(new BorderLayout());
        setBackground(UITheme.MAIN_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createSummaryPanel(), BorderLayout.SOUTH);

        refreshPromotionList();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Quản lý Khuyến mãi");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JPanel createMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        content.add(createPromotionListPanel(), BorderLayout.CENTER);
        content.add(createBottomSection(), BorderLayout.SOUTH);
        return content;
    }

    private JPanel createPromotionListPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setOpaque(false);

        panel.add(createSearchFilterPanel(), BorderLayout.NORTH);

        JScrollPane scrollPane = createPromotionScrollPanel();
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSearchFilterPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField("");
        String placeholder = " Tìm kiếm theo mã hoặc tên khuyến mãi...";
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

        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilters();
            }
        });

        searchField.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(6, 8, 6, 8)));

        searchPanel.add(searchField, BorderLayout.CENTER);

        cbStatus = new JComboBox<>(new String[] { "Tất cả", "Đang hoạt động", "Hết hạn" });
        cbStatus.setPreferredSize(new Dimension(160, 30));
        cbStatus.addActionListener(e -> applyFilters());
        searchPanel.add(cbStatus, BorderLayout.EAST);

        return searchPanel;
    }

    private JScrollPane createPromotionScrollPanel() {
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.MAIN_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.setPreferredSize(new Dimension(0, 400));

        return scrollPane;
    }

    private void applyFilters() {
        String keyword = searchField.getText().trim().toLowerCase();
        String placeholder = "tìm kiếm theo mã hoặc tên khuyến mãi...";
        if (keyword.equals(placeholder))
            keyword = "";

        String status = cbStatus.getSelectedItem().toString();

        String finalKeyword = keyword;
        filteredPromotions = promotions.stream()
                .filter(km -> {
                    // Tránh NullPointerException
                    String ma = Objects.toString(km.getMaKhuyenMai(), "").toLowerCase();
                    String ten = Objects.toString(km.getTenKhuyenMai(), "").toLowerCase();

                    boolean matchKeyword = finalKeyword.isEmpty()
                            || ma.contains(finalKeyword)
                            || ten.contains(finalKeyword);

                    boolean matchStatus = "Tất cả".equals(status)
                            || xacDinhTrangThai(km).equals(status);

                    return matchKeyword && matchStatus;
                })
                .collect(Collectors.toList());

        refreshPromotionList();
    }

    private void refreshPromotionList() {
        listPanel.removeAll();

        for (KhuyenMai km : filteredPromotions) {
            listPanel.add(createPromotionCard(km));
            listPanel.add(Box.createVerticalStrut(8));
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel createPromotionCard(KhuyenMai km) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
        card.setBackground(UITheme.COLOR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(10, 15, 10, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // === Info chính (Tên + Mã) ===
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel nameLabel = new JLabel(km.getTenKhuyenMai());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel codeLabel = new JLabel("Mã: " + km.getMaKhuyenMai());
        codeLabel.setForeground(Color.GRAY);

        infoPanel.add(nameLabel);
        infoPanel.add(codeLabel);

        // 💡 Tăng độ rộng hiển thị tên khuyến mãi
        infoPanel.setPreferredSize(new Dimension(300, 40));
        infoPanel.setBorder(new EmptyBorder(0, 5, 0, 10)); // nhẹ nhàng căn lề trái-phải

        card.add(infoPanel);

        // === Ngày bắt đầu / kết thúc ===
        card.add(createVerticalInfoPanel(
                "Bắt đầu: " + km.getNgayBatDau(),
                "Kết thúc: " + km.getNgayKetThuc(),
                160));

        // === Chiết khấu / lượt sử dụng ===
        card.add(createVerticalInfoPanel(
                "Chiết khấu: " + km.getChietKhau() + "%",
                "Lượt sử dụng: " + km.getLuotSuDung(),
                160));

        // === Trạng thái ===
        String status = xacDinhTrangThai(km);
        JLabel statusLabel = new JLabel(status, SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setOpaque(true);
        statusLabel.setForeground(Color.WHITE);
        statusLabel
                .setBackground(status.equals("Đang hoạt động") ? new Color(46, 204, 113) : new Color(192, 57, 43));
        statusLabel.setBorder(new EmptyBorder(4, 10, 4, 10));
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel);
        card.add(statusPanel);

        // === Nút chức năng ===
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

        edit.addActionListener(e -> {
            try {
                controller.handleEditKhuyenMai(km);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        delete.addActionListener(e -> {
            try {
                controller.handleDeleteKhuyenMai(km);
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        right.add(edit);
        right.add(delete);
        card.add(right);

        return card;
    }

    private JPanel createVerticalInfoPanel(String top, String bottom, int width) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(width, 40));
        p.add(new JLabel(top));
        JLabel lb2 = new JLabel(bottom);
        lb2.setForeground(Color.GRAY);
        p.add(lb2);
        return p;
    }

    private String xacDinhTrangThai(KhuyenMai km) {
        LocalDate now = LocalDate.now();
        LocalDate start = km.getNgayBatDau().toLocalDate();
        LocalDate end = km.getNgayKetThuc().toLocalDate();
        return (!now.isBefore(start) && !now.isAfter(end)) ? "Đang hoạt động" : "Hết hạn";
    }

    private JPanel createBottomSection() {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);

        JLabel title = new JLabel("Thêm khuyến mãi mới");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton btnAdd = new JButton("+ Thêm khuyến mãi");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(UITheme.ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnAdd.addActionListener(e -> {
            try {
                controller.handleAddKhuyenMai();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        container.add(title, BorderLayout.WEST);
        container.add(btnAdd, BorderLayout.EAST);
        return container;
    }

    private JPanel createSummaryPanel() {
        JPanel summary = new JPanel(new GridLayout(1, 3, 15, 15));
        summary.setOpaque(false);
        summary.setBorder(new EmptyBorder(10, 0, 100, 0));

        // Tính toán thống kê từ dữ liệu SQL
        int tongLuotDung = promotions.stream().mapToInt(KhuyenMai::getLuotSuDung).sum();

        LocalDate now = LocalDate.now();
        int soHoatDong = 0;
        int soHetHan = 0;
        for (KhuyenMai km : promotions) {
            LocalDate start = km.getNgayBatDau().toLocalDate();
            LocalDate end = km.getNgayKetThuc().toLocalDate();
            if (!now.isBefore(start) && !now.isAfter(end)) {
                soHoatDong++;
            } else {
                soHetHan++;
            }
        }

        lblTongLuot = new JLabel(String.valueOf(tongLuotDung), SwingConstants.CENTER);
        lblHoatDong = new JLabel(String.valueOf(soHoatDong), SwingConstants.CENTER);
        lblHetHan = new JLabel(String.valueOf(soHetHan), SwingConstants.CENTER);

        summary.add(createSummaryCard(lblTongLuot, "Tổng lượt dùng", new Color(110, 140, 237)));
        summary.add(createSummaryCard(lblHoatDong, "Đang hoạt động", new Color(127, 232, 172)));
        summary.add(createSummaryCard(lblHetHan, "Đã hết hạn", new Color(243, 128, 128)));

        return summary;
    }

    private JPanel createSummaryCard(JLabel valueLabel, String title, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(10, 10, 10, 10)));
        card.setOpaque(true);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(color);
        valueLabel.setText(valueLabel.getText()); // chỉ hiển thị số

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(Color.GRAY);

        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.add(valueLabel, BorderLayout.CENTER);
        inner.add(lblTitle, BorderLayout.SOUTH);

        card.add(inner, BorderLayout.CENTER);
        return card;
    }

    public void refreshStats() throws SQLException {
        // Reload data từ database
        promotions = dao.getAllKhuyenMai();

        // Tính tổng lượt dùng
        int tongLuotDung = promotions.stream().mapToInt(KhuyenMai::getLuotSuDung).sum();
        lblTongLuot.setText(String.valueOf(tongLuotDung));

        // Đếm số đang hoạt động và hết hạn
        LocalDate now = LocalDate.now();
        int soHoatDong = 0;
        int soHetHan = 0;
        for (KhuyenMai km : promotions) {
            LocalDate start = km.getNgayBatDau().toLocalDate();
            LocalDate end = km.getNgayKetThuc().toLocalDate();
            if (!now.isBefore(start) && !now.isAfter(end)) {
                soHoatDong++;
            } else {
                soHetHan++;
            }
        }
        lblHoatDong.setText(String.valueOf(soHoatDong));
        lblHetHan.setText(String.valueOf(soHetHan));
    }

    public void reloadData() throws SQLException {
        promotions = dao.getAllKhuyenMai();
        filteredPromotions = new ArrayList<>(promotions);
        applyFilters();
        refreshPromotionList();
    }
}
