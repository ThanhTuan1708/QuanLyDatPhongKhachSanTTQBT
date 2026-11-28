package ui.gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import connectDB.ConnectDB;
import entity.NhanVien;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import static ui.gui.PanelThongKeContent.MAIN_BG;
import static ui.gui.UITheme.*;

// =================================================================================
// PANEL 1: DASHBOARD QUẢN LÝ (FINAL FIXED: ADR SO SÁNH NGÀY + BIỂU ĐỒ CÓ TRỤC
// Y)
// =================================================================================
public class PanelQuanLyContent extends JPanel {
    // --- 1. KHAI BÁO CÁC HẰNG SỐ MÀU SẮC & FONT ---
    private static final Color MAIN_BG = new Color(245, 247, 251);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color TEXT_GRAY = new Color(100, 116, 139);
    private static final Color PRIMARY_COLOR = new Color(59, 130, 246);

    private static final Color SUCCESS_BG = new Color(220, 252, 231);
    private static final Color SUCCESS_TEXT = new Color(22, 163, 74);
    private static final Color INFO_BG = new Color(219, 234, 254);
    private static final Color INFO_TEXT = new Color(37, 99, 235);
    private static final Color WARNING_BG = new Color(254, 243, 199);
    private static final Color WARNING_TEXT = new Color(217, 119, 6);

    // Màu cho biểu đồ
    private static final Color CHART_FILL_COLOR = new Color(239, 68, 68, 30);
    private static final Color CHART_LINE_COLOR = new Color(239, 68, 68);

    // Font chữ
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_BIG = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_TEXT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // --- BIẾN DỮ LIỆU ---
    private double doanhThuNgay = 0;
    private double doanhThuHomQua = 0;
    private int soHoaDonHomNay = 0;

    private int totalRoom = 0, bookedRoom = 0, cleanRoom = 0, dirtyRoom = 0, maintenanceRoom = 0;

    // [SỬA 1] Đổi tên biến từ adrThangTruoc -> adrHomQua
    private double adrHomQua = 0;

    private int[] peakHourData = new int[24];
    private DefaultTableModel staffModel;
    private JTable tableStaff;

    public PanelQuanLyContent() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(30, 40, 30, 40));

        // Khởi tạo model bảng
        String[] cols = { "Mã NV", "Nhân viên", "Vị trí", "Ca làm việc", "Trạng thái" };
        staffModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        fetchRealDataFromSQL();

        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Quản Lý Khách Sạn");
        title.setFont(FONT_HEADER);
        title.setForeground(TEXT_DARK);

        String todayStr = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy").format(LocalDate.now());
        JLabel sub = new JLabel("Tổng quan vận hành ngày hôm nay: " + todayStr);
        sub.setFont(FONT_TEXT);
        sub.setForeground(TEXT_GRAY);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(sub);
        header.add(titleBox, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // 2. Body
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(25, 0, 0, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.22;
        body.add(createKPISection(), gbc);
        gbc.gridy = 1;
        gbc.weighty = 0.78;
        body.add(createMainSplitSection(), gbc);
        add(body, BorderLayout.CENTER);
    }

    public void setProfileName(String name, String role) {
    }

    // --- FETCH DATA ---
    private void fetchRealDataFromSQL() {
        try (Connection con = ConnectDB.getConnection()) {

            // 1. Room Status
            String sqlRoom = "SELECT maTrangThai, COUNT(*) as sl FROM Phong GROUP BY maTrangThai";
            try (PreparedStatement ps = con.prepareStatement(sqlRoom); ResultSet rs = ps.executeQuery()) {
                totalRoom = 0;
                bookedRoom = 0;
                cleanRoom = 0;
                dirtyRoom = 0;
                maintenanceRoom = 0;
                while (rs.next()) {
                    int stt = rs.getInt("maTrangThai");
                    int count = rs.getInt("sl");
                    totalRoom += count;
                    if (stt == 0)
                        cleanRoom += count;
                    else if (stt == 1)
                        bookedRoom += count;
                    else if (stt == 2)
                        dirtyRoom += count;
                    else if (stt == 3)
                        maintenanceRoom += count;
                }
            }

            // 2. Doanh thu & Hóa đơn HÔM NAY
            String sqlDT = "SELECT SUM(tongTien) as DT, COUNT(*) as SL FROM HoaDon WHERE CAST(ngayLap AS DATE) = CAST(GETDATE() AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlDT); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    doanhThuNgay = rs.getDouble("DT");
                    soHoaDonHomNay = rs.getInt("SL");
                }
            }

            // 3. Doanh thu HÔM QUA
            String sqlDTLast = "SELECT SUM(tongTien) as DT FROM HoaDon WHERE CAST(ngayLap AS DATE) = CAST(DATEADD(day, -1, GETDATE()) AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlDTLast); ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    doanhThuHomQua = rs.getDouble("DT");
            }

            // 4. [SỬA LOGIC] ADR HÔM QUA (Không lấy tháng trước nữa)
            // Lấy trung bình giá hóa đơn của ngày hôm qua
            String sqlADRLast = "SELECT AVG(tongTien) as ADR FROM HoaDon WHERE CAST(ngayLap AS DATE) = CAST(DATEADD(day, -1, GETDATE()) AS DATE)";
            try (PreparedStatement ps = con.prepareStatement(sqlADRLast); ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    adrHomQua = rs.getDouble("ADR");
            }

            // 5. Peak Hour
            String sqlChart = "SELECT DATEPART(HOUR, ngayNhanPhong) as Gio, COUNT(*) as SoLuong FROM PhieuDatPhong WHERE CAST(ngayNhanPhong AS DATE) = CAST(GETDATE() AS DATE) GROUP BY DATEPART(HOUR, ngayNhanPhong) "
                    +
                    "UNION ALL " +
                    "SELECT DATEPART(HOUR, ngayTraPhong) as Gio, COUNT(*) as SoLuong FROM PhieuDatPhong WHERE CAST(ngayTraPhong AS DATE) = CAST(GETDATE() AS DATE) GROUP BY DATEPART(HOUR, ngayTraPhong)";
            Arrays.fill(peakHourData, 0);
            try (PreparedStatement ps = con.prepareStatement(sqlChart); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int h = rs.getInt("Gio");
                    int count = rs.getInt("SoLuong");
                    if (h >= 0 && h < 24)
                        peakHourData[h] += count;
                }
            }

            // 6. Staff List
            String sqlNV = "SELECT nv.maNV, nv.hoTen, nv.maLoaiNV, llv.caLam, llv.gioBatDau, llv.gioKetThuc, llv.trangThai "
                    +
                    "FROM NhanVien nv LEFT JOIN LichLamViec llv ON nv.maNV = llv.maNV AND llv.ngayLam = CAST(GETDATE() AS DATE)";
            staffModel.setRowCount(0);
            try (PreparedStatement ps = con.prepareStatement(sqlNV); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String maNV = rs.getString("maNV");
                    String ten = rs.getString("hoTen");
                    int loai = rs.getInt("maLoaiNV");
                    String chucVu = (loai == 2) ? "Quản lý" : "Lễ tân";
                    String thoiGian = (rs.getTime("gioBatDau") != null)
                            ? rs.getTime("gioBatDau").toString().substring(0, 5) + " - "
                                    + rs.getTime("gioKetThuc").toString().substring(0, 5)
                            : "--:--";
                    String trangThai = rs.getString("trangThai");
                    if (trangThai == null) {
                        trangThai = "Chưa có lịch";
                        thoiGian = "";
                    }
                    staffModel.addRow(new Object[] { maNV, ten, chucVu, thoiGian, trangThai });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --- UI COMPONENTS ---
    private JPanel createKPISection() {
        JPanel p = new JPanel(new GridLayout(1, 4, 20, 0));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(0, 160));
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        String dtStr = df.format(doanhThuNgay) + " ₫";

        double revenueTrend = doanhThuHomQua > 0 ? ((doanhThuNgay - doanhThuHomQua) / doanhThuHomQua * 100) : 100;
        String revTrendStr = (revenueTrend >= 0 ? "▲ +" : "▼ ") + String.format("%.1f", revenueTrend) + "%";
        String revTrendColor = revenueTrend >= 0 ? "#16a34a" : "#dc2626";

        // [SỬA LOGIC] Tính ADR hôm nay so với HÔM QUA
        double adrToday = bookedRoom > 0 ? (doanhThuNgay / bookedRoom) : 0;
        double adrTrend = adrHomQua > 0 ? ((adrToday - adrHomQua) / adrHomQua * 100) : 0;
        String adrTrendStr = (adrTrend >= 0 ? "▲ +" : "▼ ") + String.format("%.1f", adrTrend) + "%";
        String adrTrendColor = adrTrend >= 0 ? "#16a34a" : "#dc2626";

        double revPar = totalRoom > 0 ? (doanhThuNgay / totalRoom) : 0;

        // 1. DOANH THU
        String revSub = String.format(
                "<html><font color='%s'><b>%s</b></font> so với hôm qua<br><b>%d</b> hóa đơn đã xong</html>",
                revTrendColor, revTrendStr, soHoaDonHomNay);
        JPanel cardRev = createCard("Doanh thu hôm nay", dtStr, revSub, "money", INFO_BG, INFO_TEXT);
        cardRev.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardRev.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showRevenueDetailDialog();
            }
        });
        p.add(cardRev);

        // 2. LẤP ĐẦY
        int emptyRoom = totalRoom - bookedRoom;
        JPanel cardOcc = createDetailedOccupancyCard(bookedRoom, emptyRoom, totalRoom);
        cardOcc.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardOcc.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showOccupancyDetailsDialog();
            }
        });
        p.add(cardOcc);

        // 3. ADR (GIÁ TB) - [SỬA TEXT HIỂN THỊ]
        String adrSub = String.format(
                "<html><font color='%s'><b>%s</b></font> so với hôm qua<br><font size='2' color='gray'>(Chỉ tính phòng đã check-out)</font></html>",
                adrTrendColor, adrTrendStr);
        JPanel cardADR = createCard("ADR (Giá TB/phòng)", df.format(adrToday) + " ₫", adrSub, "tag", SUCCESS_BG,
                SUCCESS_TEXT);
        cardADR.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardADR.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPriceAnalysisDialog();
            }
        });
        p.add(cardADR);

        // 4. RevPAR
        String revParSub = "<html>DT / Tổng phòng<br>🎯 Mục tiêu: <b>500.000 ₫</b></html>";
        JPanel cardRevPar = createCard("RevPAR", df.format(revPar) + " ₫", revParSub, "chart", WARNING_BG,
                WARNING_TEXT);
        cardRevPar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cardRevPar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPriceAnalysisDialog();
            }
        });
        p.add(cardRevPar);

        return p;
    }

    // ... [GIỮ NGUYÊN HÀM createDetailedOccupancyCard và createLegendRow] ...
    private JPanel createDetailedOccupancyCard(int booked, int empty, int total) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 20, Color.WHITE);
        card.setBorder(new EmptyBorder(15, 20, 15, 15));
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(45, 45));
        iconBox.setMaximumSize(new Dimension(45, 45));
        iconBox.setBackground(new Color(243, 232, 255));
        iconBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        iconBox.add(new JLabel(new AppIcon("bed", 24, new Color(147, 51, 234))));
        int percent = total > 0 ? (booked * 100 / total) : 0;
        JLabel lblPercent = new JLabel(percent + "%");
        lblPercent.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblPercent.setForeground(TEXT_DARK);
        lblPercent.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTitle = new JLabel("Tỷ lệ lấp đầy");
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTitle.setForeground(TEXT_GRAY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        leftPanel.add(iconBox);
        leftPanel.add(Box.createVerticalStrut(15));
        leftPanel.add(lblPercent);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(lblTitle);
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);
        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight());
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2.setColor(new Color(229, 231, 235));
                g2.fillOval(x, y, size, size);
                g2.setColor(new Color(168, 85, 247));
                int angle = (int) (3.6 * percent);
                g2.fillArc(x, y, size, size, 90, -angle);
                g2.setColor(Color.WHITE);
                int innerSize = (int) (size * 0.6);
                g2.fillOval(x + (size - innerSize) / 2, y + (size - innerSize) / 2, innerSize, innerSize);
            }
        };
        chart.setPreferredSize(new Dimension(70, 70));
        chart.setOpaque(false);
        JPanel legend = new JPanel(new GridLayout(2, 1, 0, 5));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(0, 10, 0, 0));
        legend.add(createLegendRow(booked + " đã đặt", new Color(168, 85, 247)));
        legend.add(createLegendRow(empty + " trống", new Color(156, 163, 175)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        rightPanel.add(chart, gbc);
        gbc.gridx = 1;
        rightPanel.add(legend, gbc);
        card.add(leftPanel, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }

    private JPanel createLegendRow(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JLabel colorBox = new JLabel();
        colorBox.setOpaque(true);
        colorBox.setBackground(color);
        colorBox.setPreferredSize(new Dimension(10, 10));
        JLabel lblText = new JLabel(text);
        lblText.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblText.setForeground(TEXT_DARK);
        p.add(colorBox);
        p.add(lblText);
        return p;
    }

    private JPanel createMainSplitSection() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        gbc.gridx = 0;
        gbc.weightx = 0.65;
        gbc.insets = new Insets(0, 0, 0, 20);
        p.add(createStaffSchedulePanel(), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.35;
        gbc.insets = new Insets(0, 0, 0, 0);
        p.add(createRightSideStats(), gbc);
        return p;
    }

    private JPanel createStaffSchedulePanel() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 20, Color.WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel title = new JLabel("Lịch làm việc hôm nay (Click để xem chi tiết)");
        title.setFont(FONT_TITLE);
        title.setBorder(new EmptyBorder(0, 0, 15, 0));
        card.add(title, BorderLayout.NORTH);
        tableStaff = new JTable(staffModel);
        tableStaff.setRowHeight(55);
        tableStaff.setShowVerticalLines(false);
        tableStaff.setGridColor(new Color(240, 240, 240));
        tableStaff.setFont(FONT_TEXT);
        tableStaff.getTableHeader().setBackground(Color.WHITE);
        tableStaff.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableStaff.getColumnModel().getColumn(0).setMinWidth(0);
        tableStaff.getColumnModel().getColumn(0).setMaxWidth(0);
        tableStaff.getColumnModel().getColumn(0).setWidth(0);
        tableStaff.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                String name = v.toString();
                String initial = name.length() > 0
                        ? name.substring(name.lastIndexOf(" ") + 1).substring(0, 1).toUpperCase()
                        : "?";
                JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
                p.setOpaque(true);
                p.setBackground(s ? t.getSelectionBackground() : Color.WHITE);
                p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
                JLabel avatar = new JLabel(initial, SwingConstants.CENTER);
                avatar.setPreferredSize(new Dimension(32, 32));
                avatar.setOpaque(true);
                avatar.setBackground(new Color(219, 234, 254));
                avatar.setForeground(PRIMARY_COLOR);
                avatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
                p.add(avatar);
                p.add(new JLabel(name));
                return p;
            }
        });
        tableStaff.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableStaff.getSelectedRow();
                if (row != -1) {
                    String maNV = tableStaff.getModel().getValueAt(row, 0).toString();
                    String tenNV = tableStaff.getModel().getValueAt(row, 1).toString();
                    showStaffScheduleDialog(maNV, tenNV);
                }
            }
        });
        JScrollPane sp = new JScrollPane(tableStaff);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRightSideStats() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 20));
        p.setOpaque(false);
        // Peak Hour Chart
        RoundedPanel chartCard = new RoundedPanel(new BorderLayout(), 20, Color.WHITE);
        chartCard.setBorder(new EmptyBorder(20, 20, 20, 20));
        chartCard.add(new JLabel("Lưu lượng khách (Hôm nay)", JLabel.LEFT), BorderLayout.NORTH);
        PeakHourChart chart = new PeakHourChart(peakHourData);
        chartCard.add(chart, BorderLayout.CENTER);
        chartCard.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chartCard.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showPeakHourDetails();
            }
        });
        // Room Status
        RoundedPanel status = new RoundedPanel(new BorderLayout(), 20, Color.WHITE);
        status.setBorder(new EmptyBorder(20, 20, 20, 20));
        status.add(new JLabel("Tình trạng phòng (Hiện tại)", JLabel.LEFT), BorderLayout.NORTH);
        JPanel statList = new JPanel(new GridLayout(3, 1, 0, 10));
        statList.setOpaque(false);
        statList.setBorder(new EmptyBorder(15, 0, 0, 0));
        statList.add(createStatusRow("⌂ Sạch sẽ", String.valueOf(cleanRoom), SUCCESS_BG, SUCCESS_TEXT,
                () -> showRoomListDialog("Phòng sạch sẽ (Trống)", 0)));
        statList.add(createStatusRow("⌂ Cần dọn", String.valueOf(dirtyRoom), WARNING_BG, WARNING_TEXT,
                () -> showRoomListDialog("Phòng cần dọn", 2)));
        statList.add(createStatusRow("⌂ Bảo trì", String.valueOf(maintenanceRoom), new Color(255, 237, 213),
                new Color(194, 65, 12), () -> showRoomListDialog("Phòng bảo trì", 3)));
        status.add(statList, BorderLayout.CENTER);
        p.add(chartCard);
        p.add(status);
        return p;
    }

    // ... [GIỮ NGUYÊN CÁC HELPER COMPONENTS: createCard, createStatusRow] ...
    private JPanel createCard(String title, String value, String subText, String iconName, Color iconBg,
            Color iconFg) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 20, Color.WHITE);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setPreferredSize(new Dimension(45, 45));
        iconBox.setBackground(iconBg);
        iconBox.add(new JLabel(new AppIcon(iconName, 24, iconFg)));
        header.add(iconBox, BorderLayout.WEST);
        JPanel content = new JPanel(new GridLayout(3, 1));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(15, 0, 0, 0));
        JLabel val = new JLabel(value);
        val.setFont(FONT_BIG);
        val.setForeground(TEXT_DARK);
        JLabel tit = new JLabel(title);
        tit.setFont(FONT_TEXT);
        tit.setForeground(TEXT_GRAY);
        JLabel sub = new JLabel(subText);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(100, 116, 139));
        content.add(val);
        content.add(tit);
        content.add(sub);
        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatusRow(String label, String count, Color bg, Color fg, Runnable onClick) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(FONT_TEXT);
        l.setForeground(TEXT_DARK);
        JLabel c = new JLabel(" " + count + " ");
        c.setOpaque(true);
        c.setBackground(bg);
        c.setForeground(fg);
        c.setFont(FONT_BOLD);
        p.add(l, BorderLayout.WEST);
        p.add(c, BorderLayout.EAST);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 240, 240)));
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onClick != null)
                    onClick.run();
            }
        });
        return p;
    }

    // ... [GIỮ NGUYÊN CÁC HÀM DRILL DOWN] ...
    private void showDrillDownDialog(String title, JComponent content, int width, int height) {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        d.setSize(width, height);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());
        d.add(new JScrollPane(content), BorderLayout.CENTER);
        d.setVisible(true);
    }

    private void showRevenueDetailDialog() {
        String[] cols = { "Mã HD", "Ngày lập", "Khách hàng", "Tổng tiền" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        String sql = "SELECT maHoaDon, ngayLap, maKH, tongTien FROM HoaDon WHERE CAST(ngayLap AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            while (rs.next()) {
                model.addRow(new Object[] { rs.getString(1), rs.getTime(2), rs.getString(3),
                        df.format(rs.getDouble(4)) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        showDrillDownDialog("Chi tiết doanh thu HÔM NAY", table, 600, 400);
    }

    private void showRoomListDialog(String title, int status) {
        String[] cols = { "Mã Phòng", "Loại Phòng", "Giá tiền" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        try (Connection con = ConnectDB.getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT p.maPhong, lp.tenLoaiPhong, p.giaTienMotDem FROM Phong p JOIN LoaiPhong lp ON p.maLoaiPhong=lp.maLoaiPhong WHERE p.maTrangThai=?")) {
            ps.setInt(1, status);
            ResultSet rs = ps.executeQuery();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            while (rs.next()) {
                model.addRow(new Object[] { rs.getString(1), rs.getString(2), df.format(rs.getDouble(3)) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        showDrillDownDialog(title, table, 500, 400);
    }

    private void showStaffScheduleDialog(String maNV, String tenNV) {
        String[] cols = { "Ngày", "Ca làm", "Giờ BĐ", "Giờ KT", "Trạng thái" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        String sql = "SELECT ngayLam, caLam, gioBatDau, gioKetThuc, trangThai FROM LichLamViec WHERE maNV=?";
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[] { rs.getDate(1), rs.getString(2), rs.getTime(3), rs.getTime(4),
                        rs.getString(5) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        showDrillDownDialog("Lịch làm việc: " + tenNV, table, 600, 350);
    }

    private void showPeakHourDetails() {
        String[] cols = { "Giờ", "Loại phiếu", "Phòng", "Khách hàng" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        String sql = "SELECT DATEPART(HOUR, ngayNhanPhong) as Gio, N'Check-in' as Loai, maPhong, maKH FROM PhieuDatPhong WHERE CAST(ngayNhanPhong AS DATE) = CAST(GETDATE() AS DATE) UNION ALL SELECT DATEPART(HOUR, ngayTraPhong) as Gio, N'Check-out' as Loai, maPhong, maKH FROM PhieuDatPhong WHERE CAST(ngayTraPhong AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(
                        new Object[] { rs.getInt(1) + "h00", rs.getString(2), rs.getString(3), rs.getString(4) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        showDrillDownDialog("Chi tiết lưu lượng khách HÔM NAY", table, 500, 400);
    }

    private void showPriceAnalysisDialog() {
        String[] cols = { "Loại phòng", "Giá niêm yết", "Số lượng phòng" };
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        String sql = "SELECT lp.tenLoaiPhong, AVG(p.giaTienMotDem), COUNT(p.maPhong) FROM Phong p JOIN LoaiPhong lp ON p.maLoaiPhong=lp.maLoaiPhong GROUP BY lp.tenLoaiPhong";
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            while (rs.next()) {
                model.addRow(new Object[] { rs.getString(1), df.format(rs.getDouble(2)), rs.getInt(3) });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        showDrillDownDialog("Phân tích giá phòng & Cơ cấu", table, 500, 300);
    }

    private void showOccupancyDetailsDialog() {
        JDialog d = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Chi tiết tình trạng phòng", true);
        d.setSize(650, 450);
        d.setLocationRelativeTo(this);
        d.setLayout(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JPanel pnlBooked = createRoomTableByStatus(1);
        tabbedPane.addTab("Đang có khách", new AppIcon("bed", 16, new Color(147, 51, 234)), pnlBooked);
        JPanel pnlEmpty = createRoomTableByStatus(0);
        tabbedPane.addTab("Phòng trống (Sạch)", new AppIcon("bed", 16, new Color(22, 163, 74)), pnlEmpty);
        d.add(tabbedPane, BorderLayout.CENTER);
        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> d.dispose());
        JPanel pnlBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtn.add(btnClose);
        d.add(pnlBtn, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private JPanel createRoomTableByStatus(int status) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.setBackground(Color.WHITE);
        String[] cols = { "Mã Phòng", "Loại Phòng", "Đơn giá", "Tầng" };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        String sql = "SELECT p.maPhong, lp.tenLoaiPhong, p.giaTienMotDem FROM Phong p JOIN LoaiPhong lp ON p.maLoaiPhong = lp.maLoaiPhong WHERE p.maTrangThai = ?";
        try (Connection con = ConnectDB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, status);
            ResultSet rs = ps.executeQuery();
            java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
            while (rs.next()) {
                String maPhong = rs.getString(1);
                String loaiPhong = rs.getString(2);
                String gia = df.format(rs.getDouble(3));
                String tang = maPhong.length() > 1 ? maPhong.substring(1, 2) : "1";
                model.addRow(new Object[] { maPhong, loaiPhong, gia, "Tầng " + tang });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setShowVerticalLines(false);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Color.WHITE);
        p.add(sp, BorderLayout.CENTER);
        JLabel lblCount = new JLabel("Tổng số lượng: " + model.getRowCount() + " phòng");
        lblCount.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblCount.setBorder(new EmptyBorder(5, 5, 0, 0));
        p.add(lblCount, BorderLayout.SOUTH);
        return p;
    }

    // --- SUB CLASSES ---

    // [SỬA 2] CẬP NHẬT CLASS PeakHourChart ĐỂ VẼ TRỤC Y (SỐ LƯỢNG)
    private static class PeakHourChart extends JPanel {
        private final int[] data;

        public PeakHourChart(int[] data) {
            this.data = data;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            int padLeft = 40; // Tăng lề trái để hiện số trục Y
            int padBot = 25;
            int chartH = h - padBot - 15;
            int chartW = w - padLeft - 10;

            // Tìm max
            int maxVal = 1;
            for (int v : data)
                if (v > maxVal)
                    maxVal = v;

            // Vẽ lưới ngang và số trục Y (5 mốc)
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            for (int i = 0; i <= 4; i++) {
                int val = (int) Math.round(maxVal * i / 4.0); // 0, 25%, 50%...
                int yPos = 15 + chartH - (int) ((double) val / maxVal * chartH);

                // Vẽ số trục Y (bên trái)
                g2.setColor(TEXT_GRAY);
                g2.drawString(String.valueOf(val), 5, yPos + 4);

                // Vẽ dòng kẻ mờ
                g2.setColor(new Color(230, 230, 230));
                g2.drawLine(padLeft, yPos, w - 10, yPos);
            }

            // Vẽ trục X và Y chính
            g2.setColor(new Color(200, 200, 200));
            g2.drawLine(padLeft, 15, padLeft, h - padBot); // Trục Y
            g2.drawLine(padLeft, h - padBot, w - 10, h - padBot); // Trục X

            java.awt.geom.GeneralPath polyline = new java.awt.geom.GeneralPath();
            double xStep = (double) chartW / 23;

            // Điểm bắt đầu
            polyline.moveTo(padLeft, 15 + chartH - (int) ((double) data[0] / maxVal * chartH));

            // Vẽ đường biểu đồ
            for (int i = 0; i < 24; i++) {
                float x = padLeft + (float) (i * xStep);
                float y = 15 + chartH - (int) ((double) data[i] / maxVal * chartH);
                polyline.lineTo(x, y);

                // Vẽ số giờ trục X
                if (i % 4 == 0) {
                    g2.setColor(TEXT_GRAY);
                    g2.drawString(i + "h", x - 5, h - 5);
                }
            }

            // Tô màu vùng dưới
            java.awt.geom.GeneralPath area = (java.awt.geom.GeneralPath) polyline.clone();
            area.lineTo(padLeft + chartW, 15 + chartH);
            area.lineTo(padLeft, 15 + chartH);
            area.closePath();
            g2.setPaint(new GradientPaint(0, 15, CHART_FILL_COLOR, 0, h, new Color(255, 255, 255, 0)));
            g2.fill(area);

            // Vẽ đường line chính
            g2.setColor(CHART_LINE_COLOR);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(polyline);
        }
    }

    // ... [GIỮ NGUYÊN RoundedPanel và AppIcon] ...
    private static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(LayoutManager layout, int radius, Color bgColor) {
            super(layout);
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(230, 230, 230));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
    }

    private static class AppIcon implements Icon {
        private String type;
        private int size;
        private Color color;

        public AppIcon(String type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        public int getIconWidth() {
            return size;
        }

        public int getIconHeight() {
            return size;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, size - 4));
            String symbol = "●";
            if (type.equals("money"))
                symbol = "$";
            else if (type.equals("tag"))
                symbol = "🏷";
            else if (type.equals("chart"))
                symbol = "📈";
            else if (type.equals("bed"))
                symbol = "🛏";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(symbol, x + (size - fm.stringWidth(symbol)) / 2,
                    y + (size - fm.getHeight()) / 2 + fm.getAscent());
        }
    }
}
