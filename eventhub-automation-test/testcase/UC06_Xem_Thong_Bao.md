# UC06: Xem Và Quản Lý Thông Báo

## 1. Thông Tin Use Case

- **Mã Use Case:** UC06
- **Tên Use Case:** Xem và quản lý thông báo (Notifications)
- **Tác nhân chính (Actor):** Customer, Organizer, Admin *(Staff không sử dụng chức năng thông báo)*
- **Mục tiêu (Goal):** Theo dõi các thông báo liên quan đến tài khoản và cập nhật trạng thái đã đọc.
- **Mô tả nghiệp vụ:** Trên thanh điều hướng của Customer, Organizer và Admin có biểu tượng chuông **Thông báo** kèm số đếm thông báo chưa đọc (badge). Khi nhấn vào biểu tượng chuông, hệ thống mở trang Thông báo (`/customer/thong-bao`, `/organizer/notifications`, hoặc `/admin/notifications`). Mỗi thông báo hiển thị tiêu đề, nội dung, thời gian và nhãn trạng thái **Chưa đọc** (kèm nút **Đánh dấu đã đọc**) hoặc **Đã đọc**. Phía trên có nút **Đánh dấu tất cả đã đọc** và **Làm mới**; phía dưới có bộ phân trang **Trước / Sau** (20 thông báo mỗi trang). Khi người dùng chưa có thông báo nào, hệ thống hiển thị `Chưa có thông báo.`.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập với vai trò Customer, Organizer hoặc Admin.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Người dùng xem được danh sách thông báo; khi đánh dấu đã đọc (từng mục hoặc tất cả), cột `is_read` trong bảng `notifications` chuyển thành `true` và số đếm chưa đọc trên biểu tượng chuông được cập nhật tương ứng.

### Dữ liệu thử nghiệm

- **Tài khoản seed (`seeddata.sql`):**
  - Customer: `demo20.customer1@example.test` / `EventHub@123`
  - Organizer: `demo20.organizer1@example.test` / `EventHub@123`
  - Admin: `demo20.admin@example.test` / `EventHub@123`
  - Staff: `demo20.staff1@example.test` / `EventHub@123`
- Các bản ghi thông báo thử nghiệm được chèn động vào bảng `notifications` và tự động dọn sạch qua `DatabaseCleaner` sau mỗi test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC06_01** | Mở trang Thông báo từ biểu tượng chuông, hiển thị danh sách và phân biệt Chưa đọc / Đã đọc | Functional (Happy Path) | **High** |
| 2 | **TC_UC06_02** | Đánh dấu một thông báo chưa đọc thành đã đọc và cập nhật số chưa đọc | Functional (Happy Path) | **High** |
| 3 | **TC_UC06_03** | Đánh dấu tất cả thông báo là đã đọc | Functional | **High** |
| 4 | **TC_UC06_04** | Hiển thị trạng thái trống khi người dùng chưa có thông báo nào | Boundary / UI | **Medium** |
| 5 | **TC_UC06_05** | Phân trang danh sách thông báo bằng nút 'Trước' và 'Sau' | Functional / Pagination | **Medium** |
| 6 | **TC_UC06_06** | Kiểm tra hiển thị biểu tượng Thông báo theo vai trò (Organizer, Admin có; Staff không) | Role / Security | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC06_01: Mở trang Thông báo từ biểu tượng chuông, hiển thị danh sách và phân biệt Chưa đọc / Đã đọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_01` |
| **Tên Test Case** | Mở trang Thông báo từ biểu tượng chuông, hiển thị danh sách và phân biệt Chưa đọc / Đã đọc |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`), tài khoản có ít nhất 1 thông báo chưa đọc và 1 thông báo đã đọc. |
| **Dữ liệu đầu vào (Test Data)** | 1 thông báo chưa đọc (`is_read = false`) + 1 thông báo đã đọc (`is_read = true`) |
| **Các bước thực hiện** | 1. Quan sát biểu tượng chuông Thông báo và số badge chưa đọc trên header.<br/>2. Nhấn vào biểu tượng chuông Thông báo.<br/>3. Kiểm tra trang `/customer/thong-bao` hiển thị tiêu đề, nội dung, thời gian và nhãn trạng thái của từng thông báo. |
| **Kết quả mong đợi** | - Bước 1: Badge trên chuông hiển thị đúng tổng số thông báo chưa đọc.<br/>- Bước 2–3: Mở đúng `/customer/thong-bao`; thông báo chưa đọc có kiểu nổi bật (`unread`), nhãn `Chưa đọc` và nút `Đánh dấu đã đọc`; thông báo đã đọc có nhãn `Đã đọc` và không có nút `Đánh dấu đã đọc`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC06_02: Đánh dấu một thông báo chưa đọc thành đã đọc và cập nhật số chưa đọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_02` |
| **Tên Test Case** | Đánh dấu một thông báo chưa đọc thành đã đọc và cập nhật số chưa đọc |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer, tài khoản có thông báo chưa đọc. |
| **Dữ liệu đầu vào (Test Data)** | Thông báo chưa đọc mới tạo (`is_read = false`) |
| **Các bước thực hiện** | 1. Ghi nhận số lượng thông báo chưa đọc trên badge chuông và trong CSDL.<br/>2. Mở `/customer/thong-bao`.<br/>3. Nhấn nút `Đánh dấu đã đọc` trên thông báo chưa đọc đầu tiên. |
| **Kết quả mong đợi** | - Thông báo chuyển sang trạng thái `Đã đọc`, nút `Đánh dấu đã đọc` của thông báo đó biến mất.<br/>- Số thông báo chưa đọc trên badge giảm đi 1.<br/>- Bản ghi tương ứng trong bảng `notifications` cập nhật `is_read = true`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC06_03: Đánh dấu tất cả thông báo là đã đọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_03` |
| **Tên Test Case** | Đánh dấu tất cả thông báo là đã đọc |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Functional |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và có ít nhất 2 thông báo chưa đọc. |
| **Dữ liệu đầu vào (Test Data)** | 2 thông báo chưa đọc mới tạo |
| **Các bước thực hiện** | 1. Mở `/customer/thong-bao`, kiểm tra nút `Đánh dấu tất cả đã đọc` đang bật.<br/>2. Nhấn nút `Đánh dấu tất cả đã đọc`. |
| **Kết quả mong đợi** | - Không còn thông báo nào ở trạng thái `Chưa đọc`.<br/>- Số badge chưa đọc trên chuông biến mất, nút `Đánh dấu tất cả đã đọc` bị vô hiệu hóa.<br/>- Trong bảng `notifications`, số thông báo chưa đọc của tài khoản bằng `0`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC06_04: Hiển thị trạng thái trống khi người dùng chưa có thông báo nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_04` |
| **Tên Test Case** | Hiển thị trạng thái trống khi người dùng chưa có thông báo nào |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Boundary / UI |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Customer mới đăng ký, chưa có thông báo nào trong bảng `notifications`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer mới tạo |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập tài khoản Customer mới.<br/>2. Nhấn vào biểu tượng chuông Thông báo trên header. |
| **Kết quả mong đợi** | - Biểu tượng chuông không hiển thị số badge chưa đọc.<br/>- Trang `/customer/thong-bao` hiển thị thông báo `Chưa có thông báo.`, chân trang hiển thị `0 thông báo` và nút `Đánh dấu tất cả đã đọc` bị vô hiệu hóa. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC06_05: Phân trang danh sách thông báo bằng nút 'Trước' và 'Sau'

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_05` |
| **Tên Test Case** | Phân trang danh sách thông báo bằng nút 'Trước' và 'Sau' |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Functional / Pagination |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Customer mới tạo có đúng 22 thông báo (vượt quá 20 thông báo/trang). |
| **Dữ liệu đầu vào (Test Data)** | 22 bản ghi thông báo cho tài khoản mới |
| **Các bước thực hiện** | 1. Mở `/customer/thong-bao` (Trang 1), kiểm tra số thông báo hiển thị và trạng thái nút `Trước` / `Sau`.<br/>2. Nhấn nút `Sau` để chuyển sang Trang 2.<br/>3. Nhấn nút `Trước` để quay về Trang 1. |
| **Kết quả mong đợi** | - Trang 1 hiển thị 20 thông báo, tổng `22 thông báo`, nút `Trước` bị vô hiệu hóa, nút `Sau` được bật.<br/>- Trang 2 hiển thị 2 thông báo còn lại, nút `Trước` được bật, nút `Sau` bị vô hiệu hóa.<br/>- Nhấn `Trước` quay lại Trang 1 hiển thị 20 thông báo. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC06_06: Kiểm tra hiển thị biểu tượng Thông báo theo vai trò (Organizer, Admin có; Staff không)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC06_06` |
| **Tên Test Case** | Kiểm tra hiển thị biểu tượng Thông báo theo vai trò (Organizer, Admin có; Staff không) |
| **Use Case liên quan** | UC06 – Xem và quản lý thông báo |
| **Phân loại kiểm thử** | Role / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Các tài khoản seed Organizer, Admin, Staff đang hoạt động. |
| **Dữ liệu đầu vào (Test Data)** | Organizer (`demo20.organizer1@example.test`), Admin (`demo20.admin@example.test`), Staff (`demo20.staff1@example.test`) |
| **Các bước thực hiện** | 1. Đăng nhập Organizer → nhấn chuông Thông báo trên header.<br/>2. Đăng xuất, đăng nhập Admin → nhấn chuông Thông báo trên header.<br/>3. Đăng xuất, đăng nhập Staff → kiểm tra header. |
| **Kết quả mong đợi** | - Organizer thấy chuông và mở được `/organizer/notifications`.<br/>- Admin thấy chuông và mở được `/admin/notifications`.<br/>- Staff không hiển thị biểu tượng chuông Thông báo trên giao diện. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

