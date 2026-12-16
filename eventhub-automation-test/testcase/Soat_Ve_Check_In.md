# Soát Vé (Check-In)

## 1. Thông Tin Chung

- **Chức năng:** Nhân viên soát vé kiểm tra vé vào cổng (check-in), chống dùng lại vé, chặn vé bị hủy/sai sự kiện, tra cứu danh sách vé và theo dõi thống kê check-in
- **Người dùng:** Nhân viên soát vé đã đăng nhập
- **Mô tả:** Nhân viên mở trang làm việc của mình và chọn sự kiện được phân công để quản lý check-in. Khi khách đến cổng, nhân viên soát vé theo mã vé hợp lệ để xác nhận vào cổng (vé chuyển sang **Đã sử dụng** và cập nhật trên màn hình). Hệ thống tự động từ chối nếu vé đã được check-in trước đó, vé đã bị hủy, mã vé giả/thuộc sự kiện khác, hoặc nhân viên chưa được phân công vào sự kiện đó. Ngoài ra, nhân viên có thể tìm kiếm vé, lọc theo trạng thái (**Chưa check-in**, **Đã check-in**) và xem các thẻ thống kê tỷ lệ vào cổng.
- **Tài khoản mẫu dùng để test:**
  - Nhân viên soát vé: `demo20.staff1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Soát vé thành công với vé hợp lệ và cập nhật trạng thái trên giao diện | Chức năng chính | Cao |
| 2 | Từ chối soát vé khi vé đã được check-in trước đó (chống dùng lại vé) | Báo lỗi | Cao |
| 3 | Từ chối soát vé khi vé đã bị hủy | Báo lỗi | Cao |
| 4 | Từ chối soát vé khi mã vé không tồn tại hoặc thuộc sự kiện khác | Báo lỗi | Cao |
| 5 | Chặn nhân viên chưa được phân công xem sự kiện hoặc thực hiện soát vé | Phân quyền | Cao |
| 6 | Nhân viên xem chi tiết sự kiện được phân công và danh sách vé | Chức năng chính | Cao |
| 7 | Nhân viên tìm kiếm vé theo từ khóa hoặc mã vé | Chức năng chính | Trung bình |
| 8 | Nhân viên lọc danh sách vé theo trạng thái Chưa check-in và Đã check-in | Chức năng chính | Trung bình |
| 9 | Kiểm tra hiển thị thẻ thống kê tỷ lệ check-in và số vé đã quét | Chức năng phụ | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Soát vé thành công với vé hợp lệ và cập nhật trạng thái trên giao diện

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Soát vé thành công với vé hợp lệ và cập nhật trạng thái trên giao diện |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên; sự kiện được phân công có ít nhất 1 vé hợp lệ chưa check-in. |
| **Dữ liệu đầu vào** | Mã vé hợp lệ đang ở trạng thái chưa sử dụng thuộc sự kiện được phân công |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Nhân viên và mở trang quản lý vé của sự kiện được phân công.<br/>2. Thực hiện soát vé (check-in) cho mã vé hợp lệ.<br/>3. Tải lại trang, chọn mục lọc **Đã check-in** và tìm lại mã vé vừa soát. |
| **Kết quả mong đợi** | - Hệ thống báo `Soát vé thành công`.<br/>- Trạng thái vé chuyển sang **Đã sử dụng** và xuất hiện trong danh sách **Đã check-in** trên giao diện. |

### 2. Từ chối soát vé khi vé đã được check-in trước đó (chống dùng lại vé)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối soát vé khi vé đã được check-in trước đó (chống dùng lại vé) |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên và có 1 vé hợp lệ thuộc sự kiện được phân công. |
| **Dữ liệu đầu vào** | Cùng 1 mã vé được đem soát 2 lần liên tiếp |
| **Các bước thực hiện** | 1. Mở trang quản lý vé của sự kiện được phân công.<br/>2. Thực hiện soát vé lần 1 thành công cho mã vé đó.<br/>3. Tiếp tục soát vé lần 2 với đúng mã vé vừa dùng. |
| **Kết quả mong đợi** | - Lần 1 soát vé thành công.<br/>- Lần 2 bị từ chối ngay với thông báo cho biết vé `đã được soát vào cổng` trước đó, không cho vào cổng lần hai. |

### 3. Từ chối soát vé khi vé đã bị hủy

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối soát vé khi vé đã bị hủy |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên; sự kiện có 1 vé đang ở trạng thái **Đã hủy**. |
| **Dữ liệu đầu vào** | Mã vé đang ở trạng thái đã bị hủy |
| **Các bước thực hiện** | 1. Đăng nhập Nhân viên và mở sự kiện được phân công.<br/>2. Thực hiện soát vé đối với mã vé đã bị hủy. |
| **Kết quả mong đợi** | - Hệ thống từ chối soát vé và báo `Vé này đã bị hủy, không thể soát vé`.<br/>- Trạng thái vé vẫn giữ nguyên là đã hủy. |

### 4. Từ chối soát vé khi mã vé không tồn tại hoặc thuộc sự kiện khác

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối soát vé khi mã vé không tồn tại hoặc thuộc sự kiện khác |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên và đang trực tại 1 sự kiện được phân công. |
| **Dữ liệu đầu vào** | 1. Mã vé không có thật: `EH_KHONG_TON_TAI_99999`<br/>2. Mã vé thật nhưng thuộc một sự kiện khác |
| **Các bước thực hiện** | 1. Mở trang quản lý vé của sự kiện đang trực.<br/>2. Thử soát vé với mã vé giả `EH_KHONG_TON_TAI_99999`.<br/>3. Thử soát vé với mã vé của một sự kiện khác. |
| **Kết quả mong đợi** | - Cả hai trường hợp đều bị từ chối với thông báo `Không tìm thấy vé hợp lệ hoặc vé không thuộc sự kiện này`. |

### 5. Chặn nhân viên chưa được phân công xem sự kiện hoặc thực hiện soát vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chặn nhân viên chưa được phân công xem sự kiện hoặc thực hiện soát vé |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên; hệ thống có 1 sự kiện mà nhân viên này chưa được phân công. |
| **Dữ liệu đầu vào** | Đường dẫn trực tiếp tới sự kiện chưa được phân công |
| **Các bước thực hiện** | 1. Đăng nhập bằng tài khoản Nhân viên.<br/>2. Mở trực tiếp trang quản lý vé của sự kiện chưa được phân công.<br/>3. Thử gửi yêu cầu soát vé cho sự kiện đó. |
| **Kết quả mong đợi** | - Trang hiển thị thông báo lỗi không có quyền truy cập.<br/>- Yêu cầu soát vé bị chặn với thông báo nhân viên `chưa được phân công` làm việc tại sự kiện này. |

### 6. Nhân viên xem chi tiết sự kiện được phân công và danh sách vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Nhân viên xem chi tiết sự kiện được phân công và danh sách vé |
| **Điều kiện trước** | Đã đăng nhập tài khoản Nhân viên soát vé và được phân công ít nhất 1 sự kiện. |
| **Dữ liệu đầu vào** | Tài khoản: `demo20.staff1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập bằng tài khoản Nhân viên.<br/>2. Mở trang bảng điều khiển Nhân viên.<br/>3. Chọn sự kiện đầu tiên được phân công. |
| **Kết quả mong đợi** | - Mở đúng trang danh sách vé của sự kiện được chọn.<br/>- Hiển thị danh sách vé sẵn sàng cho thao tác soát vé. |

### 7. Nhân viên tìm kiếm vé theo từ khóa hoặc mã vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Nhân viên tìm kiếm vé theo từ khóa hoặc mã vé |
| **Điều kiện trước** | Nhân viên đang mở trang danh sách vé của sự kiện được phân công. |
| **Dữ liệu đầu vào** | Từ khóa tìm kiếm: `TCK` |
| **Các bước thực hiện** | 1. Đăng nhập Nhân viên và mở sự kiện được phân công.<br/>2. Nhập từ khóa `TCK` vào ô tìm kiếm vé.<br/>3. Quan sát danh sách vé được lọc theo từ khóa. |
| **Kết quả mong đợi** | - Chức năng tìm kiếm hoạt động ổn định, cập nhật danh sách vé khớp với từ khóa mà không xảy ra lỗi trang. |

### 8. Nhân viên lọc danh sách vé theo trạng thái Chưa check-in và Đã check-in

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Nhân viên lọc danh sách vé theo trạng thái Chưa check-in và Đã check-in |
| **Điều kiện trước** | Nhân viên đang mở trang danh sách vé của sự kiện được phân công. |
| **Dữ liệu đầu vào** | Các bộ lọc trạng thái: `Chưa check-in`, `Đã check-in` |
| **Các bước thực hiện** | 1. Đăng nhập Nhân viên và mở sự kiện được phân công.<br/>2. Chọn bộ lọc trạng thái **Chưa check-in** và quan sát danh sách vé.<br/>3. Chọn bộ lọc trạng thái **Đã check-in** và quan sát danh sách vé. |
| **Kết quả mong đợi** | - Cả hai bộ lọc **Chưa check-in** và **Đã check-in** hoạt động ổn định, tải đúng danh sách vé theo từng trạng thái tương ứng. |

### 9. Kiểm tra hiển thị thẻ thống kê tỷ lệ check-in và số vé đã quét

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Kiểm tra hiển thị thẻ thống kê tỷ lệ check-in và số vé đã quét |
| **Điều kiện trước** | Nhân viên đang mở trang danh sách vé của sự kiện được phân công. |
| **Dữ liệu đầu vào** | Tài khoản: `demo20.staff1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập Nhân viên và mở trang bảng điều khiển Nhân viên.<br/>2. Chọn sự kiện được phân công đầu tiên.<br/>3. Quan sát khu vực thẻ thống kê ở đầu trang danh sách vé. |
| **Kết quả mong đợi** | - Hiển thị đầy đủ các thẻ thống kê số vé đã check-in, số vé chưa check-in và tỷ lệ check-in của sự kiện. |
