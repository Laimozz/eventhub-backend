# Quản Lý Đơn Đặt Vé

## 1. Thông Tin Chung

- **Chức năng:** Xem danh sách, lọc và xem chi tiết các đơn đặt vé thuộc sự kiện của Ban tổ chức
- **Người dùng:** Ban tổ chức
- **Mô tả:** Ban tổ chức vào mục Quản lý đơn đặt vé để xem các thẻ thống kê tổng quan (Tổng số đơn, Doanh thu thanh toán, Đã thanh toán, Chờ thanh toán, Đã hủy / Hết hạn) và bảng danh sách đơn đặt vé. Người dùng có thể lọc theo sự kiện, trạng thái và mở xem chi tiết từng đơn. Ban tổ chức chỉ xem được đơn thuộc sự kiện của mình.
- **Tài khoản mẫu dùng để test:**
  - Ban tổ chức (đã có nhiều đơn đặt vé): `demo20.organizer1@example.test` / `EventHub@123`
  - Khách hàng (dùng kiểm tra phân quyền): `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Ban tổ chức mở Quản lý đơn đặt vé, xem thống kê tổng quan và danh sách đơn | Chức năng chính | Cao |
| 2 | Lọc danh sách đơn đặt vé theo sự kiện, theo trạng thái và xóa bộ lọc | Chức năng phụ | Cao |
| 3 | Mở hộp thoại chi tiết đơn đặt vé hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng lại | Chức năng chính | Cao |
| 4 | Từ chối truy cập khi Ban tổ chức cố xem chi tiết đơn đặt vé không thuộc sự kiện của mình | Phân quyền | Cao |
| 5 | Tìm kiếm đơn đặt vé hoặc lọc khoảng ngày không khớp hiển thị danh sách trống | Chức năng phụ | Trung bình |
| 6 | Chặn tài khoản không phải Ban tổ chức truy cập trang Quản lý đơn đặt vé | Phân quyền | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Ban tổ chức mở Quản lý đơn đặt vé, xem thống kê tổng quan và danh sách đơn

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Ban tổ chức mở Quản lý đơn đặt vé, xem thống kê tổng quan và danh sách đơn |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức có ít nhất 1 đơn đặt vé. |
| **Dữ liệu đầu vào** | Tài khoản Ban tổ chức: `demo20.organizer1@example.test` / `EventHub@123`. |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Ban tổ chức và mở mục **Quản lý Booking**.<br/>2. Quan sát 5 thẻ thống kê tổng quan, tổng số đơn và các cột trong bảng danh sách. |
| **Kết quả mong đợi** | - Hiển thị đủ 5 thẻ thống kê tổng quan với số liệu chính xác.<br/>- Bảng hiển thị đủ 8 cột (Mã đơn, Khách hàng, Sự kiện, Số vé, Tổng tiền, Trạng thái, Ngày đặt, Thao tác) và tối đa 10 đơn ở trang đầu. |

### 2. Lọc danh sách đơn đặt vé theo sự kiện, theo trạng thái và xóa bộ lọc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc danh sách đơn đặt vé theo sự kiện, theo trạng thái và xóa bộ lọc |
| **Điều kiện trước** | Ban tổ chức đã mở trang **Quản lý Booking**. |
| **Dữ liệu đầu vào** | Trạng thái: `Đã thanh toán`; chọn sự kiện đầu tiên trong danh sách lọc. |
| **Các bước thực hiện** | 1. Ghi nhận tổng số đơn ban đầu.<br/>2. Chọn tab **Đã thanh toán**, sau đó chọn sự kiện đầu tiên trong ô lọc sự kiện.<br/>3. Bấm nút **Xóa bộ lọc**. |
| **Kết quả mong đợi** | - Khi lọc: chỉ hiển thị các đơn đúng điều kiện và hiện nút **Xóa bộ lọc**.<br/>- Khi bấm **Xóa bộ lọc**: danh sách quay lại đúng tổng số đơn ban đầu. |

### 3. Mở hộp thoại chi tiết đơn đặt vé hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng lại

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Mở hộp thoại chi tiết đơn đặt vé hiển thị đủ thông tin khách hàng, sự kiện, loại vé và đóng lại |
| **Điều kiện trước** | Ban tổ chức có ít nhất 1 đơn đặt vé trong danh sách. |
| **Dữ liệu đầu vào** | Đơn đặt vé đầu tiên trong bảng. |
| **Các bước thực hiện** | 1. Bấm nút **Chi tiết** ở dòng đơn đặt vé đầu tiên.<br/>2. Kiểm tra nội dung trong hộp thoại **Chi tiết Đơn đặt vé**.<br/>3. Bấm nút **Đóng** để đóng hộp thoại. |
| **Kết quả mong đợi** | - Hộp thoại hiển thị đầy đủ: tiêu đề **Chi tiết Đơn đặt vé**, thông tin khách hàng, thông tin sự kiện, tổng tiền đơn và danh sách loại vé đã đặt.<br/>- Bấm **Đóng** thì hộp thoại đóng lại bình thường. |

### 4. Từ chối truy cập khi Ban tổ chức cố xem chi tiết đơn đặt vé không thuộc sự kiện của mình

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối truy cập khi Ban tổ chức cố xem chi tiết đơn đặt vé không thuộc sự kiện của mình |
| **Điều kiện trước** | Đã đăng nhập tài khoản `demo20.organizer1@example.test`; có một đơn đặt vé thuộc sự kiện của Ban tổ chức khác. |
| **Dữ liệu đầu vào** | Mã đơn đặt vé thuộc sự kiện của Ban tổ chức khác. |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Ban tổ chức hiện tại.<br/>2. Thử yêu cầu xem chi tiết đơn đặt vé thuộc Ban tổ chức khác. |
| **Kết quả mong đợi** | - Hệ thống từ chối quyền truy cập và không trả về thông tin đơn đặt vé của Ban tổ chức khác. |

### 5. Tìm kiếm đơn đặt vé hoặc lọc khoảng ngày không khớp hiển thị danh sách trống

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tìm kiếm đơn đặt vé hoặc lọc khoảng ngày không khớp hiển thị danh sách trống |
| **Điều kiện trước** | Ban tổ chức đã đăng nhập và đang mở trang **Quản lý Booking**. |
| **Dữ liệu đầu vào** | Từ khóa tìm kiếm không tồn tại (`Khách hàng không tồn tại`); khoảng ngày không có đơn: từ `2020-01-01` đến `2020-01-02`. |
| **Các bước thực hiện** | 1. Nhập từ khóa không tồn tại vào ô tìm kiếm và kiểm tra bảng danh sách.<br/>2. Bấm nút **Xóa bộ lọc**.<br/>3. Chọn khoảng ngày lọc từ `2020-01-01` đến `2020-01-02` và kiểm tra bảng danh sách. |
| **Kết quả mong đợi** | - Cả hai trường hợp bảng đều trả về 0 dòng đơn đặt vé.<br/>- Hiển thị thông báo trạng thái trống: `Không có đơn đặt vé nào phù hợp với bộ lọc hiện tại`. |

### 6. Chặn tài khoản không phải Ban tổ chức truy cập trang Quản lý đơn đặt vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chặn tài khoản không phải Ban tổ chức truy cập trang Quản lý đơn đặt vé |
| **Điều kiện trước** | Đã đăng nhập bằng tài khoản Khách hàng. |
| **Dữ liệu đầu vào** | Tài khoản Khách hàng: `demo20.customer1@example.test` / `EventHub@123`; truy cập trực tiếp đường dẫn trang Quản lý đơn đặt vé (`/organizer/bookings`). |
| **Các bước thực hiện** | 1. Đăng nhập hệ thống bằng tài khoản Khách hàng.<br/>2. Nhập trực tiếp địa chỉ `/organizer/bookings` trên trình duyệt. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập và tự động chuyển hướng người dùng ra khỏi trang `/organizer/bookings`. |
