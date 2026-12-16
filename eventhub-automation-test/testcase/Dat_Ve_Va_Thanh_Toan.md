# Đặt Vé Và Thanh Toán

## 1. Thông Tin Chung

- **Chức năng:** Chọn loại vé, giữ vé 5 phút, thanh toán trực tuyến qua VNPay (hoặc xác nhận ngay với vé miễn phí) và nhận vé điện tử
- **Người dùng:** Khách hàng đã đăng nhập
- **Mô tả:** Khách hàng chọn loại vé và số lượng tại trang chọn vé của sự kiện. Với vé miễn phí (`0 ₫`), hệ thống xác nhận ngay và phát hành vé điện tử mà không cần qua VNPay. Với vé có phí, khi bấm **Tiếp tục**, hệ thống tạo đơn ở trạng thái **Chờ thanh toán** và giữ vé trong 5 phút. Tại trang **Xác nhận & thanh toán**, khách hàng tích đồng ý điều khoản rồi chuyển sang cổng VNPay. Thanh toán thành công sẽ đổi đơn sang **Đã thanh toán**, trừ tồn kho và phát hành vé điện tử kèm mã QR. Nếu khách hủy giữa chừng nhưng còn hạn giữ vé thì được bấm **Thử thanh toán lại**; nếu hết thời gian giữ vé hoặc quá hạn bên VNPay thì đơn chuyển sang **Hết hạn** và trả vé về kho. Hệ thống đồng thời kiểm tra ràng buộc chọn vé (0 vé, vượt tồn kho, vé hết chỗ, sự kiện đã hủy) và tranh chấp chiếc vé cuối cùng giữa hai người.
- **Tài khoản và dữ liệu mẫu dùng để test:**
  - Khách hàng 1: `demo20.customer1@example.test` / `EventHub@123`
  - Khách hàng 2: `demo20.customer2@example.test` / `EventHub@123`
  - Sự kiện có phí: `Đêm nhạc Thành phố lên đèn` (Tiêu chuẩn: `350.000 ₫`, VIP: `700.000 ₫`, Early Bird: `280.000 ₫`)
  - Sự kiện miễn phí (`0 ₫`) và sự kiện đã hủy có sẵn trong dữ liệu mẫu
- **Kiểm thử tải riêng (JMeter):** Kịch bản 1.000 người cùng đặt khi chỉ còn 10 vé được thực hiện riêng trên Apache JMeter với file `load-test/eventhub-booking-1000-users.jmx`.

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Đặt vé và thanh toán thành công qua VNPay (1 vé) | Chức năng chính | Cao |
| 2 | Chọn nhiều loại vé cùng lúc và thanh toán thành công qua VNPay | Chức năng chính | Cao |
| 3 | Hết thời gian chờ giữ vé ở đoạn đồng ý điều khoản trước khi sang VNPay | Báo lỗi | Cao |
| 4 | Hết thời gian thanh toán bên cổng VNPay | Báo lỗi | Cao |
| 5 | Hai người cùng đặt nhưng chỉ còn 1 vé | Kiểm tra đồng thời | Cao |
| 6 | Đặt vé miễn phí được xác nhận ngay, không cần qua VNPay | Chức năng chính | Cao |
| 7 | Hủy thanh toán VNPay lần đầu rồi bấm Thử thanh toán lại thành công | Chức năng phụ | Cao |
| 8 | Kiểm tra ràng buộc chọn vé (0 vé, vượt tồn kho, vé hết chỗ và sự kiện đã hủy) | Kiểm tra dữ liệu | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Đặt vé và thanh toán thành công qua VNPay (1 vé)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đặt vé và thanh toán thành công qua VNPay (1 vé) |
| **Điều kiện trước** | Đã đăng nhập Khách hàng; sự kiện `Đêm nhạc Thành phố lên đèn` còn ít nhất 1 vé Tiêu chuẩn. |
| **Dữ liệu đầu vào** | 1 vé Tiêu chuẩn (`350.000 ₫`) |
| **Các bước thực hiện** | 1. Mở trang chọn vé của sự kiện, bấm `+` chọn 1 vé Tiêu chuẩn.<br/>2. Kiểm tra tạm tính `350.000 ₫` và bấm **Tiếp tục (1 vé)**.<br/>3. Tại trang **Xác nhận & thanh toán**, kiểm tra đồng hồ giữ vé 5 phút, tổng tiền `350.000 ₫`, nút thanh toán bị khóa khi chưa tích điều khoản.<br/>4. Tích chọn đồng ý điều khoản và bấm **Thanh toán qua VNPay** để chuyển sang cổng **VNPay Sandbox**.<br/>5. Trên cổng VNPay Sandbox, chọn **App Ngân hàng và Ví điện tử (VNPAYQR)** để mở màn hình quét mã QR, sau đó xác nhận hoàn tất thanh toán.<br/>6. Bấm **Xem vé điện tử / QR**. |
| **Kết quả mong đợi** | - Trang kết quả báo `Thanh toán thành công!` kèm nút **Xem vé điện tử / QR**.<br/>- Đơn chuyển sang **Đã thanh toán**, hiển thị đúng `1` vé điện tử có mã QR và số vé Tiêu chuẩn trong kho giảm đúng `1`. |

### 2. Chọn nhiều loại vé cùng lúc và thanh toán thành công qua VNPay

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Chọn nhiều loại vé cùng lúc và thanh toán thành công qua VNPay |
| **Điều kiện trước** | Đã đăng nhập Khách hàng; sự kiện còn đủ vé Tiêu chuẩn (`350.000 ₫`), VIP (`700.000 ₫`) và Early Bird (`280.000 ₫`). |
| **Dữ liệu đầu vào** | 2 vé Tiêu chuẩn + 1 vé VIP + 1 vé Early Bird = **4 vé**, tổng **`1.680.000 ₫`** |
| **Các bước thực hiện** | 1. Mở trang chọn vé, lần lượt chọn 2 vé Tiêu chuẩn, 1 vé VIP và 1 vé Early Bird.<br/>2. Kiểm tra thành tiền từng dòng và tổng tạm tính `1.680.000 ₫`, bấm **Tiếp tục (4 vé)**.<br/>3. Kiểm tra tổng thanh toán `1.680.000 ₫` ở trang xác nhận, tích đồng ý điều khoản và bấm **Thanh toán qua VNPay** sang cổng **VNPay Sandbox**.<br/>4. Chọn **App Ngân hàng và Ví điện tử (VNPAYQR)** mở tới màn hình quét mã QR rồi xác nhận hoàn tất thanh toán.<br/>5. Mở trang **Xem vé điện tử / QR**. |
| **Kết quả mong đợi** | - Thanh toán thành công với đúng số tiền `1.680.000 ₫`.<br/>- Phát hành đủ `4` vé điện tử kèm `4` mã QR riêng biệt; kho vé giảm đúng 2 Tiêu chuẩn, 1 VIP và 1 Early Bird. |

### 3. Hết thời gian chờ giữ vé ở đoạn đồng ý điều khoản trước khi sang VNPay

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hết thời gian chờ giữ vé ở đoạn đồng ý điều khoản trước khi sang VNPay |
| **Điều kiện trước** | Đã đăng nhập Khách hàng và tạo đơn giữ 1 vé Tiêu chuẩn. |
| **Dữ liệu đầu vào** | 1 vé Tiêu chuẩn (`350.000 ₫`), để quá thời gian giữ vé 5 phút ngay tại trang Xác nhận & thanh toán |
| **Các bước thực hiện** | 1. Chọn 1 vé Tiêu chuẩn và bấm **Tiếp tục** để vào trang xác nhận.<br/>2. Dừng ở màn hình đồng ý điều khoản cho tới khi hết hạn giữ vé 5 phút (đồng hồ về `00:00`).<br/>3. Thử tích chọn đồng ý điều khoản và kiểm tra nút **Thanh toán qua VNPay**.<br/>4. Chờ hệ thống tự dọn đơn hết hạn và kiểm tra lại trạng thái đơn + kho vé. |
| **Kết quả mong đợi** | - Hiện thông báo hết thời gian thanh toán; dù tích đồng ý điều khoản, nút **Thanh toán qua VNPay** vẫn bị khóa.<br/>- Đơn chuyển sang trạng thái **Hết hạn** kèm nút **Chọn vé lại**, không phát hành vé (`0` vé) và hoàn trả `1` vé về kho. |

### 4. Hết thời gian thanh toán bên cổng VNPay

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hết thời gian thanh toán bên cổng VNPay |
| **Điều kiện trước** | Đã đăng nhập Khách hàng, đã giữ 1 vé Tiêu chuẩn, đồng ý điều khoản và chuyển sang cổng VNPay. |
| **Dữ liệu đầu vào** | 1 vé Tiêu chuẩn (`350.000 ₫`); quá hạn thanh toán bên VNPay (VNPay trả mã hết hạn chờ thanh toán `11`) |
| **Các bước thực hiện** | 1. Ghi nhận số vé Tiêu chuẩn còn lại ban đầu.<br/>2. Chọn 1 vé Tiêu chuẩn, tích đồng ý điều khoản và bấm **Thanh toán qua VNPay**.<br/>3. Mô phỏng hết thời gian thanh toán trên cổng VNPay và nhận kết quả trả về từ VNPay. |
| **Kết quả mong đợi** | - Trang kết quả báo `Thanh toán chưa hoàn tất`, không có nút xem vé và không cho thử thanh toán lại vì đơn đã hết hạn.<br/>- Đơn đặt vé chuyển sang **Hết hạn**, không phát hành vé (`0` vé) và số vé Tiêu chuẩn trong kho được trả về đúng như ban đầu. |

### 5. Hai người cùng đặt nhưng chỉ còn 1 vé

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hai người cùng đặt nhưng chỉ còn 1 vé |
| **Điều kiện trước** | Loại vé VIP của sự kiện chỉ còn đúng `1` vé; có 2 tài khoản Khách hàng (`customer1` và `customer2`) mở trên 2 trình duyệt song song. |
| **Dữ liệu đầu vào** | Cả Khách hàng 1 và Khách hàng 2 đều chọn `1` vé VIP cuối cùng |
| **Các bước thực hiện** | 1. Khách hàng 2 mở trang chọn vé (thấy `Còn 1 vé`) và chọn 1 vé VIP nhưng chưa bấm **Tiếp tục**.<br/>2. Khách hàng 1 mở trình duyệt thứ 2, chọn chính vé VIP cuối đó và bấm **Tiếp tục** trước.<br/>3. Khách hàng 2 bấm **Tiếp tục** ngay sau đó. |
| **Kết quả mong đợi** | - Khách hàng 1 giữ vé thành công và vào trang thanh toán.<br/>- Khách hàng 2 bị chặn ngay với thông báo `Số vé còn lại không đủ. Vui lòng chọn lại số lượng.`, nhãn đổi thành `Đã hết vé`, không tạo đơn thừa và kho vé còn đúng `0` (không âm kho). |

### 6. Đặt vé miễn phí được xác nhận ngay, không cần qua VNPay

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đặt vé miễn phí được xác nhận ngay, không cần qua VNPay |
| **Điều kiện trước** | Đã đăng nhập Khách hàng; hệ thống có sự kiện mở bán vé miễn phí (`0 ₫`). |
| **Dữ liệu đầu vào** | 1 vé Tiêu chuẩn miễn phí (`0 ₫`) |
| **Các bước thực hiện** | 1. Mở trang chọn vé của sự kiện miễn phí.<br/>2. Chọn 1 vé Tiêu chuẩn, kiểm tra tạm tính hiển thị `0 ₫`.<br/>3. Bấm **Tiếp tục**. |
| **Kết quả mong đợi** | - Hệ thống bỏ qua bước xác nhận thanh toán và cổng VNPay, chuyển thẳng sang trang chi tiết đơn hàng báo `Đặt vé thành công!`.<br/>- Đơn chuyển ngay sang trạng thái **Đã thanh toán** với tổng tiền `0 ₫`, có nút **Xem vé điện tử / QR** và phát hành đủ `1` vé điện tử. |

### 7. Hủy thanh toán VNPay lần đầu rồi bấm Thử thanh toán lại thành công

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Hủy thanh toán VNPay lần đầu rồi bấm Thử thanh toán lại thành công |
| **Điều kiện trước** | Đã đăng nhập Khách hàng; sự kiện còn ít nhất 1 vé Tiêu chuẩn. |
| **Dữ liệu đầu vào** | 1 vé Tiêu chuẩn (`350.000 ₫`); lần 1 hủy trên VNPay (mã `24`), lần 2 thanh toán thành công (mã `00`) |
| **Các bước thực hiện** | 1. Chọn 1 vé Tiêu chuẩn, giữ vé, đồng ý điều khoản và chuyển sang cổng **VNPay Sandbox**.<br/>2. Hủy giao dịch trên cổng VNPay để quay lại trang kết quả.<br/>3. Kiểm tra đơn vẫn đang giữ vé, sau đó bấm nút **Thử thanh toán lại**.<br/>4. Đồng ý điều khoản, mở lại cổng VNPay Sandbox, chọn **App Ngân hàng và Ví điện tử (VNPAYQR)** tới màn hình quét mã QR rồi xác nhận thanh toán thành công cho đúng đơn cũ. |
| **Kết quả mong đợi** | - Sau lần hủy đầu tiên, trang báo `Thanh toán chưa hoàn tất`, chưa có nút xem vé nhưng có nút **Thử thanh toán lại** và đơn vẫn giữ trạng thái **Chờ thanh toán**.<br/>- Bấm **Thử thanh toán lại** mở lại đúng mã đơn đang giữ vé; thanh toán lần 2 thành công, báo `Thanh toán thành công!`, đơn sang **Đã thanh toán** và phát hành đúng `1` vé. |

### 8. Kiểm tra ràng buộc chọn vé (0 vé, vượt tồn kho, vé hết chỗ và sự kiện đã hủy)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Kiểm tra ràng buộc chọn vé (0 vé, vượt tồn kho, vé hết chỗ và sự kiện đã hủy) |
| **Điều kiện trước** | Đã đăng nhập Khách hàng; sự kiện có vé VIP còn đúng 2 vé (sau đó cho về 0 vé) và có 1 sự kiện đã bị hủy. |
| **Dữ liệu đầu vào** | Chọn `0` vé; bấm `+` `3` lần khi VIP chỉ còn `2` vé; mở sự kiện khi VIP còn `0` vé; mở trang chọn vé của sự kiện đã hủy |
| **Các bước thực hiện** | 1. Mở trang chọn vé mà chưa chọn vé nào, kiểm tra nút **Tiếp tục** và dòng nhắc nhở.<br/>2. Bấm `+` ở vé VIP 3 lần liên tiếp khi kho chỉ còn 2 vé.<br/>3. Kiểm tra lại giao diện khi vé VIP hết chỗ (`0` vé).<br/>4. Mở trực tiếp trang chọn vé của sự kiện đã bị hủy. |
| **Kết quả mong đợi** | - Khi chưa chọn vé: tổng tiền `0 ₫`, hiện nhắc chưa chọn vé và khóa nút **Tiếp tục**.<br/>- Khi VIP còn 2 vé: chỉ tăng được tối đa lên `2` rồi tự khóa nút `+`.<br/>- Khi VIP còn 0 vé: hiển thị nhãn `Đã hết vé` và khóa nút `+`.<br/>- Khi mở sự kiện đã hủy: hiện thông báo lỗi, không cho chọn vé. |
