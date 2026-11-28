package dao;

import connectDB.ConnectDB;
import entity.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class PhieuDatPhong_DAO {

    public PhieuDatPhong_DAO() {
        // Constructor
    }

    /**
     * Thêm một phiếu đặt phòng mới (DÙNG CHO TRANSACTION)
     * (SỬA: Đã xóa cột 'maNV' để khớp CSDL)
     */
    public boolean addPhieuDatPhong(PhieuDatPhong pdp, String trangThai, Connection con) throws SQLException {
        // SỬA: Thêm cột trangThai được truyền vào tham số
        String sql = "INSERT INTO PhieuDatPhong (maPhieu, ngayDatPhong, ngayNhanPhong, ngayTraPhong, maNV, maKH, maPhong, trangThai) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, pdp.getMaPhieu());
            pstmt.setTimestamp(2, Timestamp.valueOf(pdp.getNgayDatPhong()));
            pstmt.setTimestamp(3, Timestamp.valueOf(pdp.getNgayNhanPhong()));
            pstmt.setTimestamp(4, Timestamp.valueOf(pdp.getNgayTraPhong()));
            pstmt.setString(5, pdp.getNhanVien().getMaNV());
            pstmt.setString(6, pdp.getKhachHang().getMaKH());
            pstmt.setString(7, pdp.getPhong().getMaPhong());
            pstmt.setString(8, trangThai);

            int n = pstmt.executeUpdate();
            return n > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi khi thêm phiếu đặt phòng (transaction): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Xóa phiếu đặt phòng theo mã phiếu.
     */
    public boolean deletePhieuDatPhong(String maPhieu) throws SQLException {
        Connection con = ConnectDB.getConnection();
        String sql = "DELETE FROM PhieuDatPhong WHERE maPhieu = ?";
        try (con; PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, maPhieu);
            int n = pstmt.executeUpdate();
            return n > 0;
        } catch (SQLException e) {
            System.err.println("Lỗi khi xóa phiếu đặt phòng: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // Check-in: cập nhật trạng thái Phiếu -> "Đã nhận phòng" và Phòng -> "Đang thuê"
    public boolean checkIn(String maPhieu, int maTrangThaiDaThue) throws SQLException {
        return capNhatPhieuVaPhong(maPhieu, "Đã nhận phòng", maTrangThaiDaThue);
    }

    // Check-out: cập nhật trạng thái Phiếu -> "Đã trả phòng" và Phòng -> "Đang dọn"
    public boolean checkOut(String maPhieu, int maTrangThaiDangDon) throws SQLException {
        return capNhatPhieuVaPhong(maPhieu, "Đã trả phòng", maTrangThaiDangDon);
    }

    /**
     * Cập nhật trạng thái phiếu và trạng thái phòng trong CÙNG MỘT transaction,
     * tránh trường hợp phiếu đã đổi trạng thái nhưng phòng thì chưa (hoặc ngược lại).
     */
    private boolean capNhatPhieuVaPhong(String maPhieu, String trangThaiPhieu, int maTrangThaiPhong)
            throws SQLException {
        try (Connection con = ConnectDB.getConnection()) {
            String maPhong = findMaPhongByMaPhieu(con, maPhieu);
            if (maPhong == null)
                return false;

            con.setAutoCommit(false);
            try (PreparedStatement psPhieu = con.prepareStatement(
                         "UPDATE PhieuDatPhong SET trangThai = ? WHERE maPhieu = ?");
                 PreparedStatement psPhong = con.prepareStatement(
                         "UPDATE Phong SET maTrangThai = ? WHERE maPhong = ?")) {
                psPhieu.setString(1, trangThaiPhieu);
                psPhieu.setString(2, maPhieu);
                int n1 = psPhieu.executeUpdate();

                psPhong.setInt(1, maTrangThaiPhong);
                psPhong.setString(2, maPhong);
                int n2 = psPhong.executeUpdate();

                if (n1 > 0 && n2 > 0) {
                    con.commit();
                    return true;
                }
                con.rollback();
                return false;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Helper: Tìm mã phòng dựa trên mã phiếu.
     */
    private String findMaPhongByMaPhieu(Connection con, String maPhieu) throws SQLException {
        String maPhong = null;
        String sql = "SELECT maPhong FROM PhieuDatPhong WHERE maPhieu = ?";
        try (PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, maPhieu);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    maPhong = rs.getString("maPhong");
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi tìm mã phòng từ mã phiếu: " + e.getMessage());
            e.printStackTrace();
            throw e; // Ném lỗi ra ngoài
        }
        return maPhong;
    }

    /**
     * SỬA: Lấy dữ liệu hiển thị (Code mới - Ngắn gọn và Nhanh hơn nhiều)
     */
    public List<Object[]> getFilteredBookingData(String searchText, String selectedFilterUI) throws SQLException {
        List<Object[]> dataList = new ArrayList<>();
        Connection con = ConnectDB.getConnection();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // --- SQL MỚI: JOIN TRỰC TIẾP QUA pdp.maHoaDon ---
        String sql = "SELECT kh.hoTen, kh.sdt, kh.email, p.maPhong, pdp.ngayNhanPhong, pdp.ngayTraPhong, " +
                "pdp.maPhieu, pdp.trangThai, kh.maKH, " +
                "ISNULL(hd.tongTien, 0) as tongTienHD " + // Lấy tiền trực tiếp
                "FROM PhieuDatPhong pdp " +
                "JOIN KhachHang kh ON pdp.maKH = kh.maKH " +
                "JOIN Phong p ON pdp.maPhong = p.maPhong " +
                "LEFT JOIN HoaDon hd ON pdp.maHoaDon = hd.maHoaDon " + // <-- JOIN ĐƠN GIẢN
                "WHERE 1=1";

        if (selectedFilterUI != null && !selectedFilterUI.equals("Tất cả")) {
            sql += " AND pdp.trangThai = ?";
        }
        if (searchText != null && !searchText.isEmpty()) {
            sql += " AND (kh.hoTen LIKE ? OR kh.sdt LIKE ? OR p.maPhong LIKE ? OR pdp.maPhieu LIKE ?)";
        }
        sql += " ORDER BY pdp.ngayNhanPhong DESC";

        try (con; PreparedStatement stmt = con.prepareStatement(sql)) {
            // ... (Phần set tham số giữ nguyên như cũ) ...
            int paramIndex = 1;
            if (selectedFilterUI != null && !selectedFilterUI.equals("Tất cả")) {
                stmt.setString(paramIndex++, selectedFilterUI);
            }
            if (searchText != null && !searchText.isEmpty()) {
                String searchPattern = "%" + searchText + "%";
                stmt.setString(paramIndex++, searchPattern);
                stmt.setString(paramIndex++, searchPattern);
                stmt.setString(paramIndex++, searchPattern);
                stmt.setString(paramIndex++, searchPattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // ... (Phần lấy dữ liệu giữ nguyên) ...
                    String tenKH = rs.getString("hoTen");
                    String sdt = rs.getString("sdt");
                    String maPhong = rs.getString("maPhong");
                    String email = rs.getString("email");
                    if (email == null) email = "";

                    double tongTienHD = rs.getDouble("tongTienHD"); // Lấy tiền

                    String maPhieu = rs.getString("maPhieu");
                    String maKH = rs.getString("maKH");
                    String trangThaiPhieu = rs.getString("trangThai");
                    Timestamp tsNhan = rs.getTimestamp("ngayNhanPhong");
                    Timestamp tsTra = rs.getTimestamp("ngayTraPhong");
                    String ngayNhanStr = (tsNhan != null) ? tsNhan.toLocalDateTime().format(dtf) : "";
                    String ngayTraStr = (tsTra != null) ? tsTra.toLocalDateTime().format(dtf) : "";

                    int statusUI = 0;
                    if (trangThaiPhieu != null) {
                        if (trangThaiPhieu.equalsIgnoreCase("Đã xác nhận")) statusUI = 1;
                        else if (trangThaiPhieu.equalsIgnoreCase("Đã nhận phòng")) statusUI = 2;
                        else if (trangThaiPhieu.equalsIgnoreCase("Đã trả phòng")) statusUI = 3;
                    }

                    Object[] row = {
                            tenKH, sdt, maPhong, ngayNhanStr, ngayTraStr, maPhieu,
                            trangThaiPhieu, statusUI, maKH, email, tongTienHD
                    };
                    dataList.add(row);
                }
            }
        }
        return dataList;
    }

    public int demCheckInHomNay() {
        String sql = """
                    SELECT COUNT(*)
                    FROM PhieuDatPhong
                    WHERE CAST(ngayNhanPhong AS DATE) = CAST(GETDATE() AS DATE)
                      AND trangThai = N'Đã xác nhận'
                """;

        try (var con = ConnectDB.getConnection();
                var ps = con.prepareStatement(sql);
                var rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int demCheckOutHomNay() {
        String sql = """
                    SELECT COUNT(*)
                    FROM PhieuDatPhong
                    WHERE CAST(ngayTraPhong AS DATE) = CAST(GETDATE() AS DATE)
                      AND trangThai = N'Đã nhận phòng'
                """;

        try (var con = ConnectDB.getConnection();
                var ps = con.prepareStatement(sql);
                var rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    /**
     * MỚI: Cập nhật mã hóa đơn vào phiếu đặt phòng sau khi thanh toán
     */
    public boolean updateMaHoaDon(String maPhieu, String maHoaDon) {
        String sql = "UPDATE PhieuDatPhong SET maHoaDon = ? WHERE maPhieu = ?";
        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            ps.setString(2, maPhieu);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}