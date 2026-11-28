# TBQTT Hotel – Quản lý đặt phòng khách sạn

Ứng dụng desktop **Java Swing + SQL Server** dùng cho lễ tân và quản lý khách sạn: đặt phòng,
check-in/check-out, lập hoá đơn, quản lý khách hàng, phòng, dịch vụ, nhân viên, khuyến mãi và thống kê doanh thu.

## Mục lục

- [Tính năng](#tính-năng)
- [Công nghệ](#công-nghệ)
- [Cài đặt nhanh](#cài-đặt-nhanh)
- [Cài đặt cơ sở dữ liệu](#cài-đặt-cơ-sở-dữ-liệu)
- [Cấu hình kết nối](#cấu-hình-kết-nối)
- [Chạy ứng dụng](#chạy-ứng-dụng)
- [Kiến trúc](#kiến-trúc)
- [Luồng nghiệp vụ & trạng thái](#luồng-nghiệp-vụ--trạng-thái)
- [Cơ sở dữ liệu](#cơ-sở-dữ-liệu)
- [Cấu trúc mã nguồn](#cấu-trúc-mã-nguồn)
- [Quy ước khi phát triển](#quy-ước-khi-phát-triển)
- [Xử lý sự cố](#xử-lý-sự-cố)
- [Hạn chế đã biết](#hạn-chế-đã-biết)

Tài liệu liên quan: [Kịch bản sử dụng](KICH_BAN_SU_DUNG.md) · Hướng dẫn trong ứng dụng (`src/HDSD/Huong_dan_sd.html`, nút **? Hướng dẫn** ở sidebar).

## Tính năng

Sau khi đăng nhập, ứng dụng mở giao diện theo **loại nhân viên** (`NhanVien.maLoaiNV`).

### Nhân viên lễ tân

| Màn hình | Chức năng |
|---|---|
| **Dashboard** | Lịch làm việc trong tuần, nhiệm vụ và thống kê ca làm hôm nay; mở nhanh cửa sổ check-in / check-out |
| **Đặt phòng** | Sơ đồ phòng dạng thẻ; lọc theo khoảng ngày, số người lớn/trẻ em, loại phòng, tầng, trạng thái; chọn nhiều phòng, dịch vụ, khuyến mãi rồi **Đặt phòng trước** hoặc **Đặt & Check-in ngay**; hoá đơn (tiền phòng + dịch vụ − khuyến mãi + VAT) được lập ngay khi đặt |
| **Check In/Out** | Danh sách phiếu đặt phòng, tìm kiếm, xác nhận thông tin khách, check-in; check-out và xem/in hoá đơn; xem lịch sử check-out |
| **Khách hàng** | Thêm / sửa / xoá khách hàng; hạng thành viên, số lần lưu trú, tổng chi tiêu |
| **Phòng** | Thêm / sửa / xoá phòng, đổi trạng thái (ví dụ đánh dấu đã dọn xong) |
| **Dịch vụ** | Danh mục dịch vụ, thêm / sửa / xoá, tìm kiếm |

### Nhân viên quản lý

| Màn hình | Chức năng |
|---|---|
| **Dashboard** | Doanh thu hôm nay, tỷ lệ lấp đầy, ADR, RevPAR, lịch làm việc hôm nay, lưu lượng khách theo giờ, tình trạng phòng |
| **Nhân viên** | Thêm / sửa / xoá nhân viên, thống kê số nhân viên theo loại |
| **Thống kê** | KPI theo tháng, biểu đồ doanh thu và lượt đặt phòng 12 tháng, cơ cấu loại phòng |
| **Khuyến mãi** | Thêm / sửa / xoá chương trình khuyến mãi (chiết khấu %, thời gian áp dụng, lượt sử dụng) |

## Công nghệ

| Thành phần | Phiên bản / ghi chú |
|---|---|
| Ngôn ngữ | Java **17+** (code dùng text block `"""`; đã kiểm tra với JDK 21) |
| Giao diện | Swing, FlatLaf (`FlatLightLaf`), JCalendar (`JDateChooser`) |
| CSDL | Microsoft SQL Server 2019/2022 (đã kiểm tra với 2022) |
| Driver | Microsoft JDBC Driver 12.4.2 |

Các thư viện nằm sẵn trong `library/`, không cần Maven/Gradle:

| File | Dùng cho |
|---|---|
| `mssql-jdbc-12.4.2.jre11.jar` | Driver JDBC cho SQL Server |
| `jcalendar-1.4.jar` | Ô chọn ngày |
| `flatlaf-demo-3.7.jar` | Giao diện FlatLaf |

## Cài đặt nhanh

1. Cài **JDK 17+** và **SQL Server** (bản Developer/Express đều được).
2. Clone repo:

   ```powershell
   git clone https://github.com/ThanhTuan1708/QuanLyDatPhongKhachSanTTQBT.git
   ```

3. Tạo CSDL `QuanLyKhachSan` ([chi tiết](#cài-đặt-cơ-sở-dữ-liệu)).
4. Tạo file cấu hình kết nối ([chi tiết](#cấu-hình-kết-nối)).
5. Mở dự án bằng IntelliJ IDEA và chạy `ui.Application` ([chi tiết](#chạy-ứng-dụng)).

## Cài đặt cơ sở dữ liệu

### Chuẩn bị SQL Server

1. Mở **SQL Server Configuration Manager** → *SQL Server Network Configuration* → *Protocols for MSSQLSERVER*
   → bật **TCP/IP**, kiểm tra cổng **1433** (tab *IP Addresses* → *IPAll*), rồi khởi động lại dịch vụ SQL Server.
2. Trong SSMS: chuột phải server → *Properties* → *Security* → chọn **SQL Server and Windows Authentication mode**.
3. Bật tài khoản `sa` (hoặc tạo login riêng) và đặt mật khẩu.

### Tạo CSDL

Tạo CSDL tên **`QuanLyKhachSan`** với 14 bảng mô tả ở mục [Cơ sở dữ liệu](#cơ-sở-dữ-liệu).
Các bảng tra cứu cần có sẵn dữ liệu đúng mã như bảng [Mã tra cứu](#mã-tra-cứu), vì code dùng trực tiếp các mã này.

> ⚠️ Repo hiện **chưa có script tạo CSDL**. Người đang có CSDL chạy được hãy xuất script
> (SSMS → chuột phải CSDL → *Tasks → Generate Scripts…* → *Advanced → Types of data to script: Schema and data*)
> rồi commit vào thư mục `database/` để cả nhóm dùng chung.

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

Thứ tự ưu tiên (nguồn sau ghi đè nguồn trước): giá trị mặc định → `src/database.properties` →
`database.properties` ở thư mục gốc → biến môi trường.

Kiểm tra nhanh kết nối bằng cách chạy lớp `connectDB.ConnectDB` (có hàm `main`), kết quả mong đợi:

```
Kết nối thành công!
Database: QuanLyKhachSan
```

## Chạy ứng dụng

**Từ IntelliJ IDEA**: *File → Open* thư mục dự án (module `cc1.iml` đã khai báo sẵn thư viện),
chọn JDK 17+ ở *Project Structure*, rồi chạy lớp `ui.Application`.
Thư mục làm việc (*Working directory*) phải là thư mục gốc dự án để đọc được `database.properties`.

**Từ VS Code**: cài *Extension Pack for Java*; `.vscode/settings.json` đã khai báo thư viện trong `library/`.

**Từ dòng lệnh** (PowerShell, tại thư mục gốc dự án). Trước tiên kiểm tra `java -version` và
`javac -version` đều từ **17 trở lên** (xem [Xử lý sự cố](#xử-lý-sự-cố) nếu không đúng).

```powershell
javac -encoding UTF-8 -d out -cp "library/*" (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp "out;src;library/*" ui.Application
```

`src` nằm trong classpath để nạp ảnh `src/image`, `src/img` và file hướng dẫn `src/HDSD`.
Thư mục `out/` đã được `.gitignore`.

Khi khởi động, ứng dụng kiểm tra kết nối CSDL trước; nếu thất bại sẽ báo lỗi và thoát. Đăng nhập bằng
**mã nhân viên** (`NhanVien.maNV`) và mật khẩu tương ứng trong CSDL.

## Kiến trúc

Ứng dụng chia theo lớp; mỗi màn hình có một controller (`event`) gọi xuống DAO:

```mermaid
flowchart LR
    UI["ui.gui<br/>Panel*Content, FormDialog"] -->|sự kiện người dùng| EV["event<br/>Event*"]
    EV -->|gọi| DAO["dao<br/>*_DAO"]
    EV -->|cập nhật giao diện| UI
    DAO -->|JDBC| DB[("SQL Server<br/>QuanLyKhachSan")]
    DAO --> CN["connectDB.ConnectDB"]
    DAO -.->|trả về| EN["entity"]
    EV -.-> EN
```

| Lớp | Trách nhiệm |
|---|---|
| `ui.Application` | Điểm khởi chạy, kiểm tra kết nối, luồng đăng nhập/đăng xuất (`hienThiDangNhap()`) |
| `ui.gui.GUI_NhanVienLeTan` / `GUI_NhanVienQuanLy` | Khung cửa sổ: sidebar + `CardLayout` chứa các màn hình |
| `ui.gui.Panel*Content` | Một màn hình chức năng; dựng giao diện và gắn controller |
| `ui.gui.FormDialog.*` | Hộp thoại: đăng nhập, form thêm/sửa, hoá đơn, đặt phòng, lịch sử check-out |
| `event.Event*` | Xử lý sự kiện, kiểm tra dữ liệu nhập, gọi DAO, làm mới giao diện |
| `dao.*_DAO` | Truy vấn SQL bằng `PreparedStatement`, ánh xạ sang entity |
| `entity.*` | Đối tượng dữ liệu (POJO) và enum (`GioiTinh`, `LoaiNhanVien`) |
| `ui.gui.UITheme` | Bảng màu dùng chung |

## Luồng nghiệp vụ & trạng thái

### Đặt phòng → Check-in → Check-out

```mermaid
sequenceDiagram
    actor LT as Lễ tân
    participant App as Ứng dụng
    participant DB as CSDL
    LT->>App: Chọn phòng trống, dịch vụ, khuyến mãi, nhập khách hàng
    Note over App,DB: Một transaction
    App->>DB: KhachHang (nếu mới), HoaDon, PhieuDatPhong "Đã xác nhận"
    App->>DB: ChiTietHoaDon_Phong / _DichVu, giảm lượt KhuyenMai
    LT->>App: Check-in
    App->>DB: PhieuDatPhong "Đã nhận phòng", Phong "Đã thuê" (cùng transaction)
    LT->>App: Check-out
    App->>DB: PhieuDatPhong "Đã trả phòng", Phong "Đang dọn" (cùng transaction)
    App-->>LT: Hiển thị hoá đơn
    LT->>App: Dọn xong
    App->>DB: Phong "Sẵn sàng"
```

**Đặt & Check-in ngay** gộp bước đặt phòng và check-in cho khách đến trực tiếp
(phiếu lưu thẳng trạng thái "Đã nhận phòng", phòng chuyển "Đã thuê").

### Trạng thái phòng (`Phong.maTrangThai`)

```mermaid
stateDiagram-v2
    [*] --> SanSang
    SanSang: 0 · Sẵn sàng
    DaThue: 1 · Đã thuê
    DangDon: 2 · Đang dọn
    BaoTri: 3 · Bảo trì
    SanSang --> DaThue: Check-in
    DaThue --> DangDon: Check-out
    DangDon --> SanSang: Dọn xong
    SanSang --> BaoTri: Bảo trì
    BaoTri --> SanSang: Hoàn tất
```

### Trạng thái phiếu đặt phòng (`PhieuDatPhong.trangThai`)

`Đã xác nhận` → `Đã nhận phòng` → `Đã trả phòng`

## Cơ sở dữ liệu

### Sơ đồ quan hệ

```mermaid
erDiagram
    KhachHang ||--o{ PhieuDatPhong : "đặt"
    KhachHang ||--o{ HoaDon : "thanh toán"
    NhanVien ||--o{ PhieuDatPhong : "lập"
    NhanVien ||--o{ LichLamViec : "có"
    LoaiNhanVien ||--o{ NhanVien : "phân loại"
    LichLamViec ||--o{ NhiemVuCaLam : "gồm"
    Phong ||--o{ PhieuDatPhong : "được đặt"
    LoaiPhong ||--o{ Phong : "phân loại"
    TrangThaiPhong ||--o{ Phong : "trạng thái"
    HoaDon ||--o{ ChiTietHoaDon_Phong : "gồm"
    HoaDon ||--o{ ChiTietHoaDon_DichVu : "gồm"
    Phong ||--o{ ChiTietHoaDon_Phong : ""
    DichVu ||--o{ ChiTietHoaDon_DichVu : ""
    KhuyenMai |o--o{ HoaDon : "áp dụng"
    HoaDon |o--o{ PhieuDatPhong : "maHoaDon"
```

### Các bảng

| Bảng | Khoá chính | Cột chính |
|---|---|---|
| `NhanVien` | `maNV` | `hoTen`, `ngaySinh`, `gioiTinh`, `cccd`, `sdt`, `email`, `matKhau`, `maLoaiNV` → `LoaiNhanVien` |
| `LoaiNhanVien` | `maLoaiNV` | `tenLoaiNV` |
| `KhachHang` | `maKH` | `hoTen`, `gioiTinh`, `ngaySinh`, `cccd`, `sdt`, `email`, `diaChi`, `hangThanhVien`, `soLanLuuTru`, `ngayLuuTruGanNhat`, `tongChiTieu`, `danhGiaTrungBinh` |
| `Phong` | `maPhong` | `giaTienMotDem`, `moTa`, `soChua`, `maLoaiPhong` → `LoaiPhong`, `maTrangThai` → `TrangThaiPhong` |
| `LoaiPhong` | `maLoaiPhong` | `tenLoaiPhong` |
| `TrangThaiPhong` | `maTrangThai` | `tenTrangThai` |
| `PhieuDatPhong` | `maPhieu` | `ngayDatPhong`, `ngayNhanPhong`, `ngayTraPhong`, `maNV`, `maKH`, `maPhong`, `trangThai`, `maHoaDon` |
| `HoaDon` | `maHoaDon` | `ngayLap`, `VAT`, `hinhThucThanhToan`, `tongTien`, `maKH`, `maKhuyenMai` |
| `ChiTietHoaDon_Phong` | (`maHoaDon`, `maPhong`) | `thanhTien` |
| `ChiTietHoaDon_DichVu` | (`maHoaDon`, `maDichVu`) | `soLuong`, `thanhTien` |
| `DichVu` | `maDichVu` | `tenDichVu`, `gia`, `moTa` |
| `KhuyenMai` | `maKhuyenMai` | `tenKhuyenMai`, `chietKhau` (%), `ngayBatDau`, `ngayKetThuc`, `trangThai`, `luotSuDung` |
| `LichLamViec` | `maLichLam` | `maNV`, `ngayLam`, `caLam`, `gioBatDau`, `gioKetThuc`, `gioCong`, `tangCa`, `trangThai` |
| `NhiemVuCaLam` | `maNhiemVu` | `maLichLam`, `nhiemVu`, `thoiGian`, `ghiChu`, `trangThai` |

### Mã tra cứu

Code dùng trực tiếp các mã sau, nên dữ liệu trong CSDL phải khớp:

| `LoaiNhanVien` | Ý nghĩa | Enum `LoaiNhanVien` |
|---|---|---|
| 1 | Lễ tân | `LE_TAN` |
| 2 | Quản lý | `QUAN_LY` |

| `TrangThaiPhong` | Ý nghĩa |
|---|---|
| 0 | Sẵn sàng |
| 1 | Đã thuê |
| 2 | Đang dọn |
| 3 | Bảo trì |

| `LoaiPhong` | Ý nghĩa |
|---|---|
| 0 | Tiêu chuẩn |
| 1 | Deluxe |
| 2 | View biển |
| 3 | Gia đình |
| 4 | Tổng thống |

Mã phòng có dạng `P<tầng><số>` (ví dụ `P101` = tầng 1); bộ lọc **Tầng** dựa vào quy ước này.

## Cấu trúc mã nguồn

```
.
├── library/                      Thư viện .jar
├── src/
│   ├── connectDB/ConnectDB.java  Tạo kết nối JDBC (mỗi lần gọi trả về kết nối mới)
│   ├── entity/                   Lớp thực thể (NhanVien, Phong, HoaDon, ...)
│   ├── dao/                      Truy vấn CSDL cho từng thực thể
│   ├── event/                    Controller xử lý sự kiện cho từng màn hình
│   ├── ui/
│   │   ├── Application.java      Điểm khởi chạy, luồng đăng nhập/đăng xuất
│   │   └── gui/
│   │       ├── UITheme.java              Bảng màu dùng chung
│   │       ├── GUI_NhanVienLeTan.java    Khung cửa sổ Lễ tân
│   │       ├── GUI_NhanVienQuanLy.java   Khung cửa sổ Quản lý
│   │       ├── Panel*Content.java        Từng màn hình chức năng
│   │       ├── GUI_CheckIn/CheckOut      Cửa sổ check-in/check-out nhanh từ dashboard
│   │       └── FormDialog/               Các hộp thoại
│   ├── HDSD/                     Hướng dẫn sử dụng (HTML)
│   ├── image/, img/              Logo và ảnh nền form đăng nhập
├── database.properties.example   Mẫu cấu hình kết nối
├── KICH_BAN_SU_DUNG.md           Kịch bản sử dụng
└── cc1.iml, .idea/, .vscode/     Cấu hình IDE
```

## Quy ước khi phát triển

### Viết DAO

`ConnectDB.getConnection()` luôn mở **kết nối mới**, vì vậy phải đóng nó bằng try-with-resources,
nếu không SQL Server sẽ bị rò rỉ kết nối:

```java
try (Connection con = ConnectDB.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setString(1, ma);
    try (ResultSet rs = ps.executeQuery()) { ... }
}
```

- Luôn dùng `PreparedStatement` với tham số `?`, **không** nối chuỗi giá trị người dùng nhập vào SQL.
- Cập nhật nhiều bảng cho một nghiệp vụ thì dùng chung một `Connection` với
  `setAutoCommit(false)` / `commit()` / `rollback()` (xem `PhieuDatPhong_DAO.capNhatPhieuVaPhong`).
  Các hàm DAO nhận tham số `Connection con` là để dùng trong transaction như vậy và **không** tự đóng `con`.
- Cột `nvarchar` có tiếng Việt: hằng chuỗi trong SQL cần tiền tố `N'...'`.
- Không in mật khẩu hay dữ liệu cá nhân ra console.

### Thêm một màn hình mới

1. Tạo `ui/gui/PanelXxxContent.java` (kế thừa `JPanel`), dùng màu từ `UITheme`
   (`import static ui.gui.UITheme.*;`).
2. Tạo controller `event/EventXxx.java` nhận panel và DAO, xử lý sự kiện.
3. Trong `GUI_NhanVienLeTan` hoặc `GUI_NhanVienQuanLy`: thêm panel vào `CardLayout` và thêm nút ở sidebar.

### Làm việc nhóm với Git

- Không commit thẳng vào `master`; tạo nhánh cho mỗi tính năng/sửa lỗi rồi mở Pull Request.
- Không commit file build (`*.class`, `out/`, `bin/`), file nén và `database.properties` — đã có trong `.gitignore`.
- Khi đổi cấu trúc CSDL, cập nhật script trong `database/` và mục [Cơ sở dữ liệu](#cơ-sở-dữ-liệu) của README.

## Xử lý sự cố

| Triệu chứng | Nguyên nhân thường gặp | Cách xử lý |
|---|---|---|
| `UnsupportedClassVersionError` | Lệnh `java` trên PATH là bản cũ (ví dụ Java 8) dù `javac` mới | Chạy `java -version`; sửa PATH/JAVA_HOME hoặc gọi thẳng `"C:\Program Files\Java\jdk-21\bin\java.exe"` |
| `The TCP/IP connection to the host localhost, port 1433 has failed` | SQL Server chưa chạy hoặc chưa bật TCP/IP | Bật TCP/IP cổng 1433 trong SQL Server Configuration Manager, khởi động lại dịch vụ |
| `Login failed for user 'sa'` | Sai mật khẩu hoặc chưa bật SQL Server Authentication | Kiểm tra `database.properties`; bật chế độ *SQL Server and Windows Authentication* |
| `Cannot open database "QuanLyKhachSan"` | Chưa tạo CSDL hoặc tên khác | Tạo CSDL đúng tên hoặc sửa `databaseName` trong `db.url` |
| Lỗi chứng chỉ SSL / `PKIX path building failed` | Driver bật mã hoá mặc định | Giữ `encrypt=true;trustServerCertificate=true` trong `db.url` |
| `ClassNotFoundException: com.microsoft.sqlserver.jdbc.SQLServerDriver` | Thiếu jar trong classpath | Thêm `library/*` vào classpath / thư viện của IDE |
| Không thấy logo, ảnh nền hoặc trang hướng dẫn | `src` không nằm trong classpath / sai thư mục làm việc | Chạy với `-cp "out;src;library/*"` từ thư mục gốc dự án |
| Tiếng Việt bị lỗi font khi biên dịch | Biên dịch không chỉ định mã hoá | Thêm `-encoding UTF-8` khi chạy `javac` |

## Hạn chế đã biết

- Chưa có script tạo CSDL trong repo.
- Mật khẩu nhân viên đang lưu dạng chữ thường trong bảng `NhanVien`.
- `flatlaf-demo-3.7.jar` là bản demo (5,9MB); có thể thay bằng thư viện `flatlaf` gốc.
- Nút **Xuất Excel** ở màn hình Thống kê chưa được cài đặt.
- Chưa có kiểm thử tự động.
