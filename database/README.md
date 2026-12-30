# Cơ sở dữ liệu

Database mẫu: `quanlykho_example` (MySQL 8.0.16+). Cấu trúc và dữ liệu mẫu quản lý bằng Flyway.

| File | Nội dung |
|---|---|
| `migrations/V1__create_schema.sql` | Bảng, khóa chính/ngoại, chỉ mục, ràng buộc |
| `migrations/V2__seed_example_data.sql` | Tài khoản demo, danh mục, hàng hóa, phiếu và tồn kho mẫu |

## Chạy migration trên máy mới

1. Cài MySQL và tạo database rỗng:
   ```sql
   CREATE DATABASE quanlykho_example CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Tài khoản MySQL cần quyền tạo bảng và ghi dữ liệu.
3. Từ thư mục gốc dự án:
   ```
   mvn flyway:migrate -Dflyway.url="jdbc:mysql://localhost:3306/quanlykho_example?useUnicode=true&characterEncoding=UTF-8" -Dflyway.user=root -Dflyway.password=MAT_KHAU
   ```
   Hoặc cấu hình `config/db.properties` và chạy ứng dụng, ứng dụng sẽ tự migrate.

Thay đổi cấu trúc sau này: thêm `V3__...sql`, `V4__...sql`. Không sửa các migration đã chạy ở máy khác, vì Flyway kiểm tra checksum.

Không tái sử dụng mật khẩu thật trong dữ liệu mẫu.

## Snapshot tồn kho từ Excel (27/11/2026)

Database mẫu `quanlykho_inventory_20261127` được nạp từ sheet `tong` trong file tồn kho Excel: 1.674 mặt hàng, hai kho Hà Nội/TP.HCM, giá bán và số dư theo từng kho. Sheet mua hàng `工作表3` cung cấp 12 tên nhà cung cấp. Các sheet đơn hàng và báo cáo tồn theo cấu trúc khác không được nhập vào database này.

Sau khi tạo database và chạy Flyway migrations V1/V2, nạp dữ liệu bằng script `seeds/inventory_2026_11_27.sql`. Script thay dữ liệu demo trong database đích bằng snapshot Excel và tạo hai phiếu điều chỉnh số dư đầu kỳ để báo cáo tồn kho phản ánh đúng snapshot. Chỉ chạy trên database mẫu `quanlykho_inventory_20261127`.

Tên hàng và dữ liệu văn bản lấy từ Excel trong snapshot đã được bỏ dấu tiếng Việt để tránh lỗi hiển thị phông chữ trên giao diện.
