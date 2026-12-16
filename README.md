# StockFlow

Ứng dụng desktop quản lý kho hàng bằng Java Swing, Maven và MySQL. Hỗ trợ danh mục, hàng hóa, nhà cung cấp, kho, nhập/xuất/điều chỉnh tồn kho, tài khoản demo và báo cáo tồn kho.

## Yêu cầu

- JDK 17+
- Maven 3.6+
- MySQL 8.0.16+

## Cài đặt, build và chạy

1. Tạo database rỗng:

   ```sql
   CREATE DATABASE quanlykho_example CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Sao chép `resources/config/db.properties.example` thành `config/db.properties`, rồi cập nhật `db.url`, `db.user` và `db.password`. Trên PowerShell:

   ```powershell
   New-Item -ItemType Directory -Force config
   Copy-Item resources/config/db.properties.example config/db.properties
   ```

   File cấu hình local này đã được Git ignore. Có thể dùng các biến môi trường `QLK_DB_URL`, `QLK_DB_USER`, `QLK_DB_PASSWORD` thay cho cấu hình trong file. Nếu không tạo file cấu hình, ứng dụng mặc định kết nối `localhost:3306/quanlykho_example` với user `root` và mật khẩu rỗng.

   **Lưu ý:** `your_password_here` trong file mẫu chỉ là chỗ giữ chỗ. Hãy thay bằng mật khẩu MySQL thực tế. Nếu gặp `Access denied for user 'root'@'localhost' (using password: NO)`, ứng dụng chưa nhận được mật khẩu: kiểm tra `config/db.properties` có tồn tại ở thư mục gốc dự án và dòng `db.password=...` đã được điền. Có thể thay `root` bằng tài khoản MySQL khác có quyền tạo bảng và ghi dữ liệu.

3. Từ thư mục gốc dự án, build:

   ```bash
   mvn package
   ```

   File JAR được tạo tại `target/quanlykho-1.0.0.jar`. Chạy ứng dụng trong chế độ phát triển bằng:

   ```bash
   mvn compile exec:java
   ```

   Nếu PowerShell báo `mvn` không được nhận diện, Maven chưa được cài hoặc chưa có trong `PATH`. Cài Maven rồi mở terminal mới, hoặc gọi trực tiếp Maven nếu đã tải bản Maven 3.9.9 vào thư mục Temp:

   ```powershell
   & "$env:TEMP\apache-maven-3.9.9\bin\mvn.cmd" compile exec:java
   ```

   Lệnh gọi trực tiếp chỉ dùng được khi file `mvn.cmd` ở đường dẫn trên còn tồn tại.

Flyway sẽ tự chạy các migration khi ứng dụng khởi động (trừ khi đặt `app.migrate=false` trong `config/db.properties`). MySQL phải đang chạy và user cấu hình phải có quyền tạo bảng/ghi dữ liệu; nếu không, ứng dụng sẽ không mở màn hình đăng nhập. Có thể xem thêm [hướng dẫn database](database/README.md).

## Tài khoản demo

| Tên đăng nhập | Mật khẩu | Quyền |
|---|---|---|
| `admin` | `admin123` | Quản trị |
| `staff` | `staff123` | Nhân viên |

Đây là dữ liệu giả lập được thêm bởi migration V2. Các tài khoản chỉ có sau khi migration chạy thành công. Hãy đổi mật khẩu demo trong ứng dụng trước khi dùng dữ liệu riêng.

## Cấu trúc dự án

- `src/` — mã nguồn theo các lớp app, model, dao, service, controller, view và util
- `database/migrations/` — schema và dữ liệu ví dụ do Flyway quản lý
- `resources/config/` — mẫu cấu hình kết nối MySQL
- `docs/` — sơ đồ cơ sở dữ liệu
