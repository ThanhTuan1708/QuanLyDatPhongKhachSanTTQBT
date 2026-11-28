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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.DayOfWeek;
import java.util.*;
import java.util.List;
import static ui.gui.UITheme.*;

// =================================================================================
// PANEL NỘI DUNG 1: MÀN HÌNH DASHBOARD
// =================================================================================
public class PanelLeTanContent extends JPanel {
    private NhanVien nhanVien;
    private final Color STAT_BG_1 = new Color(218, 240, 255);
    private final Color STAT_BG_2 = new Color(230, 235, 255);
    private final Color STAT_BG_3 = new Color(255, 235, 240);
    private JLabel lblCheckIn;
    private JLabel lblCheckOut;

    public PanelLeTanContent(NhanVien nhanVienDangNhap) {
        this.nhanVien = nhanVienDangNhap; // Lưu nhân viên đăng nhập
        // CẬP NHẬT TRẠNG THÁI LỊCH TRONG SQL
        new LichLamViec_DAO().capNhatTrangThaiTheoNgay();

        // UPDATE maLichLam NGAY KHI MỞ UI
        NhiemVuCaLam_DAO nvDAO = new NhiemVuCaLam_DAO();
        nvDAO.capNhatMaLichLamHomNay(nhanVien.getMaNV());

        // --- Thiết lập cho JPanel này ---
        setLayout(new BorderLayout());
        setBackground(UITheme.MAIN_BG);
        setBorder(new EmptyBorder(18, 18, 18, 18));

        // --- Chỉ thêm Header và Content Panel ---
        add(createHeader(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);

    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Nhân viên Lễ tân");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM, yyyy");
        JLabel date = new JLabel(fmt.format(LocalDate.now()));
        date.setForeground(Color.GRAY);
        header.add(title, BorderLayout.WEST);
        header.add(date, BorderLayout.EAST);
        return header;
    }

    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        JPanel topZone = createTopProfileCard();
        topZone.setPreferredSize(new Dimension(Integer.MAX_VALUE, 100));
        content.add(topZone, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(12, 0, 12, 0);
        gc.fill = GridBagConstraints.BOTH;
        gc.gridwidth = 1;
        gc.gridx = 0;
        gc.weightx = 1.0;

        gc.gridy = 0;
        gc.weighty = 0.4;
        JPanel schedulePanel = createSchedulePanel(nhanVien.getMaNV());
        schedulePanel.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(14, 14, 14, 14)));
        schedulePanel.setBackground(Color.WHITE);
        centerPanel.add(schedulePanel, gc);

        gc.gridy = 1;
        gc.weighty = 0.6;
        JPanel bottomSection = new JPanel(new GridBagLayout());
        bottomSection.setOpaque(false);

        GridBagConstraints gc2 = new GridBagConstraints();
        gc2.fill = GridBagConstraints.BOTH;
        gc2.insets = new Insets(12, 0, 12, 12);

        gc2.gridx = 0;
        gc2.gridy = 0;
        gc2.weightx = 0.65;
        gc2.weighty = 1.0;
        bottomSection.add(createTasksPanel(), gc2);

        gc2.gridx = 1;
        gc2.weightx = 0.35;
        gc2.insets = new Insets(12, 0, 12, 0);
        bottomSection.add(createStatsPanel(), gc2);

        centerPanel.add(bottomSection, gc);
        content.add(centerPanel, BorderLayout.CENTER);
        return content;
    }

    private JPanel createTopProfileCard() {

        JPanel card = new JPanel(new BorderLayout(20, 0));
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(14, 14, 14, 14)));
        card.setBackground(Color.WHITE);

        // ===== LEFT: Avatar + Info =====
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        left.setOpaque(false);

        String tenNV = nhanVien != null ? nhanVien.getTenNV() : "Không rõ tên";
        String email = nhanVien != null ? nhanVien.getEmail() : "Không có email";
        String sdt = nhanVien != null ? nhanVien.getSoDT() : "Không có SĐT";
        String maNV = nhanVien != null ? nhanVien.getMaNV() : "N/A";

        String initials = "LT";
        if (tenNV != null && !tenNV.isBlank()) {
            String[] parts = tenNV.trim().split(" ");
            initials = parts[parts.length - 1].substring(0, 1).toUpperCase();
        }

        JLabel avatar = new JLabel(initials);
        avatar.setPreferredSize(new Dimension(64, 64));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(new Color(120, 150, 255));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 20));
        avatar.setBorder(new LineBorder(new Color(100, 120, 220), 2, true));
        left.add(avatar);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(tenNV);
        name.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel details = new JLabel(String.format(
                "<html>%s • %s • Mã NV: %s</html>", email, sdt, maNV));
        details.setForeground(Color.GRAY);
        details.setFont(new Font("SansSerif", Font.PLAIN, 12));

        info.add(name);
        info.add(Box.createVerticalStrut(4));
        info.add(details);
        left.add(info);

        // ===== RIGHT: Stats =====
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);

        PhieuDatPhong_DAO pdpDAO = new PhieuDatPhong_DAO();
        LichLamViec_DAO lichDAO = new LichLamViec_DAO();

        // Label PHẢI là field để reload
        lblCheckIn = new JLabel(String.valueOf(pdpDAO.demCheckInHomNay()));
        lblCheckOut = new JLabel(String.valueOf(pdpDAO.demCheckOutHomNay()));

        JLabel lblHours = new JLabel(
                String.valueOf(lichDAO.tinhTongGioLamTrongTuan(nhanVien.getMaNV())));

        JPanel boxHours = createStatBox(lblHours, "Giờ tuần này", STAT_BG_1);
        JPanel boxCheckIn = createStatBox(lblCheckIn, "Check-in", STAT_BG_2);
        JPanel boxCheckOut = createStatBox(lblCheckOut, "Check-out", STAT_BG_3);

        // Click → mở form → reload lại dashboard
        EventDashBoardLeTan.addStatBoxClickEvent(
                boxCheckIn, "checkin", this::reloadDashboardStats);

        EventDashBoardLeTan.addStatBoxClickEvent(
                boxCheckOut, "checkout", this::reloadDashboardStats);

        right.add(boxHours);
        right.add(boxCheckIn);
        right.add(boxCheckOut);

        card.add(left, BorderLayout.WEST);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    public void reloadDashboardStats() {

        // cập nhật trạng thái lịch theo ngày trong SQL
        new LichLamViec_DAO().capNhatTrangThaiTheoNgay();

        PhieuDatPhong_DAO pdpDAO = new PhieuDatPhong_DAO();

        lblCheckIn.setText(String.valueOf(pdpDAO.demCheckInHomNay()));
        lblCheckOut.setText(String.valueOf(pdpDAO.demCheckOutHomNay()));
        lblCheckInToday.setText(String.valueOf(pdpDAO.demCheckInHomNay()));
        lblCheckOutToday.setText(String.valueOf(pdpDAO.demCheckOutHomNay()));
    }

    private JPanel createSchedulePanel(String maNV) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);

        JLabel title = new JLabel("Lịch làm việc tuần này");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        wrap.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel();
        grid.setLayout(new BoxLayout(grid, BoxLayout.Y_AXIS));
        grid.setOpaque(false);

        LichLamViec_DAO dao = new LichLamViec_DAO();
        List<LichLamViec> list = dao.getLichLamTheoMaNV(maNV);

        LocalDate today = LocalDate.now();

        for (LichLamViec llv : list) {
            LocalDate ngayLam = llv.getNgayLam().toLocalDate();
            DayOfWeek dayOfWeek = ngayLam.getDayOfWeek();

            // Tạo panel cho từng ngày
            JPanel dayRow = new JPanel(new BorderLayout(15, 0));
            dayRow.setOpaque(true);
            dayRow.setBackground(Color.WHITE);
            dayRow.setBorder(new CompoundBorder(
                    new EmptyBorder(8, 8, 8, 8),
                    new LineBorder(new Color(240, 240, 245))));
            dayRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

            // --- Cột ngày ---
            JPanel dayCol = new JPanel();
            dayCol.setLayout(new BoxLayout(dayCol, BoxLayout.Y_AXIS));
            dayCol.setOpaque(false);
            dayCol.setPreferredSize(new Dimension(100, 40));

            JLabel dayName = new JLabel(formatDayName(dayOfWeek)); // "Thứ Hai", "Thứ Ba"...
            dayName.setFont(new Font("SansSerif", Font.BOLD, 12));
            JLabel dateLabel = new JLabel(ngayLam.format(DateTimeFormatter.ofPattern("dd/MM")));
            dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            dateLabel.setForeground(Color.GRAY);
            dayCol.add(dayName);
            dayCol.add(Box.createVerticalStrut(2));
            dayCol.add(dateLabel);
            dayRow.add(dayCol, BorderLayout.WEST);

            // --- Cột ca làm ---
            JPanel shiftCol = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            shiftCol.setOpaque(false);
            String timeRange = llv.getGioBatDau() + " - " + llv.getGioKetThuc();
            JLabel shift = new JLabel(llv.getCaLam() + " (" + timeRange + ")");
            shift.setFont(new Font("SansSerif", Font.PLAIN, 12));
            JLabel hours = new JLabel("  " + llv.getGioCong());
            hours.setFont(new Font("SansSerif", Font.PLAIN, 11));
            hours.setForeground(Color.GRAY);
            shiftCol.add(shift);
            shiftCol.add(hours);
            dayRow.add(shiftCol, BorderLayout.CENTER);

            // --- Cột trạng thái + tăng ca ---
            JPanel statusCol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            statusCol.setOpaque(false);
            statusCol.setPreferredSize(new Dimension(300, 40));

            JLabel tangCaLabel = new JLabel();
            if (llv.getTangCa() != null && !llv.getTangCa().isEmpty()) {
                tangCaLabel.setText("Tăng ca: " + llv.getTangCa());
                tangCaLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
                tangCaLabel.setForeground(new Color(200, 90, 10));
                statusCol.add(tangCaLabel);
            }

            JLabel status = new JLabel();
            status.setOpaque(true);
            status.setFont(new Font("SansSerif", Font.PLAIN, 11));
            status.setBorder(new EmptyBorder(4, 10, 4, 10));

            String tt;

            if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
                tt = "Nghỉ";
            } else if (ngayLam.isBefore(today)) {
                tt = "Hoàn thành";
            } else if (ngayLam.equals(today)) {
                tt = "Đang làm";
            } else {
                tt = "Sắp tới";
            }

            status.setText(tt);

            switch (tt) {
                case "Hoàn thành" -> {
                    status.setBackground(new Color(220, 255, 230));
                    status.setForeground(new Color(25, 120, 50));
                }
                case "Đang làm" -> {
                    status.setBackground(new Color(230, 245, 255));
                    status.setForeground(new Color(10, 90, 180));
                }
                case "Sắp tới" -> {
                    status.setBackground(new Color(245, 240, 255));
                    status.setForeground(new Color(120, 80, 160));
                }
                case "Nghỉ" -> {
                    status.setBackground(new Color(245, 245, 245));
                    status.setForeground(new Color(130, 130, 130));
                }
            }

            statusCol.add(status);
            dayRow.add(statusCol, BorderLayout.EAST);

            // --- Tô viền cho ngày hiện tại ---
            if (ngayLam.equals(today)) {
                dayRow.setBorder(new CompoundBorder(
                        new EmptyBorder(8, 8, 8, 8),
                        new LineBorder(new Color(100, 150, 255), 2, true)));
            }

            grid.add(dayRow);
            grid.add(Box.createVerticalStrut(6));
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        wrap.add(scroll, BorderLayout.CENTER);

        return wrap;
    }

    private String formatDayName(DayOfWeek day) {
        switch (day) {
            case MONDAY:
                return "Thứ Hai";
            case TUESDAY:
                return "Thứ Ba";
            case WEDNESDAY:
                return "Thứ Tư";
            case THURSDAY:
                return "Thứ Năm";
            case FRIDAY:
                return "Thứ Sáu";
            case SATURDAY:
                return "Thứ Bảy";
            case SUNDAY:
                return "Chủ Nhật";
            default:
                return "";
        }
    }

    private JPanel createTasksPanel() {
        JPanel tasks = new JPanel(new BorderLayout());
        tasks.setBackground(Color.WHITE);
        tasks.setBorder(new CompoundBorder(
                new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(14, 14, 14, 14)));

        JLabel title = new JLabel("Nhiệm vụ & Thống kê hôm nay");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        tasks.add(title, BorderLayout.NORTH);

        // --- Lấy dữ liệu từ SQL ---
        NhiemVuCaLam_DAO dao = new NhiemVuCaLam_DAO();

        // TỰ ĐỘNG CẬP NHẬT TRẠNG THÁI THEO GIỜ
        dao.capNhatTrangThaiNhiemVuHomNay(nhanVien.getMaNV());

        // SAU ĐÓ MỚI LOAD DATA
        List<NhiemVu> list = dao.getNhiemVuHomNay(nhanVien.getMaNV());

        String[] columns = { "Thời gian", "Nhiệm vụ", "Trạng thái", "Ghi chú" };
        Object[][] data = new Object[list.size()][4];

        for (int i = 0; i < list.size(); i++) {
            NhiemVu nv = list.get(i);
            data[i][0] = (nv.getThoiGian() != null) ? nv.getThoiGian().toString() : "";
            data[i][1] = nv.getNhiemVu();
            data[i][2] = nv.getTrangThai();
            data[i][3] = nv.getGhiChu();
        }

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setRowHeight(40);
        table.getTableHeader().setReorderingAllowed(false);

        // Renderer trạng thái
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row,
                        column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                if (value != null) {
                    String status = value.toString();
                    if (status.equals("Hoàn thành")) {
                        label.setBackground(new Color(220, 255, 230));
                        label.setForeground(new Color(25, 120, 50));
                    } else if (status.equals("Đang làm")) {
                        label.setBackground(new Color(230, 245, 255));
                        label.setForeground(new Color(10, 90, 180));
                    } else if (status.equals("Chưa xong")) {
                        label.setBackground(new Color(255, 245, 230));
                        label.setForeground(new Color(180, 110, 20));
                    } else if (status.equals("Chờ xử lý")) {
                        label.setBackground(new Color(246, 239, 189));
                        label.setForeground(new Color(168, 139, 0));
                    }
                }
                return label;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        tasks.add(scroll, BorderLayout.CENTER);
        return tasks;
    }

    private JLabel lblCheckInToday;
    private JLabel lblCheckOutToday;

    private JPanel createStatsPanel() {
        JPanel stats = new JPanel(new GridLayout(3, 2, 12, 12));
        stats.setOpaque(false);

        String maNV = nhanVien.getMaNV();

        LichLamViec_DAO lichLamViecDAO = new LichLamViec_DAO();
        NhiemVuCaLam_DAO nhiemVuDAO = new NhiemVuCaLam_DAO();
        PhieuDatPhong_DAO pdpDAO = new PhieuDatPhong_DAO();

        // ===== Tổng giờ làm =====
        int tongGio = lichLamViecDAO.tinhTongGioLamTrongTuan(maNV);
        stats.add(createStatCard(
                new JLabel(tongGio + "h"),
                "Tổng giờ làm",
                STAT_BG_1));

        // ===== Ca làm =====
        int[] thongKe = lichLamViecDAO.getThongKeCaTuan(maNV);
        stats.add(createStatCard(
                new JLabel(thongKe[0] + "/" + thongKe[1]),
                "Ca hoàn thành",
                new Color(220, 255, 230)));

        // ===== CHECK IN =====
        lblCheckInToday = new JLabel(String.valueOf(pdpDAO.demCheckInHomNay()));

        JPanel cardCheckIn = createStatCard(
                lblCheckInToday,
                "Check-in hôm nay",
                new Color(245, 235, 255));

        cardCheckIn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cardCheckIn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new GUI_CheckIn(() -> reloadDashboardStats()).setVisible(true);
            }
        });

        stats.add(cardCheckIn);

        // ===== CHECK OUT =====
        lblCheckOutToday = new JLabel(String.valueOf(pdpDAO.demCheckOutHomNay()));

        JPanel cardCheckOut = createStatCard(
                lblCheckOutToday,
                "Check-out hôm nay",
                new Color(255, 240, 230));

        cardCheckOut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cardCheckOut.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new GUI_CheckOut(() -> reloadDashboardStats()).setVisible(true);
            }
        });

        stats.add(cardCheckOut);

        // ===== Yêu cầu =====
        int soGhiChu = nhiemVuDAO.getSoGhiChu(maNV);
        stats.add(createStatCard(
                new JLabel(String.valueOf(soGhiChu)),
                "Yêu cầu",
                new Color(255, 235, 245)));

        // ===== Tăng ca =====
        int tangCa = lichLamViecDAO.getTongGioTangCaInt(maNV);
        stats.add(createStatCard(
                new JLabel(tangCa + "h"),
                "Tăng ca",
                new Color(250, 245, 230)));

        return stats;
    }

    private JPanel createStatBox(JLabel valueLabel, String label, Color bg) {
        JPanel box = new JPanel(new BorderLayout());
        box.setPreferredSize(new Dimension(110, 60));
        box.setBackground(bg);
        box.setBorder(new LineBorder(UITheme.CARD_BORDER));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        textLabel.setForeground(Color.GRAY);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);

        box.add(valueLabel, BorderLayout.CENTER);
        box.add(textLabel, BorderLayout.SOUTH);

        return box;
    }

    private JPanel createStatCard(
            JLabel valueLabel,
            String label,
            Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(new LineBorder(UITheme.CARD_BORDER));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel textLabel = new JLabel(label);
        textLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        textLabel.setForeground(Color.GRAY);
        textLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(valueLabel, BorderLayout.CENTER);
        card.add(textLabel, BorderLayout.SOUTH);

        return card;
    }

    private DayOfWeek getDayOfWeek(String dayName) {
        switch (dayName) {
            case "Thứ Hai":
                return DayOfWeek.MONDAY;
            case "Thứ Ba":
                return DayOfWeek.TUESDAY;
            case "Thứ Tư":
                return DayOfWeek.WEDNESDAY;
            case "Thứ Năm":
                return DayOfWeek.THURSDAY;
            case "Thứ Sáu":
                return DayOfWeek.FRIDAY;
            case "Thứ Bảy":
                return DayOfWeek.SATURDAY;
            case "Chủ Nhật":
                return DayOfWeek.SUNDAY;
            default:
                return null;
        }
    }
}
