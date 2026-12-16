# Hoàn Tiền Sự Kiện Đã Hủy

## 1. Thông Tin Chung

- **Chức năng:** Xử lý hoàn tiền cho Khách hàng của các sự kiện đã hủy
- **Người dùng:** Quản trị viên
- **Mô tả:** Quản trị viên vào mục **Sự kiện đã hủy**, mở danh sách các giao dịch thanh toán cần hoàn tiền của từng sự kiện, xem chi tiết giao dịch và xác nhận hoàn tiền. Sau khi hoàn thành, hệ thống cập nhật trạng thái sang **Đã hoàn tiền** và gửi thông báo cho Khách hàng.
- **Tài khoản mẫu dùng để test:**
  - Quản trị viên: `demo20.admin1@example.test` / `EventHub@123`
  - Khách hàng (dùng kiểm tra phân quyền): `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Xem danh sách giao dịch cần hoàn của sự kiện đã hủy và xác nhận hoàn tiền thành công | Chức năng chính | Cao |
| 2 | Hiển thị danh sách trống khi sự kiện đã hủy không còn giao dịch nào cần hoàn tiền | Giao diện | Trung bình |
| 3 | Chặn hoàn tiền lại và từ chối yêu cầu hoàn trùng đối với giao dịch đã hoàn tiền | Báo lỗi | Cao |
| 4 | Chặn tài khoản không phải Quản trị viên truy cập trang Hoàn tiền sự kiện đã hủy | Phân quyền | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Xem danh sách giao dịch cần hoàn của sự kiện đã hủy và xác nhận hoàn tiền thành công

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Xem danh sách giao dịch cần hoàn của sự kiện đã hủy và xác nhận hoàn tiền thành công |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; có ít nhất 1 sự kiện đã hủy kèm giao dịch thanh toán thành công chưa được hoàn tiền. |
| **Dữ liệu đầu vào** | Tài khoản Quản trị viên: `demo20.admin1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang **Sự kiện đã hủy** và bấm **Xem giao dịch** trên sự kiện cần xử lý.<br/>2. Kiểm tra danh sách giao dịch cần hoàn tiền, bấm **Chi tiết** trên một giao dịch.<br/>3. Bấm **Hoàn tiền**, sau đó bấm **Xác nhận hoàn tiền**. |
| **Kết quả mong đợi** | - Hiện thông báo `Hoàn tiền thành công.`<br/>- Trạng thái giao dịch trên bảng cập nhật thành **Đã hoàn tiền** và hệ thống gửi thông báo hoàn tiền cho Khách hàng. |

### 2. Hiển thị danh sách trống khi sự kiện đã hủy không còn giao dịch nào cần hoàn tiền

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hiển thị danh sách trống khi sự kiện đã hủy không còn giao dịch nào cần hoàn tiền |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; có một sự kiện đã hủy không phát sinh giao dịch thanh toán nào cần hoàn tiền. |
| **Dữ liệu đầu vào** | Sự kiện đã hủy không có giao dịch cần hoàn (ví dụ sự kiện mẫu số 30). |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Quản trị viên.<br/>2. Mở trang chi tiết hoàn tiền của sự kiện đã hủy đó. |
| **Kết quả mong đợi** | - Bảng giao dịch không có dòng dữ liệu nào và hiện thông báo: `Chưa có hồ sơ hoàn tiền.` |

### 3. Chặn hoàn tiền lại và từ chối yêu cầu hoàn trùng đối với giao dịch đã hoàn tiền

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chặn hoàn tiền lại và từ chối yêu cầu hoàn trùng đối với giao dịch đã hoàn tiền |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; giao dịch của sự kiện đã hủy đã được hoàn tiền thành công. |
| **Dữ liệu đầu vào** | Giao dịch đã ở trạng thái **Đã hoàn tiền**. |
| **Các bước thực hiện** | 1. Hoàn tiền thành công cho giao dịch để trạng thái chuyển sang **Đã hoàn tiền**.<br/>2. Mở lại hộp thoại **Chi tiết** của giao dịch đó và kiểm tra các nút thao tác.<br/>3. Thử gửi lại yêu cầu hoàn tiền lần nữa cho đúng giao dịch đó. |
| **Kết quả mong đợi** | - Trên giao diện không hiển thị nút **Hoàn tiền** đối với giao dịch đã hoàn.<br/>- Nếu gửi lại yêu cầu hoàn tiền trùng, hệ thống từ chối xử lý và không hoàn tiền lần thứ hai. |

### 4. Chặn tài khoản không phải Quản trị viên truy cập trang Hoàn tiền sự kiện đã hủy

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chặn tài khoản không phải Quản trị viên truy cập trang Hoàn tiền sự kiện đã hủy |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Khách hàng. |
| **Dữ liệu đầu vào** | Tài khoản Khách hàng: `demo20.customer1@example.test` / `EventHub@123`; truy cập trực tiếp đường dẫn trang Hoàn tiền (`/admin/refunds`). |
| **Các bước thực hiện** | 1. Đăng nhập hệ thống bằng tài khoản Khách hàng.<br/>2. Nhập trực tiếp địa chỉ `/admin/refunds` trên trình duyệt. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập và tự động chuyển hướng người dùng ra khỏi trang `/admin/refunds`. |
