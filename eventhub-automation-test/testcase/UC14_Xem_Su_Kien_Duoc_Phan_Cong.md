# UC14: Xem Sự Kiện Được Phân Công

## 1. Thông Tin Use Case

- **Mã Use Case:** UC14
- **Tên Use Case:** Xem sự kiện được phân công (Staff Assigned Events)
- **Tác nhân chính (Actor):** Staff (Nhân viên soát vé)
- **Mục tiêu (Goal):** Nắm danh sách, lọc và theo dõi tình hình soát vé của các sự kiện được phân công phụ trách.
- **Mô tả nghiệp vụ:** Sau khi đăng nhập với vai trò Nhân viên soát vé (`STAFF`), người dùng truy cập cổng làm việc Staff (`/staff`) để xem **Danh sách ca trực sự kiện** được phân công. Mỗi thẻ sự kiện hiển thị tên sự kiện, thời gian diễn ra, địa điểm, trạng thái phân công (`Đang phân công` / `Tạm ngưng`), tiến độ soát vé (`Đã check-in` / `Tổng vé bán`) và nút **Chi tiết & Soát vé**. Thanh bộ lọc phía trên hỗ trợ tìm kiếm nhanh, lọc theo trạng thái (**Tất cả**, **Đang diễn ra**, **Sắp tới**, **Đã kết thúc**), lọc theo ngày (**Tất cả ngày**, **Hôm nay**, hoặc chọn ngày cụ thể) và nhà tổ chức. Khi chọn một sự kiện, hệ thống mở `/staff/events/{eventId}` hiển thị thông tin chi tiết sự kiện cùng 4 thẻ thống kê soát vé (**Tổng vé phát hành**, **Đã check-in thành công**, **Chưa check-in**, **Tỷ lệ vào cổng**). Khi Staff chưa được phân công sự kiện nào, hệ thống hiển thị danh sách trống; khi cố truy cập sự kiện không được phân công, hệ thống từ chối truy cập.
- **Tiền điều kiện (Pre-conditions):**
  - Tài khoản Staff đã đăng nhập vào hệ thống (`role = 'STAFF'`, `status = 'ACTIVE'`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Staff xem được danh sách sự kiện được phân công, lọc theo ngày/trạng thái và theo dõi đúng số liệu thống kê soát vé của các sự kiện mình phụ trách.

### Dữ liệu thử nghiệm

- **Tài khoản Staff seed (đã có phân công `ACTIVE`):** `demo20.staff1@example.test` / `EventHub@123`.
- **Tài khoản Customer seed (kiểm thử phân quyền vai trò):** `demo20.customer1@example.test` / `EventHub@123`.
- **Tài khoản Staff tạo động (chưa được phân công sự kiện nào):** `auto_staff_empty_<timestamp>@eventhub.test` / `EventHub@123` (tạo qua `StaffTestData.createUnassignedStaffAccount()` và được `DatabaseCleaner` tự động dọn sau test).

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC14_01** | Staff xem danh sách sự kiện được phân công và kiểm tra đầy đủ thông tin trên thẻ sự kiện | Functional (Happy Path) | **High** |
| 2 | **TC_UC14_02** | Lọc danh sách sự kiện phân công theo các trạng thái (Tất cả / Đang diễn ra / Sắp tới / Đã kết thúc) | Functional / Filter | **High** |
| 3 | **TC_UC14_03** | Lọc sự kiện phân công theo ngày, tìm kiếm không khớp và đặt lại bộ lọc | Functional / Filter | **Medium** |
| 4 | **TC_UC14_04** | Chọn một sự kiện được phân công để xem chi tiết sự kiện và thống kê soát vé | Functional (Happy Path) | **High** |
| 5 | **TC_UC14_05** | Hiển thị danh sách trống khi Staff chưa được phân công sự kiện nào | Exception / Empty State | **Medium** |
| 6 | **TC_UC14_06** | Từ chối truy cập khi Staff mở sự kiện không được phân công | Security / Exception | **High** |
| 7 | **TC_UC14_07** | Tài khoản không phải vai trò Staff (Customer) không thể truy cập cổng `/staff` | Security / Authorization | **High** |
| 8 | **TC_UC14_08** | Khách chưa đăng nhập truy cập cổng Staff (`/staff`) bị chuyển hướng sang trang đăng nhập | Security / Auth | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC14_01: Staff xem danh sách sự kiện được phân công và kiểm tra đầy đủ thông tin trên thẻ sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_01` |
| **Tên Test Case** | Staff xem danh sách sự kiện được phân công và kiểm tra đầy đủ thông tin trên thẻ sự kiện |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản Staff (`demo20.staff1@example.test`) đã được phân công ít nhất 1 sự kiện ở trạng thái `ACTIVE` trong bảng `event_staffs`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Staff: `demo20.staff1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Staff.<br/>2. Truy cập cổng làm việc Staff (`/staff`).<br/>3. Đối chiếu số lượng thẻ sự kiện hiển thị với bảng `event_staffs` và kiểm tra thông tin trên thẻ đầu tiên. |
| **Kết quả mong đợi** | - Trang `/staff` hiển thị tiêu đề `Giao diện của Staff` và mục `Danh sách ca trực sự kiện`.<br/>- Số lượng thẻ sự kiện khớp chính xác số bản ghi `ACTIVE` của Staff trong `event_staffs`.<br/>- Mỗi thẻ hiển thị tên sự kiện, thời gian, địa điểm, trạng thái `Đang phân công`, tiến độ soát vé (`Đã check-in:`, `Tổng vé bán:`) và nút `Chi tiết & Soát vé`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_02: Lọc danh sách sự kiện phân công theo các trạng thái (Tất cả / Đang diễn ra / Sắp tới / Đã kết thúc)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_02` |
| **Tên Test Case** | Lọc danh sách sự kiện phân công theo các trạng thái (Tất cả / Đang diễn ra / Sắp tới / Đã kết thúc) |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Functional / Filter |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Staff đã đăng nhập và đang ở trang `/staff`. |
| **Dữ liệu đầu vào (Test Data)** | Các tab trạng thái: `Tất cả`, `Đang diễn ra`, `Sắp tới`, `Đã kết thúc` |
| **Các bước thực hiện** | 1. Ghi nhận tổng số sự kiện ban đầu ở tab `Tất cả`.<br/>2. Lần lượt chọn `Đang diễn ra`, `Sắp tới`, `Đã kết thúc`.<br/>3. Chọn lại tab `Tất cả`. |
| **Kết quả mong đợi** | - Mỗi tab khi chọn đều chuyển sang trạng thái kích hoạt (`Active`) và cập nhật số sự kiện phù hợp.<br/>- Chọn lại `Tất cả` khôi phục đúng tổng số sự kiện ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_03: Lọc sự kiện phân công theo ngày, tìm kiếm không khớp và đặt lại bộ lọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_03` |
| **Tên Test Case** | Lọc sự kiện phân công theo ngày, tìm kiếm không khớp và đặt lại bộ lọc |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Functional / Filter |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Staff đã đăng nhập và có ít nhất 1 sự kiện phân công. |
| **Dữ liệu đầu vào (Test Data)** | Ngày không có sự kiện: `2020-01-01`<br/>Từ khóa không khớp: `SuKienKhongTonTai_UC14_XYZ` |
| **Các bước thực hiện** | 1. Chọn ngày `2020-01-01` trên bộ lọc ngày.<br/>2. Nhấn nút `Đặt lại bộ lọc` / `Xem tất cả sự kiện`.<br/>3. Nhập từ khóa `SuKienKhongTonTai_UC14_XYZ` vào ô tìm kiếm nhanh rồi nhấn nút xóa tìm kiếm. |
| **Kết quả mong đợi** | - Khi lọc ngày hoặc từ khóa không khớp: hiển thị 0 sự kiện và thông báo `Không tìm thấy sự kiện phù hợp`.<br/>- Khi đặt lại bộ lọc hoặc xóa từ khóa: khôi phục đầy đủ danh sách sự kiện phân công ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_04: Chọn một sự kiện được phân công để xem chi tiết sự kiện và thống kê soát vé

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_04` |
| **Tên Test Case** | Chọn một sự kiện được phân công để xem chi tiết sự kiện và thống kê soát vé |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Staff đã đăng nhập và có ít nhất 1 sự kiện được phân công. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện đầu tiên trong danh sách phân công |
| **Các bước thực hiện** | 1. Tại `/staff`, nhấn nút `Chi tiết & Soát vé` trên thẻ sự kiện đầu tiên.<br/>2. Kiểm tra thông tin sự kiện và 4 thẻ thống kê soát vé.<br/>3. Nhấn nút `Quay lại danh sách`. |
| **Kết quả mong đợi** | - Mở đúng `/staff/events/{eventId}` hiển thị tên sự kiện, thời gian, địa điểm, trạng thái phân công `ACTIVE`.<br/>- Hiển thị đủ 4 thẻ thống kê soát vé: `Tổng vé phát hành`, `Đã check-in thành công`, `Chưa check-in`, `Tỷ lệ vào cổng`.<br/>- Nhấn `Quay lại danh sách` đưa về `/staff`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_05: Hiển thị danh sách trống khi Staff chưa được phân công sự kiện nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_05` |
| **Tên Test Case** | Hiển thị danh sách trống khi Staff chưa được phân công sự kiện nào |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Staff hợp lệ nhưng chưa có bản ghi nào trong bảng `event_staffs`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Staff mới tạo: `auto_staff_empty_<timestamp>@eventhub.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập bằng tài khoản Staff chưa được phân công sự kiện nào.<br/>2. Truy cập trang `/staff`. |
| **Kết quả mong đợi** | - Không hiển thị thẻ sự kiện nào (`0` thẻ).<br/>- Hiển thị tiêu đề `Chưa có sự kiện nào` cùng mô tả `Hiện tại bạn chưa được phân công làm nhân viên soát vé cho sự kiện nào.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_06: Từ chối truy cập khi Staff mở sự kiện không được phân công

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_06` |
| **Tên Test Case** | Từ chối truy cập khi Staff mở sự kiện không được phân công |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Security / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Staff (`demo20.staff1@example.test`) đã đăng nhập; tồn tại sự kiện đã duyệt mà Staff không được phân công. |
| **Dữ liệu đầu vào (Test Data)** | Đường dẫn `/staff/events/{unassignedEventId}` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Staff.<br/>2. Truy cập trực tiếp URL `/staff/events/{unassignedEventId}` của sự kiện không được phân công. |
| **Kết quả mong đợi** | - Hệ thống từ chối truy cập, hiển thị thông báo lỗi trên màn hình.<br/>- Không hiển thị thẻ thông tin sự kiện (`eventHeroCard`) hay số liệu soát vé của sự kiện đó. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_07: Tài khoản không phải vai trò Staff (Customer) không thể truy cập cổng `/staff`

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_07` |
| **Tên Test Case** | Tài khoản không phải vai trò Staff (Customer) không thể truy cập cổng `/staff` |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Security / Authorization |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập bằng tài khoản vai trò `CUSTOMER`. |
| **Dữ liệu đầu vào (Test Data)** | Customer: `demo20.customer1@example.test` / `EventHub@123`, URL `/staff` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Truy cập trực tiếp đường dẫn `/staff`. |
| **Kết quả mong đợi** | - Hệ thống chặn quyền truy cập và tự động điều hướng trình duyệt ra khỏi `/staff`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC14_08: Khách chưa đăng nhập truy cập cổng Staff (`/staff`) bị chuyển hướng sang trang đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC14_08` |
| **Tên Test Case** | Khách chưa đăng nhập truy cập cổng Staff (`/staff`) bị chuyển hướng sang trang đăng nhập |
| **Use Case liên quan** | UC14 – Xem sự kiện được phân công |
| **Phân loại kiểm thử** | Security / Auth |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Trình duyệt ở trạng thái chưa đăng nhập (`Guest`). |
| **Dữ liệu đầu vào (Test Data)** | URL `/staff` |
| **Các bước thực hiện** | 1. Truy cập trực tiếp đường dẫn `/staff` khi chưa đăng nhập.<br/>2. Quan sát URL sau khi chuyển hướng. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập và tự động chuyển hướng trình duyệt về trang `/login`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

