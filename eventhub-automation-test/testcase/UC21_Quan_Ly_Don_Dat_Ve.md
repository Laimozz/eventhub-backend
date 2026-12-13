# UC21: Quản Lý Đơn Đặt Vé

## 1. Thông Tin Use Case

- **Mã Use Case:** UC21
- **Tên Use Case:** Quản lý đơn đặt vé (Organizer Bookings Management)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Theo dõi danh sách, lọc, tra cứu và xem chi tiết các đơn đặt vé (booking) thuộc các sự kiện của Ban tổ chức.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Quản lý Booking** (`/organizer/bookings`) để xem 5 thẻ KPI tổng quan (**Tổng số đơn**, **Doanh thu thanh toán**, **Đã thanh toán**, **Chờ thanh toán**, **Đã hủy / Hết hạn**) cùng bảng danh sách booking gồm 8 cột: **Mã đơn**, **Khách hàng**, **Sự kiện**, **Số vé**, **Tổng tiền**, **Trạng thái**, **Ngày đặt**, **Thao tác**. Thanh bộ lọc cho phép lọc theo **Sự kiện**, **Trạng thái** (`Tất cả`, `Đã thanh toán`, `Chờ thanh toán`, `Đã hủy`, `Hết hạn`, `Chờ đối soát`), tìm kiếm theo từ khóa (`#ID`, tên, email, SĐT) và lọc theo **khoảng ngày** (`Từ` – `Đến`). Khi nhấn **Chi tiết** trên một đơn, hệ thống mở hộp thoại **Chi tiết Đơn đặt vé** gồm thông tin khách hàng, thông tin sự kiện, danh sách loại vé đã đặt và thông tin thanh toán. Khi không có đơn nào khớp bộ lọc, hệ thống hiển thị trạng thái trống; nếu yêu cầu xem booking không thuộc sự kiện của Ban tổ chức, hệ thống từ chối truy cập.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Ban tổ chức xem được danh sách, lọc chính xác và xem chi tiết các booking thuộc sự kiện do mình tổ chức.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed chính:** `demo20.organizer1@example.test` / `EventHub@123` (có >10 booking thuộc các sự kiện của mình).
- **Booking của Organizer khác (kiểm thử từ chối truy cập):** Truy vấn động booking thuộc `organizer_id` khác với `demo20.organizer1@example.test` trong bảng `bookings`.
- **Tài khoản Organizer tạo động (kiểm thử danh sách trống):** `auto_empty_org_bk_<timestamp>@eventhub.test` / `EventHub@123` (được `DatabaseCleaner` tự động dọn sau mỗi test).
- **Tài khoản Customer seed (kiểm thử phân quyền):** `demo20.customer1@example.test` / `EventHub@123`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC21_01** | Ban tổ chức mở "Quản lý Booking", xem KPI tổng quan và danh sách đơn đặt vé khớp CSDL | Functional (Happy Path) | **High** |
| 2 | **TC_UC21_02** | Lọc danh sách booking theo Sự kiện, theo Trạng thái và đặt lại bộ lọc | Functional / Filter | **High** |
| 3 | **TC_UC21_03** | Tìm kiếm booking và lọc khoảng ngày không khớp hiển thị danh sách trống | Exception / Filter | **High** |
| 4 | **TC_UC21_04** | Mở modal chi tiết booking hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng modal | Functional (Happy Path) | **High** |
| 5 | **TC_UC21_05** | Kiểm tra phân trang danh sách đơn đặt vé (Trước / Sau) | Functional / Pagination | **Medium** |
| 6 | **TC_UC21_06** | Từ chối truy cập khi Ban tổ chức yêu cầu xem chi tiết booking không thuộc sự kiện của mình | Security / Exception | **High** |
| 7 | **TC_UC21_07** | Hiển thị danh sách trống khi Ban tổ chức mới chưa có đơn đặt vé nào | Exception / Empty State | **Medium** |
| 8 | **TC_UC21_08** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Quản lý Booking | Security / Authorization | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC21_01: Ban tổ chức mở "Quản lý Booking", xem KPI tổng quan và danh sách đơn đặt vé khớp CSDL

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_01` |
| **Tên Test Case** | Ban tổ chức mở "Quản lý Booking", xem KPI tổng quan và danh sách đơn đặt vé khớp CSDL |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer (`demo20.organizer1@example.test`) có ít nhất 1 đơn đặt vé trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer: `demo20.organizer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer và truy cập `/organizer/bookings`.<br/>2. Kiểm tra 5 thẻ KPI tổng quan, tổng số đơn đặt vé đối chiếu CSDL và 8 cột dữ liệu của bảng. |
| **Kết quả mong đợi** | - Hiển thị đủ 5 thẻ KPI tổng quan và tổng số đơn khớp CSDL.<br/>- Bảng hiển thị đúng 8 cột (*Mã đơn*, *Khách hàng*, *Sự kiện*, *Số vé*, *Tổng tiền*, *Trạng thái*, *Ngày đặt*, *Thao tác*) và tối đa 10 đơn ở trang 1. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_02: Lọc danh sách booking theo Sự kiện, theo Trạng thái và đặt lại bộ lọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_02` |
| **Tên Test Case** | Lọc danh sách booking theo Sự kiện, theo Trạng thái và đặt lại bộ lọc |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Functional / Filter |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã mở trang `/organizer/bookings`. |
| **Dữ liệu đầu vào (Test Data)** | Trạng thái: `Đã thanh toán`; Sự kiện đầu tiên trong dropdown lọc |
| **Các bước thực hiện** | 1. Ghi nhận tổng số đơn ban đầu.<br/>2. Chọn tab `Đã thanh toán`, sau đó chọn sự kiện đầu tiên trong dropdown lọc.<br/>3. Nhấn nút `Xóa bộ lọc`. |
| **Kết quả mong đợi** | - Khi lọc: hiển thị đúng danh sách đơn tương ứng và xuất hiện nút `Xóa bộ lọc`.<br/>- Khi nhấn `Xóa bộ lọc`: khôi phục đúng tổng số đơn ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_03: Tìm kiếm booking và lọc khoảng ngày không khớp hiển thị danh sách trống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_03` |
| **Tên Test Case** | Tìm kiếm booking và lọc khoảng ngày không khớp hiển thị danh sách trống |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Exception / Filter |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã mở trang `/organizer/bookings`. |
| **Dữ liệu đầu vào (Test Data)** | Từ khóa không tồn tại: `KhachHangKhongTonTai_UC21_XYZ`<br/>Khoảng ngày không có dữ liệu: `2020-01-01` đến `2020-01-02` |
| **Các bước thực hiện** | 1. Nhập từ khóa không tồn tại vào ô tìm kiếm và nhấn Enter.<br/>2. Nhấn `Xóa bộ lọc`, sau đó chọn khoảng ngày `2020-01-01` – `2020-01-02`. |
| **Kết quả mong đợi** | - Cả hai trường hợp hiển thị 0 dòng booking và thông báo `Không có đơn đặt vé nào phù hợp với bộ lọc hiện tại`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_04: Mở modal chi tiết booking hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng modal

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_04` |
| **Tên Test Case** | Mở modal chi tiết booking hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng modal |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có ít nhất 1 đơn đặt vé trong danh sách. |
| **Dữ liệu đầu vào (Test Data)** | Đơn đặt vé đầu tiên trong bảng |
| **Các bước thực hiện** | 1. Nhấn nút `Chi tiết` ở dòng đơn đặt vé đầu tiên.<br/>2. Kiểm tra nội dung trong modal `Chi tiết Đơn đặt vé`.<br/>3. Nhấn nút `Đóng` để đóng modal. |
| **Kết quả mong đợi** | - Modal hiển thị đủ: tiêu đề `Chi tiết Đơn đặt vé`, `Thông tin khách hàng`, `Thông tin sự kiện`, `Tổng tiền đơn` và bảng `Loại vé đã đặt`.<br/>- Nhấn `Đóng` đóng modal bình thường. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_05: Kiểm tra phân trang danh sách đơn đặt vé (Trước / Sau)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_05` |
| **Tên Test Case** | Kiểm tra phân trang danh sách đơn đặt vé (Trước / Sau) |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Functional / Pagination |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Organizer có nhiều hơn 10 đơn đặt vé. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản `demo20.organizer1@example.test` |
| **Các bước thực hiện** | 1. Mở `/organizer/bookings`, kiểm tra Trang 1 có 10 đơn và trạng thái nút `Trước` / `Sau`.<br/>2. Nhấn `Sau` chuyển sang Trang 2.<br/>3. Nhấn `Trước` quay về Trang 1. |
| **Kết quả mong đợi** | - Trang 1 hiển thị 10 đơn, nút `Trước` bị vô hiệu hóa, nút `Sau` bật.<br/>- Chuyển sang Trang 2 hiển thị các đơn tiếp theo và quay lại Trang 1 thành công. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_06: Từ chối truy cập khi Ban tổ chức yêu cầu xem chi tiết booking không thuộc sự kiện của mình

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_06` |
| **Tên Test Case** | Từ chối truy cập khi Ban tổ chức yêu cầu xem chi tiết booking không thuộc sự kiện của mình |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Security / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập `demo20.organizer1@example.test`; tồn tại booking thuộc sự kiện của Organizer khác trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Endpoint `GET /api/organizer/bookings/{otherOrganizerBookingId}` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer 1.<br/>2. Gửi yêu cầu `GET /api/organizer/bookings/{otherOrganizerBookingId}` bằng phiên đăng nhập hiện tại. |
| **Kết quả mong đợi** | - Backend từ chối truy cập với mã HTTP `403 Forbidden` hoặc `404 Not Found`, không trả về dữ liệu đơn hàng của Organizer khác. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_07: Hiển thị danh sách trống khi Ban tổ chức mới chưa có đơn đặt vé nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_07` |
| **Tên Test Case** | Hiển thị danh sách trống khi Ban tổ chức mới chưa có đơn đặt vé nào |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Organizer mới đăng ký chưa có sự kiện/booking nào. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer mới: `auto_empty_org_bk_<timestamp>@eventhub.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập tài khoản Organizer mới.<br/>2. Mở `/organizer/bookings`. |
| **Kết quả mong đợi** | - Hiển thị `0` đơn đặt vé và thông báo `Không có đơn đặt vé nào phù hợp với bộ lọc hiện tại`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC21_08: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Quản lý Booking

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC21_08` |
| **Tên Test Case** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Quản lý Booking |
| **Use Case liên quan** | UC21 – Quản lý đơn đặt vé |
| **Phân loại kiểm thử** | Security / Authorization |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập tài khoản vai trò `CUSTOMER`. |
| **Dữ liệu đầu vào (Test Data)** | Customer: `demo20.customer1@example.test` / `EventHub@123`, URL `/organizer/bookings` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Truy cập trực tiếp `/organizer/bookings`. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập và tự động điều hướng trình duyệt ra khỏi `/organizer/bookings`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

