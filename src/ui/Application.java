package ui;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.SQLException;

import connectDB.ConnectDB;
import entity.LoaiNhanVien;
import entity.NhanVien;
import ui.gui.FormDialog.FormDangNhap;
import ui.gui.GUI_NhanVienLeTan;
import ui.gui.GUI_NhanVienQuanLy;

/**
 * Điểm khởi chạy ứng dụng.
 */
public class Application {
    public static NhanVien currentLoggedInNhanVien = null;

    public static void main(String[] args) {
        // 1. Thiết lập look and feel của hệ thống
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Không thể đặt giao diện hệ thống: " + e.getMessage());
            // Vẫn tiếp tục chạy với giao diện mặc định
        }

        // 2. Kiểm tra kết nối CSDL trước khi hiện form đăng nhập
        System.out.println("Đang kết nối CSDL...");
        try (Connection conn = ConnectDB.getConnection()) {
            System.out.println("Kết nối CSDL thành công: " + conn.getCatalog());
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối CSDL: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Không thể kết nối đến cơ sở dữ liệu!\nLỗi: " + e.getMessage()
                            + "\n\nKiểm tra SQL Server và file database.properties (xem README.md).",
                    "Lỗi Khởi động",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        // 3. Hiển thị form đăng nhập trên EDT
        SwingUtilities.invokeLater(Application::hienThiDangNhap);
    }

    /**
     * Hiển thị form đăng nhập. Khi form đóng: nếu đăng nhập thành công thì mở giao diện
     * theo vai trò, nếu người dùng đóng form thì thoát ứng dụng.
     * Dùng chung cho lúc khởi động và khi đăng xuất.
     */
    public static void hienThiDangNhap() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(Application::hienThiDangNhap);
            return;
        }
        currentLoggedInNhanVien = null;
        FormDangNhap login = new FormDangNhap();
        login.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                moGiaoDienTheoVaiTro(login.getLoggedInNhanVien());
            }
        });
        login.setLocationRelativeTo(null);
        login.setVisible(true);
    }

    private static void moGiaoDienTheoVaiTro(NhanVien nhanVien) {
        if (nhanVien == null) {
            System.out.println("Đăng nhập thất bại hoặc đã hủy.");
            System.exit(0);
            return;
        }

        LoaiNhanVien vaiTro = nhanVien.getChucVu();
        try {
            if (vaiTro == LoaiNhanVien.QUAN_LY) {
                currentLoggedInNhanVien = nhanVien;
                new GUI_NhanVienQuanLy(nhanVien).setVisible(true);
            } else if (vaiTro == LoaiNhanVien.LE_TAN) {
                currentLoggedInNhanVien = nhanVien;
                new GUI_NhanVienLeTan(nhanVien).setVisible(true);
            } else {
                throw new IllegalStateException(vaiTro == null
                        ? "Không thể xác định chức vụ cho nhân viên (dữ liệu lỗi)"
                        : "Chức vụ không được hỗ trợ: " + vaiTro.getLabel());
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Lỗi khi mở giao diện: " + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
