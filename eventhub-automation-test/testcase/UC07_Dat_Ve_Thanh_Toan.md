# UC07: Đặt Vé Thanh Toán

## 1. Thông Tin Use Case

- **Mã Use Case:** UC07
- **Tên Use Case:** Đặt vé và thanh toán (Book ticket & Payment)
- **Tác nhân chính (Actor):** Customer
- **Mô tả nghiệp vụ:** Khách hàng chọn loại vé và số lượng tại màn hình **Chọn loại vé tham dự** (`/customer/events/{eventId}/book`). Khi nhấn **Tiếp tục**, hệ thống tạo booking ở trạng thái **Chờ thanh toán** (PENDING) và giữ vé trong **5 phút**. Tại màn hình **Xác nhận & thanh toán** (`/customer/bookings/{bookingId}/checkout`), khách hàng kiểm tra thông tin rồi chuyển sang cổng **VNPay Sandbox**. Booking chỉ chuyển sang **Đã thanh toán** (PAID) và phát hành vé điện tử khi backend nhận IPN thành công từ VNPay. Booking có tổng tiền 0 ₫ (vé miễn phí) được xác nhận ngay, không qua VNPay.
- **Tiền điều kiện (Pre-conditions):**
  - Đã nạp `seeddata.sql`. Các sự kiện seed còn trong thời gian mở bán (ngày diễn ra được tính tương đối theo ngày nạp seed).
  - Khách hàng đăng nhập bằng `demo20.customer1@example.test` / `EventHub@123`.
  - Backend đã cấu hình `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET` (môi trường VNPay Sandbox).
- **Hậu điều kiện (Post-conditions):** Booking được lưu với trạng thái tương ứng (PENDING / PAID / EXPIRED). Kho vé (`remaining_quantity`) bị trừ khi giữ vé và được hoàn lại khi booking hết hạn. Khi thanh toán thành công, mỗi vé được phát hành kèm mã QR và hệ thống gửi email xác nhận.

### Quy tắc nghiệp vụ được kiểm thử

| Mã | Quy tắc | Nguồn |
|:---|:---|:---|
| BR1 | Phải chọn ít nhất 1 vé mới được tiếp tục | `SelectTicketsPage.tsx` |
| BR2 | Số vé chọn của mỗi loại không vượt quá số vé còn lại | `SelectTicketsPage.tsx`, `BookingService` (`Not enough tickets available`) |
| BR3 | Mỗi đơn hàng tối đa **100 vé** | `SelectTicketsPage.tsx` (`count >= 100`), `CreateBookingRequest` (`@Max(100)`) |
| BR4 | Thời gian giữ vé là **5 phút** (`app.booking.hold-ttl=5m`) và không gia hạn khi tải lại trang | `application.properties`, `HoldNotice` |
| BR5 | Thông tin người đặt vé lấy từ tài khoản, ở chế độ chỉ đọc | `BookingCheckoutPage.tsx` |
| BR6 | Phương thức thanh toán duy nhất là VNPay Sandbox, không có bước chọn phương thức | `BookingCheckoutPage.tsx` |
| BR7 | Phải tick xác nhận đã kiểm tra đơn hàng thì nút **Thanh toán qua VNPay** mới được bật | `BookingCheckoutPage.tsx` |
| BR8 | Chỉ IPN hợp lệ từ VNPay mới xác nhận thanh toán; redirect trả về chỉ để hiển thị kết quả | `BookingService.processIpn / paymentReturn` |
| BR9 | Giữ vé có khóa theo sự kiện, không bán vượt số vé còn lại khi nhiều người mua cùng lúc | `BookingService` (`lockEvent`) |

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

| Sự kiện | Loại vé | Đơn giá | Số lượng phát hành |
|:---|:---|---:|---:|
| Đêm nhạc Thành phố lên đèn | Tiêu chuẩn | 350.000 ₫ | 120 |
| | VIP | 700.000 ₫ | 60 |
| | Early Bird | 280.000 ₫ | 80 |
| Ngày hội Sách và Sống xanh | Tiêu chuẩn / VIP / Early Bird | 0 ₫ | 120 / 60 / 80 |

> **Ghi chú tự động hóa:**
> - VNPay Sandbox là hệ thống bên ngoài. Bộ test tự động không nhập thẻ trên trang VNPay. Thay vào đó, test lấy tham số từ URL thanh toán do EventHub tạo, gửi **IPN đã ký HMAC-SHA512** bằng `VNPAY_HASH_SECRET` tới `/api/payments/vnpay/ipn`, rồi mở **return URL** đã ký. Cách này kiểm tra đúng luồng xác thực chữ ký của backend mà không phát sinh giao dịch thật.
> - Một số tiền điều kiện (số vé còn lại, hết thời gian giữ vé) được thiết lập trực tiếp trong CSDL. `DatabaseCleaner` khôi phục dữ liệu và tính lại kho vé sau mỗi test.

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC07_01** | Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ | Functional (Happy Path) | **High** |
| 2 | **TC_UC07_02** | Không thể tiếp tục khi chưa chọn loại vé nào | Validation (Negative) | **High** |
| 3 | **TC_UC07_03** | Không thể chọn vượt quá số vé còn lại trong kho | Business Rule / Boundary | **High** |
| 4 | **TC_UC07_04** | Giới hạn tối đa 100 vé cho một đơn hàng | Business Rule / Boundary | **Medium** |
| 5 | **TC_UC07_05** | Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng | Validation (Negative) | **Medium** |
| 6 | **TC_UC07_06** | Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa | Functional / UI | **Medium** |
| 7 | **TC_UC07_07** | Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay | Functional (Alternative Flow) | **Medium** |
| 8 | **TC_UC07_08** | Hủy thanh toán tại cổng VNPay | Functional (Alternative Flow) | **High** |
| 9 | **TC_UC07_09** | Hết thời gian giữ chỗ trước khi thanh toán | Business Rule / Timeout | **High** |
| 10 | **TC_UC07_10** | Hai khách hàng cùng mua vé cuối cùng (Concurrency) | Concurrency / Integrity | **High** |
| 11 | **TC_UC07_11** | Phát hành vé điện tử kèm QR và email xác nhận sau khi thanh toán thành công | Integration | **High** |
| 12 | **TC_UC07_12** | Tổng tiền chính xác khi chọn kết hợp nhiều loại vé | Functional / Calculation | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC07_01: Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_01` |
| **Tên Test Case** | Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer. Sự kiện 'Đêm nhạc Thành phố lên đèn' còn ít nhất 2 vé Tiêu chuẩn và 1 vé VIP. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện: 'Đêm nhạc Thành phố lên đèn'<br/>2 × Tiêu chuẩn (350.000 ₫) = 700.000 ₫<br/>1 × VIP (700.000 ₫) = 700.000 ₫<br/>Tổng tiền: **1.400.000 ₫**<br/>Kết quả VNPay: `vnp_ResponseCode=00`, `vnp_TransactionStatus=00` |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé của sự kiện.<br/>2. Nhấn '+' 2 lần ở vé Tiêu chuẩn và 1 lần ở vé VIP.<br/>3. Kiểm tra 'Tổng tiền tạm tính' = 1.400.000 ₫, nhấn 'Tiếp tục (3 vé)'.<br/>4. Tại màn hình 'Xác nhận & thanh toán', kiểm tra mã booking (EH-xxxxxx), đồng hồ giữ vé và 'Tổng thanh toán' = 1.400.000 ₫.<br/>5. Tick ô 'Tôi đã kiểm tra sự kiện, loại vé, số lượng và tổng tiền thanh toán.', nhấn 'Thanh toán qua VNPay'.<br/>6. Hệ thống chuyển hướng sang cổng VNPay Sandbox; VNPay gửi IPN thành công và chuyển trình duyệt về trang kết quả. |
| **Kết quả mong đợi** | - Bước 6: URL thanh toán trỏ tới `sandbox.vnpayment.vn` với `vnp_Amount` = 140000000 (1.400.000 ₫ × 100).<br/>- Backend trả IPN `RspCode=00`.<br/>- Trang kết quả hiển thị 'Thanh toán thành công!' cùng nút 'Xem vé điện tử / QR'.<br/>- Booking có trạng thái PAID; phát hành đúng 3 vé.<br/>- Số vé còn lại của Tiêu chuẩn giảm 2, của VIP giảm 1 so với trước khi đặt. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_02: Không thể tiếp tục khi chưa chọn loại vé nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_02` |
| **Tên Test Case** | Không thể tiếp tục khi chưa chọn loại vé nào |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer, đang ở màn hình chọn vé của 'Đêm nhạc Thành phố lên đèn'. |
| **Dữ liệu đầu vào (Test Data)** | Số lượng của mọi loại vé = 0 |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Không nhấn '+' ở bất kỳ loại vé nào.<br/>3. Quan sát nút 'Tiếp tục' và phần 'Tóm tắt đơn hàng tạm tính'. |
| **Kết quả mong đợi** | - Nút hiển thị 'Tiếp tục (0 vé)' và bị vô hiệu hóa.<br/>- Hiển thị thông báo: 'Bạn chưa chọn vé. Vui lòng chọn ít nhất một vé để tiếp tục.'<br/>- 'Tổng tiền tạm tính' = 0 ₫.<br/>- Không có booking mới nào được tạo. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_03: Không thể chọn vượt quá số vé còn lại trong kho

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_03` |
| **Tên Test Case** | Không thể chọn vượt quá số vé còn lại trong kho |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Business Rule / Boundary |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Loại vé VIP của 'Đêm nhạc Thành phố lên đèn' chỉ còn **2** vé (thiết lập `remaining_quantity = 2` trong CSDL). |
| **Dữ liệu đầu vào (Test Data)** | Nhấn '+' ở vé VIP 3 lần |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Kiểm tra nhãn của vé VIP.<br/>3. Nhấn '+' ở vé VIP 3 lần. |
| **Kết quả mong đợi** | - Nhãn vé VIP hiển thị 'Còn 2 vé'.<br/>- Sau 2 lần nhấn, nút '+' của vé VIP bị vô hiệu hóa; số lượng VIP dừng ở **2**, không thể lên 3.<br/>- 'Tổng tiền tạm tính' = 1.400.000 ₫. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_04: Giới hạn tối đa 100 vé cho một đơn hàng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_04` |
| **Tên Test Case** | Giới hạn tối đa 100 vé cho một đơn hàng |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Business Rule / Boundary |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tổng số vé còn lại của 'Đêm nhạc Thành phố lên đèn' từ 101 vé trở lên. |
| **Dữ liệu đầu vào (Test Data)** | Chọn lần lượt Tiêu chuẩn, VIP, Early Bird cho tới khi tổng đạt 100 vé, sau đó thử chọn thêm vé thứ 101 |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Nhấn '+' ở các loại vé cho tới khi tổng số vé = 100.<br/>3. Thử nhấn '+' ở các loại vé còn vé. |
| **Kết quả mong đợi** | - Nút hiển thị 'Tiếp tục (100 vé)' và vẫn được bật.<br/>- Khi tổng đạt 100, nút '+' của **mọi** loại vé bị vô hiệu hóa; không thể chọn vé thứ 101. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_05: Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_05` |
| **Tên Test Case** | Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã chọn 1 vé Tiêu chuẩn và đang ở màn hình 'Xác nhận & thanh toán' (booking PENDING). |
| **Dữ liệu đầu vào (Test Data)** | Checkbox 'Tôi đã kiểm tra sự kiện, loại vé, số lượng và tổng tiền thanh toán.': chưa tick → tick → bỏ tick |
| **Các bước thực hiện** | 1. Quan sát checkbox và nút 'Thanh toán qua VNPay' khi vừa mở trang.<br/>2. Tick checkbox.<br/>3. Bỏ tick checkbox. |
| **Kết quả mong đợi** | - Bước 1: checkbox mặc định chưa tick, nút 'Thanh toán qua VNPay' bị vô hiệu hóa.<br/>- Bước 2: nút được bật.<br/>- Bước 3: nút bị vô hiệu hóa trở lại.<br/>- Trình duyệt vẫn ở trang checkout, không chuyển sang VNPay. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_06: Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_06` |
| **Tên Test Case** | Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Functional / UI |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình 'Xác nhận & thanh toán' của booking vừa tạo. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản: `demo20.customer1@example.test`<br/>Họ tên, số điện thoại: lấy từ bảng `users` |
| **Các bước thực hiện** | 1. Quan sát mục '01 · Thông tin người đặt vé'.<br/>2. Thử gõ nội dung mới vào các ô Họ và tên, Số điện thoại, Email tài khoản.<br/>3. Quan sát mục '02 · Phương thức thanh toán'. |
| **Kết quả mong đợi** | - Họ và tên, Số điện thoại, Email tài khoản hiển thị đúng thông tin tài khoản đang đăng nhập.<br/>- Cả 3 ô ở chế độ chỉ đọc (`readonly`); giá trị không đổi sau khi gõ.<br/>- Phương thức thanh toán hiển thị duy nhất 'Cổng thanh toán VNPay Sandbox', không có lựa chọn phương thức nào khác. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_07: Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_07` |
| **Tên Test Case** | Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Functional (Alternative Flow) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Sự kiện miễn phí 'Ngày hội Sách và Sống xanh' còn vé Tiêu chuẩn. |
| **Dữ liệu đầu vào (Test Data)** | 1 × Tiêu chuẩn (0 ₫) |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé của 'Ngày hội Sách và Sống xanh'.<br/>2. Chọn 1 vé Tiêu chuẩn, kiểm tra 'Tổng tiền tạm tính' = 0 ₫.<br/>3. Nhấn 'Tiếp tục (1 vé)'. |
| **Kết quả mong đợi** | - Hệ thống không mở trang checkout, không chuyển sang VNPay; điều hướng tới `/customer/bookings/{id}?success=1`.<br/>- Hiển thị 'Đặt vé thành công!' và 'Vé miễn phí của bạn đã được phát hành...'; trạng thái 'Đã thanh toán'; có nút 'Xem vé điện tử / QR'.<br/>- Booking PAID với tổng tiền 0; phát hành 1 vé. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_08: Hủy thanh toán tại cổng VNPay

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_08` |
| **Tên Test Case** | Hủy thanh toán tại cổng VNPay |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Functional (Alternative Flow) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã chọn 1 vé Tiêu chuẩn, tick xác nhận và nhấn 'Thanh toán qua VNPay'; thời gian giữ vé vẫn còn. |
| **Dữ liệu đầu vào (Test Data)** | Kết quả VNPay khi khách hủy giao dịch: `vnp_ResponseCode=24`, `vnp_TransactionStatus=02` |
| **Các bước thực hiện** | 1. Tại cổng VNPay, khách hàng nhấn 'Hủy thanh toán'.<br/>2. VNPay gửi IPN hủy và chuyển trình duyệt về trang kết quả của EventHub.<br/>3. Nhấn 'Xem chi tiết booking'. |
| **Kết quả mong đợi** | - Trang kết quả hiển thị 'Thanh toán chưa hoàn tất' và 'Giao dịch đã bị hủy hoặc chưa thành công...', có nút 'Thử thanh toán lại'.<br/>- Booking vẫn ở trạng thái 'Chờ thanh toán', chi tiết booking có nút 'Tiếp tục thanh toán'; không phát hành vé nào.<br/>- Vé tiếp tục được giữ cho tới khi hết 5 phút (số vé còn lại không đổi), để khách có thể thanh toán lại. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_09: Hết thời gian giữ chỗ trước khi thanh toán

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_09` |
| **Tên Test Case** | Hết thời gian giữ chỗ trước khi thanh toán |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Business Rule / Timeout |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã chọn 1 vé Tiêu chuẩn và đang ở màn hình 'Xác nhận & thanh toán', chưa bắt đầu thanh toán. Job hết hạn booking đang bật (`app.booking.expiry-enabled=true`, chu kỳ 30 giây). |
| **Dữ liệu đầu vào (Test Data)** | Thời hạn giữ vé (`bookings.expired_at`) được lùi về quá khứ để mô phỏng việc chờ quá 5 phút |
| **Các bước thực hiện** | 1. Ghi nhận số vé Tiêu chuẩn còn lại sau khi giữ vé.<br/>2. Chờ tới khi hết thời gian giữ vé.<br/>3. Tick xác nhận và thử nhấn 'Thanh toán qua VNPay'.<br/>4. Chờ hệ thống cập nhật trạng thái booking. |
| **Kết quả mong đợi** | - Đồng hồ hiển thị '00:00' với nội dung 'Đã hết thời gian thanh toán'.<br/>- Nút 'Thanh toán qua VNPay' bị vô hiệu hóa kể cả khi đã tick xác nhận.<br/>- Booking chuyển sang 'Hết hạn' (EXPIRED); xuất hiện nút 'Chọn vé lại'.<br/>- Vé đã giữ được hoàn trả: số vé Tiêu chuẩn còn lại tăng thêm 1. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_10: Hai khách hàng cùng mua vé cuối cùng (Concurrency)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_10` |
| **Tên Test Case** | Hai khách hàng cùng mua vé cuối cùng (Concurrency) |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Concurrency / Integrity |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Loại vé VIP của 'Đêm nhạc Thành phố lên đèn' chỉ còn **1** vé. Hai trình duyệt độc lập: User A `demo20.customer1@example.test`, User B `demo20.customer2@example.test`. |
| **Dữ liệu đầu vào (Test Data)** | Mỗi người chọn 1 vé VIP |
| **Các bước thực hiện** | 1. User B mở màn hình chọn vé (VIP hiển thị 'Còn 1 vé') và chọn 1 vé VIP, chưa nhấn Tiếp tục.<br/>2. User A ở trình duyệt khác chọn 1 vé VIP và nhấn 'Tiếp tục' trước.<br/>3. User B nhấn 'Tiếp tục (1 vé)' trên trang đã mở từ trước. |
| **Kết quả mong đợi** | - User A giữ vé thành công và vào trang 'Xác nhận & thanh toán'.<br/>- User B nhận thông báo lỗi: 'Số vé còn lại không đủ. Vui lòng chọn lại số lượng.'; trang tự tải lại, vé VIP hiển thị 'Đã hết vé'.<br/>- User B không có booking mới; số vé VIP còn lại = 0, không bị âm (không overselling). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_11: Phát hành vé điện tử kèm QR và email xác nhận sau khi thanh toán thành công

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_11` |
| **Tên Test Case** | Phát hành vé điện tử kèm QR và email xác nhận sau khi thanh toán thành công |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Integration |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đặt 2 vé Tiêu chuẩn và thanh toán thành công qua VNPay (IPN `00`). Backend bật `app.payment-email.enabled=true` và đã cấu hình SMTP. |
| **Dữ liệu đầu vào (Test Data)** | 2 × Tiêu chuẩn (350.000 ₫), email người mua: `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Hoàn tất thanh toán.<br/>2. Tại trang kết quả, nhấn 'Xem vé điện tử / QR'.<br/>3. Kiểm tra hộp thư của email người mua. |
| **Kết quả mong đợi** | - Mở trang vé điện tử của booking, hiển thị **2** vé, mỗi vé có mã QR riêng ('QUÉT MÃ ĐỂ VÀO CỔNG').<br/>- CSDL có 2 vé với mã vé và `qr_token` khác nhau.<br/>- Email tiêu đề 'EventHub \| Thanh toán thành công cho đơn #{bookingId}' gồm: mã đơn, tên sự kiện, số tiền 700.000 VND, mã giao dịch VNPay, thời gian thanh toán và link 'Xem vé điện tử'. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated (phần vé/QR); kiểm tra hộp thư thực hiện thủ công |

### TC_UC07_12: Tổng tiền chính xác khi chọn kết hợp nhiều loại vé

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_12` |
| **Tên Test Case** | Tổng tiền chính xác khi chọn kết hợp nhiều loại vé |
| **Use Case liên quan** | UC07 - Đặt vé và thanh toán (Book ticket & Payment) |
| **Phân loại kiểm thử** | Functional / Calculation |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | 'Đêm nhạc Thành phố lên đèn' còn đủ vé: Tiêu chuẩn 350.000 ₫, VIP 700.000 ₫, Early Bird 280.000 ₫. |
| **Dữ liệu đầu vào (Test Data)** | 3 × Tiêu chuẩn = 1.050.000 ₫<br/>2 × VIP = 1.400.000 ₫<br/>1 × Early Bird = 280.000 ₫ |
| **Các bước thực hiện** | 1. Tăng số lượng: Tiêu chuẩn = 3, VIP = 2, Early Bird = 1.<br/>2. Quan sát từng dòng trong 'Tóm tắt đơn hàng tạm tính' và 'Tổng tiền tạm tính'.<br/>3. Nhấn 'Tiếp tục (6 vé)' và quan sát 'Tổng thanh toán' tại trang checkout. |
| **Kết quả mong đợi** | - Các dòng tạm tính: '3 × Tiêu chuẩn' 1.050.000 ₫, '2 × VIP' 1.400.000 ₫, '1 × Early Bird' 280.000 ₫.<br/>- Nút hiển thị 'Tiếp tục (6 vé)'; 'Tổng tiền tạm tính' = **2.730.000 ₫**.<br/>- 'Tổng thanh toán' tại checkout (giá do backend xác nhận) cũng bằng 2.730.000 ₫. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
