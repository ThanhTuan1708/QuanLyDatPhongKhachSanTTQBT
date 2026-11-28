package ui.gui;

// ---------------------------
// Chú thích metadata (comment)
// Người code: Đỗ Nguyễn Thanh Bình
// Mô tả: Thêm nhãn chú thích hiển thị tên người chịu trách nhiệm / hoàn thiện phần giao diện Quản lý phòng
// Mục đích: Quản lý code, dễ dàng liên hệ khi cần chỉnh sửa
// Ngày tạo: 23/10/2025
// Giờ tạo: 01:55
// Lưu ý: cập nhật thời gian/ người sửa khi chỉnh sửa tiếp
// ---------------------------

// DAO, Entity, Event
import connectDB.ConnectDB;
import dao.*;
import entity.*;
import event.*;
import ui.gui.FormDialog.FormHuongDanSuDung;

import static ui.gui.UITheme.*;

// SWING, AWT
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.*;

// SQL (chỉ cần cho try-catch)
import java.sql.*;
// TIME

import java.util.*;

public class GUI_NhanVienLeTan extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanelContainer;

    private JButton btnDashboard;
    private JButton btnDatPhong;
    private JButton btnKhachHang;
    private JButton btnDichVu;
    private JButton btnPhong;
    private JButton btnCheckInCheckOut;

    // highlight-start
    private NhanVien nhanVienHienTai; // Biến lưu nhân viên đăng nhập
    private static final String CHECK_IN_OUT_CONTENT = "CHECK_IN_OUT_CONTENT";
    private PanelCheckInCheckOut panelCheckInCheckOut; // Promote to field
    private PanelLeTanContent panelLeTanContent; // Promote to field

    // highlight-end

    // highlight-start
    /**
     * Sửa đổi Constructor:
     * - Chấp nhận NhanVien đăng nhập.
     * - Bỏ 'throws SQLException'.
     */
    public GUI_NhanVienLeTan(NhanVien nhanVienDangNhap) {
        this.nhanVienHienTai = nhanVienDangNhap; // Lưu nhân viên
        // highlight-end

        setTitle("Quản lý Khách sạn TBQTT");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Tạo Sidebar cố định và đặt vào WEST
        add(createStaticSidebar(), BorderLayout.WEST);

        // 2. Tạo Panel chứa CardLayout cho nội dung chính
        cardLayout = new CardLayout();
        contentPanelContainer = new JPanel(cardLayout);
        contentPanelContainer.setBackground(MAIN_BG);

        // 3. Tạo các Panel nội dung riêng biệt
        panelLeTanContent = new PanelLeTanContent(nhanVienDangNhap);
        // highlight-start
        // Truyền nhanVienHienTai vào PanelDatPhongContent
        PanelDatPhongContent panelDatPhongContent = new PanelDatPhongContent(this.nhanVienHienTai);
        EventDatPhong datPhongController = panelDatPhongContent.controller;
        // highlight-end
        PanelKhachHangContent panelKhachHangContent = new PanelKhachHangContent();
        PanelDichVuContent panelDichVuContent = new PanelDichVuContent();
        PanelPhongContent panelPhongContent = new PanelPhongContent();
        panelCheckInCheckOut = new PanelCheckInCheckOut(this, this.nhanVienHienTai, datPhongController);

        // 4. Thêm các Panel nội dung vào CardLayout
        contentPanelContainer.add(panelLeTanContent, "LE_TAN_CONTENT");
        contentPanelContainer.add(panelDatPhongContent, "DAT_PHONG_CONTENT");
        contentPanelContainer.add(panelKhachHangContent, "KHACH_HANG_CONTENT");
        contentPanelContainer.add(panelDichVuContent, "DICH_VU_CONTENT");
        contentPanelContainer.add(panelPhongContent, "PHONG_CONTENT");
        contentPanelContainer.add(panelCheckInCheckOut, "CHECK_IN_OUT_CONTENT");

        // 5. Thêm Panel CardLayout vào CENTER của JFrame
        add(contentPanelContainer, BorderLayout.CENTER);

        // Hiển thị nội dung Lễ tân đầu tiên
        showContentPanel("LE_TAN_CONTENT");
    }

    /**
     * Tạo Sidebar cố định (chỉ gọi 1 lần khi khởi tạo JFrame)
     */
    /**
     * Tạo Sidebar cố định (chỉ gọi 1 lần khi khởi tạo JFrame)
     * (Viết lại, đã fix lỗi 'sidebar' và đồng bộ với 'nhanVienHienTai')
     */
    private JPanel createStaticSidebar() {
        // highlight-start
        // Đây là dòng code bị thiếu trong ảnh chụp màn hình lỗi của bạn
        JPanel sidebar = new JPanel(new BorderLayout());
        // highlight-end
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(SIDEBAR_BG);

        // Khu vực Logo
        JPanel logo = new JPanel();
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setBorder(new EmptyBorder(18, 18, 18, 18));
        logo.setOpaque(false);

        JLabel hotelName = new JLabel("TBQTT");
        hotelName.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel hotelType = new JLabel("HOTEL");
        hotelType.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel subtitle = new JLabel("Hệ thống quản lý");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);
        logo.add(hotelName);
        logo.add(hotelType);
        logo.add(Box.createVerticalStrut(12));
        logo.add(subtitle);
        sidebar.add(logo, BorderLayout.NORTH);

        // Khu vực Menu
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(12, 12, 12, 12));
        menu.setOpaque(false);

        // Tạo các nút menu (lưu lại tham chiếu)
        btnDashboard = createNavButton("Dashboard");
        btnDatPhong = createNavButton("Đặt phòng");
        btnCheckInCheckOut = createNavButton("Check In/Out");
        btnKhachHang = createNavButton("Khách hàng");
        btnDichVu = createNavButton("Dịch vụ");
        btnPhong = createNavButton("Phòng");

        // Gắn ActionListener để chuyển đổi content panel
        btnDashboard.addActionListener(e -> showContentPanel("LE_TAN_CONTENT"));
        btnDatPhong.addActionListener(e -> showContentPanel("DAT_PHONG_CONTENT"));
        btnCheckInCheckOut.addActionListener(e -> showContentPanel("CHECK_IN_OUT_CONTENT"));
        btnPhong.addActionListener(e -> showContentPanel("PHONG_CONTENT"));
        btnKhachHang.addActionListener(e -> showContentPanel("KHACH_HANG_CONTENT"));
        btnDichVu.addActionListener(e -> showContentPanel("DICH_VU_CONTENT"));

        // Thêm nút vào menu
        menu.add(btnDashboard);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnDatPhong);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnCheckInCheckOut);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnKhachHang);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnPhong);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnDichVu);
        menu.add(Box.createVerticalStrut(8));

        // Nút Hướng dẫn sử dụng
        JButton btnHuongDan = new JButton("❓ Hướng dẫn");
        btnHuongDan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnHuongDan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnHuongDan.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnHuongDan.setFocusPainted(false);
        btnHuongDan.setContentAreaFilled(false);
        btnHuongDan.setOpaque(false);
        btnHuongDan.setBorder(new CompoundBorder(
                new LineBorder(new Color(230, 230, 230)),
                new EmptyBorder(6, 12, 6, 12)));
        btnHuongDan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHuongDan.addActionListener(e -> FormHuongDanSuDung.showDialog(GUI_NhanVienLeTan.this));
        menu.add(btnHuongDan);
        menu.add(Box.createVerticalStrut(8));

        sidebar.add(menu, BorderLayout.CENTER);

        // Khu vực Profile & Logout
        JPanel profile = new JPanel();
        profile.setLayout(new BoxLayout(profile, BoxLayout.Y_AXIS));
        profile.setBorder(new EmptyBorder(12, 12, 12, 12));
        profile.setOpaque(false);

        // highlight-start
        // --- SỬA: Lấy thông tin từ biến nhanVienHienTai ---
        // (Biến này được truyền vào từ constructor của GUI_NhanVienLeTan)
        JLabel user = new JLabel(nhanVienHienTai.getTenNV() != null ? nhanVienHienTai.getTenNV() : "Chưa đăng nhập");
        user.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel role = new JLabel(
                nhanVienHienTai.getChucVu() != null
                        ? nhanVienHienTai.getChucVu().getLabel()
                        : "Khách");
        // --- Kết thúc sửa ---
        // highlight-end

        role.setFont(new Font("SansSerif", Font.PLAIN, 12));
        role.setForeground(Color.GRAY);
        JButton logout = new JButton("Đăng xuất");
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setForeground(new Color(220, 50, 50));
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    GUI_NhanVienLeTan.this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose(); // Đóng cửa sổ hiện tại
                ui.Application.hienThiDangNhap(); // Quay lại màn hình đăng nhập
            }
        });

        JButton exitButton = new JButton("Thoát Ứng Dụng");
        exitButton.setBorderPainted(false);
        exitButton.setContentAreaFilled(false);
        exitButton.setForeground(new Color(200, 0, 0));
        exitButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitButton.addActionListener(e -> System.exit(0));

        profile.add(user);
        profile.add(role);
        profile.add(Box.createVerticalStrut(10));
        profile.add(logout);
        sidebar.add(profile, BorderLayout.SOUTH);

        // Đặt trạng thái active ban đầu cho nút Dashboard
        setActiveButton(btnDashboard);

        return sidebar;
    }

    /**
     * Helper: Tạo một nút điều hướng chuẩn
     */
    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        return btn;
    }

    /**
     * Helper: Đặt trạng thái active cho nút được chọn và reset các nút khác
     */
    private void setActiveButton(JButton activeButton) {
        JButton[] allButtons = { btnDashboard, btnDatPhong, btnKhachHang, btnDichVu, btnPhong, btnCheckInCheckOut };
        for (JButton btn : allButtons) {
            if (btn == activeButton) {
                btn.setForeground(Color.WHITE);
                btn.setBackground(ACCENT_BLUE);
                btn.setOpaque(true);
                btn.setBorder(new CompoundBorder(
                        new LineBorder(ACCENT_BLUE, 2, true),
                        new EmptyBorder(6, 12, 6, 12)));
            } else if (btn != null) {
                btn.setForeground(Color.BLACK);
                btn.setOpaque(false);
                btn.setBorder(new CompoundBorder(
                        new LineBorder(new Color(230, 230, 230)),
                        new EmptyBorder(6, 12, 6, 12)));
            }
        }
    }

    /**
     * Chuyển đổi Panel nội dung hiển thị trong CardLayout
     */
    public void showContentPanel(String panelName) {
        cardLayout.show(contentPanelContainer, panelName);

        // Cập nhật trạng thái active của nút menu tương ứng
        if (panelName.equals("LE_TAN_CONTENT")) {
            setActiveButton(btnDashboard);
            if (panelLeTanContent != null)
                panelLeTanContent.reloadDashboardStats();
        } else if (panelName.equals("DAT_PHONG_CONTENT")) {
            setActiveButton(btnDatPhong);
        } else if (panelName.equals("CHECK_IN_OUT_CONTENT")) {
            setActiveButton(btnCheckInCheckOut);
            if (panelCheckInCheckOut != null)
                panelCheckInCheckOut.refreshData();
        } else if (panelName.equals("PHONG_CONTENT")) {
            setActiveButton(btnPhong);
        } else if (panelName.equals("KHACH_HANG_CONTENT")) {
            setActiveButton(btnKhachHang);
        } else if (panelName.equals("DICH_VU_CONTENT")) {
            setActiveButton(btnDichVu);
        }
    }

    // Phương thức main để chạy ứng dụng
    // Phương thức main để chạy ứng dụng
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Ứng dụng đang tắt, đóng kết nối CSDL...");
            // Nhớ import connectDB.ConnectDB;
            // ConnectDB.disconnect();
        }));

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            // highlight-start
            // Bỏ try-catch SQLException
            try {
                // TODO: Thay thế bằng logic Login thực tế để lấy NhanVien
                NhanVien nhanVienLogin = new NhanVien();
                nhanVienLogin.setMaNV("NV001");
                nhanVienLogin.setTenNV("Nguyễn Văn Lễ Tân");

                new GUI_NhanVienLeTan(nhanVienLogin).setVisible(true);
            } catch (Exception e) { // Bắt Exception chung
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Không thể khởi động ứng dụng: " + e.getMessage(),
                        "Lỗi nghiêm trọng", JOptionPane.ERROR_MESSAGE);
            }
            // highlight-end
        });
    }

    // =================================================================================
    // PANEL NỘI DUNG 2: ĐẶT PHÒNG
    // =================================================================================


    // =================================================================================
    // PANEL NỘI DUNG 3: KHÁCH HÀNG
    // =================================================================================



    // =================================================================================
    // PANEL NỘI DUNG 5: DỊCH VỤ
    // =================================================================================


    // File: GUI_NhanVienLeTan.java
    // (Tìm đến cuối file và THAY THẾ TOÀN BỘ lớp PanelCheckInCheckOut)

// <-- Dấu } kết thúc lớp PanelCheckInCheckOut



}
