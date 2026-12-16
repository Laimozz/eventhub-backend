# Xem Vé Điện Tử Và Mã QR

## 1. Thông Tin Chung

- **Chức năng:** Xem danh sách vé điện tử đã mua và mã QR dùng khi vào cổng sự kiện
- **Người dùng:** Khách hàng đã đăng nhập
- **Mô tả:** Khách hàng mở mục **Vé của tôi** (hoặc bấm **Xem vé điện tử / QR** trong chi tiết đơn đặt vé đã thanh toán) để xem các vé đã mua. Có thể lọc vé theo trạng thái (**Tất cả vé**, **Vé chưa sử dụng**, **Đã check-in**). Vé còn hiệu lực sẽ hiển thị mã QR kèm nút **Phóng to mã QR** để dễ xuất trình tại cổng; vé đã sử dụng sẽ ẩn mã QR.
- **Tài khoản mẫu dùng để test:**
  - Khách hàng đã có vé: `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Mở danh sách vé điện tử từ trang Chi tiết đơn đặt vé đã thanh toán | Chức năng chính | Cao |
| 2 | Phóng to mã QR của vé còn hiệu lực và kiểm tra thông tin trong hộp thoại | Chức năng chính | Cao |
| 3 | Vé đã sử dụng sẽ ẩn mã QR và không hiện nút "Phóng to mã QR" | Chức năng phụ | Cao |
| 4 | Lọc danh sách vé theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in) | Chức năng chính | Cao |
| 5 | Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển về Đăng nhập | Phân quyền | Cao |
| 6 | Khách hàng chưa mua vé nào hiển thị trạng thái trống kèm nút khám phá sự kiện | Chức năng phụ | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Mở danh sách vé điện tử từ trang Chi tiết đơn đặt vé đã thanh toán

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Mở danh sách vé điện tử từ trang Chi tiết đơn đặt vé đã thanh toán |
| **Điều kiện trước** | Đã đăng nhập Khách hàng và có ít nhất 1 đơn đặt vé đã thanh toán. |
| **Dữ liệu đầu vào** | Đơn đặt vé đã thanh toán mới nhất của `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết của đơn đặt vé đã thanh toán.<br/>2. Bấm nút **Xem vé điện tử / QR**.<br/>3. Đếm số lượng thẻ vé hiển thị. |
| **Kết quả mong đợi** | - Chuyển sang trang danh sách vé của đúng đơn đặt vé đó.<br/>- Số lượng thẻ vé hiển thị khớp đúng với số vé đã mua trong đơn. |

### 2. Phóng to mã QR của vé còn hiệu lực và kiểm tra thông tin trong hộp thoại

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Phóng to mã QR của vé còn hiệu lực và kiểm tra thông tin trong hộp thoại |
| **Điều kiện trước** | Đã đăng nhập Khách hàng và có ít nhất 1 vé chưa sử dụng. |
| **Dữ liệu đầu vào** | Vé đầu tiên trong mục **Vé chưa sử dụng** |
| **Các bước thực hiện** | 1. Mở trang **Vé của tôi** và chọn mục **Vé chưa sử dụng**.<br/>2. Kiểm tra mã QR và nút **Phóng to mã QR** trên thẻ vé.<br/>3. Bấm **Phóng to mã QR**.<br/>4. Kiểm tra thông tin trong hộp thoại rồi bấm **Đóng mã QR**. |
| **Kết quả mong đợi** | - Hộp thoại mở ra với tiêu đề **QR vé điện tử**, hiển thị mã QR phóng to rõ nét, loại vé, mã vé và hướng dẫn bảo mật mã QR.<br/>- Bấm **Đóng mã QR** sẽ đóng hộp thoại lại bình thường. |

### 3. Vé đã sử dụng sẽ ẩn mã QR và không hiện nút "Phóng to mã QR"

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Vé đã sử dụng sẽ ẩn mã QR và không hiện nút "Phóng to mã QR" |
| **Điều kiện trước** | Đã đăng nhập Khách hàng và có vé ở trạng thái đã sử dụng. |
| **Dữ liệu đầu vào** | Mục lọc **Đã check-in** |
| **Các bước thực hiện** | 1. Mở trang **Vé của tôi**.<br/>2. Chọn mục **Đã check-in**.<br/>3. Kiểm tra khu vực mã QR trên các thẻ vé đã sử dụng. |
| **Kết quả mong đợi** | - Không hiển thị mã QR và không có nút **Phóng to mã QR**.<br/>- Mỗi thẻ vé hiển thị dòng trạng thái `Vé đã được sử dụng`. |

### 4. Lọc danh sách vé theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc danh sách vé theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in) |
| **Điều kiện trước** | Đã đăng nhập Khách hàng và đang ở trang **Vé của tôi**. |
| **Dữ liệu đầu vào** | Các mục lọc: `Tất cả vé`, `Vé chưa sử dụng`, `Đã check-in` |
| **Các bước thực hiện** | 1. Chọn mục **Vé chưa sử dụng** và kiểm tra danh sách vé.<br/>2. Chọn mục **Đã check-in** và kiểm tra danh sách vé.<br/>3. Chọn lại mục **Tất cả vé**. |
| **Kết quả mong đợi** | - Mục **Vé chưa sử dụng**: không hiển thị vé có nhãn `ĐÃ CHECK-IN`.<br/>- Mục **Đã check-in**: tất cả thẻ vé hiển thị đều có nhãn `ĐÃ CHECK-IN`.<br/>- Mục **Tất cả vé**: hiển thị lại đầy đủ toàn bộ vé của tài khoản. |

### 5. Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển về Đăng nhập

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển về Đăng nhập |
| **Điều kiện trước** | Người dùng chưa đăng nhập vào hệ thống. |
| **Dữ liệu đầu vào** | Truy cập trực tiếp trang **Vé của tôi**. |
| **Các bước thực hiện** | 1. Khi chưa đăng nhập, mở trực tiếp địa chỉ trang **Vé của tôi**. |
| **Kết quả mong đợi** | - Hệ thống không cho xem danh sách vé và tự động chuyển hướng về trang **Đăng nhập**. |

### 6. Khách hàng chưa mua vé nào hiển thị trạng thái trống kèm nút khám phá sự kiện

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Khách hàng chưa mua vé nào hiển thị trạng thái trống kèm nút khám phá sự kiện |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Khách hàng mới, chưa từng mua vé nào. |
| **Dữ liệu đầu vào** | Tài khoản Khách hàng mới đăng ký chưa có đơn đặt vé (VD: `auto_empty_tickets@eventhub.test` / `EventHub@123`). |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập bằng tài khoản Khách hàng mới chưa mua vé.<br/>2. Mở trang **Vé của tôi**.<br/>3. Kiểm tra thông báo hiển thị rồi bấm nút **Khám phá sự kiện**. |
| **Kết quả mong đợi** | - Không có thẻ vé nào được hiển thị.<br/>- Hiện thông báo `Chưa có vé trong mục này` kèm nút **Khám phá sự kiện**.<br/>- Bấm nút **Khám phá sự kiện** sẽ chuyển sang trang Khám phá sự kiện. |
