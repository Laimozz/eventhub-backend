# UC20: Quản Lý Nhân Viên Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC20
- **Tên Use Case:** Quản lý nhân viên sự kiện (Event Staff Management)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Phân công, theo dõi, khóa/mở khóa và gỡ nhân viên soát vé (`STAFF`) làm việc tại các sự kiện đã duyệt.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Nhân viên soát vé** (`/organizer/staff-dispatch`) hoặc mở tab **Nhân viên & Soát vé (Staff)** tại trang chi tiết sự kiện (`/organizer/events/{eventId}?tab=staffs`) để quản lý danh sách nhân viên đã phân công. Bảng danh sách hiển thị tên, email, số điện thoại, thời gian phân công, trạng thái (**Đang hoạt động** / **Đã khóa**) cùng 2 thao tác **Khóa / Mở khóa** và **Xóa (gỡ khỏi sự kiện)**, phía trên có nút **+ Phân công nhân viên mới**. Khi nhấn thêm Staff, hệ thống hiển thị hộp thoại nhập email tài khoản thuộc vai trò Khách hàng (`CUSTOMER`) hoặc Nhân viên (`STAFF`). Sau khi xác nhận, tài khoản được thêm vào bảng `event_staffs` với trạng thái `ACTIVE`; nếu tài khoản đang là `CUSTOMER` thì vai trò trong bảng `users` tự động chuyển thành `STAFF`. Hệ thống từ chối khi email không tồn tại, tài khoản không thuộc vai trò `CUSTOMER`/`STAFF`, hoặc sự kiện chưa được duyệt / đã bị hủy.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập (`role = 'ORGANIZER'`, `status = 'ACTIVE'`).
  - Sự kiện thuộc Ban tổ chức và đã được Admin duyệt (`APPROVED`, `ONGOING` hoặc `COMPLETED`) — trừ kịch bản kiểm thử từ chối trên sự kiện `PENDING_APPROVAL`/`CANCELED`.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Danh sách phân công trong bảng `event_staffs` (và vai trò trong bảng `users` nếu phân công từ `CUSTOMER`) được cập nhật chính xác.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123`.
- **Tài khoản Staff seed:** `demo20.staff1@example.test` (`role = 'STAFF'`).
- **Tài khoản không hợp lệ để phân công:** Admin (`demo20.admin@example.test`) và Organizer (`demo20.organizer1@example.test`).
- **Tài khoản Customer tạo động (kiểm thử nâng quyền `CUSTOMER → STAFF`):** `auto_cust_to_staff_<timestamp>@eventhub.test` (tạo qua `EventStaffTestSupport` và được `DatabaseCleaner` tự động dọn sạch sau test).
- **Sự kiện kiểm thử tạo động:** Tạo sự kiện tạm (`APPROVED`, `PENDING_APPROVAL`, `CANCELED`) và tự động rollback sau mỗi test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC20_01** | Ban tổ chức truy cập "Nhân viên soát vé", mở sự kiện và xem danh sách Staff đã phân công | Functional (Happy Path) | **High** |
| 2 | **TC_UC20_02** | Phân công thành công tài khoản Staff hiện có vào sự kiện đã duyệt | Functional (Happy Path) | **High** |
| 3 | **TC_UC20_03** | Phân công tài khoản Khách hàng làm Staff tự động chuyển vai trò sang `STAFF` | Business Rule (Happy Path) | **High** |
| 4 | **TC_UC20_04** | Khóa, mở khóa quyền soát vé và xóa nhân viên khỏi sự kiện | Functional (State) | **High** |
| 5 | **TC_UC20_05** | Từ chối phân công khi nhập email chưa tồn tại trong hệ thống | Exception / Validation | **High** |
| 6 | **TC_UC20_06** | Từ chối phân công khi email không thuộc tài khoản Khách hàng hoặc Staff | Exception / Business Rule | **High** |
| 7 | **TC_UC20_07** | Từ chối phân công Staff khi sự kiện chưa được duyệt (`PENDING_APPROVAL`) hoặc đã bị hủy (`CANCELED`) | Exception / Business Rule | **High** |
| 8 | **TC_UC20_08** | Tìm kiếm nhân viên theo email/tên trong danh sách Staff của sự kiện | Functional / Search | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC20_01: Ban tổ chức truy cập "Nhân viên soát vé", mở sự kiện và xem danh sách Staff đã phân công

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_01` |
| **Tên Test Case** | Ban tổ chức truy cập "Nhân viên soát vé", mở sự kiện và xem danh sách Staff đã phân công |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và có sự kiện ở trạng thái `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer (`demo20.organizer1@example.test`), Staff (`demo20.staff1@example.test`) |
| **Các bước thực hiện** | 1. Mở trang `/organizer/staff-dispatch`.<br/>2. Truy cập tab `Nhân viên & Soát vé (Staff)` của sự kiện (`/organizer/events/{id}?tab=staffs`).<br/>3. Kiểm tra nút `+ Phân công nhân viên mới`, phân công 1 Staff và kiểm tra thông tin dòng Staff trong bảng. |
| **Kết quả mong đợi** | - Hiển thị đầy đủ tên, email, trạng thái `Đang hoạt động`, nút `Khóa / Mở khóa` và nút `Xóa`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_02: Phân công thành công tài khoản Staff hiện có vào sự kiện đã duyệt

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_02` |
| **Tên Test Case** | Phân công thành công tài khoản Staff hiện có vào sự kiện đã duyệt |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer; sự kiện `APPROVED` chưa có Staff được phân công. |
| **Dữ liệu đầu vào (Test Data)** | Email Staff: `demo20.staff1@example.test` |
| **Các bước thực hiện** | 1. Mở tab quản lý Staff của sự kiện.<br/>2. Nhấn `+ Phân công nhân viên mới`, nhập email Staff và nhấn `Xác nhận phân công`.<br/>3. Kiểm tra UI và bảng `event_staffs`. |
| **Kết quả mong đợi** | - Modal đóng lại, hiển thị thông báo phân công thành công.<br/>- Nhân viên xuất hiện trong danh sách với trạng thái `Đang hoạt động` và bảng `event_staffs` lưu `status = 'ACTIVE'`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_03: Phân công tài khoản Khách hàng làm Staff tự động chuyển vai trò sang `STAFF`

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_03` |
| **Tên Test Case** | Phân công tài khoản Khách hàng làm Staff tự động chuyển vai trò sang `STAFF` |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Business Rule (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tồn tại tài khoản Khách hàng (`role = 'CUSTOMER'`) và sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Email Customer tạm: `auto_cust_to_staff_<timestamp>@eventhub.test` |
| **Các bước thực hiện** | 1. Mở tab Staff của sự kiện, nhấn `+ Phân công nhân viên mới`.<br/>2. Nhập email tài khoản Customer và nhấn `Xác nhận phân công`.<br/>3. Kiểm tra bảng `event_staffs` và cột `role` trong bảng `users`. |
| **Kết quả mong đợi** | - Tài khoản xuất hiện trong danh sách Staff với trạng thái `Đang hoạt động` (`event_staffs.status = 'ACTIVE'`).<br/>- Cột `role` của tài khoản trong bảng `users` tự động cập nhật từ `CUSTOMER` thành `STAFF`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_04: Khóa, mở khóa quyền soát vé và xóa nhân viên khỏi sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_04` |
| **Tên Test Case** | Khóa, mở khóa quyền soát vé và xóa nhân viên khỏi sự kiện |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Functional (State) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Sự kiện `APPROVED` đã có 1 nhân viên ở trạng thái `ACTIVE`. |
| **Dữ liệu đầu vào (Test Data)** | Nhân viên `demo20.staff1@example.test` |
| **Các bước thực hiện** | 1. Nhấn nút `Khóa quyền soát vé` -> kiểm tra UI và CSDL.<br/>2. Nhấn nút `Mở khóa quyền soát vé` -> kiểm tra UI và CSDL.<br/>3. Nhấn nút `Gỡ nhân viên khỏi sự kiện` và xác nhận hộp thoại -> kiểm tra UI và CSDL. |
| **Kết quả mong đợi** | - Khi khóa: UI hiển thị `Đã khóa`, `event_staffs.status = 'LOCKED'`.<br/>- Khi mở khóa: UI hiển thị `Đang hoạt động`, `event_staffs.status = 'ACTIVE'`.<br/>- Khi xóa: nhân viên biến mất khỏi bảng và bản ghi bị xóa khỏi `event_staffs`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_05: Từ chối phân công khi nhập email chưa tồn tại trong hệ thống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_05` |
| **Tên Test Case** | Từ chối phân công khi nhập email chưa tồn tại trong hệ thống |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang mở modal `Phân công nhân viên mới` trên sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Email không tồn tại: `khongtontai_uc20_<timestamp>@eventhub.test` |
| **Các bước thực hiện** | 1. Nhập email không tồn tại vào ô nhập.<br/>2. Nhấn `Xác nhận phân công`. |
| **Kết quả mong đợi** | - Modal giữ mở và hiển thị thông báo lỗi không tìm thấy tài khoản.<br/>- Không phát sinh bản ghi trong bảng `event_staffs`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_06: Từ chối phân công khi email không thuộc tài khoản Khách hàng hoặc Staff

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_06` |
| **Tên Test Case** | Từ chối phân công khi email không thuộc tài khoản Khách hàng hoặc Staff |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Exception / Business Rule |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang mở modal `Phân công nhân viên mới` trên sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Email Admin (`demo20.admin@example.test`) và Email Organizer (`demo20.organizer1@example.test`) |
| **Các bước thực hiện** | 1. Nhập email tài khoản `ADMIN` và nhấn `Xác nhận phân công`.<br/>2. Nhập email tài khoản `ORGANIZER` và nhấn `Xác nhận phân công`. |
| **Kết quả mong đợi** | - Hệ thống từ chối cả hai trường hợp, hiển thị thông báo lỗi vai trò không hợp lệ và không ghi vào `event_staffs`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_07: Từ chối phân công Staff khi sự kiện chưa được duyệt (`PENDING_APPROVAL`) hoặc đã bị hủy (`CANCELED`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_07` |
| **Tên Test Case** | Từ chối phân công Staff khi sự kiện chưa được duyệt (`PENDING_APPROVAL`) hoặc đã bị hủy (`CANCELED`) |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Exception / Business Rule |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện ở trạng thái `PENDING_APPROVAL` và sự kiện ở trạng thái `CANCELED`. |
| **Dữ liệu đầu vào (Test Data)** | Email Staff hợp lệ: `demo20.staff1@example.test` |
| **Các bước thực hiện** | 1. Mở tab Staff của sự kiện `PENDING_APPROVAL` và thử phân công `demo20.staff1@example.test`.<br/>2. Mở tab Staff của sự kiện `CANCELED` và thử phân công `demo20.staff1@example.test`. |
| **Kết quả mong đợi** | - Hệ thống từ chối phân công ở cả hai trạng thái, hiển thị thông báo lỗi và không lưu bản ghi nào vào `event_staffs`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC20_08: Tìm kiếm nhân viên theo email/tên trong danh sách Staff của sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC20_08` |
| **Tên Test Case** | Tìm kiếm nhân viên theo email/tên trong danh sách Staff của sự kiện |
| **Use Case liên quan** | UC20 – Quản lý nhân viên sự kiện |
| **Phân loại kiểm thử** | Functional / Search |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Sự kiện `APPROVED` đã có ít nhất 1 nhân viên được phân công. |
| **Dữ liệu đầu vào (Test Data)** | Từ khóa khớp: `demo20.staff1@example.test`<br/>Từ khóa không khớp: `KhongTonTai_UC20_XYZ` |
| **Các bước thực hiện** | 1. Nhập email nhân viên vào ô tìm kiếm -> kiểm tra danh sách hiển thị đúng 1 dòng.<br/>2. Nhập từ khóa không khớp -> kiểm tra thông báo trống. |
| **Kết quả mong đợi** | - Khớp từ khóa: hiển thị đúng nhân viên tương ứng.<br/>- Không khớp từ khóa: hiển thị 0 dòng và thông báo `Không tìm thấy nhân viên phù hợp từ khóa tìm kiếm.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

