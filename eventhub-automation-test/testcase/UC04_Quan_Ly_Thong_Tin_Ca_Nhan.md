# UC04: Quản Lý Thông Tin Cá Nhân

## 1. Thông Tin Use Case

- **Mã Use Case:** UC04
- **Tên Use Case:** Cập nhật hồ sơ cá nhân (Profile Management)
- **Tác nhân chính (Actor):** Customer, Organizer, Staff, Admin
- **Mục tiêu (Goal):** Xem và cập nhật thông tin cá nhân, ảnh đại diện của tài khoản đang đăng nhập.
- **Mô tả nghiệp vụ:** Từ trang chủ (`/customer`), người dùng mở menu Tài khoản và chọn **Thông tin cá nhân** để mở trang `/customer/profile`. Màn hình hiển thị ảnh đại diện, Họ và tên, Email, Số điện thoại, Ngày sinh, Giới tính, Vai trò tài khoản cùng nút **Chỉnh sửa thông tin cá nhân**. Khi chọn chỉnh sửa, biểu mẫu hiển thị các ô nhập **Họ và tên \***, **Email \***, **Số điện thoại \***, **Ngày sinh**, khu vực đổi ảnh đại diện (JPG/PNG, tối đa 5MB), ô **Vai trò** ở chế độ chỉ đọc (`disabled`), cùng nút **Hủy** và **Xác nhận**. Khi dữ liệu hợp lệ và nhấn **Xác nhận**, hệ thống gọi `PUT /api/users/me`, lưu thay đổi vào bảng `users`, hiển thị thông báo thành công và quay về giao diện xem thông tin cá nhân.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập vào hệ thống (`ACTIVE`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Thông tin hồ sơ cá nhân trong bảng `users` được cập nhật mới và hiển thị chính xác ở giao diện xem thông tin cá nhân.

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

- **Tài khoản chính:** `demo20.customer1@example.test` / `EventHub@123` (Họ tên: `Nguyễn Gia Bảo`, SĐT: `0908000009`, Vai trò: `CUSTOMER`).
- **Tài khoản khác (kiểm tra trùng Email):** `demo20.customer2@example.test`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC04_01** | Xem thông tin cá nhân từ menu Tài khoản và đối chiếu dữ liệu CSDL | Functional (Happy Path) | **High** |
| 2 | **TC_UC04_02** | Cập nhật thành công Họ tên, Số điện thoại và Ngày sinh với dữ liệu hợp lệ | Functional (Happy Path) | **High** |
| 3 | **TC_UC04_03** | Cập nhật thất bại khi để trống Họ và tên | Validation (Negative) | **High** |
| 4 | **TC_UC04_04** | Cập nhật thất bại khi Email sai định dạng hoặc đã được tài khoản khác sử dụng | Validation / Business Rule | **High** |
| 5 | **TC_UC04_05** | Cập nhật thất bại khi Số điện thoại sai định dạng hoặc không đủ 10 chữ số | Validation (Negative) | **High** |
| 6 | **TC_UC04_06** | Cập nhật thất bại khi Ngày sinh không trước ngày hiện tại | Validation / Logic | **Medium** |
| 7 | **TC_UC04_07** | Hủy chỉnh sửa giữ nguyên thông tin gốc và kiểm tra trường Vai trò chỉ đọc | UI / Security | **Medium** |
| 8 | **TC_UC04_08** | Tải ảnh đại diện thất bại khi chọn tệp không phải định dạng ảnh JPG/PNG | Validation / Security | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC04_01: Xem thông tin cá nhân từ menu Tài khoản và đối chiếu dữ liệu CSDL

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_01` |
| **Tên Test Case** | Xem thông tin cá nhân từ menu Tài khoản và đối chiếu dữ liệu CSDL |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Thông tin thực tế của `demo20.customer1@example.test` trong bảng `users` |
| **Các bước thực hiện** | 1. Tại trang chủ `/customer`, nhấn vào menu Tài khoản trên header.<br/>2. Chọn mục `Thông tin cá nhân`.<br/>3. Quan sát các trường thông tin hiển thị và đối chiếu với CSDL. |
| **Kết quả mong đợi** | - Mở đúng đường dẫn `/customer/profile` với tiêu đề `Thông tin cá nhân`.<br/>- Hiển thị chính xác Họ và tên, Email, Số điện thoại, Vai trò (`Khách mua vé / Customer`) khớp với bảng `users` và có nút `Chỉnh sửa thông tin cá nhân`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_02: Cập nhật thành công Họ tên, Số điện thoại và Ngày sinh với dữ liệu hợp lệ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_02` |
| **Tên Test Case** | Cập nhật thành công Họ tên, Số điện thoại và Ngày sinh với dữ liệu hợp lệ |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và đang ở màn hình `/customer/profile`. |
| **Dữ liệu đầu vào (Test Data)** | Họ và tên mới: `Nguyễn Gia Bảo Updated`<br/>Số điện thoại mới: `0912345678`<br/>Ngày sinh mới: `1999-05-15` (hiển thị `15/05/1999`) |
| **Các bước thực hiện** | 1. Nhấn nút `Chỉnh sửa thông tin cá nhân`.<br/>2. Cập nhật Họ và tên, Số điện thoại, Ngày sinh theo dữ liệu thử nghiệm.<br/>3. Nhấn nút `Xác nhận`.<br/>4. Kiểm tra thông báo, màn hình xem thông tin cá nhân và bản ghi trong bảng `users`. |
| **Kết quả mong đợi** | - Hiển thị thông báo `Cập nhật thông tin thành công!`.<br/>- Tự động quay về giao diện xem thông tin cá nhân hiển thị Họ tên, Số điện thoại, Ngày sinh (`15/05/1999`) mới.<br/>- Bảng `users` lưu đúng `full_name`, `phone`, `date_of_birth` mới. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_03: Cập nhật thất bại khi để trống Họ và tên

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_03` |
| **Tên Test Case** | Cập nhật thất bại khi để trống Họ và tên |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở chế độ chỉnh sửa thông tin cá nhân (`/customer/profile?mode=EDIT`). |
| **Dữ liệu đầu vào (Test Data)** | Họ và tên: `""` (rỗng) và `"   "` (chỉ khoảng trắng) |
| **Các bước thực hiện** | 1. Xóa trắng ô `Họ và tên` và nhấn `Xác nhận`.<br/>2. Nhập `"   "` vào ô `Họ và tên` và nhấn `Xác nhận`. |
| **Kết quả mong đợi** | - Hệ thống chặn lưu, giữ nguyên ở form chỉnh sửa.<br/>- Hiển thị lỗi dưới ô Họ và tên: `Họ và tên không được để trống.`.<br/>- Dữ liệu `full_name` trong bảng `users` không bị thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_04: Cập nhật thất bại khi Email sai định dạng hoặc đã được tài khoản khác sử dụng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_04` |
| **Tên Test Case** | Cập nhật thất bại khi Email sai định dạng hoặc đã được tài khoản khác sử dụng |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Validation / Business Rule |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở form chỉnh sửa thông tin cá nhân; tài khoản `demo20.customer2@example.test` đã tồn tại trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1 (sai định dạng): `email_sai_dinh_dang`<br/>Trường hợp 2 (trùng tài khoản khác): `demo20.customer2@example.test` |
| **Các bước thực hiện** | 1. Nhập Email = `email_sai_dinh_dang` và nhấn `Xác nhận`.<br/>2. Thay Email = `demo20.customer2@example.test` và nhấn `Xác nhận`. |
| **Kết quả mong đợi** | - Trường hợp 1: Client chặn lưu, hiển thị lỗi `Email không đúng định dạng (ví dụ: example@domain.com).`.<br/>- Trường hợp 2: Backend trả `409 Conflict`, hiển thị thông báo `Email đã được sử dụng bởi tài khoản khác`.<br/>- Cả hai trường hợp đều giữ nguyên ở form chỉnh sửa và email trong CSDL không thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_05: Cập nhật thất bại khi Số điện thoại sai định dạng hoặc không đủ 10 chữ số

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_05` |
| **Tên Test Case** | Cập nhật thất bại khi Số điện thoại sai định dạng hoặc không đủ 10 chữ số |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở form chỉnh sửa thông tin cá nhân. |
| **Dữ liệu đầu vào (Test Data)** | Các số điện thoại không hợp lệ: `0378abc` (chứa chữ), `090812345` (9 chữ số), `090812345678` (12 chữ số) |
| **Các bước thực hiện** | 1. Lần lượt nhập từng giá trị SĐT không hợp lệ vào ô `Số điện thoại`.<br/>2. Nhấn nút `Xác nhận`. |
| **Kết quả mong đợi** | - Hệ thống chặn lưu, hiển thị lỗi dưới ô SĐT: `Số điện thoại không đúng định dạng (gồm 10 chữ số, ví dụ: 0908123456).`.<br/>- Dữ liệu `phone` trong bảng `users` không bị thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_06: Cập nhật thất bại khi Ngày sinh không trước ngày hiện tại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_06` |
| **Tên Test Case** | Cập nhật thất bại khi Ngày sinh không trước ngày hiện tại |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Validation / Logic |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở form chỉnh sửa thông tin cá nhân. |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1: Ngày sinh trong tương lai `2030-01-01`<br/>Trường hợp 2: Ngày sinh bằng đúng ngày hiện tại (hôm nay) |
| **Các bước thực hiện** | 1. Nhập Ngày sinh = `2030-01-01` và nhấn `Xác nhận`.<br/>2. Nhập Ngày sinh = ngày hôm nay và nhấn `Xác nhận`. |
| **Kết quả mong đợi** | - Trường hợp 1: Client chặn lưu, hiển thị lỗi `Ngày sinh phải trước ngày hiện tại.`.<br/>- Trường hợp 2: Backend từ chối (`400 Bad Request`), hiển thị lỗi `Ngày sinh phải trước ngày hiện tại` và giữ nguyên form chỉnh sửa.<br/>- Dữ liệu `date_of_birth` trong bảng `users` không thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_07: Hủy chỉnh sửa giữ nguyên thông tin gốc và kiểm tra trường Vai trò chỉ đọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_07` |
| **Tên Test Case** | Hủy chỉnh sửa giữ nguyên thông tin gốc và kiểm tra trường Vai trò chỉ đọc |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | UI / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở form chỉnh sửa thông tin cá nhân. |
| **Dữ liệu đầu vào (Test Data)** | Thay đổi tạm Họ tên thành `Tên Tạm Không Lưu`, SĐT thành `0999888777` |
| **Các bước thực hiện** | 1. Kiểm tra ô `Vai trò` (`#userRole`) ở chế độ chỉ đọc (`disabled`).<br/>2. Sửa tạm Họ và tên và Số điện thoại.<br/>3. Nhấn nút `Hủy`. |
| **Kết quả mong đợi** | - Ô `Vai trò` bị vô hiệu hóa (`disabled`), không cho người dùng sửa đổi.<br/>- Sau khi nhấn `Hủy`, quay về giao diện xem thông tin cá nhân; Họ tên và Số điện thoại vẫn giữ nguyên dữ liệu gốc ban đầu cả trên UI và CSDL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC04_08: Tải ảnh đại diện thất bại khi chọn tệp không phải định dạng ảnh JPG/PNG

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC04_08` |
| **Tên Test Case** | Tải ảnh đại diện thất bại khi chọn tệp không phải định dạng ảnh JPG/PNG |
| **Use Case liên quan** | UC04 – Cập nhật hồ sơ cá nhân |
| **Phân loại kiểm thử** | Validation / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở form chỉnh sửa thông tin cá nhân. |
| **Dữ liệu đầu vào (Test Data)** | Tệp văn bản không phải ảnh (VD: `invalid_avatar.txt`) |
| **Các bước thực hiện** | 1. Mở form chỉnh sửa thông tin cá nhân.<br/>2. Chọn tệp `invalid_avatar.txt` cho ô tải ảnh đại diện (`input[type='file']`). |
| **Kết quả mong đợi** | - Hệ thống từ chối tệp ngay ở phía client và hiển thị thông báo lỗi: `Định dạng ảnh không hợp lệ. Vui lòng chọn tệp định dạng JPG hoặc PNG.`.<br/>- `avatar_url` của tài khoản trong bảng `users` không bị thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
