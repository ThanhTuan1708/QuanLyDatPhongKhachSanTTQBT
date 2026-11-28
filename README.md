# TBQTT Hotel – Quản lý đặt phòng khách sạn

Ứng dụng desktop (Java Swing + SQL Server) hỗ trợ hai vai trò:

- **Lễ tân**: dashboard, đặt phòng, check-in/check-out, khách hàng, phòng, dịch vụ.
- **Quản lý**: dashboard tổng quan, nhân viên & ca làm, thống kê, khuyến mãi.

Kịch bản sử dụng chi tiết: [KICH_BAN_SU_DUNG.md](KICH_BAN_SU_DUNG.md). Hướng dẫn trong ứng dụng: `src/HDSD/Huong_dan_sd.html`.

## Yêu cầu

| Thành phần | Phiên bản |
|---|---|
| JDK | 17 trở lên (đã kiểm tra với JDK 21; code dùng text block nên **không chạy được trên Java 8**) |
| SQL Server | 2019/2022 (đã kiểm tra với SQL Server 2022), bật TCP/IP cổng 1433 và đăng nhập SQL Server Authentication |
| IDE (tuỳ chọn) | IntelliJ IDEA (mở thư mục dự án, module `cc1.iml`), VS Code hoặc Eclipse |

Các thư viện nằm sẵn trong `library/`:

| File | Dùng cho |
|---|---|
| `mssql-jdbc-12.4.2.jre11.jar` | Driver JDBC cho SQL Server |
| `jcalendar-1.4.jar` | Ô chọn ngày (`JDateChooser`) |
| `flatlaf-demo-3.7.jar` | Giao diện FlatLaf (`FlatLightLaf`) |

## Cài đặt cơ sở dữ liệu

1. Tạo CSDL tên **`QuanLyKhachSan`** trên SQL Server.
2. Tạo bảng và dữ liệu mẫu cho các bảng: `NhanVien`, `KhachHang`, `Phong`, `LoaiPhong`, `TrangThaiPhong`,
   `PhieuDatPhong`, `HoaDon`, `ChiTietHoaDon_Phong`, `ChiTietHoaDon_DichVu`, `DichVu`, `KhuyenMai`,
   `LichLamViec`, `NhiemVuCaLam`.

> ⚠️ Repo hiện **chưa có script tạo CSDL**. Hãy xuất script từ máy đang chạy được
> (SSMS → chuột phải CSDL → *Tasks → Generate Scripts…* → *Types of data to script: Schema and data*)
> và lưu vào thư mục `database/` để cả nhóm dùng chung.

## Cấu hình kết nối

Mặc định ứng dụng kết nối `localhost:1433`, CSDL `QuanLyKhachSan`, user `sa`.
Để dùng thông tin của máy bạn, **không sửa code** mà làm một trong hai cách:

**Cách 1 – file cấu hình** (khuyên dùng):

```powershell
Copy-Item database.properties.example database.properties
```

Sau đó sửa `db.url`, `db.user`, `db.password` trong `database.properties`.
File này đã nằm trong `.gitignore` nên mật khẩu không bị đẩy lên GitHub.

**Cách 2 – biến môi trường**: `DB_URL`, `DB_USER`, `DB_PASSWORD` (ghi đè file cấu hình).

Kiểm tra nhanh kết nối bằng cách chạy lớp `connectDB.ConnectDB` (có hàm `main`).

## Chạy ứng dụng

**Từ IDE**: chạy lớp `ui.Application` với thư mục làm việc là thư mục gốc dự án.

**Từ dòng lệnh** (PowerShell, tại thư mục gốc dự án). Trước tiên kiểm tra `java -version` và
`javac -version` đều từ **17 trở lên** — nếu `java` trên PATH vẫn là Java 8 thì sẽ gặp lỗi
`UnsupportedClassVersionError`; khi đó sửa biến PATH/JAVA_HOME hoặc gọi thẳng `"C:\Program Files\Java\jdk-21\bin\java.exe"`.

```powershell
javac -encoding UTF-8 -d out -cp "library/*" (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp "out;src;library/*" ui.Application
```

(`src` nằm trong classpath để nạp ảnh `src/image`, `src/img` và file hướng dẫn `src/HDSD`.
Thư mục `out/` đã được `.gitignore`.)

## Cấu trúc mã nguồn

```
src/
├── connectDB/ConnectDB.java      Tạo kết nối JDBC (mỗi lần gọi trả về kết nối mới)
├── entity/                       Lớp thực thể (NhanVien, Phong, HoaDon, ...)
├── dao/                          Truy vấn CSDL cho từng thực thể
├── event/                        Controller xử lý sự kiện cho từng màn hình
└── ui/
    ├── Application.java          Điểm khởi chạy, luồng đăng nhập/đăng xuất
    └── gui/
        ├── UITheme.java          Bảng màu dùng chung
        ├── GUI_NhanVienLeTan.java    Khung cửa sổ Lễ tân (sidebar + CardLayout)
        ├── GUI_NhanVienQuanLy.java   Khung cửa sổ Quản lý
        ├── Panel*Content.java    Từng màn hình chức năng
        ├── GUI_CheckIn/CheckOut  Cửa sổ check-in/check-out nhanh từ dashboard
        └── FormDialog/           Các hộp thoại (đăng nhập, hoá đơn, form thêm/sửa, ...)
```

### Quy ước khi viết DAO

`ConnectDB.getConnection()` luôn mở **kết nối mới**, vì vậy phải đóng nó bằng try-with-resources,
nếu không SQL Server sẽ bị rò rỉ kết nối:

```java
try (Connection con = ConnectDB.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setString(1, ma);
    try (ResultSet rs = ps.executeQuery()) { ... }
}
```

Luôn dùng `PreparedStatement` với tham số `?` (không nối chuỗi SQL), và khi cần cập nhật nhiều bảng
cùng lúc thì dùng chung một `Connection` với `setAutoCommit(false)` / `commit()` / `rollback()`.
