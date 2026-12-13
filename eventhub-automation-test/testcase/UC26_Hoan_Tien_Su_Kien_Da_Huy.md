# UC26: Hoàn Tiền Sự Kiện Đã Hủy

## 1. Thông Tin Use Case

- **Mã Use Case:** UC26
- **Tên Use Case:** Hoàn tiền sự kiện đã hủy (Cancelled Event Refunds)
- **Tác nhân chính (Actor):** Admin (Quản trị viên)
- **Mục tiêu (Goal):** Xử lý hoàn tiền cho khách hàng của các sự kiện đã hủy chính thức.
- **Mô tả nghiệp vụ:** Từ cổng Quản trị viên, Admin chọn **Sự kiện đã hủy** (`/admin/refunds`) để xem danh sách các sự kiện đã hủy chính thức (`CANCELED`). Khi nhấn **Xem giao dịch** trên một sự kiện, hệ thống mở trang chi tiết hoàn tiền (`/admin/refunds/{eventId}`) hiển thị danh sách các giao dịch cần hoàn tiền gồm **Khách hàng**, **Số tiền** và **Trạng thái**. Khi Admin chọn **Chi tiết** trên một giao dịch, nhấn **Hoàn tiền** và **Xác nhận hoàn tiền**, hệ thống ghi nhận hoàn tiền trong bảng `refunds` với trạng thái **Đã hoàn tiền** (`COMPLETED`) và gửi thông báo cho Khách hàng. Nếu sự kiện đã hủy không còn giao dịch nào cần hoàn tiền thì hiển thị danh sách trống (`Chưa có hồ sơ hoàn tiền.`); nếu giao dịch đã được hoàn tiền hoặc không đủ điều kiện hoàn thì hệ thống ẩn thao tác hoàn và từ chối xử lý yêu cầu hoàn trùng.
- **Tiền điều kiện (Pre-conditions):**
  - Quản trị viên đã đăng nhập vào hệ thống (`role = 'ADMIN'`, `status = 'ACTIVE'`), có sự kiện đã hủy kèm các khoản thanh toán cần hoàn tiền.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Khoản thanh toán đủ điều kiện được ghi nhận hoàn tiền (`COMPLETED`) trong CSDL và Khách hàng nhận được thông báo.

### Dữ liệu thử nghiệm

- **Tài khoản Admin seed:** `demo20.admin1@example.test` / `EventHub@123`.
- **Sự kiện đã hủy có giao dịch cần hoàn tiền:** Chuẩn bị động sự kiện có giao dịch `payments.status = 'SUCCESS'` chưa hoàn tiền sang trạng thái `CANCELED` (được `DatabaseCleaner` tự động rollback sau mỗi test).
- **Sự kiện đã hủy không có giao dịch cần hoàn tiền:** Sự kiện `CANCELED` không có giao dịch thanh toán `SUCCESS` trong CSDL (ví dụ sự kiện seed `#30`).

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC26_01** | Admin chọn "Sự kiện đã hủy", xem danh sách giao dịch cần hoàn và xác nhận hoàn tiền thành công cho một giao dịch | Functional (Happy Path) | **High** |
| 2 | **TC_UC26_02** | Sự kiện đã hủy không còn giao dịch nào cần hoàn tiền, hệ thống hiển thị danh sách trống | Exception / Empty State | **Medium** |
| 3 | **TC_UC26_03** | Giao dịch đã được hoàn tiền, hệ thống không cho hoàn lại và từ chối xử lý khi gửi yêu cầu hoàn trùng | Exception / Validation | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC26_01: Admin chọn "Sự kiện đã hủy", xem danh sách giao dịch cần hoàn và xác nhận hoàn tiền thành công cho một giao dịch

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC26_01` |
| **Tên Test Case** | Admin chọn "Sự kiện đã hủy", xem danh sách giao dịch cần hoàn và xác nhận hoàn tiền thành công cho một giao dịch |
| **Use Case liên quan** | UC26 – Hoàn tiền sự kiện đã hủy |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Admin và có sự kiện `CANCELED` kèm ít nhất 1 giao dịch `SUCCESS` chưa hoàn tiền. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Admin: `demo20.admin1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang `/admin/refunds` và nhấn `Xem giao dịch` trên sự kiện đã hủy.<br/>2. Kiểm tra danh sách giao dịch cần hoàn tiền, nhấn `Chi tiết` trên một giao dịch.<br/>3. Nhấn `Hoàn tiền`, sau đó nhấn `Xác nhận hoàn tiền`. |
| **Kết quả mong đợi** | - Hiển thị thông báo `Hoàn tiền thành công.`, trạng thái trên bảng cập nhật thành `Đã hoàn tiền`.<br/>- Bảng `refunds` ghi nhận trạng thái `COMPLETED` và hệ thống gửi thông báo hoàn tiền cho Khách hàng. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC26_02: Sự kiện đã hủy không còn giao dịch nào cần hoàn tiền, hệ thống hiển thị danh sách trống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC26_02` |
| **Tên Test Case** | Sự kiện đã hủy không còn giao dịch nào cần hoàn tiền, hệ thống hiển thị danh sách trống |
| **Use Case liên quan** | UC26 – Hoàn tiền sự kiện đã hủy |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Admin và tồn tại sự kiện `CANCELED` không có giao dịch `SUCCESS` nào cần hoàn tiền. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện đã hủy không phát sinh giao dịch cần hoàn (ví dụ sự kiện `#30`) |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Admin.<br/>2. Mở trang chi tiết hoàn tiền `/admin/refunds/{eventId}` của sự kiện đó. |
| **Kết quả mong đợi** | - Bảng giao dịch hiển thị 0 dòng và xuất hiện thông báo `Chưa có hồ sơ hoàn tiền.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC26_03: Giao dịch đã được hoàn tiền, hệ thống không cho hoàn lại và từ chối xử lý khi gửi yêu cầu hoàn trùng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC26_03` |
| **Tên Test Case** | Giao dịch đã được hoàn tiền, hệ thống không cho hoàn lại và từ chối xử lý khi gửi yêu cầu hoàn trùng |
| **Use Case liên quan** | UC26 – Hoàn tiền sự kiện đã hủy |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Admin và giao dịch của sự kiện đã hủy đã được hoàn tiền thành công (`COMPLETED`). |
| **Dữ liệu đầu vào (Test Data)** | Giao dịch `paymentId` đã hoàn tiền; Endpoint: `POST /api/admin/refunds/{paymentId}/complete` |
| **Các bước thực hiện** | 1. Hoàn tiền thành công cho giao dịch để trạng thái chuyển thành `COMPLETED`.<br/>2. Mở lại hộp thoại `Chi tiết` của giao dịch đó và kiểm tra nút thao tác.<br/>3. Gửi yêu cầu hoàn tiền trùng qua API `POST /api/admin/refunds/{paymentId}/complete`. |
| **Kết quả mong đợi** | - Trên giao diện: không hiển thị nút `Hoàn tiền` cho giao dịch đã hoàn.<br/>- API từ chối xử lý giao dịch đã hoàn tiền với mã phản hồi HTTP `400` hoặc `409`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

