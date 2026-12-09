# UC03: Đăng Xuất

## 1. Thông Tin Use Case

- **Mã Use Case:** UC03
- **Tên Use Case:** Đăng xuất tài khoản (Logout)
- **Tác nhân chính (Actor):** Customer, Organizer, Staff, Admin
- **Mục tiêu (Goal):** Kết thúc phiên làm việc hiện tại một cách an toàn.
- **Mô tả nghiệp vụ:** Người dùng đã đăng nhập mở menu tài khoản trên thanh header (hiển thị các mục: **Thông tin cá nhân**, **Đổi mật khẩu**, **Booking của tôi**, **Vé của tôi**, **Thông báo**, **Đăng xuất**) và chọn **Đăng xuất**. Hệ thống hiển thị hộp thoại **Xác nhận đăng xuất** gồm nút **Xác nhận** và **Hủy**. Khi chọn **Xác nhận**, hệ thống gọi `POST /api/auth/logout` để thu hồi phiên đăng nhập, xóa cookie và đưa người dùng về trang `/login` (trên trang chủ `/customer`, menu tài khoản được thay bằng nút **Đăng nhập** và **Đăng ký**). Nếu chọn **Hủy**, hộp thoại đóng lại và giữ nguyên phiên làm việc.
- **Tiền điều kiện (Pre-conditions):** Người dùng đã đăng nhập vào hệ thống.
- **Hậu điều kiện (Post-conditions):** Phiên làm việc bị hủy (`refresh_tokens.revoked = true`), cookie xác thực bị xóa, người dùng quay về trạng thái khách và không thể truy cập lại các trang yêu cầu đăng nhập.

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

- **Customer:** `demo20.customer1@example.test` / `EventHub@123`
- **Admin:** `demo20.admin@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC03_01** | Đăng xuất thành công khi xác nhận trong hộp thoại | Functional (Happy Path) | **High** |
| 2 | **TC_UC03_02** | Hủy bỏ đăng xuất khi chọn 'Hủy' trong hộp thoại xác nhận | Functional (Alternative Flow) | **Medium** |
| 3 | **TC_UC03_03** | Không thể truy cập lại trang riêng tư sau khi đăng xuất | Security | **High** |
| 4 | **TC_UC03_04** | Đăng xuất vẫn hoàn tất khi phiên làm việc đã hết hạn | Resilience / Session | **Medium** |
| 5 | **TC_UC03_05** | Đăng xuất thành công trên cổng Quản trị (Admin) | Functional (Happy Path) | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC03_01: Đăng xuất thành công khi xác nhận trong hộp thoại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC03_01` |
| **Tên Test Case** | Đăng xuất thành công khi xác nhận trong hộp thoại |
| **Use Case liên quan** | UC03 – Đăng xuất tài khoản (Logout) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`) và đang ở `/customer`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.customer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Nhấn vào menu Tài khoản trên header.<br/>2. Kiểm tra menu hiển thị các mục: `Thông tin cá nhân`, `Đổi mật khẩu`, `Booking của tôi`, `Vé của tôi`, `Thông báo` và nút `Đăng xuất`.<br/>3. Nhấn nút `Đăng xuất`, kiểm tra hộp thoại `Xác nhận đăng xuất`, sau đó nhấn `Xác nhận`.<br/>4. Kiểm tra chuyển hướng `/login`, phiên bị thu hồi trong CSDL và quay lại `/customer`. |
| **Kết quả mong đợi** | - Hộp thoại `Xác nhận đăng xuất` hiển thị đúng nội dung và 2 nút `Hủy`, `Xác nhận`.<br/>- Sau khi chọn `Xác nhận`: chuyển về `/login`, phiên trong bảng `refresh_tokens` bị thu hồi (`revoked = true`).<br/>- Khi mở lại `/customer`, nút Tài khoản được thay bằng 2 nút `Đăng nhập` và `Đăng ký`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC03_02: Hủy bỏ đăng xuất khi chọn 'Hủy' trong hộp thoại xác nhận

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC03_02` |
| **Tên Test Case** | Hủy bỏ đăng xuất khi chọn 'Hủy' trong hộp thoại xác nhận |
| **Use Case liên quan** | UC03 – Đăng xuất tài khoản (Logout) |
| **Phân loại kiểm thử** | Functional (Alternative Flow) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.customer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Mở menu Tài khoản trên header và chọn `Đăng xuất`.<br/>2. Tại hộp thoại `Xác nhận đăng xuất`, nhấn nút `Hủy`. |
| **Kết quả mong đợi** | - Hộp thoại đóng lại.<br/>- Người dùng vẫn ở `/customer`, menu Tài khoản vẫn hiển thị và phiên trong `refresh_tokens` không bị thu hồi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC03_03: Không thể truy cập lại trang riêng tư sau khi đăng xuất

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC03_03` |
| **Tên Test Case** | Không thể truy cập lại trang riêng tư sau khi đăng xuất |
| **Use Case liên quan** | UC03 – Đăng xuất tài khoản (Logout) |
| **Phân loại kiểm thử** | Security |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer và đang ở trang `/customer/ve-cua-toi`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.customer1@example.test` / `EventHub@123`<br/>Trang riêng tư: `/customer/ve-cua-toi`, `/customer/booking-cua-toi` |
| **Các bước thực hiện** | 1. Từ `/customer/ve-cua-toi`, thực hiện `Đăng xuất` → `Xác nhận`.<br/>2. Nhấn nút `Back` trên trình duyệt.<br/>3. Thử mở trực tiếp `/customer/booking-cua-toi`. |
| **Kết quả mong đợi** | - Cả hai lần hệ thống đều không cho xem dữ liệu riêng tư và tự động chuyển hướng về `/login`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC03_04: Đăng xuất vẫn hoàn tất khi phiên làm việc đã hết hạn

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC03_04` |
| **Tên Test Case** | Đăng xuất vẫn hoàn tất khi phiên làm việc đã hết hạn |
| **Use Case liên quan** | UC03 – Đăng xuất tài khoản (Logout) |
| **Phân loại kiểm thử** | Resilience / Session |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Customer (`demo20.customer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Thu hồi phiên trong `refresh_tokens` để mô phỏng phiên đã hết hạn |
| **Các bước thực hiện** | 1. Đăng nhập Customer và mở `/customer`.<br/>2. Mô phỏng phiên đã hết hạn phía máy chủ (`refresh_tokens.revoked = true`).<br/>3. Nhấn menu Tài khoản → `Đăng xuất` → `Xác nhận`.<br/>4. Mở lại `/customer`. |
| **Kết quả mong đợi** | - Hệ thống vẫn hoàn tất đăng xuất không lỗi và chuyển về `/login`.<br/>- Khi mở `/customer`, giao diện hiển thị trạng thái khách (`Đăng nhập` / `Đăng ký`). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC03_05: Đăng xuất thành công trên cổng Quản trị (Admin)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC03_05` |
| **Tên Test Case** | Đăng xuất thành công trên cổng Quản trị (Admin) |
| **Use Case liên quan** | UC03 – Đăng xuất tài khoản (Logout) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Admin (`demo20.admin@example.test`) và đang ở `/admin/events/pending`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.admin@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập Admin vào `/admin/events/pending`.<br/>2. Nhấn nút `Đăng xuất` ở cuối thanh sidebar quản trị.<br/>3. Thử truy cập lại `/admin/events/pending`. |
| **Kết quả mong đợi** | - Điều hướng về `/login`, phiên của Admin trong `refresh_tokens` bị thu hồi.<br/>- Truy cập lại `/admin/events/pending` bị chặn và chuyển về `/login`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
