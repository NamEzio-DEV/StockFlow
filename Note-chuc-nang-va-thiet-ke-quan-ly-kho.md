# Note đề tài ứng dụng quản lý kho hàng

## 1. Phạm vi và mục tiêu

Xây dựng ứng dụng desktop quản lý hàng hóa và hoạt động nhập, xuất, điều chỉnh tồn kho. Ứng dụng dùng Java, giao diện Java Swing, cơ sở dữ liệu MySQL hoặc SQL Server và kết nối JDBC. Dữ liệu nghiệp vụ được lưu trong cơ sở dữ liệu.

## 2. Chức năng dự kiến

### 2.1. Chức năng bắt buộc theo hướng dẫn bài tập

- **Đăng nhập:** nhập tên đăng nhập và mật khẩu; kiểm tra tài khoản; báo lỗi khi đăng nhập sai; chỉ cho phép vào màn hình chính sau khi đăng nhập thành công.
- **Quản lý dữ liệu (CRUD):** thêm, xem, cập nhật, xóa và làm mới dữ liệu cho các danh mục phù hợp.
- **Tìm kiếm:** tối thiểu theo mã hoặc tên; khuyến khích tìm gần đúng và kết hợp nhiều tiêu chí.
- **Hiển thị danh sách:** dùng `JTable`, có tiêu đề cột, chọn dòng để sửa/xóa và tải lại bảng sau thao tác.
- **Kiểm tra dữ liệu:** trường bắt buộc không được để trống; kiểm tra kiểu và độ dài dữ liệu; mã không trùng; số lượng/giá trị hợp lệ; thông báo rõ khi dữ liệu sai.
- **Thông báo và xác nhận:** dùng `JOptionPane` để báo kết quả và xác nhận trước khi xóa.
- **Kết nối CSDL:** dùng JDBC và `PreparedStatement`; xử lý lỗi kết nối, truy vấn, dữ liệu trùng hoặc không tìm thấy; giải phóng tài nguyên sau khi dùng.

### 2.2. Chức năng nghiệp vụ kho

1. **Quản lý hàng hóa:** mã hàng, tên hàng, loại hàng, đơn vị tính, mã vạch tùy chọn, giá tham khảo, tồn tối thiểu, trạng thái.
2. **Quản lý loại hàng:** thêm, sửa, xóa hoặc ngừng sử dụng loại hàng.
3. **Quản lý nhà cung cấp:** mã, tên, số điện thoại, email, địa chỉ, trạng thái.
4. **Quản lý kho:** mã kho, tên kho, địa chỉ, trạng thái.
5. **Lập phiếu nhập:** chọn kho và nhà cung cấp, thêm nhiều mặt hàng, số lượng và đơn giá; lưu nháp hoặc xác nhận phiếu.
6. **Lập phiếu xuất:** chọn kho và người nhận/khách hàng, thêm mặt hàng và số lượng; kiểm tra tồn khả dụng trước khi xác nhận.
7. **Điều chỉnh/kiểm kê:** ghi nhận tăng hoặc giảm tồn cùng lý do như kiểm kê, hư hỏng hoặc thất thoát.
8. **Tra cứu tồn kho:** xem tồn theo từng kho và hàng hóa; cảnh báo hàng dưới mức tồn tối thiểu.
9. **Tra cứu phiếu và lịch sử:** lọc phiếu theo loại, mã, ngày, kho, nhà cung cấp hoặc người lập.
10. **Báo cáo cơ bản:** tổng hợp nhập, xuất, tồn theo khoảng thời gian và kho.

**Quy tắc nghiệp vụ:** Phiếu có trạng thái Nháp, Đã xác nhận hoặc Đã hủy. Chỉ phiếu đã xác nhận mới cập nhật tồn kho. Không xóa phiếu đã xác nhận; nếu ghi sai, hủy hoặc lập phiếu điều chỉnh để giữ lịch sử. Phiếu xuất không được làm tồn kho âm.

### 2.3. Quản lý người dùng và phân quyền

- **Quản lý tài khoản (chỉ ADMIN):** xem danh sách, tìm kiếm, tạo tài khoản nhân viên, sửa họ tên/số điện thoại, gán vai trò, khóa/mở khóa tài khoản và đặt lại mật khẩu.
- **Đăng nhập và đăng xuất:** xác thực tài khoản đang hoạt động; hiển thị tên và vai trò người dùng; đăng xuất đưa về màn hình đăng nhập.
- **Đổi mật khẩu:** mọi người dùng được đổi mật khẩu của chính mình sau khi nhập mật khẩu hiện tại; ADMIN có thể đặt lại mật khẩu cho tài khoản khác.
- **Phân quyền theo vai trò:** dùng hai vai trò `ADMIN` và `STAFF`. ADMIN quản lý danh mục, người dùng, vai trò và có thể xem/hủy mọi phiếu. STAFF tra cứu dữ liệu, lập và xác nhận phiếu nháp do mình tạo, xem lịch sử và báo cáo; không được quản lý người dùng/danh mục, điều chỉnh tồn hoặc hủy phiếu đã xác nhận.
- **Chặn thao tác trái quyền:** ẩn hoặc vô hiệu hóa nút/menu không được phép, đồng thời kiểm tra quyền trong controller/service trước khi thực hiện hành động. Không dựa riêng vào giao diện để bảo vệ thao tác.
- **Theo dõi thao tác:** lưu người lập, người xác nhận và người hủy phiếu; yêu cầu lý do khi hủy hoặc điều chỉnh. Không cho vô hiệu hóa hay hạ quyền ADMIN hoạt động cuối cùng.

### 2.4. Mở rộng khuyến khích

- Biểu đồ nhập/xuất và cảnh báo tồn thấp.
- Xuất Excel/PDF, nhập hàng loạt từ Excel, in phiếu.
- Gửi email thông báo khi tồn dưới mức tối thiểu.

## 3. Mô hình quản lý thư mục dự án

Cấu trúc đề xuất theo MVC/phân lớp; giao diện không chứa câu lệnh SQL.

```text
QuanLyKho/
├── src/
│   ├── model/          # Các lớp dữ liệu: Product, Supplier, Warehouse, ...
│   ├── dao/            # Truy vấn và CRUD với CSDL
│   ├── service/        # Quy tắc nghiệp vụ nhập, xuất, kiểm tra tồn
│   ├── view/           # Các cửa sổ Swing, form và bảng dữ liệu
│   ├── controller/     # Nhận thao tác giao diện, gọi service
│   └── util/           # Kết nối CSDL, kiểm tra dữ liệu, tiện ích
├── resources/
│   ├── images/         # Icon, hình giao diện
│   └── config/         # Mẫu cấu hình kết nối, không chứa mật khẩu thật
├── database/
│   ├── migrations/     # Các phiên bản thay đổi CSDL theo thứ tự
│   │   ├── V1__create_schema.sql
│   │   └── V2__seed_example_data.sql
│   └── README.md       # Hướng dẫn tạo DB và chạy migrate
├── pom.xml             # Khai báo thư viện Java và cấu hình migration
├── docs/               # Đặc tả, sơ đồ CSDL, hướng dẫn sử dụng
└── README.md           # Cách cấu hình CSDL và chạy ứng dụng
```

**Luồng xử lý:** `View → Controller → Service → DAO → JDBC/CSDL`. DAO chịu trách nhiệm truy vấn; Service xử lý quy tắc nghiệp vụ; View chỉ hiển thị và nhận dữ liệu. Cấu hình kết nối thật nên được đặt bên ngoài mã nguồn và không đưa mật khẩu vào repository.

### 3.1. Database mẫu và quy trình migrate trên máy khác

Để máy mới có cùng cấu trúc và dữ liệu phục vụ code/demo, quản lý thay đổi CSDL bằng migration (đề xuất Flyway) thay vì chỉ giữ một bản database đã tạo sẵn. Database mẫu dùng tên `quanlykho_example`; file migration được lưu trong repository và chạy theo phiên bản:

- `V1__create_schema.sql`: tạo schema gồm bảng, khóa chính, khóa ngoại, chỉ mục và ràng buộc.
- `V2__seed_example_data.sql`: thêm dữ liệu demo nhất quán như tài khoản demo, loại hàng, sản phẩm, nhà cung cấp, kho, phiếu nhập/xuất và số tồn ban đầu.
- Mỗi thay đổi cấu trúc sau này được thêm thành migration mới (`V3__...sql`, `V4__...sql`), không sửa các migration đã chạy ở máy khác.

**Các bước trên máy mới:** cài MySQL/SQL Server, tạo database rỗng `quanlykho_example`, cấu hình URL/tên người dùng/mật khẩu kết nối theo môi trường, sau đó chạy `mvn flyway:migrate` từ thư mục dự án (hoặc cấu hình ứng dụng tự chạy Flyway khi khởi động). Flyway sẽ áp dụng migration chưa chạy và ghi nhận phiên bản đã áp dụng. Tài khoản database cần quyền tạo bảng và ghi dữ liệu.

Lệnh migrate không tự cài database server và thường không tự tạo database rỗng ban đầu; cần tạo database và cấu hình kết nối trước. Tài khoản, mật khẩu mẫu chỉ dùng dữ liệu giả lập, không tái sử dụng thông tin thật. README nên ghi rõ phiên bản Java, database, cấu hình kết nối mẫu và các bước migrate để thành viên nhóm làm theo được.

## 4. Phác thảo cấu trúc dữ liệu

### 4.1. Danh sách bảng

| Bảng | Trường chính | Khóa/ý nghĩa |
|---|---|---|
| `roles` | `role_id`, `role_name`, `description` | PK `role_id`; nhóm quyền người dùng |
| `users` | `user_id`, `role_id`, `username`, `password_hash`, `full_name`, `phone`, `is_active`, `created_at` | PK `user_id`; FK `role_id`; `username` duy nhất |
| `categories` | `category_id`, `category_name`, `description`, `is_active` | PK `category_id`; danh mục loại hàng |
| `products` | `product_id`, `category_id`, `sku`, `product_name`, `unit`, `barcode`, `default_price`, `min_stock`, `is_active`, `created_at` | PK `product_id`; FK `category_id`; `sku` duy nhất |
| `suppliers` | `supplier_id`, `supplier_code`, `supplier_name`, `phone`, `email`, `address`, `is_active` | PK `supplier_id`; `supplier_code` duy nhất |
| `warehouses` | `warehouse_id`, `warehouse_code`, `warehouse_name`, `address`, `is_active` | PK `warehouse_id`; `warehouse_code` duy nhất |
| `stock_transactions` | `transaction_id`, `transaction_code`, `transaction_type`, `transaction_date`, `warehouse_id`, `supplier_id`, `recipient_name`, `status`, `note`, `created_by`, `created_at`, `confirmed_at` | PK `transaction_id`; FK đến kho, nhà cung cấp (nếu là phiếu nhập), người lập; loại phiếu IN/OUT/ADJUST |
| `stock_transaction_details` | `detail_id`, `transaction_id`, `product_id`, `quantity`, `unit_price`, `line_note` | PK `detail_id`; FK `transaction_id`, `product_id`; mỗi dòng là một mặt hàng trên phiếu |
| `stock_balances` | `warehouse_id`, `product_id`, `quantity_on_hand`, `updated_at` | PK ghép (`warehouse_id`, `product_id`); tồn hiện tại của một mặt hàng tại một kho |

### 4.2. Quan hệ giữa các bảng

- `roles` 1–n `users`.
- `categories` 1–n `products`.
- `warehouses` 1–n `stock_transactions` và 1–n `stock_balances`.
- `stock_transactions` 1–n `stock_transaction_details`.
- `products` 1–n `stock_transaction_details` và 1–n `stock_balances`.
- `suppliers` 1–n phiếu nhập; `users` 1–n phiếu do họ lập.

### 4.3. Ghi chú thiết kế

- Dùng khóa chính số nguyên tự tăng (hoặc kiểu tương đương) cho các bảng chính; mã nghiệp vụ như `sku` và `transaction_code` có ràng buộc duy nhất.
- Lưu giá tiền bằng kiểu decimal phù hợp, ngày giờ bằng kiểu ngày giờ của hệ quản trị CSDL, trạng thái bằng mã/giá trị được kiểm soát.
- `stock_balances` là số tồn hiện tại để tra cứu nhanh; lịch sử phát sinh nằm ở phiếu và chi tiết phiếu. Mỗi lần xác nhận phiếu cần cập nhật tồn và trạng thái phiếu trong cùng một transaction của CSDL.
- Với phiếu điều chỉnh, cho phép số lượng dương để tăng tồn hoặc âm để giảm tồn, kèm lý do. Với phiếu nhập, số lượng phải dương.
- Các bản ghi đã được tham chiếu nên ưu tiên chuyển sang trạng thái ngừng hoạt động thay vì xóa vật lý.
- Tạo dữ liệu mẫu cho người dùng, loại hàng, hàng hóa, nhà cung cấp, kho và một số phiếu để trình diễn.

## 5. Màn hình dự kiến

- Đăng nhập.
- Màn hình chính có tiêu đề, menu/toolbar và thông tin người dùng.
- Danh sách hàng hóa, loại hàng, nhà cung cấp, kho: vùng nhập, tìm kiếm, nút Thêm/Sửa/Xóa/Làm mới và `JTable`.
- Lập phiếu nhập/xuất: thông tin phiếu và bảng nhiều dòng hàng.
- Tra cứu tồn kho và báo cáo: bộ lọc kho, hàng hóa, loại phiếu và thời gian.

## 6. Phạm vi ưu tiên để hoàn thành

1. Thiết kế CSDL và dữ liệu mẫu.
2. Đăng nhập và màn hình chính.
3. CRUD hàng hóa, loại hàng, nhà cung cấp, kho.
4. Phiếu nhập và cập nhật tồn khi xác nhận.
5. Phiếu xuất, kiểm tra tồn và cập nhật tồn.
6. Tìm kiếm, kiểm tra dữ liệu, xác nhận xóa và xử lý lỗi.
7. Báo cáo nhập/xuất/tồn; sau đó mới cân nhắc các phần mở rộng.

## 7. Tiêu chí nghiệm thu chức năng

- Đăng nhập đúng/sai cho kết quả phù hợp.
- Thêm, sửa, xóa, tìm và làm mới danh sách hoạt động; dữ liệu hiển thị đúng trên `JTable`.
- Không lưu dữ liệu thiếu trường bắt buộc, mã trùng, số lượng/giá trị sai.
- Phiếu nháp không làm đổi tồn; xác nhận nhập/xuất làm đổi tồn chính xác; xuất vượt tồn bị từ chối.
- Hủy hoặc điều chỉnh có lịch sử truy vết; lỗi CSDL được thông báo thay vì làm ứng dụng dừng đột ngột.
