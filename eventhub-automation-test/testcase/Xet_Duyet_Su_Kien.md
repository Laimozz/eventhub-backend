# Xét Duyệt Sự Kiện

## 1. Thông Tin Chung

- **Chức năng:** Xét duyệt hồ sơ sự kiện do Ban tổ chức gửi lên
- **Người dùng:** Quản trị viên
- **Mô tả:** Quản trị viên vào mục **Sự kiện chờ phê duyệt** để xem danh sách các sự kiện đang chờ duyệt, kiểm tra chi tiết thông tin sự kiện, loại vé, khách mời, nhà tổ chức rồi chọn **Duyệt sự kiện** (mở bán vé và thông báo Ban tổ chức) hoặc **Từ chối** kèm lý do.
- **Tài khoản mẫu dùng để test:**
  - Quản trị viên: `demo20.admin1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Xem danh sách chờ duyệt, xem chi tiết hồ sơ và duyệt sự kiện thành công | Chức năng chính | Cao |
| 2 | Từ chối sự kiện có nhập lý do hợp lệ và gửi thông báo cho Ban tổ chức | Chức năng chính | Cao |
| 3 | Từ chối sự kiện nhưng không nhập lý do, hệ thống báo lỗi và giữ nguyên trạng thái | Kiểm tra dữ liệu | Cao |
| 4 | Hồ sơ bị Ban tổ chức sửa đổi trong lúc đang xem, hệ thống từ chối duyệt và yêu cầu tải lại | Báo lỗi | Cao |
| 5 | Hủy ở hộp thoại xác nhận duyệt thì sự kiện vẫn giữ trạng thái Chờ duyệt | Chức năng phụ | Trung bình |
| 6 | Hiển thị trạng thái trống rõ ràng khi không còn sự kiện chờ duyệt | Giao diện | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Xem danh sách chờ duyệt, xem chi tiết hồ sơ và duyệt sự kiện thành công

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Xem danh sách chờ duyệt, xem chi tiết hồ sơ và duyệt sự kiện thành công |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; có ít nhất 1 sự kiện có loại vé đang ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Tài khoản Quản trị viên: `demo20.admin1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang **Sự kiện chờ phê duyệt** và bấm xem chi tiết một sự kiện chờ duyệt.<br/>2. Kiểm tra đầy đủ thông tin sự kiện, danh sách loại vé và khách mời.<br/>3. Bấm **Duyệt sự kiện**, sau đó bấm **Xác nhận duyệt** trên hộp thoại xác nhận. |
| **Kết quả mong đợi** | - Quay về trang **Sự kiện chờ phê duyệt** kèm thông báo đã duyệt sự kiện.<br/>- Trạng thái sự kiện chuyển sang **Đã duyệt**, mở bán vé và gửi thông báo đã duyệt cho Ban tổ chức. |

### 2. Từ chối sự kiện có nhập lý do hợp lệ và gửi thông báo cho Ban tổ chức

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối sự kiện có nhập lý do hợp lệ và gửi thông báo cho Ban tổ chức |
| **Điều kiện trước** | Quản trị viên đã đăng nhập và đang mở trang chi tiết một sự kiện ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Lý do từ chối: `Thông tin địa điểm và hình ảnh sơ đồ chỗ ngồi chưa rõ ràng, vui lòng bổ sung.` |
| **Các bước thực hiện** | 1. Bấm nút **Từ chối** trên trang chi tiết sự kiện.<br/>2. Nhập lý do từ chối rồi bấm **Xác nhận từ chối**. |
| **Kết quả mong đợi** | - Quay về trang **Sự kiện chờ phê duyệt** kèm thông báo đã từ chối sự kiện.<br/>- Trạng thái sự kiện chuyển sang **Bị từ chối**, lưu đúng lý do từ chối và gửi thông báo cho Ban tổ chức. |

### 3. Từ chối sự kiện nhưng không nhập lý do, hệ thống báo lỗi và giữ nguyên trạng thái

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Từ chối sự kiện nhưng không nhập lý do, hệ thống báo lỗi và giữ nguyên trạng thái |
| **Điều kiện trước** | Quản trị viên đã đăng nhập và đang mở trang chi tiết một sự kiện ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Lý do từ chối: bỏ trống hoặc chỉ nhập khoảng trắng (`   `). |
| **Các bước thực hiện** | 1. Bấm nút **Từ chối**.<br/>2. Để trống hoặc chỉ nhập khoảng trắng vào ô lý do rồi bấm **Xác nhận từ chối**. |
| **Kết quả mong đợi** | - Hiện thông báo lỗi: `Vui lòng nhập lý do từ chối.`<br/>- Hộp thoại từ chối vẫn mở và trạng thái sự kiện vẫn giữ nguyên **Chờ duyệt**. |

### 4. Hồ sơ bị Ban tổ chức sửa đổi trong lúc đang xem, hệ thống từ chối duyệt và yêu cầu tải lại

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hồ sơ bị Ban tổ chức sửa đổi trong lúc đang xem, hệ thống từ chối duyệt và yêu cầu tải lại |
| **Điều kiện trước** | Quản trị viên đang mở trang chi tiết hồ sơ một sự kiện ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Hồ sơ sự kiện được Ban tổ chức chỉnh sửa và lưu lại trước khi Quản trị viên bấm xác nhận duyệt. |
| **Các bước thực hiện** | 1. Mở trang chi tiết hồ sơ sự kiện đang chờ duyệt.<br/>2. Thực hiện cập nhật nội dung sự kiện (mô phỏng Ban tổ chức vừa sửa hồ sơ).<br/>3. Quản trị viên bấm **Duyệt sự kiện** rồi bấm **Xác nhận duyệt**. |
| **Kết quả mong đợi** | - Hệ thống từ chối thao tác duyệt, hiện thông báo nội dung hồ sơ đã thay đổi kèm nút **Tải lại hồ sơ**.<br/>- Trạng thái sự kiện vẫn giữ nguyên **Chờ duyệt**. |

### 5. Hủy ở hộp thoại xác nhận duyệt thì sự kiện vẫn giữ trạng thái Chờ duyệt

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hủy ở hộp thoại xác nhận duyệt thì sự kiện vẫn giữ trạng thái Chờ duyệt |
| **Điều kiện trước** | Quản trị viên đã đăng nhập và đang mở trang chi tiết một sự kiện ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Sự kiện đang ở trạng thái **Chờ duyệt**. |
| **Các bước thực hiện** | 1. Trên trang chi tiết sự kiện chờ duyệt, bấm nút **Duyệt sự kiện** để mở hộp thoại xác nhận.<br/>2. Bấm nút **Hủy bỏ** trên hộp thoại xác nhận duyệt. |
| **Kết quả mong đợi** | - Hộp thoại xác nhận duyệt đóng lại.<br/>- Trạng thái sự kiện vẫn giữ nguyên là **Chờ duyệt**, không bị duyệt nhầm. |

### 6. Hiển thị trạng thái trống rõ ràng khi không còn sự kiện chờ duyệt

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hiển thị trạng thái trống rõ ràng khi không còn sự kiện chờ duyệt |
| **Điều kiện trước** | Quản trị viên đã đăng nhập; hệ thống hiện không còn sự kiện nào ở trạng thái **Chờ duyệt**. |
| **Dữ liệu đầu vào** | Tài khoản Quản trị viên: `demo20.admin1@example.test` / `EventHub@123`. |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Quản trị viên.<br/>2. Mở trang **Sự kiện chờ phê duyệt**. |
| **Kết quả mong đợi** | - Trang tải thành công, bảng danh sách không có dòng dữ liệu nào.<br/>- Hiển thị thông báo trạng thái trống: `Không có sự kiện chờ duyệt`. |
