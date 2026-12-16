# Tạo Sự Kiện

## 1. Thông Tin Chung

- **Chức năng:** Tạo sự kiện mới và gửi Quản trị viên xét duyệt
- **Người dùng:** Ban tổ chức
- **Mô tả:** Ban tổ chức vào mục Tạo sự kiện mới và thực hiện lần lượt 3 bước: nhập thông tin sự kiện kèm ảnh bìa, chọn danh mục và thêm khách mời, rồi thiết lập các loại vé và gửi Quản trị viên xét duyệt. Sau khi gửi thành công, sự kiện chuyển sang trạng thái Chờ duyệt.
- **Tài khoản mẫu dùng để test:**
  - Ban tổ chức: `demo20.organizer1@example.test` / `EventHub@123`
  - Khách hàng (kiểm tra phân quyền): `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi duyệt | Chức năng chính | Cao |
| 2 | Không cho sang Bước 2 khi bỏ trống các thông tin bắt buộc ở Bước 1 | Kiểm tra dữ liệu | Cao |
| 3 | Không cho chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc | Kiểm tra dữ liệu | Cao |
| 4 | Không cho chuyển bước khi thời gian bắt đầu sự kiện nằm trong quá khứ | Kiểm tra dữ liệu | Cao |
| 5 | Không cho gửi duyệt khi chưa thêm loại vé nào ở Bước 3 | Kiểm tra dữ liệu | Cao |
| 6 | Cảnh báo và không cho gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm | Báo lỗi | Cao |
| 7 | Tài khoản Khách hàng không thể truy cập trang Tạo sự kiện | Phân quyền | Cao |
| 8 | Không cho lưu loại vé và gửi duyệt khi thời gian mở bán vé không hợp lệ ở Bước 3 | Kiểm tra dữ liệu | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi duyệt

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi duyệt |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Ban tổ chức; hệ thống đã có sẵn ít nhất một danh mục sự kiện. |
| **Dữ liệu đầu vào** | Tên sự kiện: `Đêm nhạc Mùa Hè`, Thành phố: `Hồ Chí Minh`, Sức chứa: `500`, ảnh bìa và ảnh thu nhỏ hợp lệ.<br/>Khách mời: `Nghệ sĩ Kiểm Thử` (`Ca sĩ chính`).<br/>2 loại vé: `Vé Tiêu chuẩn` (`250.000 ₫`, 200 vé) và `Vé VIP` (`500.000 ₫`, 100 vé). |
| **Các bước thực hiện** | 1. Mở trang Tạo sự kiện mới, điền đầy đủ thông tin Bước 1, tải ảnh bìa/ảnh thu nhỏ rồi bấm **Tiếp tục: Bước 2**.<br/>2. Chọn danh mục đầu tiên, thêm 1 khách mời rồi bấm **Tiếp tục: Bước 3**.<br/>3. Thêm 2 loại vé hợp lệ rồi bấm **Gửi Admin xét duyệt**. |
| **Kết quả mong đợi** | - Hiện màn hình thông báo `Đã gửi sự kiện chờ duyệt!` kèm tên sự kiện, mã sự kiện và trạng thái `Chờ duyệt`.<br/>- Sự kiện mới cùng 2 loại vé được lưu thành công trong hệ thống ở trạng thái Chờ duyệt. |

### 2. Không cho sang Bước 2 khi bỏ trống các thông tin bắt buộc ở Bước 1

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho sang Bước 2 khi bỏ trống các thông tin bắt buộc ở Bước 1 |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức và đang ở Bước 1 của trang Tạo sự kiện. |
| **Dữ liệu đầu vào** | Bỏ trống tất cả các ô thông tin bắt buộc ở Bước 1. |
| **Các bước thực hiện** | 1. Không nhập bất kỳ thông tin nào ở Bước 1.<br/>2. Bấm nút **Tiếp tục: Bước 2**. |
| **Kết quả mong đợi** | - Không chuyển sang Bước 2.<br/>- Hiện thông báo lỗi chung và báo lỗi cụ thể tại từng ô bắt buộc còn thiếu. |

### 3. Không cho chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức và đang ở Bước 1. |
| **Dữ liệu đầu vào** | Thời gian bắt đầu: 25 ngày tới (20:00).<br/>Thời gian kết thúc: 24 ngày tới (18:00), sớm hơn thời gian bắt đầu. |
| **Các bước thực hiện** | 1. Nhập đầy đủ thông tin chung và tải ảnh bắt buộc.<br/>2. Nhập thời gian bắt đầu muộn hơn thời gian kết thúc.<br/>3. Bấm nút **Tiếp tục: Bước 2**. |
| **Kết quả mong đợi** | - Không cho chuyển sang Bước 2.<br/>- Hiện thông báo lỗi yêu cầu thời gian kết thúc phải sau thời gian bắt đầu. |

### 4. Không cho chuyển bước khi thời gian bắt đầu sự kiện nằm trong quá khứ

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho chuyển bước khi thời gian bắt đầu sự kiện nằm trong quá khứ |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức và đang ở Bước 1. |
| **Dữ liệu đầu vào** | Thời gian bắt đầu: 2 ngày trước (18:00, nằm trong quá khứ).<br/>Thời gian kết thúc: 5 ngày tới (22:00). |
| **Các bước thực hiện** | 1. Nhập đầy đủ thông tin chung và tải ảnh bắt buộc.<br/>2. Nhập thời gian bắt đầu nằm trong quá khứ.<br/>3. Bấm nút **Tiếp tục: Bước 2**. |
| **Kết quả mong đợi** | - Không cho chuyển sang Bước 2.<br/>- Hiện thông báo lỗi yêu cầu thời gian bắt đầu phải ở tương lai. |

### 5. Không cho gửi duyệt khi chưa thêm loại vé nào ở Bước 3

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho gửi duyệt khi chưa thêm loại vé nào ở Bước 3 |
| **Điều kiện trước** | Ban tổ chức đã hoàn tất Bước 1, Bước 2 và đang ở Bước 3, chưa thêm loại vé nào. |
| **Dữ liệu đầu vào** | Không có loại vé nào (0 loại vé). |
| **Các bước thực hiện** | 1. Hoàn tất Bước 1 và Bước 2.<br/>2. Tại Bước 3, không thêm loại vé nào và bấm nút **Gửi Admin xét duyệt**. |
| **Kết quả mong đợi** | - Không gửi duyệt sự kiện.<br/>- Hiện thông báo lỗi: `Vui lòng thêm ít nhất một loại vé trước khi gửi duyệt.` |

### 6. Cảnh báo và không cho gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Cảnh báo và không cho gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm |
| **Điều kiện trước** | Ban tổ chức đã nhập sức chứa địa điểm ở Bước 1 là `50` người. |
| **Dữ liệu đầu vào** | Sức chứa: `50` người; Loại vé thêm vào có số lượng `80` vé. |
| **Các bước thực hiện** | 1. Điền Bước 1 với sức chứa `50` và đi tiếp đến Bước 3.<br/>2. Thêm một loại vé có số lượng `80`.<br/>3. Quan sát cảnh báo hiển thị và bấm **Gửi Admin xét duyệt**. |
| **Kết quả mong đợi** | - Hiện cảnh báo: `Tổng số vé vượt sức chứa. Hãy giảm số lượng vé.`<br/>- Khi bấm gửi duyệt, hệ thống chặn lại và hiện thông báo: `Tổng số lượng vé không được vượt quá sức chứa địa điểm.` |

### 7. Tài khoản Khách hàng không thể truy cập trang Tạo sự kiện

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tài khoản Khách hàng không thể truy cập trang Tạo sự kiện |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Khách hàng. |
| **Dữ liệu đầu vào** | Tài khoản Khách hàng: `demo20.customer1@example.test` / `EventHub@123`. |
| **Các bước thực hiện** | 1. Đăng nhập bằng tài khoản Khách hàng.<br/>2. Thử mở trực tiếp địa chỉ trang Tạo sự kiện của Ban tổ chức. |
| **Kết quả mong đợi** | - Hệ thống từ chối truy cập và tự động chuyển ra khỏi trang Tạo sự kiện. |

### 8. Không cho lưu loại vé và gửi duyệt khi thời gian mở bán vé không hợp lệ ở Bước 3

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho lưu loại vé và gửi duyệt khi thời gian mở bán vé không hợp lệ ở Bước 3 |
| **Điều kiện trước** | Ban tổ chức đã hoàn tất Bước 1, Bước 2 và đang ở Bước 3 của trang Tạo sự kiện. |
| **Dữ liệu đầu vào** | Tên loại vé: `Vé Sai Thời Gian`, Giá vé: `150.000 ₫`, Số lượng: `100` vé.<br/>Thời gian bắt đầu bán: 10 ngày tới (18:00).<br/>Thời gian kết thúc bán: 5 ngày tới (18:00), sớm hơn thời gian bắt đầu bán. |
| **Các bước thực hiện** | 1. Hoàn tất Bước 1 (sức chứa `300`) và Bước 2 để sang Bước 3.<br/>2. Mở hộp thoại thêm loại vé và nhập thông tin với thời gian kết thúc bán vé sớm hơn thời gian bắt đầu bán vé.<br/>3. Bấm nút lưu loại vé. |
| **Kết quả mong đợi** | - Hộp thoại thiết lập loại vé hiện thông báo lỗi và chặn không cho lưu loại vé.<br/>- Danh sách loại vé vẫn trống (0 loại vé), không thể gửi duyệt sự kiện với thời gian mở bán không hợp lệ. |
