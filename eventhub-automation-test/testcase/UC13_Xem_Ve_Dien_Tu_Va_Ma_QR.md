# UC13: Xem Vé Điện Tử Và Mã QR

## 1. Thông Tin Use Case

- **Mã Use Case:** UC13
- **Tên Use Case:** Xem vé điện tử và mã QR (My Tickets & QR Code)
- **Tác nhân chính (Actor):** Customer
- **Mục tiêu (Goal):** Xem danh sách vé điện tử đã mua và mã QR dùng khi soát vé tại cổng sự kiện.
- **Mô tả nghiệp vụ:** Từ trang chủ (`/customer`), khách hàng mở menu Tài khoản và chọn **Vé của tôi** để truy cập trang `/customer/ve-cua-toi` (hoặc mở từ nút **Xem vé điện tử / QR** trong chi tiết booking tại `/customer/bookings/{bookingId}/tickets`). Hệ thống hiển thị danh sách vé kèm bộ lọc trạng thái (**Tất cả vé**, **Vé chưa sử dụng**, **Đã check-in**). Mỗi thẻ vé hiển thị thông tin sự kiện (tên sự kiện, thời gian, địa điểm), mã vé điện tử, loại vé theo khu vực (không gắn số ghế), chủ sở hữu và nhãn trạng thái (**SẴN SÀNG CHECK-IN**, **ĐÃ CHECK-IN** hoặc **KHÔNG THỂ CHECK-IN**). Với vé còn hiệu lực, hệ thống hiển thị mã QR kèm nút **Phóng to mã QR** mở hộp thoại phóng to; vé đã sử dụng hoặc không còn hiệu lực sẽ ẩn mã QR. Khi người dùng chưa có vé nào, hệ thống hiển thị trạng thái danh sách trống kèm nút **Khám phá sự kiện**.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập với vai trò Khách hàng (`CUSTOMER`) và đã thanh toán vé (trừ kịch bản kiểm thử danh sách trống và chuyển hướng khách chưa đăng nhập).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Người dùng xem được danh sách vé điện tử, lọc theo trạng thái và mở phóng to mã QR của các vé còn hiệu lực.

### Dữ liệu thử nghiệm

- **Tài khoản seed:** `demo20.customer1@example.test` / `EventHub@123` (đã có các booking `PAID` và vé điện tử đã phát hành).
- **Tài khoản tạo động (kiểm thử trạng thái danh sách vé trống):** `auto_empty_tickets_<timestamp>@eventhub.test` / `EventHub@123` (được `DatabaseCleaner` tự động dọn sau mỗi test).

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC13_01** | Mở "Vé của tôi" từ menu Tài khoản và kiểm tra thông tin vé điện tử hiển thị | Functional (Happy Path) | **High** |
| 2 | **TC_UC13_02** | Phóng to mã QR của vé còn hiệu lực và kiểm tra đầy đủ thông tin trong hộp thoại QR | Functional (Happy Path) | **High** |
| 3 | **TC_UC13_03** | Lọc danh sách vé điện tử theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in) | Functional / Filter | **High** |
| 4 | **TC_UC13_04** | Hiển thị trạng thái danh sách trống khi người dùng chưa có vé nào | Exception / Empty State | **Medium** |
| 5 | **TC_UC13_05** | Mở danh sách vé điện tử trực tiếp từ trang Chi tiết booking đã thanh toán (PAID) | Integration / Navigation | **High** |
| 6 | **TC_UC13_06** | Điều hướng từ thẻ vé điện tử sang trang Chi tiết booking tương ứng | Navigation / Usability | **Low** |
| 7 | **TC_UC13_07** | Vé đã sử dụng (USED) ẩn mã QR và không hiển thị nút "Phóng to mã QR" | Security / Business Rule | **High** |
| 8 | **TC_UC13_08** | Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển hướng sang trang đăng nhập | Security / Auth | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC13_01: Mở "Vé của tôi" từ menu Tài khoản và kiểm tra thông tin vé điện tử hiển thị

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_01` |
| **Tên Test Case** | Mở "Vé của tôi" từ menu Tài khoản và kiểm tra thông tin vé điện tử hiển thị |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`) và tài khoản đã có vé điện tử. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer: `demo20.customer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Nhấn vào menu Tài khoản trên thanh điều hướng và chọn **"Vé của tôi"**.<br/>3. Quan sát URL, tab mặc định và thông tin hiển thị trên thẻ vé đầu tiên. |
| **Kết quả mong đợi** | - Điều hướng tới `/customer/ve-cua-toi`, mặc định chọn tab **"Tất cả vé"**.<br/>- Hiển thị ít nhất 1 thẻ vé gồm đầy đủ: tên sự kiện, mã vé điện tử (`MÃ VÉ ĐIỆN TỬ`), loại vé theo khu vực (`LOẠI VÉ`), thời gian, địa điểm, nhãn trạng thái (`SẴN SÀNG CHECK-IN` / `ĐÃ CHECK-IN` / `KHÔNG THỂ CHECK-IN`) và liên kết **"Chi tiết booking"**. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_02: Phóng to mã QR của vé còn hiệu lực và kiểm tra đầy đủ thông tin trong hộp thoại QR

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_02` |
| **Tên Test Case** | Phóng to mã QR của vé còn hiệu lực và kiểm tra đầy đủ thông tin trong hộp thoại QR |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và tài khoản có ít nhất 1 vé còn hiệu lực (`VALID`). |
| **Dữ liệu đầu vào (Test Data)** | Vé đầu tiên trong tab **"Vé chưa sử dụng"** |
| **Các bước thực hiện** | 1. Mở `/customer/ve-cua-toi` và chọn tab **"Vé chưa sử dụng"**.<br/>2. Kiểm tra mã QR và nút **"Phóng to mã QR"** trên thẻ vé.<br/>3. Nhấn **"Phóng to mã QR"** để mở hộp thoại phóng to.<br/>4. Kiểm tra nội dung trong hộp thoại, sau đó nhấn **"Đóng mã QR"**. |
| **Kết quả mong đợi** | - Hộp thoại mở ra với tiêu đề **"QR vé điện tử"**, hiển thị mã QR SVG phóng to, loại vé, mã vé và hướng dẫn xuất trình/bảo mật mã QR.<br/>- Khi nhấn **"Đóng mã QR"**, hộp thoại đóng lại bình thường. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_03: Lọc danh sách vé điện tử theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_03` |
| **Tên Test Case** | Lọc danh sách vé điện tử theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in) |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Functional / Filter |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và đang ở trang `/customer/ve-cua-toi`. |
| **Dữ liệu đầu vào (Test Data)** | Các bộ lọc: `Tất cả vé`, `Vé chưa sử dụng` (`VALID`), `Đã check-in` (`USED`) |
| **Các bước thực hiện** | 1. Chọn tab **"Vé chưa sử dụng"** và kiểm tra URL cùng danh sách vé.<br/>2. Chọn tab **"Đã check-in"** và kiểm tra URL cùng danh sách vé.<br/>3. Chọn lại tab **"Tất cả vé"** và kiểm tra URL. |
| **Kết quả mong đợi** | - Tab **"Vé chưa sử dụng"**: cập nhật `?status=VALID`, không chứa vé mang nhãn `ĐÃ CHECK-IN`.<br/>- Tab **"Đã check-in"**: cập nhật `?status=USED`, mọi thẻ vé hiển thị đều có nhãn `ĐÃ CHECK-IN`.<br/>- Tab **"Tất cả vé"**: bỏ tham số `status` trên URL và hiển thị toàn bộ vé. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_04: Hiển thị trạng thái danh sách trống khi người dùng chưa có vé nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_04` |
| **Tên Test Case** | Hiển thị trạng thái danh sách trống khi người dùng chưa có vé nào |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Customer mới đăng ký, chưa từng mua vé nào. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer mới: `auto_empty_tickets_<timestamp>@eventhub.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập tài khoản Customer mới.<br/>2. Mở trang `/customer/ve-cua-toi`.<br/>3. Quan sát thông báo trống và nhấn nút **"Khám phá sự kiện"**. |
| **Kết quả mong đợi** | - Không hiển thị thẻ vé nào; hiển thị thông báo **"Chưa có vé trong mục này"** cùng nút **"Khám phá sự kiện"**.<br/>- Nhấn **"Khám phá sự kiện"** điều hướng sang `/customer/explore`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_05: Mở danh sách vé điện tử trực tiếp từ trang Chi tiết booking đã thanh toán (PAID)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_05` |
| **Tên Test Case** | Mở danh sách vé điện tử trực tiếp từ trang Chi tiết booking đã thanh toán (PAID) |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Integration / Navigation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và có ít nhất 1 booking ở trạng thái `PAID` đã phát hành vé trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Booking `PAID` mới nhất của `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết booking `PAID` (`/customer/bookings/{bookingId}`).<br/>2. Nhấn nút **"Xem vé điện tử / QR"**.<br/>3. Kiểm tra URL và số lượng thẻ vé hiển thị so với CSDL. |
| **Kết quả mong đợi** | - Điều hướng tới `/customer/bookings/{bookingId}/tickets`.<br/>- Số lượng thẻ vé hiển thị khớp chính xác số lượng vé đã phát hành của booking đó trong bảng `tickets`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_06: Điều hướng từ thẻ vé điện tử sang trang Chi tiết booking tương ứng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_06` |
| **Tên Test Case** | Điều hướng từ thẻ vé điện tử sang trang Chi tiết booking tương ứng |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Navigation / Usability |
| **Mức độ ưu tiên** | **Low** |
| **Tiền điều kiện** | Đã đăng nhập Customer và có ít nhất 1 vé điện tử. |
| **Dữ liệu đầu vào (Test Data)** | Thẻ vé đầu tiên trong `/customer/ve-cua-toi` |
| **Các bước thực hiện** | 1. Mở trang `/customer/ve-cua-toi`.<br/>2. Nhấn liên kết **"Chi tiết booking"** trên thẻ vé đầu tiên. |
| **Kết quả mong đợi** | - Điều hướng sang `/customer/bookings/{bookingId}` và hiển thị tiêu đề `Chi tiết booking EH-xxxxxx`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_07: Vé đã sử dụng (USED) ẩn mã QR và không hiển thị nút "Phóng to mã QR"

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_07` |
| **Tên Test Case** | Vé đã sử dụng (USED) ẩn mã QR và không hiển thị nút "Phóng to mã QR" |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Security / Business Rule |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và đang ở trang `/customer/ve-cua-toi`. |
| **Dữ liệu đầu vào (Test Data)** | Bộ lọc trạng thái **"Đã check-in"** (`USED`) |
| **Các bước thực hiện** | 1. Mở `/customer/ve-cua-toi`.<br/>2. Chọn tab **"Đã check-in"**.<br/>3. Kiểm tra khu vực hiển thị QR trên các thẻ vé đã sử dụng. |
| **Kết quả mong đợi** | - Không có bất kỳ mã QR SVG nào hiển thị và không có nút **"Phóng to mã QR"**.<br/>- Mỗi thẻ vé đã sử dụng hiển thị trạng thái **"Vé đã được sử dụng"**. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC13_08: Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển hướng sang trang đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC13_08` |
| **Tên Test Case** | Khách chưa đăng nhập truy cập trang Vé của tôi bị chuyển hướng sang trang đăng nhập |
| **Use Case liên quan** | UC13 – Xem vé điện tử và mã QR |
| **Phân loại kiểm thử** | Security / Auth |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Trình duyệt ở trạng thái chưa đăng nhập (`Guest`). |
| **Dữ liệu đầu vào (Test Data)** | URL `/customer/ve-cua-toi` |
| **Các bước thực hiện** | 1. Truy cập trực tiếp URL `/customer/ve-cua-toi` khi chưa đăng nhập.<br/>2. Quan sát URL sau khi chuyển hướng. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập và tự động chuyển hướng trình duyệt về trang `/login`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

