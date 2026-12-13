# UC12: Xem Lịch Sử Và Chi Tiết Đơn Đặt Vé

## 1. Thông Tin Use Case

- **Mã Use Case:** UC12
- **Tên Use Case:** Xem lịch sử và chi tiết đơn đặt vé (Booking)
- **Tác nhân chính (Actor):** Customer
- **Mục tiêu (Goal):** Theo dõi danh sách lịch sử và xem thông tin chi tiết các booking đã tạo.
- **Mô tả nghiệp vụ:** Cho phép khách hàng theo dõi toàn bộ các đơn đặt vé đã tạo từ menu Tài khoản, duyệt qua các trang lịch sử booking và mở xem chi tiết từng booking (mã đơn, thời gian đặt, thông tin sự kiện, danh sách loại vé, tổng tiền, thông tin thanh toán và nút in thông tin).
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập với vai trò Khách hàng (Customer).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Người dùng xem được danh sách lịch sử và thông tin chi tiết đơn đặt vé thuộc tài khoản của mình.

### Dữ liệu thử nghiệm

- **Tài khoản seed:**
  - Customer chính (có >10 booking gồm cả `PAID` và `EXPIRED`): `demo20.customer1@example.test` / `EventHub@123`
  - Customer khác (kiểm thử từ chối truy cập trái phép): `demo20.customer2@example.test` / `EventHub@123`
- **Tài khoản tạo động (kiểm thử trạng thái danh sách booking trống):** `auto_empty_booking_<timestamp>@eventhub.test` / `EventHub@123` (được `DatabaseCleaner` tự động dọn sau mỗi test).

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC12_01** | Mở "Booking của tôi" từ menu Tài khoản và kiểm tra thông tin danh sách lịch sử booking | Functional (Happy Path) | **High** |
| 2 | **TC_UC12_02** | Kiểm tra thanh phân trang ở cuối danh sách lịch sử booking | Functional / Pagination | **High** |
| 3 | **TC_UC12_03** | Xem chi tiết booking đã thanh toán (PAID) đầy đủ thông tin và nhấn nút "In thông tin" | Functional (Happy Path) | **High** |
| 4 | **TC_UC12_04** | Xem chi tiết booking đã hết hạn (EXPIRED) không hiển thị nút xem vé QR hay tiếp tục thanh toán | Functional / State | **Medium** |
| 5 | **TC_UC12_05** | Hiển thị trạng thái danh sách trống khi người dùng chưa có booking nào | Exception / Empty State | **Medium** |
| 6 | **TC_UC12_06** | Từ chối truy cập khi xem chi tiết booking không thuộc tài khoản của người dùng | Security / Exception | **High** |
| 7 | **TC_UC12_07** | Điều hướng từ trang chi tiết booking quay lại lịch sử và sang trang chi tiết sự kiện | Navigation / Usability | **Low** |
| 8 | **TC_UC12_08** | Khách chưa đăng nhập truy cập trang Lịch sử booking bị chuyển hướng sang trang đăng nhập | Security / Auth | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC12_01: Mở "Booking của tôi" từ menu Tài khoản và kiểm tra thông tin danh sách lịch sử booking

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_01` |
| **Tên Test Case** | Mở "Booking của tôi" từ menu Tài khoản và kiểm tra thông tin danh sách lịch sử booking |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Khách hàng đã đăng nhập và có ít nhất 1 booking trong hệ thống. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer (`demo20.customer1@example.test`) |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Nhấn vào menu Tài khoản trên thanh điều hướng.<br/>3. Kiểm tra các mục trong menu và chọn **"Booking của tôi"**.<br/>4. Quan sát tổng số booking và thông tin hiển thị trên thẻ booking. |
| **Kết quả mong đợi** | 1. Menu Tài khoản hiển thị đầy đủ các mục (*Booking của tôi*, *Vé của tôi*, *Đổi mật khẩu*, *Đăng xuất*).<br/>2. Điều hướng sang `/customer/booking-cua-toi`.<br/>3. Hiển thị đúng tổng số booking khớp CSDL; mỗi thẻ có mã `EH-xxxxxx`, ngày đặt, trạng thái, tên sự kiện, tổng tiền và nút **"Xem chi tiết booking"**. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_02: Kiểm tra thanh phân trang ở cuối danh sách lịch sử booking

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_02` |
| **Tên Test Case** | Kiểm tra thanh phân trang ở cuối danh sách lịch sử booking |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Functional / Pagination |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Khách hàng đã đăng nhập và có nhiều hơn 10 booking (nhiều hơn 1 trang). |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer (`demo20.customer1@example.test`) |
| **Các bước thực hiện** | 1. Mở trang `/customer/booking-cua-toi`.<br/>2. Kiểm tra số lượng thẻ ở trang 1 và trạng thái hai nút **"Trang trước"** / **"Trang sau"**.<br/>3. Nhấn **"Trang sau"** để chuyển sang trang 2.<br/>4. Nhấn **"Trang trước"** để quay lại trang 1. |
| **Kết quả mong đợi** | 1. Trang 1 hiển thị 10 booking, nút **Trang trước** bị vô hiệu hóa, nút **Trang sau** bật.<br/>2. Chuyển sang trang 2 cập nhật URL `?page=1`, hiển thị đúng số booking còn lại và bật nút **Trang trước**.<br/>3. Quay lại trang 1 hiển thị lại đủ 10 booking. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_03: Xem chi tiết booking đã thanh toán (PAID) đầy đủ thông tin và nhấn nút "In thông tin"

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_03` |
| **Tên Test Case** | Xem chi tiết booking đã thanh toán (PAID) đầy đủ thông tin và nhấn nút "In thông tin" |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Khách hàng đã đăng nhập và có ít nhất 1 booking ở trạng thái `PAID`. |
| **Dữ liệu đầu vào (Test Data)** | Booking `PAID` mới nhất của `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang lịch sử booking và nhấn **"Xem chi tiết booking"** ở đơn đã thanh toán.<br/>2. Kiểm tra tiêu đề mã booking, ngày đặt, trạng thái, thẻ thông tin sự kiện.<br/>3. Kiểm tra bảng danh sách vé, tổng thanh toán và khu vực **Thông tin thanh toán**.<br/>4. Nhấn nút **"In thông tin"**. |
| **Kết quả mong đợi** | 1. Hiển thị đúng mã `EH-xxxxxx`, ngày đặt, trạng thái **"Đã thanh toán"**, thông tin sự kiện.<br/>2. Bảng vé hiển thị đủ 4 cột (*LOẠI VÉ*, *SỐ LƯỢNG*, *ĐƠN GIÁ*, *THÀNH TIỀN*) và tổng thanh toán.<br/>3. Khu vực **Thông tin thanh toán** hiển thị phương thức và số tiền.<br/>4. Nút **"In thông tin"** hiển thị và kích hoạt lệnh in trình duyệt (`window.print()`). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_04: Xem chi tiết booking đã hết hạn (EXPIRED) không hiển thị nút xem vé QR hay tiếp tục thanh toán

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_04` |
| **Tên Test Case** | Xem chi tiết booking đã hết hạn (EXPIRED) không hiển thị nút xem vé QR hay tiếp tục thanh toán |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Functional / State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Khách hàng có ít nhất 1 booking ở trạng thái `EXPIRED`. |
| **Dữ liệu đầu vào (Test Data)** | Booking `EXPIRED` mới nhất của `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer và mở chi tiết booking ở trạng thái `EXPIRED`.<br/>2. Kiểm tra nhãn trạng thái và các nút hành động hiển thị trên trang. |
| **Kết quả mong đợi** | Hiển thị trạng thái **"Hết hạn"**, vẫn hiển thị thông tin sự kiện/danh sách vé/thanh toán, nhưng **không** hiển thị nút *"Xem vé điện tử / QR"* hay *"Tiếp tục thanh toán"*. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_05: Hiển thị trạng thái danh sách trống khi người dùng chưa có booking nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_05` |
| **Tên Test Case** | Hiển thị trạng thái danh sách trống khi người dùng chưa có booking nào |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Customer mới đăng ký, chưa từng thực hiện đặt vé. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer mới (`auto_empty_booking_<timestamp>@eventhub.test`) |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập tài khoản khách hàng mới.<br/>2. Truy cập trang **"Booking của tôi"** (`/customer/booking-cua-toi`).<br/>3. Quan sát trạng thái rỗng và nhấn nút **"Khám phá sự kiện"**. |
| **Kết quả mong đợi** | 1. Hiển thị `0 booking`, thông báo **"Bạn chưa có booking nào"**, không hiển thị thanh phân trang.<br/>2. Nút **"Khám phá sự kiện"** điều hướng sang `/customer/explore`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_06: Từ chối truy cập khi xem chi tiết booking không thuộc tài khoản của người dùng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_06` |
| **Tên Test Case** | Từ chối truy cập khi xem chi tiết booking không thuộc tài khoản của người dùng |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Security / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập bằng Customer A (`demo20.customer1@example.test`); có 1 booking thuộc Customer B (`demo20.customer2@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Đường dẫn `/customer/bookings/{bookingId_cua_Customer_B}` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer A.<br/>2. Truy cập trực tiếp URL chi tiết booking thuộc Customer B.<br/>3. Quan sát phản hồi trên màn hình. |
| **Kết quả mong đợi** | Hệ thống từ chối truy cập, không hiển thị thông tin đơn hàng và hiển thị thông báo lỗi *"Chưa thể tải thông tin / Không tìm thấy thông tin hoặc bạn không có quyền truy cập."*. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_07: Điều hướng từ trang chi tiết booking quay lại lịch sử và sang trang chi tiết sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_07` |
| **Tên Test Case** | Điều hướng từ trang chi tiết booking quay lại lịch sử và sang trang chi tiết sự kiện |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Navigation / Usability |
| **Mức độ ưu tiên** | **Low** |
| **Tiền điều kiện** | Khách hàng đã đăng nhập và có ít nhất 1 booking. |
| **Dữ liệu đầu vào (Test Data)** | Booking đầu tiên trong danh sách lịch sử |
| **Các bước thực hiện** | 1. Mở chi tiết booking đầu tiên.<br/>2. Nhấn nút **"Lịch sử booking"** để quay lại danh sách.<br/>3. Mở lại chi tiết booking và nhấn nút **"Xem sự kiện"**. |
| **Kết quả mong đợi** | 1. Nút **"Lịch sử booking"** đưa về `/customer/booking-cua-toi`.<br/>2. Nút **"Xem sự kiện"** điều hướng sang `/customer/events/{eventId}`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC12_08: Khách chưa đăng nhập truy cập trang Lịch sử booking bị chuyển hướng sang trang đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC12_08` |
| **Tên Test Case** | Khách chưa đăng nhập truy cập trang Lịch sử booking bị chuyển hướng sang trang đăng nhập |
| **Use Case liên quan** | UC12 - Xem lịch sử và chi tiết đơn đặt vé |
| **Phân loại kiểm thử** | Security / Auth |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Trình duyệt ở trạng thái chưa đăng nhập (Guest). |
| **Dữ liệu đầu vào (Test Data)** | URL `/customer/booking-cua-toi` |
| **Các bước thực hiện** | 1. Mở trực tiếp URL `/customer/booking-cua-toi` khi chưa đăng nhập.<br/>2. Quan sát URL sau khi chuyển hướng. |
| **Kết quả mong đợi** | Hệ thống chặn truy cập và tự động chuyển hướng trình duyệt về trang `/login`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

