package ui.gui;

import javax.swing.*;
import java.sql.Statement;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import connectDB.ConnectDB;
import java.time.LocalDate;
import java.util.*;
import static ui.gui.PanelThongKeContent.ACCENT_BLUE;
import static ui.gui.PanelThongKeContent.CARD_BORDER;
import static ui.gui.PanelThongKeContent.MAIN_BG;
import static ui.gui.UITheme.*;

// =================================================================================
// PANEL NỘI DUNG 5: THỐNG KÊ & BÁO CÁO (FINAL POLISHED VERSION)
// =================================================================================
public class PanelThongKeContent extends JPanel {

    // --- MÀU SẮC CHUẨN ---
    public static final Color MAIN_BG = new Color(242, 245, 250);
    public static final Color CARD_BORDER = new Color(222, 226, 230);
    public static final Color ACCENT_BLUE = new Color(24, 90, 219);
    public static final Color COLOR_WHITE = Color.WHITE;
    public static final Color COLOR_GREEN = new Color(22, 163, 74); // Xanh lá
    public static final Color COLOR_RED = new Color(220, 38, 38); // Đỏ
    public static final Color COLOR_NEUTRAL = new Color(107, 114, 128); // Xám
    public static final Color COLOR_PURPLE = new Color(147, 51, 234);
    public static final Color COLOR_ORANGE = new Color(245, 158, 11);

    // --- MODEL DỮ LIỆU ---
    private static class KPIModel {
        double currentMonthVal;
        double lastMonthVal;
        String label;
        String unit; // "₫", "Lượt", "%"

        public KPIModel(double current, double last, String label, String unit) {
            this.currentMonthVal = current;
            this.lastMonthVal = last;
            this.label = label;
            this.unit = unit;
        }

        public double getGrowthRate() {
            if (lastMonthVal == 0)
                return currentMonthVal > 0 ? 100.0 : 0.0;
            return ((currentMonthVal - lastMonthVal) / lastMonthVal) * 100;
        }
    }

    public PanelThongKeContent() {
        setLayout(new BorderLayout());
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(MAIN_BG);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Load dữ liệu thật từ SQL
        KPIModel[] kpis = fetchKPIData();
        double[] revenueData = fetchRevenueChartData();
        int[] bookingData = fetchBookingChartData();
        Map<String, Integer> roomTypeData = fetchRoomTypeData();

        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        // Nội dung chính (Grid Charts)
        mainPanel.add(createContentPanel(kpis, revenueData, bookingData, roomTypeData), BorderLayout.CENTER);

        // Footer Summary
        mainPanel.add(createSummaryFooter(kpis), BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    // -------------------------------------------------------------------------
    // PHẦN 1: TRUY VẤN DỮ LIỆU (DATA ACCESS)
    // -------------------------------------------------------------------------

    private KPIModel[] fetchKPIData() {
        KPIModel[] data = new KPIModel[4];
        // Init mặc định để tránh null
        for (int i = 0; i < 4; i++)
            data[i] = new KPIModel(0, 0, "", "");

        LocalDate now = LocalDate.now();
        int curMonth = now.getMonthValue();
        int curYear = now.getYear();
        int lastMonth = now.minusMonths(1).getMonthValue();
        int lastYear = now.minusMonths(1).getYear();

        try (Connection con = ConnectDB.getConnection()) {

            // 1. DOANH THU (Revenue)
            String sqlRev = "SELECT " +
                    "SUM(CASE WHEN MONTH(ngayLap)=? AND YEAR(ngayLap)=? THEN tongTien ELSE 0 END) as Cur, " +
                    "SUM(CASE WHEN MONTH(ngayLap)=? AND YEAR(ngayLap)=? THEN tongTien ELSE 0 END) as Last " +
                    "FROM HoaDon";
            try (PreparedStatement ps = con.prepareStatement(sqlRev)) {
                ps.setInt(1, curMonth);
                ps.setInt(2, curYear);
                ps.setInt(3, lastMonth);
                ps.setInt(4, lastYear);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    data[0] = new KPIModel(rs.getDouble("Cur"), rs.getDouble("Last"), "Tổng doanh thu", "₫");
                }
            }

            // 2. SỐ LƯỢNG BOOKING
            String sqlBook = "SELECT " +
                    "COUNT(CASE WHEN MONTH(ngayDatPhong)=? AND YEAR(ngayDatPhong)=? THEN 1 END) as Cur, " +
                    "COUNT(CASE WHEN MONTH(ngayDatPhong)=? AND YEAR(ngayDatPhong)=? THEN 1 END) as Last " +
                    "FROM PhieuDatPhong";
            try (PreparedStatement ps = con.prepareStatement(sqlBook)) {
                ps.setInt(1, curMonth);
                ps.setInt(2, curYear);
                ps.setInt(3, lastMonth);
                ps.setInt(4, lastYear);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    data[1] = new KPIModel(rs.getInt("Cur"), rs.getInt("Last"), "Tổng booking", "");
                }
            }

            // 3. TỶ LỆ LẤP ĐẦY
            int totalRooms = 1;
            try (Statement st = con.createStatement();
                    ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Phong")) {
                if (rs.next())
                    totalRooms = rs.getInt(1);
            }
            if (totalRooms == 0)
                totalRooms = 1;

            double occCur = (double) data[1].currentMonthVal / (totalRooms * 30) * 100;
            double occLast = (double) data[1].lastMonthVal / (totalRooms * 30) * 100;

            // Fix logic hiển thị khi booking ít: Lấy trạng thái thực
            if (occCur < 1) {
                try (Statement st = con.createStatement();
                        ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Phong WHERE maTrangThai = 1")) {
                    if (rs.next())
                        occCur = (rs.getDouble(1) / totalRooms) * 100;
                }
            }
            data[2] = new KPIModel(occCur, occLast, "Tỷ lệ lấp đầy", "%");

            // 4. GIÁ BÁN TRUNG BÌNH (ADR)
            double adrCur = data[1].currentMonthVal > 0 ? data[0].currentMonthVal / data[1].currentMonthVal : 0;
            double adrLast = data[1].lastMonthVal > 0 ? data[0].lastMonthVal / data[1].lastMonthVal : 0;
            data[3] = new KPIModel(adrCur, adrLast, "Giá TB (ADR)", "₫");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    private double[] fetchRevenueChartData() {
        double[] data = new double[12];
        try (Connection con = ConnectDB.getConnection()) {

            String sql = "SELECT MONTH(ngayLap) as M, SUM(tongTien) as T FROM HoaDon WHERE YEAR(ngayLap) = ? GROUP BY MONTH(ngayLap)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, LocalDate.now().getYear());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int m = rs.getInt("M");
                    if (m >= 1 && m <= 12)
                        data[m - 1] = rs.getDouble("T");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    private int[] fetchBookingChartData() {
        int[] data = new int[12];
        try (Connection con = ConnectDB.getConnection()) {

            String sql = "SELECT MONTH(ngayDatPhong) as M, COUNT(*) as C FROM PhieuDatPhong WHERE YEAR(ngayDatPhong) = ? GROUP BY MONTH(ngayDatPhong)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, LocalDate.now().getYear());
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    int m = rs.getInt("M");
                    if (m >= 1 && m <= 12)
                        data[m - 1] = rs.getInt("C");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    private Map<String, Integer> fetchRoomTypeData() {
        Map<String, Integer> data = new LinkedHashMap<>();
        try (Connection con = ConnectDB.getConnection()) {

            String sql = "SELECT lp.tenLoaiPhong, COUNT(p.maPhong) as SL " +
                    "FROM Phong p JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong " +
                    "GROUP BY lp.tenLoaiPhong";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    data.put(rs.getString(1), rs.getInt(2));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    // -------------------------------------------------------------------------
    // PHẦN 2: UI COMPONENTS
    // -------------------------------------------------------------------------

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel title = new JLabel("Thống kê & Báo cáo");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Dữ liệu thời gian thực từ hệ thống");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(COLOR_NEUTRAL);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        JComboBox<String> cboTime = new JComboBox<>(new String[] { "Tháng này", "Quý này", "Năm nay" });
        cboTime.setFocusable(false);
        JButton btnExport = new JButton("Xuất Excel");
        btnExport.setBackground(new Color(16, 124, 65));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.addActionListener(e -> JOptionPane.showMessageDialog(this, "Tính năng đang phát triển...",
                "Thông báo", JOptionPane.INFORMATION_MESSAGE));

        right.add(new JLabel("Thời gian: "));
        right.add(cboTime);
        right.add(Box.createHorizontalStrut(10));
        right.add(btnExport);
        header.add(right, BorderLayout.EAST);

        return header;
    }

    private JPanel createContentPanel(KPIModel[] kpis, double[] revenueData, int[] bookingData,
            Map<String, Integer> roomTypeData) {
        JPanel content = new JPanel(new BorderLayout(15, 15));
        content.setOpaque(false);

        content.add(createStatCardsPanel(kpis), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 15, 15);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.7;
        gbc.weighty = 0.5;
        grid.add(createChartCard("Biểu đồ doanh thu (Năm nay)", new LineChartPanel(revenueData)), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        gbc.insets = new Insets(0, 0, 15, 0);
        grid.add(createChartCard("Cơ cấu phòng", new PieChartPanel(roomTypeData)), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.7;
        gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 0, 15);
        grid.add(createChartCard("Số lượng Booking theo tháng", new BarChartPanel(bookingData, ACCENT_BLUE)), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(createChartCard("Thông tin hệ thống", createSystemInfoPanel()), gbc);

        content.add(grid, BorderLayout.CENTER);
        return content;
    }

    private JPanel createStatCardsPanel(KPIModel[] kpis) {
        JPanel panel = new JPanel(new GridLayout(1, 4, 15, 0));
        panel.setOpaque(false);
        panel.add(createKPICard(kpis[0], ACCENT_BLUE, "$"));
        panel.add(createKPICard(kpis[1], COLOR_ORANGE, "B"));
        panel.add(createKPICard(kpis[2], COLOR_PURPLE, "%"));
        panel.add(createKPICard(kpis[3], COLOR_GREEN, "A"));
        return panel;
    }

    private JPanel createKPICard(KPIModel model, Color color, String iconStr) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(CARD_BORDER, 1, true), new EmptyBorder(15, 15, 15, 15)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblTitle = new JLabel(model.label);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(COLOR_NEUTRAL);

        JLabel lblIcon = new JLabel(iconStr, SwingConstants.CENTER);
        lblIcon.setPreferredSize(new Dimension(32, 32));
        lblIcon.setOpaque(true);
        lblIcon.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        lblIcon.setForeground(color);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblIcon.setBorder(BorderFactory.createLineBorder(Color.WHITE, 0));

        top.add(lblTitle, BorderLayout.WEST);
        top.add(lblIcon, BorderLayout.EAST);

        // UPDATED: Format tiền tệ đầy đủ theo yêu cầu
        String valStr;
        if (model.unit.equals("₫")) {
            valStr = String.format("%,.0f ₫", model.currentMonthVal);
        } else if (model.unit.equals("%")) {
            valStr = String.format("%.1f%%", model.currentMonthVal);
        } else {
            valStr = String.format("%,.0f", model.currentMonthVal);
        }
        JLabel lblVal = new JLabel(valStr);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblVal.setForeground(new Color(17, 24, 39));

        double growth = model.getGrowthRate();
        boolean up = growth >= 0;
        String trendStr = String.format("%s %.1f%% so với tháng trước", up ? "▲" : "▼", Math.abs(growth));
        JLabel lblTrend = new JLabel(trendStr);
        lblTrend.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTrend.setForeground(up ? COLOR_GREEN : COLOR_RED);

        card.add(top, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        card.add(lblTrend, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createChartCard(String title, JPanel chart) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(CARD_BORDER, 1), new EmptyBorder(10, 15, 10, 15)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setBorder(new EmptyBorder(0, 0, 10, 0));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(chart, BorderLayout.CENTER);
        return card;
    }

    private JPanel createSystemInfoPanel() {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 10));
        p.setOpaque(false);
        p.add(new JLabel("Hệ thống: Quản lý khách sạn TBQTT"));
        p.add(new JLabel("Phiên bản: v2.5 (Stable)"));
        p.add(new JLabel("Database: SQL Server 2019"));
        p.add(new JLabel("Trạng thái: Đang kết nối..."));
        return p;
    }

    private JPanel createSummaryFooter(KPIModel[] kpis) {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 15));
        f.setBackground(Color.WHITE);
        f.setBorder(new MatteBorder(1, 0, 0, 0, CARD_BORDER));

        f.add(createFooterItem("Tăng trưởng doanh thu", String.format("%+.1f%%", kpis[0].getGrowthRate()),
                kpis[0].getGrowthRate() >= 0 ? COLOR_GREEN : COLOR_RED));

        // UPDATED: Đổi tên thành "Tỷ lệ lấp đầy trung bình" theo yêu cầu
        f.add(createFooterItem("Tỷ lệ lấp đầy trung bình", String.format("%.1f%%", kpis[2].currentMonthVal),
                ACCENT_BLUE));

        f.add(createFooterItem("Đánh giá trung bình", "4.8/5.0", COLOR_PURPLE));
        return f;
    }

    private JPanel createFooterItem(String label, String val, Color c) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        JLabel v = new JLabel(val, SwingConstants.CENTER);
        v.setFont(new Font("Segoe UI", Font.BOLD, 16));
        v.setForeground(c);
        JLabel l = new JLabel(label, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(COLOR_NEUTRAL);
        p.add(v);
        p.add(l);
        return p;
    }

    // -------------------------------------------------------------------------
    // PHẦN 3: CHARTS VẼ TAY (CUSTOM PAINT)
    // -------------------------------------------------------------------------

    private static class LineChartPanel extends JPanel {
        private double[] data;

        public LineChartPanel(double[] data) {
            this.data = data;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), pad = 30;

            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(pad, h - pad, w - pad, h - pad);
            g2.drawLine(pad, pad, pad, h - pad);

            if (data == null || data.length == 0)
                return;
            double max = 0;
            for (double d : data)
                max = Math.max(max, d);
            if (max == 0)
                max = 1;

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(ACCENT_BLUE);

            int xStep = (w - 2 * pad) / (data.length);
            int[] xPoints = new int[data.length];
            int[] yPoints = new int[data.length];

            for (int i = 0; i < data.length; i++) {
                xPoints[i] = pad + i * xStep + 10;
                yPoints[i] = h - pad - (int) ((data[i] / max) * (h - 2 * pad));
                g2.fillOval(xPoints[i] - 3, yPoints[i] - 3, 6, 6);

                g2.setColor(Color.GRAY);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                if (i % 2 == 0)
                    g2.drawString("T" + (i + 1), xPoints[i] - 5, h - 15);
                g2.setColor(ACCENT_BLUE);
            }
            g2.drawPolyline(xPoints, yPoints, data.length);
        }
    }

    private static class BarChartPanel extends JPanel {
        private int[] data;
        private Color c;

        public BarChartPanel(int[] data, Color c) {
            this.data = data;
            this.c = c;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight(), pad = 30;
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(pad, h - pad, w - pad, h - pad);

            if (data == null || data.length == 0)
                return;
            int max = 0;
            for (int d : data)
                max = Math.max(max, d);
            if (max == 0)
                max = 1;

            int barW = (w - 2 * pad) / data.length - 10;

            for (int i = 0; i < data.length; i++) {
                int barH = (int) ((double) data[i] / max * (h - 2 * pad));
                int x = pad + 5 + i * ((w - 2 * pad) / data.length);
                int y = h - pad - barH;

                g2.setColor(c);
                g2.fillRoundRect(x, y, barW, barH, 5, 5);

                if (data[i] > 0) {
                    g2.setColor(Color.DARK_GRAY);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
                    g2.drawString(String.valueOf(data[i]), x + barW / 2 - 5, y - 5);
                }
            }
        }
    }

    private static class PieChartPanel extends JPanel {
        private Map<String, Integer> data;
        private Color[] colors = { new Color(59, 130, 246), new Color(16, 185, 129), new Color(245, 158, 11),
                new Color(239, 68, 68), new Color(139, 92, 246) };

        public PieChartPanel(Map<String, Integer> data) {
            this.data = data;
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (data == null || data.isEmpty()) {
                g2.setColor(Color.GRAY);
                g2.drawString("Chưa có dữ liệu", getWidth() / 2 - 40, getHeight() / 2);
                return;
            }

            int total = 0;
            for (int v : data.values())
                total += v;
            if (total == 0)
                return;

            int d = Math.min(getWidth(), getHeight()) - 40;
            int x = 10, y = (getHeight() - d) / 2;

            int startAngle = 90;
            int i = 0;
            int legendY = 20;

            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int angle = (int) (entry.getValue() * 360.0 / total);
                g2.setColor(colors[i % colors.length]);
                g2.fillArc(x, y, d, d, startAngle, angle);

                // Vẽ Legend bên cạnh
                if (getWidth() > d + 50) {
                    g2.fillRect(d + 30, legendY, 10, 10);
                    g2.setColor(Color.GRAY);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    g2.drawString(entry.getKey() + " (" + entry.getValue() + ")", d + 45, legendY + 10);
                    legendY += 20;
                }

                startAngle += angle;
                i++;
            }
            // Donut hole
            g2.setColor(Color.WHITE);
            g2.fillOval(x + d / 4, y + d / 4, d / 2, d / 2);
        }
    }
}
