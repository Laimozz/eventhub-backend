# UC11: Đặt Vé Và Thanh Toán

## 1. Thông Tin Use Case

- **Mã Use Case:** UC11
- **Tên Use Case:** Đặt vé và thanh toán (Book ticket & Payment)
- **Tác nhân chính (Actor):** Customer
- **Mục tiêu (Goal):** Chọn loại vé, giữ vé, thanh toán trực tuyến qua cổng VNPay và nhận vé điện tử kèm mã QR.
- **Mô tả nghiệp vụ:** Khách hàng chọn loại vé và số lượng tại màn hình **Chọn loại vé tham dự** (`/customer/events/{eventId}/book`). Khi nhấn **Tiếp tục**, hệ thống tạo booking ở trạng thái **Chờ thanh toán** (`PENDING`) và giữ vé trong **5 phút**. Tại màn hình **Xác nhận & thanh toán** (`/customer/bookings/{bookingId}/checkout`), khách hàng kiểm tra thông tin người đặt (chỉ đọc), tick xác nhận đã kiểm tra đơn hàng và nhấn **Thanh toán qua VNPay**. Booking chỉ chuyển sang **Đã thanh toán** (`PAID`) và phát hành vé điện tử kèm mã QR khi backend nhận IPN hợp lệ từ VNPay. Booking có tổng tiền `0 ₫` (vé miễn phí) được xác nhận ngay, không qua VNPay. Nếu VNPay báo thanh toán thành công sau khi booking đã hết thời gian giữ chỗ, backend ghi nhận khoản tiền, không phát hành vé và chuyển booking sang trạng thái **Chờ đối soát** (`PAYMENT_REVIEW`) để xử lý hoàn tiền.
- **Tiền điều kiện (Pre-conditions):**
  - Đã nạp `seeddata.sql`. Các sự kiện seed còn trong thời gian mở bán.
  - Khách hàng đăng nhập bằng `demo20.customer1@example.test` / `EventHub@123`.
  - Backend đã cấu hình `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`.
- **Hậu điều kiện (Post-conditions):**
  - Booking được lưu đúng trạng thái (`PENDING` / `PAID` / `EXPIRED` / `PAYMENT_REVIEW`). Kho vé (`remaining_quantity`) trừ khi giữ vé và hoàn lại khi hết hạn. Khi thanh toán thành công, phát hành đủ số vé điện tử với mã QR riêng biệt.

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

| Sự kiện | Loại vé | Đơn giá | Số lượng phát hành |
|:---|:---|---:|---:|
| Đêm nhạc Thành phố lên đèn | Tiêu chuẩn | 350.000 ₫ | 120 |
| | VIP | 700.000 ₫ | 60 |
| | Early Bird | 280.000 ₫ | 80 |
| Ngày hội Sách và Sống xanh | Tiêu chuẩn / VIP / Early Bird | 0 ₫ | 120 / 60 / 80 |

> **Cơ chế giả lập thanh toán VNPay trong bộ test tự động:**
> - Khi nhấn **Thanh toán qua VNPay**, trình duyệt gọi thật `POST /api/bookings/{bookingId}/payments/vnpay` tới backend để tạo giao dịch và nhận `paymentUrl` đã ký. Bộ test bắt lại `paymentUrl` ngay trước khi chuyển hướng sang tên miền ngoài `sandbox.vnpayment.vn` (tránh treo/kẹt tại cổng sandbox bên ngoài), sau đó dùng `VnPaySimulator` ký HMAC-SHA512 bằng `VNPAY_HASH_SECRET`, gửi **IPN** tới `/api/payments/vnpay/ipn` và mở **return URL** `/customer/payment-result?...` để kiểm chứng trọn vẹn quy trình xác nhận giao dịch của hệ thống.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC11_01** | Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ | Functional (Happy Path) | **High** |
| 2 | **TC_UC11_02** | Không thể tiếp tục khi chưa chọn loại vé nào | Validation (Negative) | **High** |
| 3 | **TC_UC11_03** | Không thể chọn vượt quá số vé còn lại trong kho | Business Rule / Boundary | **High** |
| 4 | **TC_UC11_04** | Giới hạn tối đa 100 vé cho một đơn hàng | Business Rule / Boundary | **Medium** |
| 5 | **TC_UC11_05** | Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng | Validation (Negative) | **Medium** |
| 6 | **TC_UC11_06** | Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa | Functional / UI | **Medium** |
| 7 | **TC_UC11_07** | Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay | Functional (Alternative Flow) | **Medium** |
| 8 | **TC_UC11_08** | Hủy thanh toán tại cổng VNPay | Functional (Alternative Flow) | **High** |
| 9 | **TC_UC11_09** | Hết thời gian giữ chỗ trước khi thanh toán | Business Rule / Timeout | **High** |
| 10 | **TC_UC11_10** | Hai khách hàng cùng mua vé cuối cùng (Concurrency) | Concurrency / Integrity | **High** |
| 11 | **TC_UC11_11** | Phát hành vé điện tử kèm QR sau khi thanh toán thành công | Integration | **High** |
| 12 | **TC_UC11_12** | Tổng tiền chính xác khi chọn kết hợp nhiều loại vé | Functional / Calculation | **Medium** |
| 13 | **TC_UC11_13** | VNPay báo thanh toán thành công sau khi hết hạn giữ vé → chuyển Chờ đối soát (`PAYMENT_REVIEW`) | Business Rule / Integrity | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC11_01: Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_01` |
| **Tên Test Case** | Đặt vé và thanh toán thành công qua VNPay với dữ liệu hợp lệ |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer. Sự kiện `Đêm nhạc Thành phố lên đèn` còn ít nhất 2 vé Tiêu chuẩn và 1 vé VIP. |
| **Dữ liệu đầu vào (Test Data)** | 2 × Tiêu chuẩn (350.000 ₫) + 1 × VIP (700.000 ₫) = **1.400.000 ₫**<br/>Kết quả VNPay: `vnp_ResponseCode=00`, `vnp_TransactionStatus=00` |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé của sự kiện.<br/>2. Nhấn `+` 2 lần ở vé Tiêu chuẩn và 1 lần ở vé VIP.<br/>3. Kiểm tra `Tổng tiền tạm tính` = 1.400.000 ₫, nhấn `Tiếp tục (3 vé)`.<br/>4. Tại `Xác nhận & thanh toán`, kiểm tra mã booking (`EH-xxxxxx`), đồng hồ giữ vé và `Tổng thanh toán` = 1.400.000 ₫.<br/>5. Tick xác nhận và nhấn `Thanh toán qua VNPay`.<br/>6. Giả lập VNPay gửi IPN thành công (`00`) và mở return URL trang kết quả. |
| **Kết quả mong đợi** | - Backend tạo `paymentUrl` trỏ tới VNPay với `vnp_Amount` = `140000000` (1.400.000 × 100).<br/>- IPN trả `RspCode=00`.<br/>- Trang kết quả hiển thị `Thanh toán thành công!` cùng nút `Xem vé điện tử / QR`.<br/>- Booking trạng thái `PAID`, phát hành đúng 3 vé, kho Tiêu chuẩn giảm 2 và VIP giảm 1. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_02: Không thể tiếp tục khi chưa chọn loại vé nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_02` |
| **Tên Test Case** | Không thể tiếp tục khi chưa chọn loại vé nào |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Customer, mở màn hình chọn vé của `Đêm nhạc Thành phố lên đèn`. |
| **Dữ liệu đầu vào (Test Data)** | Số lượng mọi loại vé = `0` |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Không chọn bất kỳ vé nào.<br/>3. Quan sát nút `Tiếp tục` và `Tóm tắt đơn hàng tạm tính`. |
| **Kết quả mong đợi** | - Nút hiển thị `Tiếp tục (0 vé)` và bị vô hiệu hóa.<br/>- Hiển thị thông báo `Bạn chưa chọn vé. Vui lòng chọn ít nhất một vé để tiếp tục.` và tổng tiền `0 ₫`.<br/>- Không có booking mới được tạo. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_03: Không thể chọn vượt quá số vé còn lại trong kho

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_03` |
| **Tên Test Case** | Không thể chọn vượt quá số vé còn lại trong kho |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Business Rule / Boundary |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Loại vé VIP của `Đêm nhạc Thành phố lên đèn` chỉ còn **2** vé (`remaining_quantity = 2`). |
| **Dữ liệu đầu vào (Test Data)** | Nhấn `+` ở vé VIP 3 lần |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Kiểm tra nhãn của vé VIP.<br/>3. Nhấn `+` ở vé VIP 3 lần. |
| **Kết quả mong đợi** | - Nhãn vé VIP hiển thị `Còn 2 vé`.<br/>- Sau 2 lần nhấn, nút `+` bị vô hiệu hóa, số lượng dừng ở `2` và tạm tính = `1.400.000 ₫`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_04: Giới hạn tối đa 100 vé cho một đơn hàng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_04` |
| **Tên Test Case** | Giới hạn tối đa 100 vé cho một đơn hàng |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Business Rule / Boundary |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tổng số vé còn lại của sự kiện ≥ 101 vé. |
| **Dữ liệu đầu vào (Test Data)** | Chọn tổng cộng 100 vé rồi thử chọn thêm vé thứ 101 |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé.<br/>2. Tăng số lượng vé cho đến khi tổng = 100.<br/>3. Kiểm tra nút `+` của tất cả các loại vé. |
| **Kết quả mong đợi** | - Nút hiển thị `Tiếp tục (100 vé)` và vẫn bật.<br/>- Nút `+` của mọi loại vé bị vô hiệu hóa; không thể chọn vé thứ 101. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_05: Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_05` |
| **Tên Test Case** | Không thể thanh toán khi chưa tick xác nhận kiểm tra đơn hàng |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình `Xác nhận & thanh toán` của booking `PENDING`. |
| **Dữ liệu đầu vào (Test Data)** | Checkbox xác nhận: chưa tick → tick → bỏ tick |
| **Các bước thực hiện** | 1. Quan sát trạng thái checkbox và nút `Thanh toán qua VNPay` khi vừa mở trang.<br/>2. Tick checkbox.<br/>3. Bỏ tick checkbox. |
| **Kết quả mong đợi** | - Mặc định chưa tick và nút bị vô hiệu hóa.<br/>- Khi tick: nút được bật; khi bỏ tick: nút bị vô hiệu hóa lại. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_06: Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_06` |
| **Tên Test Case** | Thông tin người đặt vé tự động lấy từ tài khoản và không cho chỉnh sửa |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Functional / UI |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình `Xác nhận & thanh toán`. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản `demo20.customer1@example.test` |
| **Các bước thực hiện** | 1. Kiểm tra mục `01 · Thông tin người đặt vé`.<br/>2. Thử nhập giá trị mới vào các ô Họ tên, SĐT, Email.<br/>3. Kiểm tra mục `02 · Phương thức thanh toán`. |
| **Kết quả mong đợi** | - Cả 3 ô hiển thị đúng thông tin tài khoản và ở chế độ `readonly`, không đổi khi gõ.<br/>- Phương thức thanh toán chỉ hiển thị duy nhất `Cổng thanh toán VNPay Sandbox`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_07: Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_07` |
| **Tên Test Case** | Đặt vé miễn phí (0 ₫) được xác nhận ngay, không chuyển sang VNPay |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Functional (Alternative Flow) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Sự kiện miễn phí `Ngày hội Sách và Sống xanh` còn vé Tiêu chuẩn. |
| **Dữ liệu đầu vào (Test Data)** | 1 × Tiêu chuẩn (`0 ₫`) |
| **Các bước thực hiện** | 1. Mở màn hình chọn vé của `Ngày hội Sách và Sống xanh`.<br/>2. Chọn 1 vé Tiêu chuẩn, kiểm tra tạm tính = `0 ₫` và nhấn `Tiếp tục (1 vé)`. |
| **Kết quả mong đợi** | - Không qua checkout/VNPay; điều hướng thẳng tới `/customer/bookings/{id}?success=1`.<br/>- Booking trạng thái `PAID`, tổng tiền `0`, phát hành ngay 1 vé điện tử. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_08: Hủy thanh toán tại cổng VNPay

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_08` |
| **Tên Test Case** | Hủy thanh toán tại cổng VNPay |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Functional (Alternative Flow) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở checkout với 1 vé Tiêu chuẩn, thời gian giữ vé vẫn còn. |
| **Dữ liệu đầu vào (Test Data)** | Kết quả VNPay khi khách hủy: `vnp_ResponseCode=24`, `vnp_TransactionStatus=02` |
| **Các bước thực hiện** | 1. Bắt đầu thanh toán VNPay.<br/>2. Giả lập VNPay gửi IPN hủy (`24`/`02`) và mở return URL.<br/>3. Nhấn `Xem chi tiết booking`. |
| **Kết quả mong đợi** | - Trang kết quả hiển thị `Thanh toán chưa hoàn tất` và nút `Thử thanh toán lại`.<br/>- Booking vẫn ở trạng thái `PENDING` (chờ thanh toán), không phát hành vé nào, kho vé tiếp tục được giữ cho tới khi hết hạn 5 phút. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_09: Hết thời gian giữ chỗ trước khi thanh toán

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_09` |
| **Tên Test Case** | Hết thời gian giữ chỗ trước khi thanh toán |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Business Rule / Timeout |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã giữ 1 vé Tiêu chuẩn ở checkout (`PENDING`); job hết hạn booking đang bật (`app.booking.expiry-enabled=true`). |
| **Dữ liệu đầu vào (Test Data)** | Lùi `bookings.expired_at` về quá khứ để mô phỏng quá 5 phút |
| **Các bước thực hiện** | 1. Ghi nhận kho vé sau khi giữ chỗ.<br/>2. Lùi `expired_at` về quá khứ và tải lại trang.<br/>3. Chờ job hết hạn cập nhật trạng thái booking. |
| **Kết quả mong đợi** | - Đồng hồ hiển thị `00:00`, nút thanh toán bị vô hiệu hóa.<br/>- Booking chuyển sang `EXPIRED` (`Hết hạn`), xuất hiện nút `Chọn vé lại` và kho vé được hoàn trả (+1 vé). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_10: Hai khách hàng cùng mua vé cuối cùng (Concurrency)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_10` |
| **Tên Test Case** | Hai khách hàng cùng mua vé cuối cùng (Concurrency) |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Concurrency / Integrity |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Vé VIP chỉ còn **1** vé; 2 trình duyệt độc lập cho `demo20.customer1@example.test` (User A) và `demo20.customer2@example.test` (User B). |
| **Dữ liệu đầu vào (Test Data)** | Cả hai cùng chọn 1 vé VIP |
| **Các bước thực hiện** | 1. User B mở chọn vé và chọn 1 vé VIP (chưa bấm Tiếp tục).<br/>2. User A chọn 1 vé VIP và bấm `Tiếp tục` trước.<br/>3. User B bấm `Tiếp tục (1 vé)`. |
| **Kết quả mong đợi** | - User A giữ vé thành công.<br/>- User B nhận lỗi `Số vé còn lại không đủ. Vui lòng chọn lại số lượng.`, không tạo booking mới, kho vé VIP dừng ở `0` (không âm). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_11: Phát hành vé điện tử kèm QR sau khi thanh toán thành công

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_11` |
| **Tên Test Case** | Phát hành vé điện tử kèm QR sau khi thanh toán thành công |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Integration |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đặt 2 vé Tiêu chuẩn và hoàn tất thanh toán VNPay (`00`). |
| **Dữ liệu đầu vào (Test Data)** | 2 × Tiêu chuẩn (350.000 ₫) |
| **Các bước thực hiện** | 1. Hoàn tất thanh toán VNPay.<br/>2. Tại trang kết quả, nhấn `Xem vé điện tử / QR`. |
| **Kết quả mong đợi** | - Mở trang vé điện tử hiển thị đúng **2** vé kèm mã QR.<br/>- Bảng `tickets` có 2 vé với `qr_token` riêng biệt. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_12: Tổng tiền chính xác khi chọn kết hợp nhiều loại vé

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_12` |
| **Tên Test Case** | Tổng tiền chính xác khi chọn kết hợp nhiều loại vé |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Functional / Calculation |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Sự kiện còn đủ vé Tiêu chuẩn (350.000 ₫), VIP (700.000 ₫), Early Bird (280.000 ₫). |
| **Dữ liệu đầu vào (Test Data)** | 3 × Tiêu chuẩn + 2 × VIP + 1 × Early Bird = **2.730.000 ₫** |
| **Các bước thực hiện** | 1. Chọn số lượng tương ứng và kiểm tra từng dòng tạm tính.<br/>2. Nhấn `Tiếp tục (6 vé)` và đối chiếu `Tổng thanh toán` tại checkout. |
| **Kết quả mong đợi** | - Tạm tính và `Tổng thanh toán` tại checkout đều bằng **2.730.000 ₫** (6 vé). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC11_13: VNPay báo thanh toán thành công sau khi hết hạn giữ vé → chuyển Chờ đối soát (`PAYMENT_REVIEW`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC11_13` |
| **Tên Test Case** | VNPay báo thanh toán thành công sau khi hết hạn giữ vé → chuyển Chờ đối soát (`PAYMENT_REVIEW`) |
| **Use Case liên quan** | UC11 – Đặt vé và thanh toán |
| **Phân loại kiểm thử** | Business Rule / Integrity |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Khách đã giữ 1 vé Tiêu chuẩn và khởi tạo giao dịch thanh toán VNPay (`PENDING`). |
| **Dữ liệu đầu vào (Test Data)** | Lùi `bookings.expired_at` về quá khứ, sau đó VNPay gửi IPN thành công (`vnp_ResponseCode=00`, `vnp_TransactionStatus=00`) |
| **Các bước thực hiện** | 1. Ghi nhận kho vé Tiêu chuẩn trước khi đặt.<br/>2. Chọn 1 vé Tiêu chuẩn, vào checkout và bắt đầu thanh toán VNPay (nhận `paymentUrl` hợp lệ).<br/>3. Mô phỏng thời gian giữ chỗ đã hết (`bookings.expired_at` lùi về quá khứ).<br/>4. Giả lập VNPay gửi IPN thanh toán thành công (`00`) đến `/api/payments/vnpay/ipn`. |
| **Kết quả mong đợi** | - Backend vẫn trả `RspCode=00` và ghi nhận giao dịch thanh toán đã thu tiền.<br/>- Booking chuyển sang trạng thái **`PAYMENT_REVIEW`** (chờ đối soát hoàn tiền), **không** phát hành vé điện tử (`0` vé).<br/>- Kho vé Tiêu chuẩn được hoàn trả về đúng số lượng ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

