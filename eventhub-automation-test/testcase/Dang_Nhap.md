# Đăng Nhập

## 1. Thông Tin Chung

- **Chức năng:** Đăng nhập vào hệ thống EventHub
- **Người dùng:** Khách chưa đăng nhập (Khách hàng, Ban tổ chức, Nhân viên, Quản trị viên)
- **Mô tả:** Người dùng mở trang đăng nhập, nhập email và mật khẩu để vào hệ thống. Đăng nhập thành công sẽ tự chuyển về đúng trang làm việc theo vai trò của tài khoản.
- **Tài khoản mẫu dùng để test:**
  - Khách hàng: `demo20.customer1@example.test` / `EventHub@123`
  - Ban tổ chức: `demo20.organizer1@example.test` / `EventHub@123`
  - Nhân viên: `demo20.staff1@example.test` / `EventHub@123`
  - Quản trị viên: `demo20.admin@example.test` / `EventHub@123`
  - Tài khoản bị khóa: `demo20.customer12@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Đăng nhập thành công bằng tài khoản Khách hàng | Chức năng chính | Cao |
| 2 | Đăng nhập thành công bằng tài khoản Ban tổ chức | Chức năng chính | Cao |
| 3 | Đăng nhập thành công bằng tài khoản Quản trị viên | Chức năng chính | Cao |
| 4 | Đăng nhập thành công bằng tài khoản Nhân viên | Chức năng chính | Cao |
| 5 | Đăng nhập thất bại khi nhập sai mật khẩu | Báo lỗi | Cao |
| 6 | Đăng nhập thất bại với tài khoản đang bị khóa | Báo lỗi | Cao |
| 7 | Đăng nhập thất bại khi bỏ trống email hoặc mật khẩu | Kiểm tra dữ liệu | Trung bình |
| 8 | Đăng nhập thất bại khi email chưa tồn tại trong hệ thống | Báo lỗi | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Đăng nhập thành công bằng tài khoản Khách hàng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thành công bằng tài khoản Khách hàng |
| **Điều kiện trước** | Người dùng chưa đăng nhập; tài khoản Khách hàng đang hoạt động. |
| **Dữ liệu đầu vào** | Email: `demo20.customer1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang chủ và bấm nút **Đăng nhập**.<br/>2. Nhập email và mật khẩu Khách hàng.<br/>3. Bấm nút **Đăng nhập**.<br/>4. Tải lại trang (F5). |
| **Kết quả mong đợi** | - Chuyển về trang chủ Khách hàng, hiển thị ảnh đại diện và menu tài khoản.<br/>- Tải lại trang vẫn giữ trạng thái đã đăng nhập. |

### 2. Đăng nhập thành công bằng tài khoản Ban tổ chức

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thành công bằng tài khoản Ban tổ chức |
| **Điều kiện trước** | Người dùng chưa đăng nhập; tài khoản Ban tổ chức đang hoạt động. |
| **Dữ liệu đầu vào** | Email: `demo20.organizer1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập email và mật khẩu Ban tổ chức.<br/>3. Bấm nút **Đăng nhập**.<br/>4. Tải lại trang (F5). |
| **Kết quả mong đợi** | - Đăng nhập thành công và chuyển thẳng sang trang quản lý của Ban tổ chức.<br/>- Tải lại trang vẫn giữ trạng thái đã đăng nhập. |

### 3. Đăng nhập thành công bằng tài khoản Quản trị viên

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thành công bằng tài khoản Quản trị viên |
| **Điều kiện trước** | Người dùng chưa đăng nhập; tài khoản Quản trị viên đang hoạt động. |
| **Dữ liệu đầu vào** | Email: `demo20.admin@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập email và mật khẩu Quản trị viên.<br/>3. Bấm nút **Đăng nhập**.<br/>4. Tải lại trang (F5). |
| **Kết quả mong đợi** | - Đăng nhập thành công và chuyển thẳng sang trang quản trị Admin.<br/>- Tải lại trang vẫn giữ trạng thái đã đăng nhập. |

### 4. Đăng nhập thành công bằng tài khoản Nhân viên

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thành công bằng tài khoản Nhân viên |
| **Điều kiện trước** | Người dùng chưa đăng nhập; tài khoản Nhân viên đang hoạt động. |
| **Dữ liệu đầu vào** | Email: `demo20.staff1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập email và mật khẩu Nhân viên.<br/>3. Bấm nút **Đăng nhập**.<br/>4. Bấm nút mở trang làm việc của Nhân viên. |
| **Kết quả mong đợi** | - Đăng nhập thành công, hiện thanh thông báo tài khoản Nhân viên.<br/>- Bấm vào liên kết sẽ mở đúng trang làm việc của Nhân viên. |

### 5. Đăng nhập thất bại khi nhập sai mật khẩu

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thất bại khi nhập sai mật khẩu |
| **Điều kiện trước** | Tài khoản `demo20.customer1@example.test` đang hoạt động. |
| **Dữ liệu đầu vào** | Email: `demo20.customer1@example.test`<br/>Mật khẩu: `SaiMatKhau123@` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập đúng email và nhập sai mật khẩu.<br/>3. Bấm nút **Đăng nhập**. |
| **Kết quả mong đợi** | - Không cho đăng nhập, vẫn ở trang đăng nhập.<br/>- Hiện thông báo lỗi: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.`<br/>- Ô email vẫn giữ giá trị đã nhập. |

### 6. Đăng nhập thất bại với tài khoản đang bị khóa

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thất bại với tài khoản đang bị khóa |
| **Điều kiện trước** | Tài khoản `demo20.customer12@example.test` đang ở trạng thái bị khóa. |
| **Dữ liệu đầu vào** | Email: `demo20.customer12@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập email và mật khẩu của tài khoản bị khóa.<br/>3. Bấm nút **Đăng nhập**. |
| **Kết quả mong đợi** | - Không cho đăng nhập, vẫn ở trang đăng nhập.<br/>- Hiện thông báo lỗi: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.` |

### 7. Đăng nhập thất bại khi bỏ trống email hoặc mật khẩu

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thất bại khi bỏ trống email hoặc mật khẩu |
| **Điều kiện trước** | Đang ở trang đăng nhập. |
| **Dữ liệu đầu vào** | Bỏ trống cả 2 ô; chỉ bỏ trống mật khẩu; chỉ bỏ trống email. |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Lần lượt thử từng trường hợp bỏ trống ở trên rồi bấm nút **Đăng nhập**. |
| **Kết quả mong đợi** | - Không cho đăng nhập, vẫn ở trang đăng nhập và báo yêu cầu nhập đầy đủ thông tin bắt buộc. |

### 8. Đăng nhập thất bại khi email chưa tồn tại trong hệ thống

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng nhập thất bại khi email chưa tồn tại trong hệ thống |
| **Điều kiện trước** | Email `notfound_user_99999@eventhub.test` chưa tồn tại trong hệ thống. |
| **Dữ liệu đầu vào** | Email: `notfound_user_99999@eventhub.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng nhập.<br/>2. Nhập email chưa đăng ký và mật khẩu bất kỳ.<br/>3. Bấm nút **Đăng nhập**. |
| **Kết quả mong đợi** | - Không cho đăng nhập, vẫn ở trang đăng nhập.<br/>- Hiện thông báo lỗi chung: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.`<br/>- Nút **Đăng nhập** vẫn bấm được để người dùng nhập lại. |
