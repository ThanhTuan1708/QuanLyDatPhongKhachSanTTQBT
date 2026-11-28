/**
 * Author: ThanhTuan
 * Date: 2025-10-23
 * Description: Giao dien quan ly khach san cho nhan vien quan ly
 */

package ui.gui;

// ---------------------------
// Chú thích metadata (comment)
// Người code: Phan Minh Thuận
// Mô tả: Thêm nhãn chú thích hiển thị tên người chịu trách nhiệm / phần giao diện thống kê
// Mục đích: Quản lý code, dễ dàng liên hệ khi cần chỉnh sửa
// Ngày tạo: 26/10/2025
// Giờ tạo: 1:52AM
// Lưu ý: cập nhật thời gian/ người sửa khi chỉnh sửa tiếp
// ---------------------------
import ui.gui.PanelThongKeContent;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import connectDB.ConnectDB;
import entity.LoaiNhanVien;
import entity.NhanVien;
import ui.gui.FormDialog.FormHuongDanSuDung;

import java.util.*;

import static entity.LoaiNhanVien.QUAN_LY;
import static ui.gui.PanelThongKeContent.ACCENT_BLUE;
import static ui.gui.PanelThongKeContent.MAIN_BG;

/**
 * Giao diện Dashboard cho Nhân viên Quản lý
 */
public class GUI_NhanVienQuanLy extends JFrame {
    // thêm vào trong thân class GUI_NhanVienQuanLy (không ở ngoài)
    private String maNV;

    // Labels that will be updated with the real user name/role after login
    private JLabel sidebarUserLabel;
    private JLabel sidebarRoleLabel;

    // reference to dashboard panel so we can update the profile section
    private PanelQuanLyContent panelQuanLyContent;

    public GUI_NhanVienQuanLy(NhanVien nhanVien) throws SQLException {
        this(); // gọi constructor mặc định của class (phải tồn tại)
        this.maNV = (nhanVien != null) ? nhanVien.getMaNV() : null;
        initAfterLogin();
    }

    // khởi tạo thêm sau khi đăng nhập (ví dụ hiển thị mã NV)
    private void initAfterLogin() {
        if (maNV != null) {
            // cố gắng lấy tên thực từ CSDL
            try (Connection conn = ConnectDB.getConnection()) {
                String sql = "SELECT hoTen, maLoaiNV FROM NhanVien WHERE maNV=?";
                try (PreparedStatement pst = conn.prepareStatement(sql)) {
                    pst.setString(1, maNV);
                    try (ResultSet rs = pst.executeQuery()) {
                        if (rs.next()) {
                            String hoTen = rs.getString("hoTen");
                            int maLoai = rs.getInt("maLoaiNV");
                            // Dùng enum để khớp mã trong CSDL (1 = Lễ tân, 2 = Quản lý)
                            LoaiNhanVien loai = LoaiNhanVien.fromId(maLoai);
                            String roleText = (loai == LoaiNhanVien.KHAC) ? "Nhân viên" : loai.getLabel();

                            if (sidebarUserLabel != null)
                                sidebarUserLabel.setText(hoTen);
                            if (sidebarRoleLabel != null)
                                sidebarRoleLabel.setText(roleText);
                            if (panelQuanLyContent != null)
                                panelQuanLyContent.setProfileName(hoTen, "\u2022 " + roleText);
                            setTitle(getTitle() + " - " + hoTen);
                        } else {
                            // fallback
                            if (sidebarUserLabel != null)
                                sidebarUserLabel.setText(maNV);
                            if (panelQuanLyContent != null)
                                panelQuanLyContent.setProfileName(maNV, "\u2022 Quản lý");
                            setTitle(getTitle() + " - " + maNV);
                        }
                    }
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                if (sidebarUserLabel != null)
                    sidebarUserLabel.setText(maNV);
                if (panelQuanLyContent != null)
                    panelQuanLyContent.setProfileName(maNV, "\u2022 Quản lý");
                setTitle(getTitle() + " - " + maNV);
            }
        }
        // các xử lý khởi tạo khác nếu cần
    }

    // --- Các hằng số màu sắc nội bộ ---
    private final Color SIDEBAR_BG = new Color(245, 250, 255);
    private final Color ACCENT = new Color(124, 58, 237);

    // HẰNG SỐ CHO CARD LAYOUT
    private static final String DASHBOARD_PANEL = "QUAN_LY_CONTENT";
    private static final String EMPLOYEE_PANEL = "NHAN_VIEN_CONTENT";
    private static final String STATISTIC_PANEL = "THONG_KE_CONTENT";
    private static final String PROMOTION_PANEL = "KHUYEN_MAI_CONTENT";

    // CardLayout để chuyển nội dung bên phải
    private CardLayout cardLayout;
    private JPanel contentPanelContainer;

    // Lưu lại các nút menu để đổi màu khi active
    private JButton btnNhanVien;
    private JButton btnDashboard;
    private JButton btnThongKe;
    private JButton btnKhuyenMai;

    public GUI_NhanVienQuanLy() throws SQLException {
        setTitle("Dashboard Quản lý khách sạn");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Khởi tạo CardLayout & Container (Khắc phục lỗi khởi tạo 2 lần)
        cardLayout = new CardLayout();
        contentPanelContainer = new JPanel(cardLayout);
        contentPanelContainer.setBackground(MAIN_BG);

        // 2. Thêm Sidebar
        add(createSidebar(), BorderLayout.WEST);

        // 3. Tạo các Panel nội dung riêng biệt
        // create panels and keep reference to dashboard panel so we can update profile
        // name later
        this.panelQuanLyContent = new PanelQuanLyContent();
        PanelNhanVienContent panelNhanVienContent = new PanelNhanVienContent();
        PanelThongKeContent panelThongKeContent = new PanelThongKeContent(); // Thêm Panel Thống kê
        PanelKhuyenMaiContent panelKhuyenMaiContent = new PanelKhuyenMaiContent();

        // 4. Thêm các Panel nội dung vào CardLayout
        contentPanelContainer.add(panelQuanLyContent, DASHBOARD_PANEL);
        contentPanelContainer.add(panelNhanVienContent, EMPLOYEE_PANEL);
        contentPanelContainer.add(panelThongKeContent, STATISTIC_PANEL); // Thêm Panel Thống kê
        contentPanelContainer.add(panelKhuyenMaiContent, PROMOTION_PANEL);

        // 5. Thêm Panel CardLayout vào CENTER của JFrame
        add(contentPanelContainer, BorderLayout.CENTER);

        // 6. Hiển thị Dashboard mặc định và Active button
        showContentPanel(DASHBOARD_PANEL);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(SIDEBAR_BG); // Màu nền sidebar

        // --- Phần Logo ---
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

        // --- Phần Menu ---
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(12, 12, 12, 12));
        menu.setOpaque(false);

        // Tạo các nút menu (lưu lại tham chiếu)
        btnDashboard = createNavButton("Dashboard");
        btnNhanVien = createNavButton("Nhân viên");
        btnThongKe = createNavButton("Thống kê"); // Lưu tham chiếu
        btnKhuyenMai = createNavButton("Khuyến mãi");

        // Gắn ActionListener để chuyển đổi content panel
        btnDashboard.addActionListener(e -> showContentPanel(DASHBOARD_PANEL));
        btnNhanVien.addActionListener(e -> showContentPanel(EMPLOYEE_PANEL));
        btnThongKe.addActionListener(e -> showContentPanel(STATISTIC_PANEL)); // Action cho Thống kê
        btnKhuyenMai.addActionListener(e -> showContentPanel(PROMOTION_PANEL)); // Action Khuyến mãi

        // Thêm nút vào menu
        menu.add(btnDashboard);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnNhanVien);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnThongKe);
        menu.add(Box.createVerticalStrut(8));
        menu.add(btnKhuyenMai);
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
        btnHuongDan.addActionListener(e -> FormHuongDanSuDung.showDialog(GUI_NhanVienQuanLy.this));
        menu.add(btnHuongDan);
        menu.add(Box.createVerticalStrut(8));

        JPanel menuWrap = new JPanel(new BorderLayout());
        menuWrap.setOpaque(false);
        menuWrap.setBorder(new EmptyBorder(12, 12, 12, 12));
        menuWrap.add(menu, BorderLayout.NORTH);
        sidebar.add(menuWrap, BorderLayout.CENTER);

        // --- Phần Profile (Bottom) ---
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(12, 12, 12, 12));
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        sidebarUserLabel = new JLabel("admin");
        sidebarUserLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        sidebarRoleLabel = new JLabel("Quản lý khách sạn");
        sidebarRoleLabel.setForeground(Color.GRAY);
        bottom.add(sidebarUserLabel);
        bottom.add(sidebarRoleLabel);
        bottom.add(Box.createVerticalStrut(8));
        JButton logout = new JButton("Đăng xuất");
        logout.setContentAreaFilled(false);
        logout.setBorderPainted(false);
        logout.setForeground(new Color(200, 50, 50));
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    GUI_NhanVienQuanLy.this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose(); // Đóng cửa sổ hiện tại
                ui.Application.hienThiDangNhap(); // Quay lại màn hình đăng nhập
            }
        });
        bottom.add(logout);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false); // Quan trọng để có thể đổi màu nền
        return btn;
    }

    /**
     * Helper: Đặt trạng thái active cho nút được chọn và reset các nút khác
     */
    private void setActiveButton(JButton activeButton) {
        JButton[] allButtons = { btnDashboard, btnNhanVien, btnThongKe, btnKhuyenMai /* , các nút khác */ };
        for (JButton btn : allButtons) {
            if (btn == activeButton) {
                btn.setForeground(Color.WHITE);
                btn.setBackground(ACCENT_BLUE);
                btn.setOpaque(true); // Chỉ bật Opaque cho nút active
                btn.setBorder(new CompoundBorder(
                        new LineBorder(ACCENT_BLUE, 2, true),
                        new EmptyBorder(6, 12, 6, 12)));
            } else if (btn != null) { // Kiểm tra null phòng trường hợp chưa khởi tạo hết
                btn.setForeground(Color.BLACK);
                btn.setOpaque(false); // Tắt Opaque cho nút không active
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
        if (panelName.equals(DASHBOARD_PANEL)) {
            setActiveButton(btnDashboard);
        } else if (panelName.equals(EMPLOYEE_PANEL)) {
            setActiveButton(btnNhanVien);
        } else if (panelName.equals(STATISTIC_PANEL)) { // Kích hoạt nút Thống kê
            setActiveButton(btnThongKe);
        } else if (panelName.equals(PROMOTION_PANEL)) { // Kích hoạt nút Khuyến mãi
            setActiveButton(btnKhuyenMai);
        }

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            try {
                new GUI_NhanVienQuanLy().setVisible(true);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        });
    }

    // =================================================================================
    // PANEL NỘI DUNG 3: QUẢN LÝ NHÂN VIÊN
    // =================================================================================


    // =================================================================================
    // PANEL NỘI DUNG 4: QUẢN LÝ KHUYẾN MÃI
    // =================================================================================

    // Lớp giao diện quản lý khuyến mãi, kế thừa từ JPanel


    // =================================================================================
    // PANEL NỘI DUNG 6: KHUYẾN MÃI
    // =================================================================================

}