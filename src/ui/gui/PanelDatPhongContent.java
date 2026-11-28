package ui.gui;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.JTextFieldDateEditor;
import dao.*;
import entity.*;
import event.*;
import entity.Phong;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import static ui.gui.UITheme.*;

public class PanelDatPhongContent extends JPanel {
    // --- Biến tham chiếu DAO ---
    private PhieuDatPhong_DAO phieuDatPhongDAO;
    private Phong_DAO phongDAO;

    // --- Biến tham chiếu UI ---
    private JTextField searchField;
    private JComboBox<String> bookingFilterComboBox;
    private JDateChooser fromDateChooser; // Từ ngày
    private JDateChooser toDateChooser; // Đến ngày
    private JSpinner adultSpinner;
    private JSpinner childSpinner;
    private JPanel cardListPanelContainer;
    private JPanel roomGridPanel;
    private JPanel filterButtonsPanel;
    private ButtonGroup typeGroup;
    private ButtonGroup peopleGroup;
    private ButtonGroup floorGroup;
    private ButtonGroup statusGroup;
    private JButton btnContinueBooking;
    // New action buttons for booking (top-right on Đặt phòng)
    private JButton btnBookLater;
    private JButton btnBookAndCheckin;

    // --- Biến tham chiếu Controller ---
    public EventDatPhong controller;

    // --- Biến trạng thái ---
    private Set<String> selectedRoomIds = new HashSet<>();

    /**
     * Sửa Constructor:
     * - Chấp nhận NhanVien đăng nhập.
     * - Bỏ 'throws SQLException'.
     * - Bọc các lệnh gọi DAO trong try-catch.
     */
    public PanelDatPhongContent(NhanVien nhanVienDangNhap) {
        // Khởi tạo Controller và DAO (Giữ nguyên)
        try {
            this.phieuDatPhongDAO = new PhieuDatPhong_DAO();
            this.phongDAO = new Phong_DAO();
            this.controller = new EventDatPhong(this, nhanVienDangNhap);
        } catch (Exception e) {
            /* ... */ }

        // Thiết lập layout và nền (Giữ nguyên)
        setLayout(new BorderLayout()); /* ... */

        searchField = new JTextField();
        bookingFilterComboBox = new JComboBox<>(new String[] { "Tất cả", "Đã xác nhận", "Đã nhận phòng" });
        cardListPanelContainer = new JPanel();
        roomGridPanel = new JPanel();
        filterButtonsPanel = new JPanel();

        // Initialize the buttons first
        btnContinueBooking = new JButton("Tiếp tục (0 phòng)");
        btnContinueBooking.setEnabled(false);
        btnBookLater = new JButton("Đặt phòng trước (0)");
        btnBookLater.setEnabled(false);
        btnBookAndCheckin = new JButton("Đặt & Check-in ngay (0)");
        btnBookAndCheckin.setEnabled(false);

        // Add UI components
        add(createHeader(), BorderLayout.NORTH);
        try {
            add(createMainContent(), BorderLayout.CENTER);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Attach listeners
        if (this.controller != null) {
            this.controller.initListeners();
        }
        updateContinueButton();
    }

    // --- Các Getter cho Controller ---
    public JTextField getSearchField() {
        return searchField;
    }

    public JComboBox<String> getBookingFilterComboBox() {
        return bookingFilterComboBox;
    }

    public JPanel getCardListPanelContainer() {
        return cardListPanelContainer;
    }

    public JPanel getRoomGridPanel() {
        return roomGridPanel;
    }

    public JPanel getFilterButtonsPanel() {
        return filterButtonsPanel;
    }

    public ButtonGroup getTypeGroup() {
        return typeGroup;
    }

    public ButtonGroup getPeopleGroup() {
        return peopleGroup;
    }

    public ButtonGroup getFloorGroup() {
        return floorGroup;
    }

    public ButtonGroup getStatusGroup() {
        return statusGroup;
    }

    public Set<String> getSelectedRoomIds() {
        return selectedRoomIds;
    }

    public JDateChooser getFromDateChooser() {
        return fromDateChooser;
    }

    public JDateChooser getToDateChooser() {
        return toDateChooser;
    }

    public JSpinner getAdultSpinner() {
        return adultSpinner;
    }

    public JSpinner getChildSpinner() {
        return childSpinner;
    }

    public JButton getBtnBookLater() {
        return btnBookLater;
    }

    public JButton getBtnBookAndCheckin() {
        return btnBookAndCheckin;
    }

    // --- Các hàm tạo giao diện (Sửa: Bỏ 'throws SQLException') ---
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        // Consistent bottom padding
        header.setBorder(new EmptyBorder(0, 0, 15, 0)); // Add/Adjust this line

        // Consistent Title Font
        JLabel title = new JLabel("Đặt Phòng"); // Change title accordingly
        title.setFont(new Font("SansSerif", Font.BOLD, 20)); // Consistent font
        header.add(title, BorderLayout.WEST);

        // Optional: Add consistent date label if needed (like in Dashboard)
        // DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM, yyyy");
        // JLabel date = new JLabel(fmt.format(LocalDate.now()));
        // date.setForeground(Color.GRAY);
        // header.add(date, BorderLayout.EAST);

        return header;
    }

    private JPanel createMainContent() { // Bỏ 'throws SQLException'
        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 5, 5, 5));
        // Chỉ hiển thị panel chọn phòng
        content.add(createRoomSelectionPanel(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createBookingsListPanel() { // Bỏ 'throws SQLException'
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setOpaque(false);
        mainPanel.add(createSearchFilterPanel(), BorderLayout.NORTH);

        // Bọc hàm có thể ném lỗi
        try {
            mainPanel.add(createCardListScrollPane(), BorderLayout.CENTER);
        } catch (Exception e) {
            e.printStackTrace();
            mainPanel.add(new JLabel("Lỗi tải danh sách đặt phòng."), BorderLayout.CENTER);
        }
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(mainPanel, BorderLayout.NORTH);
        return wrapper;
    }

    private JPanel createSearchFilterPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField();
        String placeholder = " Tìm kiếm...";
        // ... (Code placeholder y như cũ)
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
        searchField.setBorder(
                new CompoundBorder(new LineBorder(UITheme.CARD_BORDER), new EmptyBorder(5, 8, 5, 8)));
        // ... (Code UI ComboBox y như cũ)
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return searchPanel;
    }

    private JScrollPane createCardListScrollPane() { // Bỏ 'throws SQLException'
        cardListPanelContainer = new JPanel();
        cardListPanelContainer.setLayout(new BoxLayout(cardListPanelContainer, BoxLayout.Y_AXIS));
        cardListPanelContainer.setOpaque(false);
        // Hàm getAllBookingData() đã được bọc try-catch
        populateBookingCards(getAllBookingData()); // Load dữ liệu ban đầu
        JScrollPane scrollPane = new JScrollPane(cardListPanelContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.MAIN_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.setPreferredSize(new Dimension(0, 250));
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        return scrollPane;
    }

    /**
     * Xóa thẻ cũ và vẽ lại thẻ đặt phòng.
     */
    public void populateBookingCards(Object[][] data) {
        cardListPanelContainer.removeAll();
        if (data != null && controller != null) { // Thêm kiểm tra controller != null
            for (Object[] rowData : data) {
                try {
                    // Mapping Object[] từ DAO:
                    // {hoTen, sdt, maPhong, ngayNhanStr, ngayTraStr, maPhieu, tenTrangThai(Phong),
                    // status(UI), maKH}
                    String name = (String) rowData[0];
                    String phone = (String) rowData[1];
                    String roomNum = (String) rowData[2];
                    String ngayNhan = (String) rowData[3];
                    String ngayTra = (String) rowData[4];
                    String bookingId = (String) rowData[5]; // maPhieu
                    // String tenTrangThaiPhong = (String) rowData[6]; // Trạng thái phòng (Sẵn
                    // sàng, Đã thuê...)
                    int statusUI = (int) rowData[7]; // Trạng thái UI (1=Xác nhận, 2=Nhận phòng)
                    // String maKH = (String) rowData[8];

                    // --- Tính toán giá tiền đơn giản ---
                    String priceStr = "N/A";
                    try {
                        // Lấy giá phòng gốc từ CSDL (cần truy vấn lại hoặc DAO trả về)
                        // Tạm thời lấy giá phòng trực tiếp (có thể chậm)
                        Phong phong = phongDAO.getPhongById(roomNum);
                        double pricePerNight = (phong != null) ? phong.getGiaTienMotDem() : 0;

                        // Tính số đêm
                        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        LocalDate checkin = LocalDate.parse(ngayNhan, dtf);
                        LocalDate checkout = LocalDate.parse(ngayTra, dtf);
                        long durationDays = ChronoUnit.DAYS.between(checkin, checkout);
                        if (durationDays == 0)
                            durationDays = 1; // Ít nhất 1 đêm

                        priceStr = String.format("%,.0f đ", pricePerNight * durationDays);
                    } catch (Exception eCalc) {
                        System.err.println("Lỗi tính giá tiền cho thẻ đặt phòng: " + eCalc.getMessage());
                    }
                    // ------------------------------------

                    // Gọi hàm tạo thẻ với dữ liệu đã map
                    cardListPanelContainer.add(createBookingCard(
                            name, phone, roomNum,
                            "Nhận: " + ngayNhan, // line1_sub
                            "Trả: " + ngayTra, // line2_sub
                            "Mã: " + bookingId, // line3_sub
                            priceStr, statusUI, bookingId, controller));
                    cardListPanelContainer.add(Box.createVerticalStrut(10));
                } catch (Exception e) {
                    System.err.println("Lỗi nghiêm trọng khi tạo thẻ đặt phòng: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else if (controller == null) {
            System.err.println("Lỗi: Controller chưa được khởi tạo trong PanelDatPhongContent!");
        }
        cardListPanelContainer.revalidate();
        cardListPanelContainer.repaint();
    }

    /**
     * Tạo thẻ đặt phòng (gắn listener gọi controller).
     */
    private JPanel createBookingCard(String name, String phone, String roomNum, String line1_sub, String line2_sub,
            String line3_sub, String price, int status, String bookingId, EventDatPhong ctrl) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.X_AXIS));
        card.setBackground(UITheme.COLOR_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(12, 8, 12, 12)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(createVerticalInfoPanel(name, phone, 180));
        card.add(Box.createHorizontalStrut(10));
        card.add(createVerticalInfoPanel(roomNum, line1_sub, 120)); // Hiển thị mã phòng và ngày nhận
        card.add(Box.createHorizontalStrut(10));
        card.add(createVerticalInfoPanel(line2_sub, line3_sub, 120)); // Hiển thị ngày trả và mã phiếu
        card.add(Box.createHorizontalStrut(10));
        card.add(createVerticalInfoPanel(price, "", 120));
        card.add(Box.createHorizontalGlue());
        JLabel statusLabel = new JLabel();
        JButton actionButton = new JButton();
        actionButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        actionButton.setFocusPainted(false);
        actionButton.setBorderPainted(false);
        actionButton.setOpaque(true);
        actionButton.setContentAreaFilled(true);
        actionButton.setForeground(UITheme.COLOR_WHITE);
        Color buttonColor;

        // Dùng mã trạng thái (TT_PDP_...)
        if (status == 1) { // 1 = Đã xác nhận
            statusLabel.setText("Đã xác nhận");
            statusLabel.setForeground(UITheme.COLOR_GREEN);
            actionButton.setText("In");
            actionButton.setBackground(UITheme.COLOR_GREEN);
            buttonColor = UITheme.COLOR_GREEN;
            actionButton.addActionListener(e -> {
                ctrl.handleCheckIn(bookingId, name, roomNum);
            });
        } else if (status == 2) { // 2 = Đã nhận phòng
            statusLabel.setText("Đã nhận phòng");
            statusLabel.setForeground(UITheme.COLOR_ORANGE);
            actionButton.setText("Out");
            actionButton.setBackground(UITheme.COLOR_ORANGE);
            buttonColor = UITheme.COLOR_ORANGE;
            actionButton.addActionListener(e -> {
                ctrl.handleCheckOut(bookingId, name, roomNum);
            });
        } else { // Các trạng thái khác
            statusLabel.setText("Đã xử lý"); // Ví dụ: Đã trả, đã hủy
            statusLabel.setForeground(UITheme.COLOR_TEXT_MUTED);
            actionButton.setText("Xem");
            actionButton.setBackground(UITheme.COLOR_TEXT_MUTED);
            buttonColor = UITheme.COLOR_TEXT_MUTED;
            actionButton.addActionListener(e -> {
                ctrl.handleShowBill(bookingId); // Ví dụ: chỉ cho xem bill
            });
        }

        Border lineBorder = new LineBorder(buttonColor.darker(), 1);
        Border paddingBorder = new EmptyBorder(5, 15, 5, 15);
        actionButton.setBorder(new CompoundBorder(lineBorder, paddingBorder));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        card.add(statusLabel);
        card.add(Box.createHorizontalStrut(15));
        card.add(actionButton);
        card.add(Box.createHorizontalStrut(5));
        JButton btnEdit = createCardActionButton("📄", Color.BLUE, "Xem hóa đơn", bookingId, ctrl::handleShowBill);
        JButton btnView = createCardActionButton("👁️", new Color(108, 117, 125), "Xem chi tiết", bookingId,
                ctrl::handleViewBooking);
        JButton btnDelete = createCardActionButton("🗑️", Color.RED, "Xóa đặt phòng", bookingId,
                ctrl::handleDeleteBooking);
        card.add(btnEdit);
        card.add(btnView);
        card.add(btnDelete);
        return card;
    }

    /**
     * Helper tạo nút biểu tượng
     */
    private JButton createCardActionButton(String unicodeChar, Color color, String tooltip, String id,
            java.util.function.Consumer<String> action) {
        JButton button = new JButton(unicodeChar);
        button.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        button.setForeground(color);
        button.setToolTipText(tooltip);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(2, 2, 2, 2));
        button.addActionListener(e -> action.accept(id));
        return button;
    }

    /**
     * Helper tạo panel thông tin 2 dòng
     */
    private JPanel createVerticalInfoPanel(String line1, String line2, int width) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        JLabel l1 = new JLabel(line1);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l1.setForeground(Color.BLACK);
        panel.add(l1);
        JLabel l2 = new JLabel(line2);
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l2.setForeground(UITheme.COLOR_TEXT_MUTED);
        panel.add(l2);
        Dimension d = new Dimension(width, 50);
        panel.setPreferredSize(d);
        panel.setMinimumSize(d);
        panel.setMaximumSize(d);
        panel.setAlignmentY(Component.TOP_ALIGNMENT);
        return panel;
    }

    /**
     * Tạo panel chọn phòng (với nút Tiếp tục)
     */
    private JPanel createRoomSelectionPanel() { // Bỏ 'throws SQLException'
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setOpaque(false);
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel title = new JLabel("Chọn phòng để đặt");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(title, BorderLayout.WEST);

        // Top controls: date range + big action buttons
        JPanel topControls = new JPanel(new BorderLayout(8, 0));
        topControls.setOpaque(false);

        // Panel chọn ngày
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        datePanel.setOpaque(false);

        // Date chooser for "from date"
        fromDateChooser = new JDateChooser();
        fromDateChooser.setDateFormatString("dd/MM/yyyy");
        fromDateChooser.setPreferredSize(new Dimension(120, 28));
        JTextFieldDateEditor fromEditor = (JTextFieldDateEditor) fromDateChooser.getDateEditor();
        fromEditor.setEditable(false);
        fromEditor.setBackground(Color.WHITE);

        // Date chooser for "to date"
        toDateChooser = new JDateChooser();
        toDateChooser.setDateFormatString("dd/MM/yyyy");
        toDateChooser.setPreferredSize(new Dimension(120, 28));
        JTextFieldDateEditor toEditor = (JTextFieldDateEditor) toDateChooser.getDateEditor();
        toEditor.setEditable(false);
        toEditor.setBackground(Color.WHITE);

        // Spinners for number of guests
        SpinnerModel adultModel = new SpinnerNumberModel(1, 1, 10, 1); // default, min, max, step
        adultSpinner = new JSpinner(adultModel);
        adultSpinner.setPreferredSize(new Dimension(60, 28));

        SpinnerModel childModel = new SpinnerNumberModel(0, 0, 10, 1); // default, min, max, step
        childSpinner = new JSpinner(childModel);
        childSpinner.setPreferredSize(new Dimension(60, 28));

        // Thêm nút lọc
        JButton filterButton = new JButton("Lọc");
        filterButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        filterButton.setBackground(new Color(0, 150, 136));
        filterButton.setForeground(Color.WHITE);
        filterButton.setBorderPainted(false);
        filterButton.setFocusPainted(false);
        filterButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        filterButton.addActionListener(e -> {
            if (controller != null) {
                controller.filterRooms(); // Gọi hàm lọc khi nhấn nút
            }
        });

        datePanel.add(new JLabel("Từ ngày:"));
        datePanel.add(fromDateChooser);
        datePanel.add(new JLabel("Đến ngày:"));
        datePanel.add(toDateChooser);
        datePanel.add(new JLabel("Người lớn:"));
        datePanel.add(adultSpinner);
        datePanel.add(new JLabel("Trẻ em:"));
        datePanel.add(childSpinner);
        datePanel.add(filterButton);

        topControls.add(datePanel, BorderLayout.WEST);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actionsPanel.setOpaque(false);

        btnBookLater = new JButton("Đặt phòng trước (0)");
        btnBookLater.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBookLater.setBackground(UITheme.ACCENT_BLUE);
        btnBookLater.setForeground(Color.WHITE);
        btnBookLater.setBorderPainted(false);
        btnBookLater.setFocusPainted(false);
        btnBookLater.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBookLater.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnBookLater.setEnabled(false);
        btnBookAndCheckin = new JButton("Đặt & Check-in ngay (0)");
        btnBookAndCheckin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBookAndCheckin.setBackground(UITheme.COLOR_GREEN);
        btnBookAndCheckin.setForeground(Color.WHITE);
        btnBookAndCheckin.setBorderPainted(false);
        btnBookAndCheckin.setFocusPainted(false);
        btnBookAndCheckin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBookAndCheckin.setBorder(new EmptyBorder(8, 15, 8, 15));
        btnBookAndCheckin.setEnabled(false);
        actionsPanel.add(btnBookLater);
        actionsPanel.add(btnBookAndCheckin);
        topControls.add(actionsPanel, BorderLayout.EAST);

        headerPanel.add(topControls, BorderLayout.SOUTH);
        panel.add(headerPanel, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(createRoomFilterPanel(), BorderLayout.NORTH);

        // Bọc hàm có thể ném lỗi
        try {
            centerPanel.add(createRoomGridScrollPane(), BorderLayout.CENTER);
        } catch (Exception e) {
            e.printStackTrace();
            centerPanel.add(new JLabel("Lỗi tải danh sách phòng."), BorderLayout.CENTER);
        }
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Tạo panel lọc phòng (với ButtonGroup)
     */
    private JPanel createRoomFilterPanel() {
        filterButtonsPanel = new JPanel();
        filterButtonsPanel.setLayout(new BoxLayout(filterButtonsPanel, BoxLayout.Y_AXIS));
        filterButtonsPanel.setOpaque(false);

        // Panel for room type filters
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        typePanel.setOpaque(false);
        typeGroup = new ButtonGroup();
        JToggleButton btnAllTypes = createFilterToggleButton("Tất cả", typeGroup, true, controller);
        JToggleButton btnStandard = createFilterToggleButton("Tiêu chuẩn", typeGroup, false, controller);
        JToggleButton btnDeluxe = createFilterToggleButton("Deluxe", typeGroup, false, controller);
        JToggleButton btnView = createFilterToggleButton("View biển", typeGroup, false, controller);
        JToggleButton btnFamily = createFilterToggleButton("Gia đình", typeGroup, false, controller);
        JToggleButton btnPresident = createFilterToggleButton("Tổng thống", typeGroup, false, controller);
        styleActiveTypeButton(btnAllTypes);

        // Panel for floor filters
        JPanel floorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        floorPanel.setOpaque(false);
        floorGroup = new ButtonGroup();
        JToggleButton btnAllFloors = createFilterToggleButton("Tất cả tầng", floorGroup, true, controller);
        JToggleButton btnFloor1 = createFilterToggleButton("Tầng 1", floorGroup, false, controller);
        JToggleButton btnFloor2 = createFilterToggleButton("Tầng 2", floorGroup, false, controller);
        JToggleButton btnFloor3 = createFilterToggleButton("Tầng 3", floorGroup, false, controller);
        JToggleButton btnFloor4 = createFilterToggleButton("Tầng 4", floorGroup, false, controller);
        styleActiveFloorButton(btnAllFloors);

        // Panel for status filters
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        statusPanel.setOpaque(false);
        statusGroup = new ButtonGroup();
        JToggleButton btnAllStatus = createFilterToggleButton("Tất cả trạng thái", statusGroup, true, controller);
        JToggleButton btnAvailable = createFilterToggleButton("Sẵn sàng", statusGroup, false, controller);
        JToggleButton btnOccupied = createFilterToggleButton("Đã thuê", statusGroup, false, controller);
        JToggleButton btnReserved = createFilterToggleButton("Đã đặt", statusGroup, false, controller);
        JToggleButton btnMaintenance = createFilterToggleButton("Bảo trì", statusGroup, false, controller);
        JToggleButton btnCleaning = createFilterToggleButton("Đang dọn", statusGroup, false, controller);
        styleActiveStatusButton(btnAllStatus);

        // Add buttons to each panel
        typePanel.add(btnAllTypes);
        typePanel.add(btnStandard);
        typePanel.add(btnDeluxe);
        typePanel.add(btnView);
        typePanel.add(btnFamily);
        typePanel.add(btnPresident);

        floorPanel.add(btnAllFloors);
        floorPanel.add(btnFloor1);
        floorPanel.add(btnFloor2);
        floorPanel.add(btnFloor3);
        floorPanel.add(btnFloor4);

        statusPanel.add(btnAllStatus);
        statusPanel.add(btnAvailable);
        statusPanel.add(btnOccupied);
        statusPanel.add(btnReserved);
        statusPanel.add(btnMaintenance);
        statusPanel.add(btnCleaning);

        // Add panels to main filter panel
        filterButtonsPanel.add(typePanel);
        filterButtonsPanel.add(Box.createVerticalStrut(5));
        filterButtonsPanel.add(floorPanel);
        filterButtonsPanel.add(Box.createVerticalStrut(5));
        filterButtonsPanel.add(statusPanel);

        return filterButtonsPanel;

    }

    /**
     * Tạo JScrollPane chứa lưới phòng
     */
    private JScrollPane createRoomGridScrollPane() { // Bỏ 'throws SQLException'
        roomGridPanel = new JPanel(new GridLayout(0, 4, 15, 15));
        roomGridPanel.setOpaque(false);
        roomGridPanel.setBorder(new EmptyBorder(0, 0, 0, 0));
        // Hàm getAllRoomData() đã được bọc try-catch
        populateRoomCards(getAllRoomData()); // Load dữ liệu ban đầu
        JScrollPane scrollPane = new JScrollPane(roomGridPanel);
        scrollPane.getViewport().setBackground(UITheme.MAIN_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        scrollPane.setPreferredSize(new Dimension(0, 600)); // Tăng chiều cao lên 600px
        scrollPane.setBorder(new EmptyBorder(10, 0, 0, 0));
        return scrollPane;
    }

    /**
     * Vẽ lại lưới phòng
     * (SỬA: Truyền moTa và soChua vào createRoomCard)
     * 
     * @param data Danh sách phòng (List<Phong>) từ DAO
     */
    public void populateRoomCards(List<Phong> data) {
        roomGridPanel.removeAll();
        if (data != null && controller != null) {
            for (Phong phong : data) {
                try {
                    String roomNum = phong.getMaPhong();
                    String roomType = (phong.getLoaiPhong() != null) ? phong.getLoaiPhong().getTenLoaiPhong()
                            : "N/A";
                    // highlight-start
                    // Lấy moTa và soChua từ entity Phong
                    String moTa = (phong.getMoTa() != null) ? phong.getMoTa() : "";
                    int soNguoi = phong.getSoChua(); // Lấy trực tiếp
                    // highlight-end
                    String price = String.format("%,.0f đ", phong.getGiaTienMotDem());

                    String tenTrangThai = "Không xác định";
                    boolean isAvailable = false;
                    if (phong.getTrangThaiPhong() != null) {
                        tenTrangThai = phong.getTrangThaiPhong().getTenTrangThai();
                        isAvailable = tenTrangThai.equalsIgnoreCase("Sẵn sàng");
                    }
                    String roomId = phong.getMaPhong();

                    // highlight-start
                    // Gọi hàm createRoomCard với tham số mới
                    JPanel card = createRoomCard(roomNum, roomType, moTa, soNguoi, price, isAvailable, roomId,
                            tenTrangThai, controller);
                    // highlight-end
                    roomGridPanel.add(card);
                } catch (Exception e) {
                    System.err.println("Lỗi populateRoomCards (List<Phong>): " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } else if (controller == null) {
            System.err.println("Lỗi: Controller chưa được khởi tạo trong PanelDatPhongContent!");
        }
        roomGridPanel.revalidate();
        roomGridPanel.repaint();
    }

    /**
     * Tạo thẻ phòng (gắn listener gọi controller)
     * (ĐÃ SỬA: Hiển thị Mô tả + Số người thay vì Tầng/Diện tích)
     *
     * @param roomNum      Mã phòng (ví dụ: "P101")
     * @param roomType     Loại phòng (ví dụ: "Tiêu chuẩn")
     * @param moTa         Mô tả chi tiết phòng
     * @param soNguoi      Số người ở tối đa
     * @param price        Giá phòng đã định dạng (ví dụ: "500.000 đ")
     * @param isAvailable  Phòng có sẵn sàng không (true/false)
     * @param roomId       Mã phòng (dùng cho sự kiện)
     * @param tenTrangThai Tên trạng thái (ví dụ: "Sẵn sàng")
     * @param ctrl         Controller xử lý sự kiện (hoặc this nếu tích hợp)
     * @return JPanel hiển thị thông tin phòng
     */
    // Sửa lại tham số đầu vào của hàm
    private JPanel createRoomCard(String roomNum, String roomType, String moTa, int soNguoi, String price,
            boolean isAvailable, String roomId, String tenTrangThai, EventDatPhong ctrl) {
        JPanel card = new JPanel(new BorderLayout(0, 8)); // Giảm khoảng cách dọc
        card.setBackground(UITheme.COLOR_WHITE);
        // Giảm padding và border nếu cần
        card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(UITheme.CARD_BORDER),
                new EmptyBorder(10, 10, 10, 10)));
        // --- Selected state ---
        boolean isSelected = selectedRoomIds.contains(roomId);

        // --- Phần trên: Mã phòng và Trạng thái --- (có badge "Đã chọn" khi selected)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel numLabel = new JLabel(roomNum);
        numLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel leftWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftWrap.setOpaque(false);
        leftWrap.add(numLabel);

        JLabel selectedBadge = new JLabel("✓ Đã chọn");
        selectedBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        selectedBadge.setOpaque(true);
        selectedBadge.setBackground(new Color(138, 43, 226));
        selectedBadge.setForeground(Color.WHITE);
        selectedBadge.setBorder(new EmptyBorder(4, 8, 4, 8));
        selectedBadge.setVisible(isSelected && isAvailable);
        leftWrap.add(selectedBadge);

        JLabel statusLabel = new JLabel(tenTrangThai);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        StatusColors colors = getStatusColors(tenTrangThai); // Giả sử hàm này tồn tại
        statusLabel.setForeground(colors.fg);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(colors.bg);
        statusLabel.setBorder(new EmptyBorder(2, 5, 2, 5));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        topPanel.add(leftWrap, BorderLayout.WEST);
        topPanel.add(statusLabel, BorderLayout.EAST);
        card.add(topPanel, BorderLayout.NORTH);

        // --- Phần giữa: Loại phòng, Mô tả, Số người ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        JLabel typeLabel = new JLabel(roomType);
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        centerPanel.add(typeLabel);
        centerPanel.add(Box.createVerticalStrut(3)); // Khoảng cách nhỏ

        // Hiển thị Mô tả + Số người
        String moTaHienThi = (moTa != null && !moTa.isEmpty()) ? moTa : "Không có mô tả";
        // highlight-start
        // Tạo chuỗi details mới sử dụng moTa và soNguoi từ tham số
        String detailsText = String.format("%s<br>• %d người", moTaHienThi, soNguoi);
        JLabel detailsLabel = new JLabel("<html>" + detailsText + "</html>");
        // highlight-end
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailsLabel.setForeground(UITheme.COLOR_TEXT_MUTED); // Giả sử màu này tồn tại
        centerPanel.add(detailsLabel);

        card.add(centerPanel, BorderLayout.CENTER);

        // --- Phần dưới: Giá và Nút chọn --- (Giữ nguyên)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        JLabel priceLabel = new JLabel("<html><b>" + price + "</b> /đêm</html>");
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton selectButton = new JButton();
        selectButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        selectButton.setFocusPainted(false);
        selectButton.setOpaque(true);
        selectButton.setContentAreaFilled(true);
        updateRoomButtonAppearance(selectButton, isSelected, isAvailable); // Hàm style nút
        selectButton.addActionListener(e -> ctrl.handleRoomSelectionToggle(roomId, (JButton) e.getSource()));
        bottomPanel.add(priceLabel, BorderLayout.CENTER);
        bottomPanel.add(selectButton, BorderLayout.EAST);
        card.add(bottomPanel, BorderLayout.SOUTH);

        // --- Sự kiện Click cho toàn bộ Card --- (Giữ nguyên)
        if (isAvailable) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evt) {
                    if (!(evt.getSource() instanceof JButton)) {
                        ctrl.handleRoomSelectionToggle(roomId, selectButton);
                    }
                }
            });
        } else {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }

        // Thêm viền tím nếu được chọn (Giữ nguyên)
        if (isSelected && isAvailable) {
            card.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(138, 43, 226), 2),
                    new EmptyBorder(11, 11, 11, 11)));
        }

        return card;
    }

    /**
     * Cập nhật giao diện của nút chọn phòng (màu nền, chữ, viền)
     * (Sửa lại: Đảm bảo màu chữ trắng rõ ràng trên nền xanh/tím)
     */
    private void updateRoomButtonAppearance(JButton button, boolean isSelected, boolean isAvailable) {
        // --- Định nghĩa màu (Đảm bảo các màu này đậm) ---
        // Lấy từ hằng số hoặc định nghĩa trực tiếp
        Color ACCENT_BLUE_COLOR = UITheme.ACCENT_BLUE; // new Color(24, 90, 219);
        // Color for selected (purple) is available as literal below when needed
        Color COLOR_DISABLED_BG_COLOR = new Color(220, 220, 220);
        Color COLOR_DISABLED_FG_COLOR = new Color(150, 150, 150);
        Color COLOR_DISABLED_BORDER_COLOR = new Color(180, 180, 180);
        Color COLOR_RED_COLOR = UITheme.COLOR_RED; // Màu đỏ cho nút Bỏ chọn

        Border paddingBorder = new EmptyBorder(5, 15, 5, 15);
        Border lineBorder;

        // --- Logic đặt màu ---
        if (!isAvailable) { // Phòng không sẵn sàng
            button.setEnabled(false);
            button.setText("Chọn");
            button.setBackground(COLOR_DISABLED_BG_COLOR);
            button.setForeground(COLOR_DISABLED_FG_COLOR);
            lineBorder = new LineBorder(COLOR_DISABLED_BORDER_COLOR, 1);
        } else if (isSelected) { // Sẵn sàng và ĐÃ chọn -> Nút Bỏ chọn
            button.setEnabled(true);
            button.setText("Bỏ chọn");
            button.setBackground(COLOR_RED_COLOR); // Nền đỏ
            button.setForeground(Color.WHITE);
            lineBorder = new LineBorder(COLOR_RED_COLOR.darker(), 1);
        } else { // Sẵn sàng và CHƯA chọn -> Nút Chọn
            button.setEnabled(true);
            button.setText("Chọn");
            button.setBackground(ACCENT_BLUE_COLOR); // Nền xanh đậm
            button.setForeground(Color.WHITE);
            lineBorder = new LineBorder(ACCENT_BLUE_COLOR.darker(), 1);
        }

        // --- Áp dụng Style ---
        button.setBorder(new CompoundBorder(lineBorder, paddingBorder));
        // Đảm bảo màu nền được vẽ đúng cách
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        // Yêu cầu vẽ lại nút ngay lập tức
        button.repaint();
    }

    /** Lớp Helper cho màu Trạng thái */
    private static class StatusColors {
        Color bg;
        Color fg;

        StatusColors(Color bg, Color fg) {
            this.bg = bg;
            this.fg = fg;
        }
    }

    /** Logic lấy màu trạng thái */
    private StatusColors getStatusColors(String status) {
        if (status == null)
            status = ""; // Tránh NullPointerException
        switch (status) {
            case "Sẵn sàng":
                return new StatusColors(UITheme.STATUS_GREEN_BG, UITheme.STATUS_GREEN_FG);
            case "Đã thuê":
            case "Đã đặt": // Thêm "Đã đặt"
                return new StatusColors(UITheme.STATUS_RED_BG, UITheme.STATUS_RED_FG);
            case "Bảo trì":
                return new StatusColors(UITheme.STATUS_ORANGE_BG, UITheme.STATUS_ORANGE_FG);
            case "Đang dọn":
                return new StatusColors(UITheme.STATUS_YELLOW_BG, UITheme.STATUS_YELLOW_FG);
            default:
                return new StatusColors(new Color(240, 240, 240), UITheme.COLOR_TEXT_MUTED);
        }
    }

    /**
     * Helper: Tạo JToggleButton lọc phòng
     */
    private JToggleButton createFilterToggleButton(String text, ButtonGroup group, boolean selected,
            EventDatPhong ctrl) {
        JToggleButton button = new JToggleButton(text, selected);
        button.setFocusPainted(false);
        button.addActionListener(e -> {
            // SỬA: Hàm filterRooms() của controller đã tự bắt lỗi
            ctrl.filterRooms();
        }); // Gắn listener
        if (group != null) {
            group.add(button);
        }
        return button;
    }

    /** Helper: Định dạng nút active nhóm Loại phòng */
    public void styleActiveTypeButton(JToggleButton button) {
        button.setForeground(UITheme.COLOR_WHITE);
        button.setBackground(UITheme.ACCENT_BLUE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
    }

    /** Helper: Định dạng nút active nhóm Số người */
    public void styleActivePeopleButton(JToggleButton button) {
        button.setForeground(UITheme.COLOR_WHITE);
        button.setBackground(UITheme.COLOR_GREEN);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
    }

    /** Helper: Reset định dạng nút lọc */
    public void resetButtonStyle(JToggleButton button) {
        button.setForeground(Color.BLACK);
        button.setBackground(UIManager.getColor("Button.background"));
        button.setOpaque(false);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
    }

    /** Helper: Định dạng nút active nhóm Tầng */
    public void styleActiveFloorButton(JToggleButton button) {
        button.setForeground(UITheme.COLOR_WHITE);
        button.setBackground(new Color(100, 149, 237)); // Cornflower Blue
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
    }

    /** Helper: Định dạng nút active nhóm Trạng thái */
    public void styleActiveStatusButton(JToggleButton button) {
        button.setForeground(UITheme.COLOR_WHITE);
        button.setBackground(new Color(147, 112, 219)); // Medium Purple
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
    }

    /** Cập nhật nút "Tiếp tục" */
    public void updateContinueButton() {
        int count = selectedRoomIds.size();
        if (count > 0) {
            btnContinueBooking.setText("Tiếp tục (" + count + " phòng)");
            btnContinueBooking.setEnabled(true);
        } else {
            btnContinueBooking.setText("Tiếp tục (0 phòng)");
            btnContinueBooking.setEnabled(false);
        }
        // Update new top-right action buttons if present
        if (btnBookLater != null) {
            btnBookLater.setText("Đặt phòng trước (" + count + ")");
            btnBookLater.setEnabled(count > 0);
        }
        if (btnBookAndCheckin != null) {
            btnBookAndCheckin.setText("Đặt & Check-in ngay (" + count + ")");
            btnBookAndCheckin.setEnabled(count > 0);
        }
    }

    // --- HÀM LẤY DỮ LIỆU TỪ DAO ---

    /**
     * Lấy dữ liệu đặt phòng TỪ CSDL.
     * SỬA: Bọc trong try-catch và trả về mảng rỗng nếu lỗi.
     */
    public Object[][] getAllBookingData() { // Bỏ 'throws SQLException'
        System.out.println("--- Lấy dữ liệu đặt phòng TỪ CSDL ---");
        try {
            // SỬA: Gọi hàm lọc với tham số mặc định
            // Điều này đảm bảo nó chỉ tải "Đã xác nhận" lúc đầu (nếu bạn muốn)
            // Hoặc gọi hàm lọc với "Tất cả"
            List<Object[]> dataList = phieuDatPhongDAO.getFilteredBookingData("", "Tất cả");

            if (dataList == null) {
                return new Object[0][0]; // Trả về mảng rỗng nếu lỗi
            }
            return dataList.toArray(new Object[0][]);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách đặt phòng: " + e.getMessage(), "Lỗi CSDL",
                    JOptionPane.ERROR_MESSAGE);
            return new Object[0][0]; // Trả về mảng rỗng
        }
    }

    /**
     * Lấy dữ liệu phòng TỪ CSDL.
     * SỬA: Bọc trong try-catch và trả về List rỗng nếu lỗi.
     */
    public List<Phong> getAllRoomData() { // Bỏ 'throws SQLException'
        System.out.println("--- Lấy dữ liệu phòng TỪ CSDL ---");
        try {
            // SỬA: Gọi hàm lọc với tham số mặc định "Tất cả"
            List<Phong> dataList = phongDAO.getFilteredPhong(null, -1, null, null, null, null);

            if (dataList == null) {
                return new ArrayList<Phong>();
            }
            return dataList;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách phòng: " + e.getMessage(), "Lỗi CSDL",
                    JOptionPane.ERROR_MESSAGE);
            return new ArrayList<Phong>(); // Trả về List rỗng
        }
    }
}
