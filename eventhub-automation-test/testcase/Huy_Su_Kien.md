# Hủy Sự Kiện

## 1. Thông Tin Chung

- **Chức năng:** Hủy sự kiện trước giờ diễn ra
- **Người dùng:** Ban tổ chức
- **Mô tả:** Ban tổ chức mở chi tiết một sự kiện đang ở trạng thái Chờ duyệt hoặc Đã duyệt (trước giờ bắt đầu) và bấm nút Hủy sự kiện. Hệ thống mở hộp thoại xác nhận yêu cầu nhập lý do hủy (bắt buộc). Nếu xác nhận hủy, sự kiện chuyển sang trạng thái Đã hủy, ngừng bán toàn bộ vé và bắt đầu quy trình hoàn tiền cho khách hàng đã thanh toán. Sự kiện đã kết thúc hoặc đã hủy không được phép hủy lại.
- **Tài khoản mẫu dùng để test:**
  - Ban tổ chức: `demo20.organizer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé | Chức năng chính | Cao |
| 2 | Không cho xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng | Kiểm tra dữ liệu | Cao |
| 3 | Không cho phép hủy sự kiện đã kết thúc | Báo lỗi | Cao |
| 4 | Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy" | Báo lỗi | Cao |
| 5 | Đóng hộp thoại xác nhận hủy bằng nút "Giữ sự kiện" thì giữ nguyên trạng thái sự kiện | Chức năng phụ | Trung bình |
| 6 | Hộp thoại xác nhận hủy hiển thị đầy đủ tên sự kiện, cảnh báo dừng bán vé và hoàn tiền | Giao diện | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức; có sự kiện đang ở trạng thái Đã duyệt (chưa đến giờ bắt đầu) và có loại vé đang mở bán. |
| **Dữ liệu đầu vào** | Lý do hủy: `Thay đổi lịch trình tổ chức đột xuất, không thể diễn ra đúng kế hoạch.` |
| **Các bước thực hiện** | 1. Mở trang **Sự kiện của tôi**, bấm **Xem chi tiết** sự kiện cần hủy.<br/>2. Bấm nút **Hủy sự kiện**.<br/>3. Nhập lý do hủy hợp lệ vào hộp thoại **Xác nhận hủy sự kiện** rồi bấm **Xác nhận hủy**. |
| **Kết quả mong đợi** | - Hộp thoại đóng lại, trạng thái sự kiện đổi sang **Đã hủy**, nút **Hủy sự kiện** biến mất và khung thông tin hủy hiển thị đúng lý do vừa nhập.<br/>- Toàn bộ loại vé của sự kiện tự động ngừng bán. |

### 2. Không cho xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng |
| **Điều kiện trước** | Đang mở hộp thoại **Xác nhận hủy sự kiện** trên trang chi tiết sự kiện Đã duyệt. |
| **Dữ liệu đầu vào** | Để trống ô lý do; hoặc nhập toàn dấu cách (`"     "`). |
| **Các bước thực hiện** | 1. Không nhập lý do và bấm **Xác nhận hủy**.<br/>2. Nhập toàn dấu cách và bấm **Xác nhận hủy**. |
| **Kết quả mong đợi** | - Không hủy sự kiện và hiện thông báo lỗi: `Vui lòng nhập lý do hủy, tối đa 255 ký tự.`<br/>- Sự kiện vẫn giữ nguyên trạng thái **Đã duyệt**. |

### 3. Không cho phép hủy sự kiện đã kết thúc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho phép hủy sự kiện đã kết thúc |
| **Điều kiện trước** | Ban tổ chức có một sự kiện đang ở trạng thái Đã kết thúc. |
| **Dữ liệu đầu vào** | Sự kiện đã kết thúc của `demo20.organizer1@example.test`. |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện đã kết thúc.<br/>2. Quan sát trạng thái và các nút thao tác trên trang. |
| **Kết quả mong đợi** | - Hiển thị trạng thái **Đã kết thúc** và không hiển thị nút **Hủy sự kiện**. |

### 4. Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy"

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy" |
| **Điều kiện trước** | Ban tổ chức có một sự kiện đã ở trạng thái Đã hủy. |
| **Dữ liệu đầu vào** | Sự kiện đã hủy của `demo20.organizer1@example.test`. |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện đã hủy.<br/>2. Quan sát trạng thái, khung thông tin hủy và các nút thao tác. |
| **Kết quả mong đợi** | - Hiển thị trạng thái **Đã hủy**, khung thông tin lý do hủy và không hiển thị nút **Hủy sự kiện**. |

### 5. Đóng hộp thoại xác nhận hủy bằng nút "Giữ sự kiện" thì giữ nguyên trạng thái sự kiện

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đóng hộp thoại xác nhận hủy bằng nút "Giữ sự kiện" thì giữ nguyên trạng thái sự kiện |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức; có sự kiện đang ở trạng thái Đã duyệt (chưa đến giờ bắt đầu). |
| **Dữ liệu đầu vào** | Lý do nhập thử: `Lý do thử nghiệm không xác nhận hủy`. |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện đang ở trạng thái **Đã duyệt** và bấm nút **Hủy sự kiện**.<br/>2. Nhập lý do thử vào ô lý do hủy.<br/>3. Bấm nút **Giữ sự kiện** trên hộp thoại xác nhận. |
| **Kết quả mong đợi** | - Hộp thoại xác nhận hủy đóng lại.<br/>- Trạng thái sự kiện vẫn giữ nguyên là **Đã duyệt**, không bị chuyển sang **Đã hủy**. |

### 6. Hộp thoại xác nhận hủy hiển thị đầy đủ tên sự kiện, cảnh báo dừng bán vé và hoàn tiền

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hộp thoại xác nhận hủy hiển thị đầy đủ tên sự kiện, cảnh báo dừng bán vé và hoàn tiền |
| **Điều kiện trước** | Đã đăng nhập tài khoản Ban tổ chức; có sự kiện đang ở trạng thái Đã duyệt. |
| **Dữ liệu đầu vào** | Sự kiện đang ở trạng thái Đã duyệt của `demo20.organizer1@example.test`. |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện cần hủy.<br/>2. Bấm nút **Hủy sự kiện** để mở hộp thoại xác nhận.<br/>3. Quan sát tiêu đề, nội dung cảnh báo và các nút thao tác trên hộp thoại. |
| **Kết quả mong đợi** | - Hộp thoại hiển thị tiêu đề **Xác nhận hủy sự kiện** cùng đúng tên sự kiện đang thao tác.<br/>- Hiển thị đầy đủ lưu ý về việc dừng bán vé và quy trình hoàn tiền.<br/>- Có đủ 2 nút thao tác: **Giữ sự kiện** và **Xác nhận hủy**. |
