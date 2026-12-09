# UC01: Đăng Ký Tài Khoản

## 1. Thông Tin Use Case

- **Mã Use Case:** UC01
- **Tên Use Case:** Đăng ký tài khoản (Register)
- **Tác nhân chính (Actor):** Guest (Khách vãng lai chưa đăng nhập)
- **Mục tiêu (Goal):** Tạo tài khoản mới với vai trò **Khách mua vé (`CUSTOMER`)** hoặc **Ban tổ chức (`ORGANIZER`)**.
- **Mô tả nghiệp vụ:** Từ trang chủ EventHub (`/customer`), khách vãng lai nhấn nút **Đăng ký** trên thanh điều hướng để mở màn hình `/register`. Biểu mẫu gồm 2 lựa chọn loại tài khoản (`Khách mua vé` mặc định được chọn, và `Ban tổ chức`), các trường **Họ và tên \***, **Email \***, **Số điện thoại** *(Không bắt buộc)*, **Mật khẩu \*** *(Tối thiểu 8 ký tự)*, **Xác nhận mật khẩu \***, cùng nút **Đăng ký**. Khi dữ liệu hợp lệ, hệ thống gọi `POST /api/auth/register`, lưu tài khoản vào bảng `users` với trạng thái `ACTIVE`, email đã chuẩn hóa chữ thường và mật khẩu mã hóa BCrypt (`strength = 12`), sau đó chuyển hướng sang `/login` kèm thông báo thành công (không tự động đăng nhập).
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng chưa đăng nhập (`Guest`) và chưa có tài khoản với email định đăng ký.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Tài khoản mới được lưu trong bảng `users` với đúng `role` (`CUSTOMER` hoặc `ORGANIZER`), `status = 'ACTIVE'`, `email` đã chuẩn hóa (`trim` + chữ thường), mật khẩu được băm BCrypt (`$2a$...`).
  - Trình duyệt chuyển sang `/login` kèm thông báo `Đăng ký thành công! Hãy đăng nhập để tiếp tục.`, chưa tự cấp phiên đăng nhập.
  - Người dùng có thể đăng nhập ngay bằng tài khoản vừa tạo và được điều hướng về đúng trang chủ theo vai trò (`/customer` với Customer, `/organizer` với Organizer).

### Dữ liệu thử nghiệm

- **Email chưa tồn tại:** sinh động theo mẫu `auto_<timestamp>_<seq>@eventhub.test` để không trùng giữa các lần chạy.
- **Email đã tồn tại (seed `seeddata.sql`):** `demo20.customer1@example.test` (mật khẩu `EventHub@123`).
- **Tự động dọn dẹp:** Sau mỗi test case, `DatabaseCleaner.rollbackToSnapshot` tự động xóa toàn bộ bản ghi `users` và `refresh_tokens` phát sinh trong test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC01_01** | Đăng ký thành công tài khoản Khách mua vé (Customer) từ trang chủ và xác minh đăng nhập | Functional (Happy Path) | **High** |
| 2 | **TC_UC01_02** | Đăng ký thành công tài khoản Ban tổ chức (Organizer) khi bỏ trống số điện thoại và xác minh đăng nhập | Functional (Happy Path) | **High** |
| 3 | **TC_UC01_03** | Đăng ký thất bại khi nhập sai định dạng Email | Validation (Negative) | **High** |
| 4 | **TC_UC01_04** | Đăng ký thất bại khi mật khẩu ngắn hơn 8 ký tự | Validation / Boundary (Negative) | **High** |
| 5 | **TC_UC01_05** | Đăng ký thất bại khi mật khẩu chỉ chứa khoảng trắng | Validation / Security (Negative) | **Medium** |
| 6 | **TC_UC01_06** | Đăng ký thất bại khi Xác nhận mật khẩu không khớp | Validation (Negative) | **High** |
| 7 | **TC_UC01_07** | Đăng ký thất bại khi Email đã tồn tại trên hệ thống, gồm cả khác hoa/thường | Business Rule (Negative) | **High** |
| 8 | **TC_UC01_08** | Đăng ký thất bại khi để trống các trường bắt buộc | Validation (Negative) | **High** |
| 9 | **TC_UC01_09** | Chuẩn hóa Email, Họ tên và đăng ký thành công với mật khẩu biên 8 ký tự thường | Functional / Boundary | **Medium** |
| 10 | **TC_UC01_10** | Kiểm tra giao diện form, nút ẩn/hiện mật khẩu, liên kết đăng nhập và chặn truy cập `/register` khi đã đăng nhập | UI / Navigation / Security | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC01_01: Đăng ký thành công tài khoản Khách mua vé (Customer) từ trang chủ và xác minh đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_01` |
| **Tên Test Case** | Đăng ký thành công tài khoản Khách mua vé (Customer) từ trang chủ và xác minh đăng nhập |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Người dùng chưa đăng nhập (`Guest`), email sinh mới chưa tồn tại trong bảng `users`. |
| **Dữ liệu đầu vào (Test Data)** | Loại tài khoản: `Khách mua vé` (`CUSTOMER`)<br/>Họ và tên: sinh động (VD: `Nguyễn Minh Bảo`)<br/>Email: `auto_<unique>@eventhub.test`<br/>Số điện thoại: `09xxxxxxxx`<br/>Mật khẩu: `EventHub@123`<br/>Xác nhận mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Truy cập trang chủ EventHub (`/customer`).<br/>2. Nhấn nút `Đăng ký` trên header để mở `/register`.<br/>3. Kiểm tra tùy chọn `Khách mua vé` được chọn; nhập Họ và tên, Email, Số điện thoại, Mật khẩu và Xác nhận mật khẩu hợp lệ.<br/>4. Nhấn nút `Đăng ký`.<br/>5. Kiểm tra màn hình `/login` và dữ liệu lưu trong bảng `users`.<br/>6. Đăng nhập ngay trên `/login` bằng email và mật khẩu vừa đăng ký. |
| **Kết quả mong đợi** | - Bước 2: Chuyển tới `/register`, tiêu đề `Đăng ký tài khoản`.<br/>- Bước 4–5: Chuyển hướng sang `/login` kèm thông báo `[role='status']`: `Đăng ký thành công! Hãy đăng nhập để tiếp tục.`; hệ thống chưa tự đăng nhập.<br/>- CSDL bảng `users` có bản ghi mới với `email` đúng (chữ thường), `full_name` đúng, `phone` đúng, `role = 'CUSTOMER'`, `status = 'ACTIVE'`, cột `password` là chuỗi băm BCrypt (`$2a$...`, khác mật khẩu gốc).<br/>- Bước 6: Đăng nhập thành công, chuyển về `/customer` và hiển thị menu tài khoản đã đăng nhập. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_02: Đăng ký thành công tài khoản Ban tổ chức (Organizer) khi bỏ trống số điện thoại và xác minh đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_02` |
| **Tên Test Case** | Đăng ký thành công tài khoản Ban tổ chức (Organizer) khi bỏ trống số điện thoại và xác minh đăng nhập |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Người dùng chưa đăng nhập, email sinh mới chưa tồn tại trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Loại tài khoản: `Ban tổ chức` (`ORGANIZER`)<br/>Họ và tên: `Công Ty Tổ Chức Sự Kiện Auto`<br/>Email: `auto_<unique>@eventhub.test`<br/>Số điện thoại: *(bỏ trống — Không bắt buộc)*<br/>Mật khẩu: `OrganizerPass123@`<br/>Xác nhận mật khẩu: `OrganizerPass123@` |
| **Các bước thực hiện** | 1. Mở trang `/register`.<br/>2. Chọn loại tài khoản `Ban tổ chức`.<br/>3. Nhập Họ và tên, Email, để trống Số điện thoại, nhập Mật khẩu và Xác nhận mật khẩu hợp lệ.<br/>4. Nhấn nút `Đăng ký`.<br/>5. Kiểm tra màn hình `/login` và bản ghi mới trong bảng `users`.<br/>6. Đăng nhập bằng tài khoản vừa đăng ký. |
| **Kết quả mong đợi** | - Bước 4–5: Chuyển hướng sang `/login`, hiển thị `Đăng ký thành công! Hãy đăng nhập để tiếp tục.`.<br/>- CSDL bảng `users` lưu `role = 'ORGANIZER'`, `status = 'ACTIVE'`, `phone IS NULL`, `password` băm BCrypt (`$2a$...`).<br/>- Bước 6: Đăng nhập thành công và tự động chuyển hướng sang trang quản trị Ban tổ chức (`/organizer`). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_03: Đăng ký thất bại khi nhập sai định dạng Email

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_03` |
| **Tên Test Case** | Đăng ký thất bại khi nhập sai định dạng Email |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đăng ký (`/register`). |
| **Dữ liệu đầu vào (Test Data)** | Các email sai định dạng:<br/>- `email_sai_dinh_dang` (thiếu `@` và domain)<br/>- `phucna@` (thiếu tên miền sau `@`)<br/>- `@eventhub.test` (thiếu phần tên trước `@`)<br/>- `phuc na@eventhub.test` (chứa khoảng trắng giữa email)<br/>Các trường khác (Họ tên, SĐT, Mật khẩu, Xác nhận mật khẩu) nhập hợp lệ. |
| **Các bước thực hiện** | 1. Ghi nhận tổng số tài khoản hiện có trong bảng `users`.<br/>2. Mở `/register`, chọn `Khách mua vé`, nhập Họ tên, SĐT, Mật khẩu và Xác nhận mật khẩu hợp lệ.<br/>3. Lần lượt nhập từng email sai định dạng và nhấn nút `Đăng ký`. |
| **Kết quả mong đợi** | - Với mỗi email không hợp lệ, backend trả HTTP `400 Bad Request` (`VALIDATION_ERROR`).<br/>- Trình duyệt vẫn ở `/register`, hiển thị thông báo lỗi `[role='alert']`: `Thông tin chưa hợp lệ. Vui lòng kiểm tra lại các trường đã nhập.`.<br/>- Không có bản ghi mới nào được tạo trong bảng `users`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_04: Đăng ký thất bại khi mật khẩu ngắn hơn 8 ký tự

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_04` |
| **Tên Test Case** | Đăng ký thất bại khi mật khẩu ngắn hơn 8 ký tự |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Validation / Boundary (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đăng ký (`/register`). |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu biên dưới: `Pass12@` (7 ký tự) và `Abc12@` (6 ký tự)<br/>Xác nhận mật khẩu: trùng với mật khẩu tương ứng<br/>Họ tên, Email, SĐT: hợp lệ |
| **Các bước thực hiện** | 1. Ghi nhận số bản ghi hiện có trong `users`.<br/>2. Mở `/register`, điền Họ tên và Email hợp lệ.<br/>3. Nhập Mật khẩu = `Pass12@` (7 ký tự) và Xác nhận mật khẩu = `Pass12@`, nhấn `Đăng ký`.<br/>4. Kiểm tra lỗi, sau đó thử lại với `Abc12@` (6 ký tự). |
| **Kết quả mong đợi** | - Hệ thống chặn ở phía client, giữ nguyên trang `/register` và không gửi request tạo tài khoản.<br/>- Hiển thị lỗi `#password-error`: `Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.`.<br/>- Ô mật khẩu được đánh dấu `aria-invalid="true"`.<br/>- Không có tài khoản nào được tạo trong CSDL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_05: Đăng ký thất bại khi mật khẩu chỉ chứa khoảng trắng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_05` |
| **Tên Test Case** | Đăng ký thất bại khi mật khẩu chỉ chứa khoảng trắng |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Validation / Security (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình Đăng ký (`/register`). |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu gồm 8 dấu cách `"        "` (đủ 8 ký tự nhưng rỗng sau khi trim)<br/>Xác nhận mật khẩu: `"        "` |
| **Các bước thực hiện** | 1. Mở `/register`, nhập Họ tên và Email hợp lệ.<br/>2. Nhập Mật khẩu & Xác nhận mật khẩu = `"        "` (8 khoảng trắng).<br/>3. Nhấn `Đăng ký` và kiểm tra thông báo lỗi ở `#password-error`. |
| **Kết quả mong đợi** | - Hệ thống chặn ở phía client, giữ nguyên tại `/register`.<br/>- `#password-error` hiển thị `Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.` và ô mật khẩu được đánh dấu `aria-invalid="true"`.<br/>- Không tạo bản ghi mới trong bảng `users`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_06: Đăng ký thất bại khi Xác nhận mật khẩu không khớp

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_06` |
| **Tên Test Case** | Đăng ký thất bại khi Xác nhận mật khẩu không khớp |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đăng ký (`/register`). |
| **Dữ liệu đầu vào (Test Data)** | Họ tên & Email: hợp lệ<br/>Mật khẩu: `EventHub@123`<br/>Xác nhận mật khẩu: `EventHub@456` |
| **Các bước thực hiện** | 1. Mở `/register`, nhập Họ tên và Email hợp lệ.<br/>2. Nhập Mật khẩu = `EventHub@123`.<br/>3. Nhập Xác nhận mật khẩu = `EventHub@456`.<br/>4. Nhấn nút `Đăng ký`. |
| **Kết quả mong đợi** | - Hệ thống chặn submit phía client, giữ nguyên trang `/register`.<br/>- Hiển thị lỗi `#confirmPassword-error`: `Mật khẩu xác nhận chưa khớp.` và đánh dấu `aria-invalid="true"` trên ô `confirmPassword`.<br/>- Không tạo bản ghi mới trong bảng `users`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_07: Đăng ký thất bại khi Email đã tồn tại trên hệ thống, gồm cả khác hoa/thường

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_07` |
| **Tên Test Case** | Đăng ký thất bại khi Email đã tồn tại trên hệ thống, gồm cả khác hoa/thường |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Business Rule (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` đã tồn tại trong bảng `users` (từ `seeddata.sql`). |
| **Dữ liệu đầu vào (Test Data)** | Lần 1: `demo20.customer1@example.test` (trùng khớp hoàn toàn)<br/>Lần 2: `  DEMO20.CUSTOMER1@EXAMPLE.TEST  ` (chữ hoa + khoảng trắng đầu cuối)<br/>Họ tên: `Người Dùng Trùng Email`, Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Ghi nhận số bản ghi trong bảng `users` và xác nhận `demo20.customer1@example.test` đang tồn tại.<br/>2. Mở `/register`, điền đầy đủ thông tin hợp lệ với Email = `demo20.customer1@example.test` rồi nhấn `Đăng ký`.<br/>3. Kiểm tra thông báo lỗi, URL và việc form vẫn giữ nguyên giá trị nhập + nút `Đăng ký` vẫn bật.<br/>4. Đổi Email thành `  DEMO20.CUSTOMER1@EXAMPLE.TEST  ` và nhấn `Đăng ký` lần nữa. |
| **Kết quả mong đợi** | - Cả 2 lần backend đều trả HTTP `409 Conflict`, frontend giữ nguyên trang `/register` và hiển thị `[role='alert']`: `Email này đã được đăng ký. Vui lòng sử dụng email khác hoặc đăng nhập.`.<br/>- Form không bị xóa dữ liệu đã nhập, nút `Đăng ký` vẫn ở trạng thái enabled để người dùng sửa lại.<br/>- Tổng số bản ghi trong bảng `users` không đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_08: Đăng ký thất bại khi để trống các trường bắt buộc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_08` |
| **Tên Test Case** | Đăng ký thất bại khi để trống các trường bắt buộc |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở màn hình Đăng ký (`/register`). |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1: Bỏ trống toàn bộ các ô.<br/>Trường hợp 2: Họ và tên chỉ chứa khoảng trắng `"   "`, các ô còn lại hợp lệ.<br/>Trường hợp 3: Họ và tên + Mật khẩu + Xác nhận mật khẩu hợp lệ, bỏ trống riêng trường Email. |
| **Các bước thực hiện** | 1. Mở `/register`, không nhập gì và nhấn `Đăng ký`.<br/>2. Nhập Họ tên = `"   "`, Email + Mật khẩu + Xác nhận mật khẩu hợp lệ, nhấn `Đăng ký`.<br/>3. Nhập Họ tên hợp lệ, xóa trống Email, nhập Mật khẩu + Xác nhận mật khẩu hợp lệ, nhấn `Đăng ký`. |
| **Kết quả mong đợi** | - Trường hợp 1: Ở lại `/register`; hiển thị đồng thời `#fullName-error` (`Vui lòng nhập họ và tên.`) và `#password-error` (`Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.`).<br/>- Trường hợp 2: Ở lại `/register`; hiển thị `#fullName-error` (`Vui lòng nhập họ và tên.`).<br/>- Trường hợp 3: Backend từ chối Email rỗng (`400 Bad Request`), ở lại `/register`, hiển thị `[role='alert']`: `Thông tin chưa hợp lệ. Vui lòng kiểm tra lại các trường đã nhập.`.<br/>- Không tạo bất kỳ bản ghi mới nào trong bảng `users`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_09: Chuẩn hóa Email, Họ tên và đăng ký thành công với mật khẩu biên 8 ký tự thường

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_09` |
| **Tên Test Case** | Chuẩn hóa Email, Họ tên và đăng ký thành công với mật khẩu biên 8 ký tự thường |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | Functional / Boundary |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Người dùng chưa đăng nhập, email sinh mới chưa tồn tại. |
| **Dữ liệu đầu vào (Test Data)** | Loại tài khoản: `Khách mua vé`<br/>Họ và tên: `"  Nguyễn Văn Biên  "` (có khoảng trắng đầu/cuối)<br/>Email: `"  Auto_Boundary_<unique>@EventHub.Test  "` (chữ hoa + khoảng trắng đầu/cuối)<br/>Mật khẩu & Xác nhận mật khẩu: `"abcd1234"` (đúng giá trị biên 8 ký tự, không chữ hoa/ký tự đặc biệt) |
| **Các bước thực hiện** | 1. Mở `/register`, nhập dữ liệu trên và nhấn `Đăng ký`.<br/>2. Kiểm tra chuyển hướng `/login` và dữ liệu thực tế lưu trong bảng `users`.<br/>3. Đăng nhập lại bằng email viết thường đã chuẩn hóa và mật khẩu `"abcd1234"`. |
| **Kết quả mong đợi** | - Đăng ký thành công, chuyển về `/login` kèm thông báo `Đăng ký thành công! Hãy đăng nhập để tiếp tục.`.<br/>- CSDL lưu `email` ở dạng chữ thường không khoảng trắng (`auto_boundary_<unique>@eventhub.test`), `full_name` đã cắt khoảng trắng (`Nguyễn Văn Biên`), `status = 'ACTIVE'`, `password` băm BCrypt.<br/>- Đăng nhập thành công vào `/customer` với mật khẩu 8 ký tự `"abcd1234"`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC01_10: Kiểm tra giao diện form, nút ẩn/hiện mật khẩu, liên kết đăng nhập và chặn truy cập `/register` khi đã đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC01_10` |
| **Tên Test Case** | Kiểm tra giao diện form, nút ẩn/hiện mật khẩu, liên kết đăng nhập và chặn truy cập `/register` khi đã đăng nhập |
| **Use Case liên quan** | UC01 – Đăng ký tài khoản (Register) |
| **Phân loại kiểm thử** | UI / Navigation / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Hệ thống hoạt động bình thường; tài khoản seed `demo20.customer1@example.test` đang hoạt động. |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu thử nghiệm UI: `Secret1234`<br/>Tài khoản đăng nhập kiểm tra `GuestRoute`: `demo20.customer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Truy cập trang chủ `/customer` (Guest) và nhấn nút `Đăng ký` trên header.<br/>2. Kiểm tra đầy đủ thành phần form: tiêu đề `Đăng ký tài khoản`, 2 lựa chọn vai trò (`Khách mua vé` mặc định được chọn, `Ban tổ chức` chưa chọn), gợi ý `Không bắt buộc` ở SĐT, gợi ý `Tối thiểu 8 ký tự` ở Mật khẩu, nút `Đăng ký`.<br/>3. Nhập mật khẩu và xác nhận mật khẩu; nhấn nút `Hiện mật khẩu` → `Ẩn mật khẩu` và `Hiện xác nhận mật khẩu` → `Ẩn xác nhận mật khẩu`.<br/>4. Nhấn liên kết `Đăng nhập ngay ›` ở cuối form.<br/>5. Đăng nhập bằng tài khoản Customer, sau đó điều hướng trực tiếp tới `/register`. |
| **Kết quả mong đợi** | - Bước 1–2: Mở đúng `/register`, hiển thị đầy đủ thành phần, radio `CUSTOMER` được chọn mặc định.<br/>- Bước 3: Kiểu của cả 2 ô input đổi đúng `password` → `text` → `password` kèm thuộc tính `aria-pressed` tương ứng.<br/>- Bước 4: Điều hướng về `/login`.<br/>- Bước 5: Khi đã đăng nhập, truy cập `/register` bị `GuestRoute` tự động chuyển hướng về `/customer` (không hiển thị form đăng ký). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
