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
import java.util.*;
import java.util.List;
import static ui.gui.UITheme.*;

public class PanelDichVuContent extends JPanel {
    private EventDichVu controller;

    private JPanel listPanel;
    private JButton btnAdd;
    private JTextField searchField;
    private JButton searchButton;
    private JPanel categoryGrid;

    public PanelDichVuContent() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.MAIN_BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // KHỞI TẠO DAO VÀ CONTROLLER
        try {

        } catch (Exception e) {
            e.printStackTrace();
        }
        this.controller = new EventDichVu(this);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        // GẮN LISTENER VÀ TẢI DỮ LIỆU
        controller.initListeners();
        controller.loadDichVuData(); // Tải dữ liệu ban đầu
    }

    public JButton getBtnAdd() {
        return btnAdd;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    // Tiêu đề + nút thêm dịch vụ
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        // Consistent bottom padding
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        JLabel title = new JLabel("Quản lý Dịch vụ");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);

        return header;
    }

    // Chia làm 2 phần: danh sách dịch vụ và danh mục dịch vụ
    private JPanel createMainContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // THÊM THANH TÌM KIẾM
        content.add(createSearchFilterPanel());
        content.add(Box.createVerticalStrut(15)); // Khoảng cách

        // Danh sách dịch vụ ở trên
        content.add(createServiceListPanel());
        content.add(Box.createVerticalStrut(20)); // khoảng cách

        // Danh mục dịch vụ ở dưới
        content.add(createServiceCategoryPanel());

        return content;
    }

    // THÊM PHƯƠNG THỨC NÀY
    private JPanel createSearchFilterPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField("");
        String placeholder = " Tìm kiếm dịch vụ...";
        // ... (Copy code placeholder từ PanelKhachHangContent) ...
        searchField.setText(placeholder);
        searchField.setForeground(Color.GRAY);
        searchField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals(placeholder)) {
                    searchField.setText("");
                    searchField.setForeground(UIManager.getColor("TextField.foreground"));
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText(placeholder);
                    searchField.setForeground(Color.GRAY);
                }
            }
        });
        searchField.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(5, 8, 5, 8)));

        searchButton = new JButton("Tìm");
        searchButton.setFocusPainted(false);

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return searchPanel;
    }

    // Danh sách dịch vụ chi tiết
    private JScrollPane createServiceListPanel() {
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.MAIN_BG);
        scroll.setPreferredSize(new Dimension(0, 400));
        scroll.getVerticalScrollBar().setUnitIncrement(15);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        return scroll;
    }

    /**
     * Vẽ lại danh sách thẻ dịch vụ từ List<DichVu>
     * 
     * @param dsDV Danh sách dịch vụ
     */
    public void populateDichVuList(List<DichVu> dsDV) {
        listPanel.removeAll(); // Xóa thẻ cũ

        if (dsDV == null || dsDV.isEmpty()) {
            listPanel.add(new JLabel("Không tìm thấy dịch vụ nào."));
        } else {
            for (DichVu dv : dsDV) {
                // Tạo thẻ mới từ đối tượng DichVu
                JPanel card = createServiceCard(dv); // Gọi hàm đã sửa
                listPanel.add(card);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        listPanel.revalidate();
        listPanel.repaint();
    }

    // Một thẻ dịch vụ chi tiết
    // Sửa chữ ký phương thức
    private JPanel createServiceCard(DichVu dv) {
        String name = dv.getTenDV();
        String price = String.format("%,.0f đ", dv.getGiaTien()); // Use getGiaTien

        // (Logic trạng thái "Còn" hay "Hết" cần thêm vào Entity/DAO nếu muốn)
        String status = "Còn";
        String desc = dv.getMoTa();
        double rating = 4.5; // (Tạm thời hard-code)

        // --- BẮT ĐẦU CODE GIAO DIỆN (Giữ nguyên) ---
        JPanel card = new JPanel(new BorderLayout(10, 10));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        card.setBackground(Color.WHITE);
        card.setBorder(
                new CompoundBorder(new LineBorder(UITheme.CARD_BORDER), new EmptyBorder(10, 10, 10, 10)));

        JLabel title = new JLabel(name);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel priceLabel = new JLabel(price); // Dùng biến price
        priceLabel.setForeground(new Color(0, 128, 0));

        JLabel statusLabel = new JLabel(status); // Dùng biến status
        statusLabel
                .setForeground(status.equals("Còn") ? UITheme.COLOR_GREEN : UITheme.COLOR_RED);

        JLabel descLabel = new JLabel("<html><i>" + desc + "</i></html>"); // Dùng biến desc
        descLabel.setForeground(UITheme.COLOR_TEXT_MUTED);

        JLabel ratingLabel = new JLabel("★ " + rating); // Dùng biến rating
        ratingLabel.setForeground(new Color(255, 165, 0));

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(title);
        info.add(priceLabel);
        info.add(statusLabel);
        info.add(descLabel);
        info.add(ratingLabel);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        // Sửa các nút này
        JButton edit = createIconButton("✎", Color.BLUE);
        JButton view = createIconButton("👁", new Color(0, 180, 0)); // (Chưa có sự kiện)
        JButton delete = createIconButton("🗑", Color.RED);

        // === GẮN SỰ KIỆN VÀO NÚT ===
        edit.addActionListener(e -> controller.handleShowEditForm(dv));
        delete.addActionListener(e -> controller.handleDeleteDichVu(dv));
        // view.addActionListener(e -> ...);

        actions.add(edit);
        actions.add(view);
        actions.add(delete);

        card.add(info, BorderLayout.CENTER);
        card.add(actions, BorderLayout.EAST);
        return card;
    }

    // Danh mục dịch vụ theo nhóm
    private JPanel createServiceCategoryPanel() {

        categoryGrid = new JPanel(new GridLayout(0, 3, 15, 15));
        categoryGrid.setOpaque(false);
        categoryGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tiêu đề + nút thêm
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(10, 0, 0, 0));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Danh mục dịch vụ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnAdd = new JButton("+ Thêm dịch vụ");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(UITheme.ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBorderPainted(false);
        btnAdd.setFocusPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(new EmptyBorder(8, 15, 8, 15));

        wrapper.add(title);
        wrapper.add(Box.createVerticalStrut(10));
        wrapper.add(btnAdd); // Thêm nút vào wrapper
        wrapper.add(Box.createVerticalStrut(10));
        wrapper.add(categoryGrid);

        return wrapper;
    }

    // 3. THÊM HÀM NÀY ĐỂ LOAD TOÀN BỘ DỮ LIỆU TỪ DB
    public void populateCategoryPanel(List<DichVu> allServices) {
        categoryGrid.removeAll(); // Xóa sạch các thẻ cũ

        if (allServices != null && !allServices.isEmpty()) {
            // Mảng màu để xoay vòng cho đẹp
            Color[] colors = {
                    new Color(255, 230, 230), // Hồng nhạt
                    new Color(230, 255, 230), // Xanh lá nhạt
                    new Color(230, 240, 255), // Xanh dương nhạt
                    new Color(255, 245, 230), // Cam nhạt
                    new Color(240, 240, 255), // Tím nhạt
                    new Color(255, 255, 224)  // Vàng nhạt
            };

            int index = 0;
            // DUYỆT QUA TẤT CẢ DỊCH VỤ TRONG DB
            for (DichVu dv : allServices) {
                String name = dv.getTenDV();
                // Lấy giá thực tế từ DB
                String priceStr = String.format("%,.0f đ", dv.getGiaTien());

                // Chọn màu xoay vòng
                Color bg = colors[index % colors.length];

                // Tạo thẻ
                JPanel card = createCategoryCard(name, priceStr, bg);
                categoryGrid.add(card);

                index++;
            }
        } else {
            // Nếu không có dịch vụ nào
            JLabel emptyLabel = new JLabel("Chưa có dịch vụ nào trong hệ thống.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            categoryGrid.add(emptyLabel);
        }

        // Cập nhật lại giao diện ngay lập tức
        categoryGrid.revalidate();
        categoryGrid.repaint();
    }

    private JPanel createCategoryCard(String name, String price, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(10, 10, 10, 10)));

        // --- THÊM: Hiệu ứng con trỏ tay ---
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel priceLabel = new JLabel(price);
        priceLabel.setForeground(Color.DARK_GRAY);

        card.add(nameLabel, BorderLayout.CENTER);
        card.add(priceLabel, BorderLayout.SOUTH);

        // --- THÊM: Gắn sự kiện Click gọi Controller ---
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Gọi hàm xử lý bên EventDichVu
                if (controller != null) {
                    controller.handleQuickEditPrice(name, priceLabel);
                }
            }

            // (Tùy chọn) Hiệu ứng Hover
            public void mouseEntered(MouseEvent e) {
                card.setBorder(new CompoundBorder(new LineBorder(Color.BLUE, 1), new EmptyBorder(10, 10, 10, 10)));
            }
            public void mouseExited(MouseEvent e) {
                card.setBorder(new CompoundBorder(new LineBorder(UITheme.CARD_BORDER), new EmptyBorder(10, 10, 10, 10)));
            }
        });

        return card;
    }

    // Phương thức tạo nút Icon bằng Unicode/Emoji cho Dịch vụ
    private JButton createIconButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        btn.setForeground(color);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
