package connectDB;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Cung cấp kết nối tới SQL Server.
 *
 * <p>Mỗi lần gọi {@link #getConnection()} sẽ trả về một kết nối MỚI, vì vậy nơi gọi
 * PHẢI tự đóng kết nối, tốt nhất bằng try-with-resources:
 *
 * <pre>
 * try (Connection con = ConnectDB.getConnection();
 *      PreparedStatement ps = con.prepareStatement(sql)) { ... }
 * </pre>
 *
 * <p>Thứ tự ưu tiên cấu hình (nguồn sau ghi đè nguồn trước):
 * <ol>
 *   <li>Giá trị mặc định bên dưới (dùng cho môi trường phát triển cục bộ)</li>
 *   <li>File {@code src/database.properties} (vị trí cũ, giữ để tương thích)</li>
 *   <li>File {@code database.properties} ở thư mục gốc dự án</li>
 *   <li>Biến môi trường {@code DB_URL}, {@code DB_USER}, {@code DB_PASSWORD}</li>
 * </ol>
 * Xem {@code database.properties.example} để biết định dạng file.
 */
public final class ConnectDB {

    private static final Properties props = new Properties();

    static {
        props.setProperty("db.url",
                "jdbc:sqlserver://localhost:1433;databaseName=QuanLyKhachSan;encrypt=true;trustServerCertificate=true");
        props.setProperty("db.user", "sa");
        props.setProperty("db.password", "sapassword");

        loadFile("src/database.properties");
        loadFile("database.properties");

        overrideFromEnv("db.url", "DB_URL");
        overrideFromEnv("db.user", "DB_USER");
        overrideFromEnv("db.password", "DB_PASSWORD");

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Không thể tải JDBC driver: " + e.getMessage());
        }
    }

    private ConnectDB() {
    }

    private static void loadFile(String path) {
        File propFile = new File(path);
        if (!propFile.isFile()) {
            return;
        }
        try (FileInputStream input = new FileInputStream(propFile)) {
            Properties fileProps = new Properties();
            fileProps.load(input);
            props.putAll(fileProps);
        } catch (IOException e) {
            System.err.println("Cảnh báo: Không thể đọc file cấu hình " + path + ": " + e.getMessage());
        }
    }

    private static void overrideFromEnv(String key, String envName) {
        String value = System.getenv(envName);
        if (value != null && !value.isBlank()) {
            props.setProperty(key, value);
        }
    }

    /**
     * Mở một kết nối mới tới CSDL. Nơi gọi chịu trách nhiệm đóng kết nối.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }

    /** Kiểm tra nhanh cấu hình kết nối: chạy trực tiếp lớp này. */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Kết nối thành công!");
            System.out.println("Database: " + conn.getCatalog());
            System.out.println("Server version: " + conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
