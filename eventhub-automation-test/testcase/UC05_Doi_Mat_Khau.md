# UC05: Đổi Mật Khẩu

## 1. Thông Tin Use Case

- **Mã Use Case:** UC05
- **Tên Use Case:** Đổi mật khẩu (Change Password)
- **Tác nhân chính (Actor):** Customer, Organizer, Staff, Admin
- **Mục tiêu (Goal):** Thay đổi mật khẩu đăng nhập của tài khoản đang sử dụng.
- **Mô tả nghiệp vụ:** Từ trang chủ (`/customer`), người dùng mở menu Tài khoản và chọn **Đổi mật khẩu** để mở biểu mẫu `/customer/profile?mode=CHANGE_PASSWORD` gồm 3 ô nhập: **Mật khẩu hiện tại \***, **Mật khẩu mới \***, **Xác nhận mật khẩu mới \*** và nút xác nhận đổi mật khẩu. Hệ thống xác thực mật khẩu hiện tại, kiểm tra quy tắc độ mạnh mật khẩu mới (8–72 ký tự, gồm chữ hoa, chữ thường, chữ số và ký tự đặc biệt), kiểm tra không trùng mật khẩu hiện tại và không trùng mật khẩu đã sử dụng trong 45 ngày gần nhất (`last_change_passwords`), sau đó băm BCrypt và lưu mật khẩu mới vào bảng `users`.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập thành công vào hệ thống với tài khoản đang hoạt động (`ACTIVE`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Mật khẩu mới được mã hóa BCrypt và lưu vào bảng `users`; mật khẩu cũ được ghi vào `last_change_passwords` và không còn hiệu lực đăng nhập.

### Dữ liệu thử nghiệm

- **Tài khoản seed:** `demo20.customer1@example.test` / `EventHub@123`.
- **Tài khoản tạo động (kiểm thử lịch sử 45 ngày):** `auto_<timestamp>_<seq>@eventhub.test` (được `DatabaseCleaner` tự động dọn sau mỗi test).

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC05_01** | Đổi mật khẩu thành công với dữ liệu hợp lệ | Functional (Happy Path) | **High** |
| 2 | **TC_UC05_02** | Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại | Security / Validation | **High** |
| 3 | **TC_UC05_03** | Đổi mật khẩu thất bại khi để trống các trường bắt buộc | Validation (Negative) | **Medium** |
| 4 | **TC_UC05_04** | Đổi mật khẩu thất bại khi xác nhận mật khẩu mới không khớp | Validation (Negative) | **High** |
| 5 | **TC_UC05_05** | Đổi mật khẩu thất bại khi mật khẩu mới dưới 8 ký tự hoặc không đủ độ mạnh | Security / Validation | **High** |
| 6 | **TC_UC05_06** | Đổi mật khẩu thất bại khi mật khẩu mới trùng mật khẩu hiện tại | Business Rule (Negative) | **High** |
| 7 | **TC_UC05_07** | Đổi mật khẩu thất bại khi trùng mật khẩu đã sử dụng trong 45 ngày gần nhất | Business Rule / Security | **High** |
| 8 | **TC_UC05_08** | Cho phép đổi lại mật khẩu đã sử dụng cách đây hơn 45 ngày | Business Rule / Security | **Medium** |
| 9 | **TC_UC05_09** | Đăng nhập thành công bằng mật khẩu mới sau khi đổi | Integration (Positive) | **High** |
| 10 | **TC_UC05_10** | Đăng nhập thất bại bằng mật khẩu cũ sau khi đổi | Security / Integration | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC05_01: Đổi mật khẩu thành công với dữ liệu hợp lệ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_01` |
| **Tên Test Case** | Đổi mật khẩu thành công với dữ liệu hợp lệ |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`), mật khẩu hiện tại là `EventHub@123`. |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu hiện tại: `EventHub@123`<br/>Mật khẩu mới: `NewPass@2026!`<br/>Xác nhận mật khẩu mới: `NewPass@2026!` |
| **Các bước thực hiện** | 1. Từ trang chủ `/customer`, mở menu Tài khoản và chọn `Đổi mật khẩu`.<br/>2. Nhập Mật khẩu hiện tại, Mật khẩu mới và Xác nhận mật khẩu mới hợp lệ.<br/>3. Nhấn nút xác nhận đổi mật khẩu.<br/>4. Kiểm tra thông báo thành công và hash mật khẩu mới trong bảng `users`. |
| **Kết quả mong đợi** | - Hiển thị thông báo `Đổi mật khẩu thành công!` và quay về giao diện xem hồ sơ.<br/>- Cột `password` trong bảng `users` được cập nhật sang chuỗi băm BCrypt mới (khác hash cũ). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_02: Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_02` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Security / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`) và mở màn hình Đổi mật khẩu. |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu hiện tại: `WrongPassword@999`<br/>Mật khẩu mới: `NewPass@2026!`<br/>Xác nhận mật khẩu mới: `NewPass@2026!` |
| **Các bước thực hiện** | 1. Mở màn hình Đổi mật khẩu.<br/>2. Nhập sai mật khẩu hiện tại, nhập mật khẩu mới và xác nhận hợp lệ.<br/>3. Nhấn nút xác nhận đổi mật khẩu. |
| **Kết quả mong đợi** | - Hệ thống từ chối và hiển thị thông báo lỗi `Mật khẩu hiện tại không chính xác`.<br/>- Mật khẩu trong bảng `users` không bị thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_03: Đổi mật khẩu thất bại khi để trống các trường bắt buộc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_03` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi để trống các trường bắt buộc |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình Đổi mật khẩu. |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1: Để trống toàn bộ 3 ô.<br/>Trường hợp 2: Nhập Mật khẩu hiện tại, để trống Mật khẩu mới và Xác nhận.<br/>Trường hợp 3: Nhập Mật khẩu hiện tại và Mật khẩu mới, để trống Xác nhận mật khẩu. |
| **Các bước thực hiện** | 1. Bấm xác nhận khi để trống cả 3 ô.<br/>2. Nhập Mật khẩu hiện tại rồi bấm xác nhận.<br/>3. Nhập thêm Mật khẩu mới nhưng để trống Xác nhận mật khẩu rồi bấm xác nhận. |
| **Kết quả mong đợi** | - Hệ thống chặn gửi form và hiển thị lỗi tương ứng: `Mật khẩu hiện tại không được để trống.`, `Mật khẩu mới không được để trống.`, `Vui lòng nhập lại mật khẩu mới để xác nhận.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_04: Đổi mật khẩu thất bại khi xác nhận mật khẩu mới không khớp

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_04` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi xác nhận mật khẩu mới không khớp |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đổi mật khẩu. |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu hiện tại: `EventHub@123`<br/>Mật khẩu mới: `NewPass@2026!`<br/>Xác nhận mật khẩu mới: `DifferentPass@2026!` |
| **Các bước thực hiện** | 1. Nhập Mật khẩu hiện tại đúng.<br/>2. Nhập Mật khẩu mới và Xác nhận mật khẩu khác nhau.<br/>3. Nhấn nút xác nhận đổi mật khẩu. |
| **Kết quả mong đợi** | - Hệ thống chặn gửi form và hiển thị lỗi `Mật khẩu xác nhận không trùng khớp.`.<br/>- Mật khẩu trong bảng `users` không thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_05: Đổi mật khẩu thất bại khi mật khẩu mới dưới 8 ký tự hoặc không đủ độ mạnh

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_05` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi mật khẩu mới dưới 8 ký tự hoặc không đủ độ mạnh |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Security / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đổi mật khẩu. |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1 (ngắn hơn 8 ký tự): `Pass1@` (6 ký tự)<br/>Trường hợp 2 (không đủ độ mạnh): `weakpass` (chỉ có chữ thường) |
| **Các bước thực hiện** | 1. Nhập Mật khẩu hiện tại đúng.<br/>2. Nhập Mật khẩu mới & Xác nhận = `Pass1@`, nhấn xác nhận.<br/>3. Thay Mật khẩu mới & Xác nhận = `weakpass`, nhấn xác nhận. |
| **Kết quả mong đợi** | - Trường hợp 1: Hiển thị lỗi `Mật khẩu mới phải từ 8 đến 72 ký tự.`.<br/>- Trường hợp 2: Hiển thị lỗi `Mật khẩu mới phải bao gồm chữ hoa, chữ thường, số và ký tự đặc biệt.`.<br/>- Mật khẩu trong bảng `users` không thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_06: Đổi mật khẩu thất bại khi mật khẩu mới trùng mật khẩu hiện tại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_06` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi mật khẩu mới trùng mật khẩu hiện tại |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Business Rule (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đổi mật khẩu. Mật khẩu hiện tại là `EventHub@123`. |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu hiện tại, Mật khẩu mới và Xác nhận đều là `EventHub@123` |
| **Các bước thực hiện** | 1. Nhập cả 3 ô cùng giá trị `EventHub@123`.<br/>2. Nhấn nút xác nhận đổi mật khẩu. |
| **Kết quả mong đợi** | - Hệ thống từ chối và hiển thị thông báo lỗi `Mật khẩu mới không được trùng với mật khẩu hiện tại`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_07: Đổi mật khẩu thất bại khi trùng mật khẩu đã sử dụng trong 45 ngày gần nhất

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_07` |
| **Tên Test Case** | Đổi mật khẩu thất bại khi trùng mật khẩu đã sử dụng trong 45 ngày gần nhất |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Business Rule / Security |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản có sẵn `demo20.customer1@example.test` với mật khẩu hiện tại là `EventHub@123`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.customer1@example.test`<br/>Mật khẩu ban đầu: `EventHub@123`<br/>Mật khẩu đổi lần 1: `ChangedPass@2026!`<br/>Mật khẩu đổi lần 2: `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập bằng tài khoản `demo20.customer1@example.test` / `EventHub@123`.<br/>2. Mở màn hình Đổi mật khẩu và đổi lần 1 từ `EventHub@123` sang `ChangedPass@2026!`.<br/>3. Mở lại màn hình Đổi mật khẩu và đổi lần 2 liên tiếp từ `ChangedPass@2026!` quay về lại `EventHub@123`. |
| **Kết quả mong đợi** | - Lần 1 đổi mật khẩu thành công.<br/>- Lần 2 bị từ chối với thông báo lỗi không cho phép dùng lại mật khẩu đã sử dụng trong 45 ngày gần nhất. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_08: Cho phép đổi lại mật khẩu đã sử dụng cách đây hơn 45 ngày

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_08` |
| **Tên Test Case** | Cho phép đổi lại mật khẩu đã sử dụng cách đây hơn 45 ngày |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Business Rule / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản mới có mật khẩu hiện tại `CurrentPass@2026!` và có bản ghi lịch sử mật khẩu `EventHub@123` trong bảng `last_change_passwords` với `changed_at` lùi 60 ngày (`> 45` ngày). |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu hiện tại: `CurrentPass@2026!`<br/>Mật khẩu mới & Xác nhận: `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng ký tài khoản mới với mật khẩu `CurrentPass@2026!`.<br/>2. Chèn bản ghi lịch sử `EventHub@123` cách đây 60 ngày vào `last_change_passwords`.<br/>3. Đăng nhập và đổi mật khẩu từ `CurrentPass@2026!` sang `EventHub@123`. |
| **Kết quả mong đợi** | - Hệ thống cho phép đổi mật khẩu thành công do lịch sử sử dụng đã quá 45 ngày và hiển thị thông báo thành công. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_09: Đăng nhập thành công bằng mật khẩu mới sau khi đổi

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_09` |
| **Tên Test Case** | Đăng nhập thành công bằng mật khẩu mới sau khi đổi |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Integration (Positive) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` vừa đổi mật khẩu thành công sang `NewPass@2026!`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.customer1@example.test`<br/>Mật khẩu mới: `NewPass@2026!` |
| **Các bước thực hiện** | 1. Đăng nhập Customer và đổi mật khẩu sang `NewPass@2026!`.<br/>2. Đăng xuất khỏi hệ thống.<br/>3. Đăng nhập lại bằng `NewPass@2026!`. |
| **Kết quả mong đợi** | - Đăng nhập thành công vào `/customer` và hiển thị menu tài khoản đã đăng nhập. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC05_10: Đăng nhập thất bại bằng mật khẩu cũ sau khi đổi

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC05_10` |
| **Tên Test Case** | Đăng nhập thất bại bằng mật khẩu cũ sau khi đổi |
| **Use Case liên quan** | UC05 – Đổi mật khẩu (Change Password) |
| **Phân loại kiểm thử** | Security / Integration |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` đã đổi mật khẩu từ `EventHub@123` sang `NewPass@2026!`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.customer1@example.test`<br/>Mật khẩu cũ: `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập Customer và đổi mật khẩu sang `NewPass@2026!`.<br/>2. Đăng xuất khỏi hệ thống.<br/>3. Thử đăng nhập lại bằng mật khẩu cũ `EventHub@123`. |
| **Kết quả mong đợi** | - Hệ thống từ chối đăng nhập (`401 Unauthorized`), giữ nguyên tại `/login` và hiển thị thông báo lỗi `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
