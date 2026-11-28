package ui.gui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import dao.NhanVien_DAO;
import entity.GioiTinh;
import entity.LoaiNhanVien;
import entity.NhanVien;
import event.EventNhanVien;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import static entity.LoaiNhanVien.QUAN_LY;
import static ui.gui.PanelThongKeContent.ACCENT_BLUE;
import static ui.gui.PanelThongKeContent.CARD_BORDER;
import static ui.gui.PanelThongKeContent.MAIN_BG;
import static ui.gui.UITheme.*;

public class PanelNhanVienContent extends JPanel {

    private List<entity.NhanVien> employees; // danh sách gốc
    private List<entity.NhanVien> filteredEmployees; // danh sách sau khi lọc
    private JTextField searchField;
    private JComboBox<String> cbType;
    private JPanel listPanel;
    private JScrollPane scrollPane;
    private JLabel totalLabel, breakdownLabel;
    private JLabel lblTongNV;
    private JLabel lblLeTan;
    private JLabel lblQuanLy;
    private NhanVien_DAO dao = new NhanVien_DAO();
    private final EventNhanVien event = new EventNhanVien();
    // Note: Dùng lại các hằng số màu sắc từ PanelThongKeContent (đã đổi tên)

    public PanelNhanVienContent() {
        setLayout(new BorderLayout());
        setBackground(MAIN_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        dao = new NhanVien_DAO();
        employees = dao.getAllNhanVien();

        filteredEmployees = new ArrayList<>(employees);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        // Note: Tiêu đề Quản lý Nhân viên và nút Thêm
        JPanel header = new JPanel(new BorderLayout());
        searchField = new JTextField(20);
        header.setOpaque(false);

        JLabel title = new JLabel("Quản lý Nhân viên");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);

        JButton btnAdd = new JButton("Thêm nhân viên");
        btnAdd.setBackground(ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnAdd.setFocusPainted(false);
        btnAdd.setBorderPainted(false);
        btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // === Sự kiện: Thêm nhân viên ===
        btnAdd.addActionListener(ae -> {
            event.handleAdd((Frame) SwingUtilities.getWindowAncestor(this), () -> {
                employees = event.reloadAll();
                applyFilters();
                refreshStats(lblTongNV, lblLeTan, lblQuanLy);
            });
        });
        header.add(btnAdd, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() {
        // Note: Cấu trúc chính: Controls (Search/Filter/Stats), Table, Footer
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        content.add(createTopControls(), BorderLayout.NORTH);

        // Gọi createFooterSummary() TRƯỚC khi createCenterArea()
        // để đảm bảo totalLabel và breakdownLabel đã được khởi tạo
        JPanel footer = createFooterSummary();
        JPanel center = createCenterArea();

        content.add(center, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        return content;
    }

    // ======== Đầu: tìm + lọc + thông tin=========
    private JPanel createTopControls() {
        // Note: Chứa thanh tìm kiếm và các ô thống kê nhanh
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(10, 15, 10, 15));

        // ===== Hàng tìm kiếm + lọc =====
        JPanel searchFilter = createSearchFilterPanel();
        searchFilter.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(searchFilter);

        // ===== Hàng thống kê =====
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 15, 0)); // 3 cột, cách nhau 15px
        statsRow.setOpaque(false);
        statsRow.setBorder(new EmptyBorder(10, 0, 5, 0));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        NhanVien_DAO dao = new NhanVien_DAO();
        lblTongNV = new JLabel(String.valueOf(dao.countAllNhanVien()));
        lblLeTan = new JLabel(String.valueOf(dao.countNhanVienByLoai(1)));
        lblQuanLy = new JLabel(String.valueOf(dao.countNhanVienByLoai(2)));

        statsRow.add(createStatCard(lblTongNV, "Tổng nhân viên", Color.gray));
        statsRow.add(createStatCard(lblLeTan, "Nhân viên lễ tân", new Color(99, 132, 244)));
        statsRow.add(createStatCard(lblQuanLy, "Nhân viên quản lý", new Color(186, 85, 211)));

        top.add(statsRow);

        return top;
    }

    private void refreshStats(JLabel lblTongNV, JLabel lblLeTan, JLabel lblQuanLy) {
        NhanVien_DAO dao = new NhanVien_DAO();
        lblTongNV.setText(String.valueOf(dao.countAllNhanVien()));
        lblLeTan.setText(String.valueOf(dao.countNhanVienByLoai(1))); // lễ tân = 2
        lblQuanLy.setText(String.valueOf(dao.countNhanVienByLoai(2))); // quản lý = 1

    }

    private JPanel createSearchFilterPanel() {
        // Note: Thanh tìm kiếm và ComboBox Lọc
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        // Không khai báo lại biến cục bộ
        searchField = new JTextField(""); // <-- dùng biến instance

        String placeholder = " Tìm kiếm theo mã NV, họ tên, số điện thoại, email, CCCD...";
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

        // Sự kiện gõ chữ để lọc tự động
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilters();
            }
        });

        searchField.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER),
                new EmptyBorder(6, 8, 6, 8)));

        searchPanel.add(searchField, BorderLayout.CENTER);

        cbType = new JComboBox<>(new String[] { "Tất cả loại", "Lễ tân", "Quản lý" });
        cbType.setPreferredSize(new Dimension(160, 30));

        // === Sự kiện lọc loại ===
        cbType.addActionListener(e -> applyFilters());

        searchPanel.add(cbType, BorderLayout.EAST);
        return searchPanel;
    }

    private JPanel createStatCard(JLabel valueLabel, String label, Color color) {
        // Note: ô thống kê nhanh cho nhân viên
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(
                new CompoundBorder(new LineBorder(new Color(230, 230, 230)), new EmptyBorder(12, 18, 12, 18)));
        card.setPreferredSize(new Dimension(200, 60));

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(color);

        JLabel lab = new JLabel(label);
        lab.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lab.setForeground(Color.GRAY);
        lab.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lab);
        card.add(Box.createRigidArea(new Dimension(0, 2)));
        card.add(valueLabel);

        return card;
    }

    // ======== Giữa: Danh sách nhân viên ========
    private JPanel createCenterArea() {
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(createTableHeader(), BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(MAIN_BG);
        scrollPane.setPreferredSize(new Dimension(0, 420));
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        center.add(scrollPane, BorderLayout.CENTER);
        refreshEmployeeList();
        return center;
    }

    // Note: Trọng số của các cột
    private static final double[] COL_WEIGHTS = {
            0.06, // Mã NV
            0.07, // Họ tên (Tăng để hiển thị đủ)
            0.07, // Ngày sinh
            0.07, // Giới tính
            0.08, // Liên hệ (Tăng để hiển thị đủ)
            0.10, // CCCD
            0.10, // Loại nhân viên
            0.05, // Thao tác
    };

    private JPanel createTableHeader() {
        // Note: Dòng tiêu đề của bảng
        JPanel header = new JPanel();
        header.setLayout(new GridBagLayout());
        header.setOpaque(false);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                new EmptyBorder(8, 8, 8, 8)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 8, 0, 8);
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int col = 0;
        addHeaderLabel(header, "Mã NV", col++, 0.06, gbc);
        addHeaderLabel(header, "Họ tên", col++, 0.06, gbc);
        addHeaderLabel(header, "Ngày sinh", col++, 0.04, gbc);
        addHeaderLabel(header, "Giới tính", col++, 0.08, gbc);
        addHeaderLabel(header, "Liên hệ", col++, 0.10, gbc);
        addHeaderLabel(header, "CCCD", col++, 0.10, gbc);
        addHeaderLabel(header, "Loại nhân viên", col++, 0.10, gbc);
        addHeaderLabel(header, "Thao tác", col++, 0.03, gbc);

        return header;
    }

    private void addHeaderLabel(JPanel panel, String text, int gridx, double weightx, GridBagConstraints gbcBase) {
        GridBagConstraints gbc = (GridBagConstraints) gbcBase.clone();
        gbc.gridx = gridx;
        gbc.weightx = weightx;

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(90, 90, 90));
        panel.add(lbl, gbc);
    }

    private JScrollPane createEmployeeScroll() {
        // Note: Khung cuộn chứa các hàng nhân viên
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);

        List<NhanVien> employees = dao.getAllNhanVien();

        for (NhanVien e : employees) {
            listPanel.add(createEmployeeRow(e));
            listPanel.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(MAIN_BG);
        scroll.setPreferredSize(new Dimension(0, 420));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        return scroll;
    }

    private JPanel createEmployeeRow(NhanVien e) {
        // Note: Một hàng dữ liệu nhân viên
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.anchor = GridBagConstraints.WEST;

        int col = 0;
        double[] weights = COL_WEIGHTS; // Sử dụng trọng số đã định nghĩa

        // ===== Mã NV =====
        JPanel idPanel = new JPanel(new BorderLayout());
        idPanel.setOpaque(false);
        JLabel idLabel = new JLabel(" " + e.getMaNV());
        idLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        idPanel.add(idLabel, BorderLayout.CENTER);
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(idPanel, gbc);

        // ===== Họ tên =====
        JLabel nameLbl = new JLabel(e.getTenNV());
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(nameLbl, gbc);

        // ===== Ngày sinh =====
        JLabel dob = new JLabel(e.getNgaySinh().toString()); // hoặc format đẹp hơn
        dob.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dob.setForeground(new Color(100, 100, 100));
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(dob, gbc);

        // ===== Giới tính =====
        JLabel gender = new JLabel(e.getGioiTinh() != null ? e.getGioiTinh().getLabel() : "");
        gender.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gender.setForeground(new Color(100, 100, 100));
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(gender, gbc);

        // ===== Liên hệ (Thay icon emoji bằng ký tự đơn giản hơn để tránh lỗi font)
        JPanel contact = new JPanel(new GridLayout(2, 1, 0, 2));
        contact.setOpaque(false);
        JLabel phone = new JLabel("☎ " + e.getSoDT()); // Dùng ký tự điện thoại ổn định hơn
        phone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        phone.setForeground(new Color(100, 100, 100));
        JLabel email = new JLabel("✉ " + e.getEmail()); // Dùng ký tự email ổn định hơn
        email.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        email.setForeground(new Color(100, 100, 100));
        contact.add(phone);
        contact.add(email);
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(contact, gbc);

        // ===== CCCD (Thay icon emoji bằng ký tự đơn giản hơn) =====
        JLabel cccd = new JLabel("ID " + e.getCCCD()); // Dùng ID thay cho biểu tượng thẻ
        cccd.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cccd.setForeground(new Color(100, 100, 100));
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(cccd, gbc);

        // ===== Loại nhân viên =====
        JLabel role = new JLabel(e.getChucVu() != null ? e.getChucVu().getLabel() : "", SwingConstants.CENTER);
        role.setBackground(getRoleColor(e.getChucVu()));
        role.setFont(new Font("Segoe UI", Font.BOLD, 12));
        role.setOpaque(true);
        role.setBackground(getRoleColor(e.getChucVu()));
        role.setForeground(Color.WHITE);
        role.setBorder(new EmptyBorder(4, 10, 4, 10));
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(role, gbc);

        // ===== Thao tác =====
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        JButton btnEdit = new JButton("✎"); // Thay thế
        JButton btnDelete = new JButton("🗑"); // Thay thế
        for (JButton b : new JButton[] { btnEdit, btnDelete }) {
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setContentAreaFilled(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        }
        // === Sự kiện sửa ===
        btnEdit.addActionListener(ae -> {
            event.handleEdit((Frame) SwingUtilities.getWindowAncestor(this), e, () -> {
                employees = event.reloadAll();
                applyFilters();
                refreshStats(lblTongNV, lblLeTan, lblQuanLy);
            });
        });

        // === Sự kiện xoá ===
        btnDelete.addActionListener(ae -> {
            event.handleDelete(this, e, () -> {
                employees = event.reloadAll();
                applyFilters();
                refreshStats(lblTongNV, lblLeTan, lblQuanLy);
            });
        });
        btnEdit.setForeground(new Color(15, 118, 255));
        btnDelete.setForeground(Color.RED);
        actions.add(btnEdit);
        actions.add(btnDelete);
        gbc.gridx = col;
        gbc.weightx = weights[col++];
        row.add(actions, gbc);

        return row;
    }

    private Color getRoleColor(LoaiNhanVien loai) {
        switch (loai) {
            case LE_TAN:
                return new Color(99, 132, 244);
            case QUAN_LY:
                return new Color(186, 85, 211);
            default:
                return new Color(180, 180, 180);
        }
    }

    private void openAddOrEditForm(NhanVien editEmp) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        JDialog dialog = new JDialog((Frame) null, editEmp == null ? "Thêm nhân viên" : "Sửa nhân viên", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);

        JTextField code = new JTextField(editEmp == null ? "" : editEmp.getMaNV());
        JTextField name = new JTextField(editEmp == null ? "" : editEmp.getTenNV());
        JTextField dob = new JTextField(editEmp == null ? ""
                : editEmp.getNgaySinh() != null ? editEmp.getNgaySinh().format(formatter) : "");
        JTextField phone = new JTextField(editEmp == null ? "" : editEmp.getSoDT());
        JTextField email = new JTextField(editEmp == null ? "" : editEmp.getEmail());
        JTextField cccd = new JTextField(editEmp == null ? "" : editEmp.getCCCD());

        JRadioButton radNam = new JRadioButton("Nam");
        JRadioButton radNu = new JRadioButton("Nữ");
        ButtonGroup groupGender = new ButtonGroup();
        groupGender.add(radNam);
        groupGender.add(radNu);
        if (editEmp != null) {
            radNam.setSelected(editEmp.getGioiTinh() == GioiTinh.NAM);
            radNu.setSelected(editEmp.getGioiTinh() == GioiTinh.NU);
        } else {
            radNam.setSelected(true);
        }

        JComboBox<String> role = new JComboBox<>(new String[] { "Lễ tân", "Quản lý" });
        if (editEmp != null)
            role.setSelectedItem(editEmp.getChucVu());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Mã NV:"));
        panel.add(code);
        panel.add(new JLabel("Họ tên:"));
        panel.add(name);
        panel.add(new JLabel("Ngày sinh(dd/mm/yy):"));
        panel.add(dob);
        panel.add(new JLabel("Giới tính:"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.add(radNam);
        genderPanel.add(radNu);
        panel.add(genderPanel);
        panel.add(new JLabel("SĐT:"));
        panel.add(phone);
        panel.add(new JLabel("Email:"));
        panel.add(email);
        panel.add(new JLabel("CCCD:"));
        panel.add(cccd);
        panel.add(new JLabel("Loại NV:"));
        panel.add(role);
        // Font chữ
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        for (Component comp : panel.getComponents()) {
            if (comp instanceof JLabel) {
                ((JLabel) comp).setFont(labelFont);
            }
        }

        JPanel buttonPanel = new JPanel();
        JButton btnOk = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");
        buttonPanel.add(btnOk);
        buttonPanel.add(btnCancel);

        dialog.setLayout(new BorderLayout());
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dialog.dispose());

        btnOk.addActionListener(e -> {
            String maNV = code.getText().trim();
            String hoTen = name.getText().trim();
            String sdtStr = phone.getText().trim();
            String emailStr = email.getText().trim();
            String cccdStr = cccd.getText().trim();
            String dobText = dob.getText().trim();
            LocalDate ngaySinh = null;
            GioiTinh gioiTinh = radNam.isSelected() ? GioiTinh.NAM : GioiTinh.NU;
            LoaiNhanVien loaiNV = role.getSelectedItem().equals("Lễ tân")
                    ? LoaiNhanVien.LE_TAN
                    : LoaiNhanVien.QUAN_LY;

            // ===== Validate =====
            if (maNV.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Mã NV không được để trống!");
                return;
            }
            if (hoTen.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Họ tên không được để trống!");
                return;
            }
            if (sdtStr.isEmpty() || !sdtStr.matches("\\d{10,11}")) {
                JOptionPane.showMessageDialog(dialog, "SĐT không hợp lệ!");
                return;
            }
            if (cccdStr.isEmpty() || !cccdStr.matches("\\d{9,12}")) {
                JOptionPane.showMessageDialog(dialog, "CCCD không hợp lệ!");
                return;
            }
            if (!emailStr.isEmpty() && !emailStr.matches("^[\\w-.]+@[\\w-]+\\.[a-z]{2,}$")) {
                JOptionPane.showMessageDialog(dialog, "Email không hợp lệ!");
                return;
            }
            if (!dobText.isEmpty()) {
                try {
                    ngaySinh = LocalDate.parse(dobText, formatter);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(dialog, "Ngày sinh không hợp lệ!");
                    return;
                }
            }

            NhanVien_DAO dao = new NhanVien_DAO();

            if (editEmp == null) {
                NhanVien nv = new NhanVien(maNV, hoTen, sdtStr, emailStr, "", cccdStr, ngaySinh, gioiTinh, loaiNV,
                        "123456");
                if (dao.addNhanVien(nv)) {
                    JOptionPane.showMessageDialog(dialog, "Thêm thành công!");
                    employees = dao.getAllNhanVien();
                    applyFilters();
                    refreshStats(lblTongNV, lblLeTan, lblQuanLy);
                    dialog.dispose(); // chỉ đóng khi thành công
                } else {
                    JOptionPane.showMessageDialog(dialog, "Thêm thất bại!");
                }
            } else {
                editEmp.setTenNV(hoTen);
                editEmp.setSoDT(sdtStr);
                editEmp.setEmail(emailStr);
                editEmp.setCCCD(cccdStr);
                editEmp.setNgaySinh(ngaySinh);
                editEmp.setGioiTinh(gioiTinh);
                editEmp.setChucVu(loaiNV);
                if (dao.updateNhanVien(editEmp)) {
                    JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
                    employees = dao.getAllNhanVien();
                    applyFilters();
                    refreshStats(lblTongNV, lblLeTan, lblQuanLy);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Cập nhật thất bại!");
                }
            }
        });

        dialog.setVisible(true);
    }

    // ======== FOOTER: tổng kết ========
    private JPanel createFooterSummary() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(true);
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(10, 15, 10, 15)));

        // Gán cho biến instance, không tạo biến mới
        totalLabel = new JLabel("Tổng số nhân viên: " + filteredEmployees.size());
        totalLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        totalLabel.setForeground(Color.DARK_GRAY);

        long countLT = filteredEmployees.stream()
                .filter(e -> e.getChucVu() == LoaiNhanVien.LE_TAN)
                .count();

        long countQL = filteredEmployees.stream()
                .filter(e -> e.getChucVu() == LoaiNhanVien.QUAN_LY)
                .count();
        breakdownLabel = new JLabel("Lễ tân: " + countLT + " | Quản lý: " + countQL);
        breakdownLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        breakdownLabel.setForeground(Color.DARK_GRAY);

        footer.add(totalLabel, BorderLayout.WEST);
        footer.add(breakdownLabel, BorderLayout.EAST);

        return footer;
    }

    private void refreshEmployeeList() {
        listPanel.removeAll();
        for (NhanVien e : filteredEmployees) {
            listPanel.add(createEmployeeRow(e));
            listPanel.add(Box.createVerticalStrut(8));
        }
        updateFooter();

        listPanel.revalidate();
        listPanel.repaint();

    }

    private void applyFilters() {
        String tempKeyword = searchField.getText().trim().toLowerCase();
        String placeholder = "tìm kiếm theo mã nv, họ tên, số điện thoại, email, cccd...";
        final String keyword = tempKeyword.equals(placeholder.toLowerCase()) ? "" : tempKeyword;

        final String type = cbType.getSelectedItem().toString();

        filteredEmployees = employees.stream()
                .filter(e -> {
                    boolean matchType = type.equals("Tất cả loại")
                            || (type.equals("Lễ tân") && e.getChucVu() == LoaiNhanVien.LE_TAN)
                            || (type.equals("Quản lý") && e.getChucVu() == LoaiNhanVien.QUAN_LY);
                    boolean matchKeyword = keyword.isEmpty()
                            || e.getMaNV().toLowerCase().contains(keyword)
                            || e.getTenNV().toLowerCase().contains(keyword)
                            || e.getSoDT().contains(keyword)
                            || e.getEmail().toLowerCase().contains(keyword)
                            || e.getCCCD().contains(keyword);
                    return matchType && matchKeyword;
                })
                .collect(Collectors.toList());

        refreshEmployeeList();
    }

    private void updateFooter() {
        if (totalLabel == null || breakdownLabel == null)
            return;

        totalLabel.setText("Tổng số nhân viên: " + filteredEmployees.size());

        long countLT = filteredEmployees.stream()
                .filter(e -> e.getChucVu() == LoaiNhanVien.LE_TAN)
                .count();

        long countQL = filteredEmployees.stream()
                .filter(e -> e.getChucVu() == LoaiNhanVien.QUAN_LY)
                .count();

        breakdownLabel.setText("Lễ tân: " + countLT + " | Quản lý: " + countQL);
    }
}
