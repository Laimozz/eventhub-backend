# Xét Duyệt Yêu Cầu Rút Tiền

## 1. Thông Tin Chung

- **Chức năng:** Xem danh sách, lọc theo trạng thái và kiểm tra chi tiết yêu cầu rút tiền của Ban tổ chức
- **Người dùng:** Quản trị viên
- **Mô tả:** Quản trị viên vào mục **Yêu cầu rút tiền** để xem danh sách các yêu cầu rút tiền do Ban tổ chức gửi lên, lọc danh sách theo trạng thái (Chờ duyệt, Đã duyệt), mở xem chi tiết yêu cầu và mở hộp thoại xác nhận từ chối yêu cầu rút tiền.
- **Tài khoản mẫu dùng để test:**
  - Quản trị viên: `demo20.admin1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Quản trị viên xem danh sách các yêu cầu rút tiền từ Ban tổ chức | Chức năng chính | Cao |
| 2 | Lọc danh sách yêu cầu rút tiền theo trạng thái Chờ duyệt và Đã duyệt | Chức năng phụ | Cao |
| 3 | Mở chi tiết yêu cầu rút tiền, nhấn nút Từ chối để hiển thị hộp thoại nhập lý do và đóng lại | Chức năng chính | Cao |
| 4 | Quản trị viên xem chi tiết một yêu cầu rút tiền | Chức năng chính | Cao |
| 5 | Hủy ở hộp thoại từ chối yêu cầu rút tiền thì giữ nguyên trạng thái | Chức năng phụ | Trung bình |
| 6 | Kiểm tra hiển thị nhãn trạng thái trên danh sách yêu cầu rút tiền khi lọc | Giao diện | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Quản trị viên xem danh sách các yêu cầu rút tiền từ Ban tổ chức

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Quản trị viên xem danh sách các yêu cầu rút tiền từ Ban tổ chức |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; hệ thống có ít nhất 1 yêu cầu rút tiền từ Ban tổ chức. |
| **Dữ liệu đầu vào** | Tài khoản Quản trị viên: `demo20.admin1@example.test` / `EventHub@123`. |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Quản trị viên.<br/>2. Mở trang **Yêu cầu rút tiền**.<br/>3. Quan sát bảng danh sách yêu cầu rút tiền hiển thị. |
| **Kết quả mong đợi** | - Trang **Yêu cầu rút tiền** tải thành công và bảng hiển thị danh sách các yêu cầu rút tiền hiện có. |

### 2. Lọc danh sách yêu cầu rút tiền theo trạng thái Chờ duyệt và Đã duyệt

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc danh sách yêu cầu rút tiền theo trạng thái Chờ duyệt và Đã duyệt |
| **Điều kiện trước** | Quản trị viên đã đăng nhập và đang ở trang **Yêu cầu rút tiền**. |
| **Dữ liệu đầu vào** | Bộ lọc trạng thái: `Chờ duyệt` (`PENDING`), sau đó `Đã duyệt` (`APPROVED`). |
| **Các bước thực hiện** | 1. Mở trang **Yêu cầu rút tiền**.<br/>2. Chọn lọc theo trạng thái **Chờ duyệt** và kiểm tra danh sách hiển thị.<br/>3. Chuyển bộ lọc sang trạng thái **Đã duyệt** và kiểm tra danh sách hiển thị. |
| **Kết quả mong đợi** | - Hệ thống lọc và cập nhật bảng danh sách đúng theo từng trạng thái **Chờ duyệt** và **Đã duyệt** đã chọn. |

### 3. Mở chi tiết yêu cầu rút tiền, nhấn nút Từ chối để hiển thị hộp thoại nhập lý do và đóng lại

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Mở chi tiết yêu cầu rút tiền, nhấn nút Từ chối để hiển thị hộp thoại nhập lý do và đóng lại |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; có ít nhất 1 yêu cầu rút tiền đang ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Yêu cầu rút tiền đầu tiên trong danh sách. |
| **Các bước thực hiện** | 1. Mở trang **Yêu cầu rút tiền** và bấm xem chi tiết yêu cầu đầu tiên.<br/>2. Trên trang chi tiết yêu cầu rút tiền, bấm nút **Từ chối**.<br/>3. Kiểm tra hộp thoại xác nhận từ chối hiển thị, sau đó bấm nút hủy để đóng hộp thoại. |
| **Kết quả mong đợi** | - Trang chi tiết yêu cầu rút tiền mở thành công.<br/>- Hộp thoại xác nhận từ chối (nhập lý do) hiển thị đầy đủ khi bấm **Từ chối** và đóng lại bình thường khi bấm hủy. |

### 4. Quản trị viên xem chi tiết một yêu cầu rút tiền

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Quản trị viên xem chi tiết một yêu cầu rút tiền |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; hệ thống có ít nhất 1 yêu cầu rút tiền trong danh sách. |
| **Dữ liệu đầu vào** | Yêu cầu rút tiền đầu tiên trong danh sách. |
| **Các bước thực hiện** | 1. Mở trang **Yêu cầu rút tiền**.<br/>2. Bấm vào yêu cầu rút tiền đầu tiên để mở trang chi tiết.<br/>3. Quan sát tiêu đề và thông tin chi tiết của yêu cầu. |
| **Kết quả mong đợi** | - Trang chi tiết yêu cầu rút tiền mở thành công.<br/>- Tiêu đề hiển thị đúng mã yêu cầu dạng `Yêu cầu #...` kèm đầy đủ thông tin tài khoản ngân hàng và số tiền rút. |

### 5. Hủy ở hộp thoại từ chối yêu cầu rút tiền thì giữ nguyên trạng thái

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hủy ở hộp thoại từ chối yêu cầu rút tiền thì giữ nguyên trạng thái |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; có ít nhất 1 yêu cầu rút tiền đang ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Bộ lọc trạng thái: `Chờ duyệt`; Lý do nhập thử: `Lý do tạm thời...`. |
| **Các bước thực hiện** | 1. Mở trang **Yêu cầu rút tiền**, lọc theo trạng thái **Chờ duyệt** và mở chi tiết yêu cầu đầu tiên.<br/>2. Bấm nút **Từ chối** để mở hộp thoại nhập lý do.<br/>3. Nhập thử lý do vào ô nhập rồi bấm **Hủy bỏ**. |
| **Kết quả mong đợi** | - Hộp thoại từ chối đóng lại.<br/>- Trang chi tiết yêu cầu rút tiền vẫn hiển thị bình thường và trạng thái yêu cầu được giữ nguyên là **Chờ duyệt**. |

### 6. Kiểm tra hiển thị nhãn trạng thái trên danh sách yêu cầu rút tiền khi lọc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Kiểm tra hiển thị nhãn trạng thái trên danh sách yêu cầu rút tiền khi lọc |
| **Điều kiện trước** | Quản trị viên đã đăng nhập và đang mở trang **Yêu cầu rút tiền**. |
| **Dữ liệu đầu vào** | Bộ lọc trạng thái lần lượt: `Đã duyệt`, `Bị từ chối`. |
| **Các bước thực hiện** | 1. Mở trang **Yêu cầu rút tiền**.<br/>2. Chọn lọc theo trạng thái **Đã duyệt** và quan sát nhãn trạng thái của dòng đầu tiên.<br/>3. Chuyển bộ lọc sang trạng thái **Bị từ chối** và quan sát nhãn trạng thái của dòng đầu tiên. |
| **Kết quả mong đợi** | - Khi lọc **Đã duyệt**, nhãn trạng thái hiển thị là **Đã duyệt**.<br/>- Khi lọc **Bị từ chối**, nhãn trạng thái hiển thị là **Bị từ chối**. |
