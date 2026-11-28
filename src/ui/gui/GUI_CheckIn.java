package ui.gui;

import com.formdev.flatlaf.FlatLightLaf;
import connectDB.ConnectDB;
import dao.*;
import entity.*;
import event.*;
import entity.Phong;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

// danh sach check in
public class GUI_CheckIn extends JFrame {
    private Runnable callback;

    // ===== CARD =====
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JPanel panelDanhSach;
    private PanelCheckInCheckOut panelCheckIn;

    // ===== TABLE =====
    private JTable table;
    private DefaultTableModel model;
    private JButton btnCheckIn;

    // ===== CONTROLLER =====
    private EventDatPhong datPhongController;

    // =====================================================
    // ================== CONSTRUCTOR ======================
    // =====================================================
    public GUI_CheckIn(Runnable callback) {
        this(); // ⭐ GỌI KHỞI TẠO UI
        this.callback = callback;

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (callback != null) {
                    callback.run(); // 🔄 refresh lại UI lễ tân
                }
            }
        });
    }

    public GUI_CheckIn() {

        FlatLightLaf.setup(); // UI hiện đại

        setTitle("Check In hôm nay");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // --- Panel danh sách
        panelDanhSach = createDanhSachPanel();

        // --- Controller dummy
        PanelDatPhongContent dummyPanel = new PanelDatPhongContent(null);
        datPhongController = new EventDatPhong(dummyPanel, null);

        // --- Panel CheckIn
        panelCheckIn = new PanelCheckInCheckOut(
                this,
                null,
                datPhongController);

        mainPanel.add(panelDanhSach, "LIST");
        mainPanel.add(panelCheckIn, "CHECKIN");

        add(mainPanel, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "LIST");
        loadKhachHangHomNay();

        loadKhachHangHomNay();
        setVisible(true);
    }

    // =====================================================
    // =============== UI DANH SÁCH ========================
    // =====================================================
    private JPanel createDanhSachPanel() {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        root.setBackground(new Color(245, 243, 255));

        // ===== TITLE =====
        JLabel title = new JLabel("Danh sách khách check-in hôm nay");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(88, 28, 135));
        root.add(title, BorderLayout.NORTH);

        // ===== TABLE =====
        String[] cols = {
                "", "Mã ĐP", "Khách hàng", "Phòng",
                "Loại phòng", "Ngày đến", "Khách",
                "Liên hệ", "Tạm tính"
        };

        model = new DefaultTableModel(cols, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0 -> Boolean.class;
                    case 6 -> Integer.class;
                    default -> String.class;
                };
            }

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0;
            }
        };

        table = new JTable(model);
        table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        table.setSelectionBackground(new Color(168, 85, 247));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(237, 233, 254));
        header.setForeground(new Color(76, 29, 149));
        header.setReorderingAllowed(false);

        // ===== Căn giữa ======
        CenterCellRenderer centerRenderer = new CenterCellRenderer();

        // Mã ĐP
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);

        // Khách hàng
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        // Phòng
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Loại phòng
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        // Ngày đến
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        // Số khách
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        // ===== COLUMN WIDTH =====
        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(0).setMinWidth(40);
        table.getColumnModel().getColumn(6).setMaxWidth(60);

        // ===== RENDERER TẠM TÍNH =====
        DefaultTableCellRenderer moneyRenderer = new DefaultTableCellRenderer();
        moneyRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        moneyRenderer.setForeground(new Color(88, 28, 135));
        table.getColumnModel().getColumn(8).setCellRenderer(moneyRenderer);

        // ===== RENDERER LIÊN HỆ (XUỐNG DÒNG) =====
        table.getColumnModel()
                .getColumn(7) // cột "Liên hệ"
                .setCellRenderer(new MultiLineCellRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(scroll, BorderLayout.CENTER);

        // ===== BUTTON =====
        btnCheckIn = new JButton("Thực hiện Check In");
        btnCheckIn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCheckIn.setPreferredSize(new Dimension(230, 44));
        btnCheckIn.setBackground(new Color(124, 58, 237));
        btnCheckIn.setForeground(Color.WHITE);
        btnCheckIn.setFocusPainted(false);
        btnCheckIn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCheckIn.addActionListener(e -> handleCheckIn());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnCheckIn);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    // =====================================================
    // ================= CHECK IN ==========================
    // =====================================================
    private void handleCheckIn() {

        List<String> maPhieuList = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                maPhieuList.add(model.getValueAt(i, 1).toString());
            }
        }

        if (maPhieuList.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn ít nhất 1 khách để check-in.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        cardLayout.show(mainPanel, "CHECKIN");

        // TRUYỀN DANH SÁCH MÃ PHIẾU
        panelCheckIn.loadCheckInToday(maPhieuList);
    }

    // xuống dòng
    private static class MultiLineCellRenderer extends JTextArea implements TableCellRenderer {

        public MultiLineCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            setText(value == null ? "" : value.toString());

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.DARK_GRAY);
            }

            // Tự động tăng chiều cao row
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            int preferredHeight = getPreferredSize().height;

            if (table.getRowHeight(row) != preferredHeight) {
                table.setRowHeight(row, preferredHeight);
            }

            return this;
        }
    }

    // căn giữa
    private static class CenterCellRenderer extends DefaultTableCellRenderer {

        public CenterCellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

            if (isSelected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.DARK_GRAY);
            }

            return this;
        }
    }

    // =====================================================
    // ================= LOAD DATA =========================
    // =====================================================
    private void loadKhachHangHomNay() {

        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String sql = """
                SELECT pdp.maPhieu, kh.hoTen, kh.sdt, kh.email,
                       p.maPhong, lp.tenLoaiPhong, pdp.ngayNhanPhong,
                       p.giaTienMotDem, p.soChua,
                       CASE
                           WHEN DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong) <= 0
                           THEN 1
                           ELSE DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong)
                       END AS soDem
                FROM PhieuDatPhong pdp
                JOIN KhachHang kh ON pdp.maKH = kh.maKH
                JOIN Phong p ON pdp.maPhong = p.maPhong
                JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong
                WHERE CAST(pdp.ngayNhanPhong AS DATE) = CAST(GETDATE() AS DATE)
                  AND pdp.trangThai = N'Đã xác nhận'
                ORDER BY pdp.ngayNhanPhong DESC
                """;

        try (var con = connectDB.ConnectDB.getConnection();
                var ps = con.prepareStatement(sql);
                var rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("ngayNhanPhong");
                String ngayNhan = ts != null ? ts.toLocalDateTime().format(dtf) : "";

                int soDem = Math.max(rs.getInt("soDem"), 1);
                long tamTinh = (long) rs.getInt("giaTienMotDem") * soDem;

                model.addRow(new Object[] {
                        false,
                        rs.getString("maPhieu"),
                        rs.getString("hoTen"),
                        rs.getString("maPhong"),
                        rs.getString("tenLoaiPhong"),
                        ngayNhan,
                        rs.getInt("soChua"),
                        rs.getString("sdt") + " - " + rs.getString("email"),
                        String.format("%,d đ", tamTinh)
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi load khách hôm nay: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
