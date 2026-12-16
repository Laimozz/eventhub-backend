# Quản Lý Ví Và Yêu Cầu Rút Tiền

## 1. Thông Tin Chung

- **Chức năng:** Theo dõi số dư ví, lịch sử rút tiền và tạo yêu cầu rút tiền về tài khoản ngân hàng
- **Người dùng:** Ban tổ chức
- **Mô tả:** Ban tổ chức vào mục Doanh thu & Rút tiền để xem 4 chỉ số số dư ví (Số dư chờ xác nhận, Số dư khả dụng, Số dư đang chờ rút, Tổng tiền đã rút) và lịch sử các yêu cầu rút tiền có thể lọc theo trạng thái. Khi tạo yêu cầu rút tiền, Ban tổ chức nhập số tiền, ngân hàng, số tài khoản, xem trước thông tin xác nhận rồi gửi duyệt. Hệ thống trừ số tiền tương ứng khỏi số dư khả dụng, cộng vào số dư đang chờ rút và tạo yêu cầu ở trạng thái Chờ duyệt.
- **Tài khoản mẫu dùng để test:**
  - Ban tổ chức (có số dư khả dụng và lịch sử rút tiền): `demo20.organizer1@example.test` / `EventHub@123`
  - Khách hàng (dùng kiểm tra phân quyền): `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Ban tổ chức xem thông tin ví, lịch sử rút tiền và lọc theo trạng thái | Chức năng chính | Cao |
| 2 | Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng | Chức năng chính | Cao |
| 3 | Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng | Kiểm tra dữ liệu | Cao |
| 4 | Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0 | Kiểm tra dữ liệu | Cao |
| 5 | Tạo yêu cầu rút tiền thất bại khi nhập thiếu thông tin tài khoản ngân hàng | Kiểm tra dữ liệu | Cao |
| 6 | Hủy ở bước xem trước xác nhận rút tiền thì không tạo yêu cầu rút và giữ nguyên số dư | Chức năng phụ | Cao |
| 7 | Chặn tài khoản không phải Ban tổ chức truy cập trang Ví & Rút tiền | Phân quyền | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Ban tổ chức xem thông tin ví, lịch sử rút tiền và lọc theo trạng thái

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Ban tổ chức xem thông tin ví, lịch sử rút tiền và lọc theo trạng thái |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức có số dư khả dụng lớn hơn 0 và đã có lịch sử rút tiền. |
| **Dữ liệu đầu vào** | Tài khoản Ban tổ chức: `demo20.organizer1@example.test` / `EventHub@123`; bộ lọc trạng thái: `Chờ duyệt`, `Tất cả`. |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Ban tổ chức và mở mục **Doanh thu & Rút tiền**.<br/>2. Quan sát 4 thẻ số dư ví và bảng lịch sử rút tiền.<br/>3. Bấm tab lọc **Chờ duyệt**, sau đó quay lại tab **Tất cả**. |
| **Kết quả mong đợi** | - Hiển thị đủ 4 thẻ chỉ số ví (số dư khả dụng lớn hơn 0, tổng tiền đã rút hiển thị rõ).<br/>- Danh sách lịch sử rút tiền hiển thị đúng theo từng tab lọc. |

### 2. Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và có số dư khả dụng từ `100.000 đ` trở lên. |
| **Dữ liệu đầu vào** | Số tiền: `100000`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567`. |
| **Các bước thực hiện** | 1. Mở mục **Doanh thu & Rút tiền** và bấm **+ Tạo yêu cầu rút tiền**.<br/>2. Nhập số tiền, chọn ngân hàng, nhập số tài khoản rồi bấm **Tiếp tục kiểm tra**.<br/>3. Kiểm tra thông tin trên bước **Xác nhận thông tin rút tiền** (số tiền, ngân hàng, số tài khoản, số dư còn lại).<br/>4. Bấm **Xác nhận gửi yêu cầu**. |
| **Kết quả mong đợi** | - Hiện thông báo tạo yêu cầu rút tiền thành công và đóng hộp thoại.<br/>- Xuất hiện yêu cầu rút tiền mới ở trạng thái **Chờ duyệt**; **Số dư khả dụng** giảm `100.000 đ` và **Số dư đang chờ rút** tăng `100.000 đ`. |

### 3. Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và đang mở hộp thoại **+ Tạo yêu cầu rút tiền**. |
| **Dữ liệu đầu vào** | Số tiền lớn hơn số dư khả dụng hiện tại `1.000.000 đ`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567`. |
| **Các bước thực hiện** | 1. Nhập số tiền vượt quá số dư khả dụng, chọn ngân hàng và nhập số tài khoản.<br/>2. Bấm **Tiếp tục kiểm tra**. |
| **Kết quả mong đợi** | - Hiện thông báo lỗi số tiền vượt quá số dư khả dụng.<br/>- Không chuyển sang bước xác nhận và không tạo yêu cầu rút tiền mới. |

### 4. Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0 |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và đang mở hộp thoại **+ Tạo yêu cầu rút tiền**. |
| **Dữ liệu đầu vào** | Số tiền: `0` hoặc `-100000`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567`. |
| **Các bước thực hiện** | 1. Nhập số tiền `0`, chọn ngân hàng, nhập số tài khoản rồi bấm **Tiếp tục kiểm tra**.<br/>2. Đổi số tiền thành `-100000` rồi bấm **Tiếp tục kiểm tra**. |
| **Kết quả mong đợi** | - Cả hai lần đều bị chặn và báo lỗi số tiền không hợp lệ.<br/>- Không chuyển sang bước xác nhận và không tạo yêu cầu mới. |

### 5. Tạo yêu cầu rút tiền thất bại khi nhập thiếu thông tin tài khoản ngân hàng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi nhập thiếu thông tin tài khoản ngân hàng |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và đang mở hộp thoại **+ Tạo yêu cầu rút tiền**. |
| **Dữ liệu đầu vào** | Số tiền: `100000`; Ngân hàng: `Vietcombank`; Số tài khoản để trống hoặc nhập toàn dấu cách (`"     "`). |
| **Các bước thực hiện** | 1. Nhập số tiền hợp lệ, để trống ô số tài khoản rồi bấm **Tiếp tục kiểm tra**.<br/>2. Nhập toàn dấu cách vào ô số tài khoản rồi bấm **Tiếp tục kiểm tra**. |
| **Kết quả mong đợi** | - Cả hai trường hợp đều không cho đi tiếp và hiện thông báo yêu cầu nhập số tài khoản ngân hàng.<br/>- Không tạo yêu cầu rút tiền mới. |

### 6. Hủy ở bước xem trước xác nhận rút tiền thì không tạo yêu cầu rút và giữ nguyên số dư

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hủy ở bước xem trước xác nhận rút tiền thì không tạo yêu cầu rút và giữ nguyên số dư |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và có số dư khả dụng từ `200.000 đ` trở lên. |
| **Dữ liệu đầu vào** | Số tiền: `200000`; Ngân hàng: `Techcombank`; Số tài khoản: `19031234567890`. |
| **Các bước thực hiện** | 1. Mở mục **Doanh thu & Rút tiền** và bấm **+ Tạo yêu cầu rút tiền**.<br/>2. Nhập thông tin hợp lệ rồi bấm **Tiếp tục kiểm tra** để sang bước **Xác nhận thông tin rút tiền**.<br/>3. Bấm **Quay lại sửa** để về bước nhập thông tin, sau đó bấm nút đóng hộp thoại mà không xác nhận gửi. |
| **Kết quả mong đợi** | - Bấm **Quay lại sửa** quay về biểu mẫu **Tạo yêu cầu rút tiền**, sau đó hộp thoại đóng lại bình thường.<br/>- Không tạo yêu cầu rút tiền mới; **Số dư khả dụng** và **Số dư đang chờ rút** giữ nguyên như ban đầu. |

### 7. Chặn tài khoản không phải Ban tổ chức truy cập trang Ví & Rút tiền

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chặn tài khoản không phải Ban tổ chức truy cập trang Ví & Rút tiền |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Khách hàng. |
| **Dữ liệu đầu vào** | Tài khoản Khách hàng: `demo20.customer1@example.test` / `EventHub@123`; truy cập trực tiếp đường dẫn trang Doanh thu & Rút tiền (`/organizer/wallet`). |
| **Các bước thực hiện** | 1. Đăng nhập hệ thống bằng tài khoản Khách hàng.<br/>2. Nhập trực tiếp địa chỉ `/organizer/wallet` trên trình duyệt. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập; tài khoản Khách hàng không thể xem hay thao tác trên trang **Doanh thu & Rút tiền** của Ban tổ chức. |
