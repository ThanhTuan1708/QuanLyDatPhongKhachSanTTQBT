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

// danh sach check out
public class GUI_CheckOut extends JFrame {
    private Runnable callback;

    // ===== CARD =====
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JPanel panelDanhSach;
    private PanelCheckInCheckOut panelCheckOut;

    // ===== TABLE =====
    private JTable table;
    private DefaultTableModel model;
    private JButton btnCheckOut;

    // ===== CONTROLLER =====
    private EventDatPhong datPhongController;

    // =====================================================
    // ================== CONSTRUCTOR ======================
    // =====================================================

    public GUI_CheckOut(Runnable callback) {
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

    public GUI_CheckOut() {

        FlatLightLaf.setup();

        setTitle("Check Out hôm nay");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        panelDanhSach = createDanhSachPanel();

        // controller dummy
        PanelDatPhongContent dummyPanel = new PanelDatPhongContent(null);
        datPhongController = new EventDatPhong(dummyPanel, null);

        // dùng chung panel CheckInCheckOut
        panelCheckOut = new PanelCheckInCheckOut(
                this,
                null,
                datPhongController);

        mainPanel.add(panelDanhSach, "LIST");
        mainPanel.add(panelCheckOut, "CHECKOUT");

        add(mainPanel, BorderLayout.CENTER);

        loadKhachHangCheckOutHomNay();
        cardLayout.show(mainPanel, "LIST");
        setVisible(true);
    }

    // =====================================================
    // ================= UI DANH SÁCH ======================
    // =====================================================
    private JPanel createDanhSachPanel() {

        JPanel root = new JPanel(new BorderLayout(15, 15));
        root.setBorder(new EmptyBorder(20, 20, 20, 20));
        root.setBackground(new Color(255, 247, 237)); // CAM NHẠT

        JLabel title = new JLabel("Danh sách khách check-out hôm nay");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(194, 65, 12)); // CAM ĐẬM
        root.add(title, BorderLayout.NORTH);

        String[] cols = {
                "", "Mã ĐP", "Khách hàng", "Phòng",
                "Loại phòng", "Ngày đi", "Khách",
                "Liên hệ", "Tổng tiền"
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

        table.setSelectionBackground(new Color(251, 146, 60)); // CAM
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(255, 237, 213));
        header.setForeground(new Color(154, 52, 18));
        header.setReorderingAllowed(false);

        CenterCellRenderer center = new CenterCellRenderer();

        for (int i = 1; i <= 6; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(6).setMaxWidth(60);

        DefaultTableCellRenderer moneyRenderer = new DefaultTableCellRenderer();
        moneyRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        moneyRenderer.setForeground(new Color(194, 65, 12));
        table.getColumnModel().getColumn(8).setCellRenderer(moneyRenderer);

        table.getColumnModel()
                .getColumn(7)
                .setCellRenderer(new MultiLineCellRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        root.add(scroll, BorderLayout.CENTER);

        btnCheckOut = new JButton("Thực hiện Check Out");
        btnCheckOut.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCheckOut.setPreferredSize(new Dimension(230, 44));
        btnCheckOut.setBackground(new Color(249, 115, 22));
        btnCheckOut.setForeground(Color.WHITE);
        btnCheckOut.setFocusPainted(false);
        btnCheckOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCheckOut.addActionListener(e -> handleCheckOut());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnCheckOut);
        root.add(bottom, BorderLayout.SOUTH);

        return root;
    }

    // =====================================================
    // ================= CHECK OUT =========================
    // =====================================================
    private void handleCheckOut() {

        List<String> maPhieuList = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) {
                maPhieuList.add(model.getValueAt(i, 1).toString());
            }
        }

        if (maPhieuList.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn ít nhất 1 khách để check-out.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 👉 LOAD DATA TRƯỚC
        panelCheckOut.loadCheckOutToday(maPhieuList);

        // 👉 ĐỔI CARD
        cardLayout.show(mainPanel, "CHECKOUT");

        // 👉 BẮT BUỘC
        panelCheckOut.revalidate();
        panelCheckOut.repaint();
    }

    // =================== XUỐNG DÒNG ===================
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

            // tự động tăng chiều cao row
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            int preferredHeight = getPreferredSize().height;

            if (table.getRowHeight(row) != preferredHeight) {
                table.setRowHeight(row, preferredHeight);
            }

            return this;
        }
    }

    // =================== CĂN GIỮA ===================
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
    private void loadKhachHangCheckOutHomNay() {

        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        String sql = """
                SELECT pdp.maPhieu, kh.hoTen, kh.sdt, kh.email,
                       p.maPhong, lp.tenLoaiPhong, pdp.ngayTraPhong,
                       p.giaTienMotDem, p.soChua,
                       DATEDIFF(DAY, pdp.ngayNhanPhong, pdp.ngayTraPhong) AS soDem
                FROM PhieuDatPhong pdp
                JOIN KhachHang kh ON pdp.maKH = kh.maKH
                JOIN Phong p ON pdp.maPhong = p.maPhong
                JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong
                WHERE CAST(pdp.ngayTraPhong AS DATE) = CAST(GETDATE() AS DATE)
                  AND pdp.trangThai = N'Đã nhận phòng'
                """;

        try (var con = connectDB.ConnectDB.getConnection();
                var ps = con.prepareStatement(sql);
                var rs = ps.executeQuery()) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("ngayTraPhong");
                String ngayTra = ts != null ? ts.toLocalDateTime().format(dtf) : "";

                int soDem = Math.max(rs.getInt("soDem"), 1);
                long tongTien = (long) rs.getInt("giaTienMotDem") * soDem;

                model.addRow(new Object[] {
                        false,
                        rs.getString("maPhieu"),
                        rs.getString("hoTen"),
                        rs.getString("maPhong"),
                        rs.getString("tenLoaiPhong"),
                        ngayTra,
                        rs.getInt("soChua"),
                        rs.getString("sdt") + " - " + rs.getString("email"),
                        String.format("%,d đ", tongTien)
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
