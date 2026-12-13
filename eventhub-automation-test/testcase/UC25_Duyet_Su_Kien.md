# UC25: Xét Duyệt Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC25
- **Tên Use Case:** Xét duyệt sự kiện (Admin Event Approval)
- **Tác nhân chính (Actor):** Admin (Quản trị viên)
- **Mục tiêu (Goal):** Kiểm duyệt hồ sơ sự kiện do Ban tổ chức gửi lên trước khi công khai và mở bán vé.
- **Mô tả nghiệp vụ:** Từ cổng Quản trị viên, Admin chọn **Sự kiện chờ phê duyệt** (`/admin/events/pending`) để xem danh sách các sự kiện ở trạng thái **Chờ duyệt** (`PENDING_APPROVAL`) gồm tên sự kiện, nhà tổ chức, ngày tạo và trạng thái. Khi nhấn vào một sự kiện, hệ thống mở trang chi tiết hồ sơ (`/admin/events/pending/{id}`) hiển thị đầy đủ **Thông tin sự kiện**, **Loại vé**, **Khách mời**, thông tin **Nhà tổ chức** cùng 2 nút thao tác **Duyệt sự kiện** và **Từ chối**. Khi Admin chọn **Duyệt sự kiện** và nhấn **Xác nhận duyệt**, hệ thống chuyển sự kiện sang trạng thái **Đã duyệt** (`APPROVED`), kích hoạt mở bán các loại vé và gửi thông báo (`EVENT_APPROVED`) cho Ban tổ chức. Khi Admin chọn **Từ chối**, nhập lý do và nhấn **Xác nhận từ chối**, hệ thống chuyển sự kiện sang trạng thái **Bị từ chối** (`REJECTED`), lưu lý do và gửi thông báo (`EVENT_REJECTED`) cho Ban tổ chức. Nếu không có sự kiện nào chờ duyệt thì hiển thị danh sách trống; nếu từ chối mà không nhập lý do thì hệ thống yêu cầu nhập lý do; nếu chọn **Hủy bỏ** ở hộp thoại xác nhận thì giữ nguyên trạng thái; nếu hồ sơ bị Ban tổ chức sửa đổi trong lúc Admin đang xem (xung đột `version`), hệ thống từ chối thao tác và yêu cầu tải lại hồ sơ.
- **Tiền điều kiện (Pre-conditions):**
  - Quản trị viên đã đăng nhập vào hệ thống (`role = 'ADMIN'`, `status = 'ACTIVE'`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Sự kiện chuyển sang trạng thái `APPROVED` hoặc `REJECTED` tương ứng trong CSDL và Ban tổ chức nhận được thông báo.

### Dữ liệu thử nghiệm

- **Tài khoản Admin seed:** `demo20.admin1@example.test` / `EventHub@123`.
- **Sự kiện chờ duyệt:** Chuẩn bị động 1 sự kiện có loại vé ở trạng thái `PENDING_APPROVAL` trong bảng `events` (được `DatabaseCleaner` tự động rollback sau mỗi test).
- **Lý do từ chối hợp lệ:** `"Thông tin địa điểm và hình ảnh sơ đồ chỗ ngồi chưa rõ ràng, vui lòng bổ sung."`.
- **Xung đột phiên bản hồ sơ:** Tăng cột `version` của sự kiện trong bảng `events` trong lúc Admin đang mở trang chi tiết thẩm định.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC25_01** | Admin xem danh sách sự kiện chờ duyệt, xem hồ sơ chi tiết và duyệt sự kiện thành công | Functional (Happy Path) | **High** |
| 2 | **TC_UC25_02** | Admin từ chối sự kiện có nhập lý do hợp lệ, chuyển trạng thái REJECTED và thông báo Ban tổ chức | Functional (Alternative) | **High** |
| 3 | **TC_UC25_03** | Không có sự kiện nào đang chờ duyệt, hệ thống hiển thị danh sách trống | Exception / Empty State | **Medium** |
| 4 | **TC_UC25_04** | Admin từ chối sự kiện nhưng không nhập lý do, hệ thống yêu cầu nhập lý do và giữ nguyên trạng thái | Exception / Validation | **High** |
| 5 | **TC_UC25_05** | Admin chọn "Hủy bỏ" ở hộp thoại xác nhận duyệt, hệ thống đóng hộp thoại và giữ nguyên trạng thái sự kiện | Exception / Cancel Flow | **Medium** |
| 6 | **TC_UC25_06** | Hồ sơ sự kiện bị Ban tổ chức sửa đổi trong lúc Admin đang xem, hệ thống từ chối thao tác và yêu cầu tải lại hồ sơ | Exception / Concurrency | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC25_01: Admin xem danh sách sự kiện chờ duyệt, xem hồ sơ chi tiết và duyệt sự kiện thành công

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_01` |
| **Tên Test Case** | Admin xem danh sách sự kiện chờ duyệt, xem hồ sơ chi tiết và duyệt sự kiện thành công |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Admin và có ít nhất 1 sự kiện có loại vé ở trạng thái `PENDING_APPROVAL`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Admin: `demo20.admin1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang `/admin/events/pending` và chọn xem chi tiết sự kiện chờ duyệt.<br/>2. Kiểm tra đầy đủ thông tin sự kiện, danh sách loại vé và khách mời.<br/>3. Nhấn `Duyệt sự kiện`, sau đó nhấn `Xác nhận duyệt` trên hộp thoại xác nhận. |
| **Kết quả mong đợi** | - Chuyển về `/admin/events/pending` kèm thông báo đã duyệt sự kiện.<br/>- CSDL cập nhật trạng thái sự kiện thành `APPROVED` và phát sinh thông báo `EVENT_APPROVED` cho Ban tổ chức. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC25_02: Admin từ chối sự kiện có nhập lý do hợp lệ, chuyển trạng thái REJECTED và thông báo Ban tổ chức

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_02` |
| **Tên Test Case** | Admin từ chối sự kiện có nhập lý do hợp lệ, chuyển trạng thái REJECTED và thông báo Ban tổ chức |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Functional (Alternative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Admin và mở hồ sơ chi tiết sự kiện `PENDING_APPROVAL`. |
| **Dữ liệu đầu vào (Test Data)** | Lý do từ chối: `"Thông tin địa điểm và hình ảnh sơ đồ chỗ ngồi chưa rõ ràng, vui lòng bổ sung."` |
| **Các bước thực hiện** | 1. Nhấn nút `Từ chối` trên trang chi tiết sự kiện.<br/>2. Nhập lý do từ chối và nhấn `Xác nhận từ chối`. |
| **Kết quả mong đợi** | - Chuyển về `/admin/events/pending` kèm thông báo đã từ chối sự kiện.<br/>- CSDL cập nhật trạng thái thành `REJECTED`, lưu chính xác `reject_reason` và tạo thông báo `EVENT_REJECTED` cho Ban tổ chức. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC25_03: Không có sự kiện nào đang chờ duyệt, hệ thống hiển thị danh sách trống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_03` |
| **Tên Test Case** | Không có sự kiện nào đang chờ duyệt, hệ thống hiển thị danh sách trống |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Không có sự kiện nào ở trạng thái `PENDING_APPROVAL` trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | URL mục tiêu: `/admin/events/pending` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Admin.<br/>2. Truy cập trang `/admin/events/pending`. |
| **Kết quả mong đợi** | - Bảng hiển thị 0 dòng và xuất hiện thông báo `Không có sự kiện chờ duyệt.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC25_04: Admin từ chối sự kiện nhưng không nhập lý do, hệ thống yêu cầu nhập lý do và giữ nguyên trạng thái

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_04` |
| **Tên Test Case** | Admin từ chối sự kiện nhưng không nhập lý do, hệ thống yêu cầu nhập lý do và giữ nguyên trạng thái |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Admin và mở hồ sơ chi tiết sự kiện `PENDING_APPROVAL`. |
| **Dữ liệu đầu vào (Test Data)** | Lý do từ chối: chuỗi chỉ chứa khoảng trắng (`"   "`) |
| **Các bước thực hiện** | 1. Nhấn nút `Từ chối`.<br/>2. Để trống / chỉ nhập khoảng trắng vào ô lý do và nhấn `Xác nhận từ chối`. |
| **Kết quả mong đợi** | - Hiển thị thông báo lỗi `Vui lòng nhập lý do từ chối.`.<br/>- Hộp thoại vẫn giữ mở và trạng thái sự kiện trong CSDL giữ nguyên `PENDING_APPROVAL`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC25_05: Admin chọn "Hủy bỏ" ở hộp thoại xác nhận duyệt, hệ thống đóng hộp thoại và giữ nguyên trạng thái sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_05` |
| **Tên Test Case** | Admin chọn "Hủy bỏ" ở hộp thoại xác nhận duyệt, hệ thống đóng hộp thoại và giữ nguyên trạng thái sự kiện |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Exception / Cancel Flow |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Admin và mở hồ sơ chi tiết sự kiện `PENDING_APPROVAL`. |
| **Dữ liệu đầu vào (Test Data)** | Nút thao tác: `Duyệt sự kiện` → `Hủy bỏ` |
| **Các bước thực hiện** | 1. Nhấn nút `Duyệt sự kiện` để mở hộp thoại xác nhận.<br/>2. Nhấn nút `Hủy bỏ`. |
| **Kết quả mong đợi** | - Hộp thoại xác nhận đóng lại.<br/>- Trạng thái sự kiện trong CSDL giữ nguyên `PENDING_APPROVAL`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC25_06: Hồ sơ sự kiện bị Ban tổ chức sửa đổi trong lúc Admin đang xem, hệ thống từ chối thao tác và yêu cầu tải lại hồ sơ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC25_06` |
| **Tên Test Case** | Hồ sơ sự kiện bị Ban tổ chức sửa đổi trong lúc Admin đang xem, hệ thống từ chối thao tác và yêu cầu tải lại hồ sơ |
| **Use Case liên quan** | UC25 – Xét duyệt sự kiện |
| **Phân loại kiểm thử** | Exception / Concurrency |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Admin đang mở trang chi tiết hồ sơ sự kiện `PENDING_APPROVAL`. |
| **Dữ liệu đầu vào (Test Data)** | Tăng `version` của sự kiện trong bảng `events` trước khi Admin nhấn xác nhận duyệt |
| **Các bước thực hiện** | 1. Mở trang chi tiết hồ sơ `/admin/events/pending/{id}`.<br/>2. Cập nhật tăng `version` của sự kiện trong CSDL để mô phỏng Ban tổ chức vừa sửa hồ sơ.<br/>3. Admin nhấn `Duyệt sự kiện` → `Xác nhận duyệt`. |
| **Kết quả mong đợi** | - Hệ thống từ chối thao tác (xung đột phiên bản), hiển thị thông báo nội dung đã thay đổi và nút `Tải lại hồ sơ`.<br/>- Trạng thái sự kiện trong CSDL giữ nguyên `PENDING_APPROVAL`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
