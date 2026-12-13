# UC23: Quản Lý Ví Và Yêu Cầu Rút Tiền

## 1. Thông Tin Use Case

- **Mã Use Case:** UC23
- **Tên Use Case:** Quản lý ví và yêu cầu rút tiền (Organizer Wallet & Withdrawal Requests)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Theo dõi doanh thu, số dư ví và tạo yêu cầu rút tiền về tài khoản ngân hàng.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Doanh thu & Rút tiền** (`/organizer/wallet`) để xem 4 thẻ chỉ số ví (**Số dư chờ xác nhận**, **Số dư khả dụng**, **Số dư đang chờ rút**, **Tổng tiền đã rút**), bảng phân tích doanh thu theo sự kiện và bảng **Lịch sử yêu cầu rút tiền** kèm các tab lọc theo trạng thái (`Tất cả`, `Chờ duyệt`, `Đã duyệt`, `Bị từ chối`, `Đã hủy`). Khi chọn **+ Tạo yêu cầu rút tiền**, hệ thống mở biểu mẫu gồm các trường: **Số tiền muốn rút (VNĐ)**, **Tên ngân hàng** và **Số tài khoản ngân hàng**. Sau khi nhập hợp lệ và nhấn **Tiếp tục kiểm tra**, hệ thống hiển thị bước **Xác nhận thông tin rút tiền** (xem trước số tiền rút, ngân hàng, số tài khoản, số dư khả dụng hiện tại và số dư còn lại sau khi rút). Khi Ban tổ chức nhấn **Xác nhận gửi yêu cầu**, hệ thống tạo yêu cầu rút tiền ở trạng thái **Chờ duyệt** (`PENDING`), trừ số tiền tương ứng khỏi **Số dư khả dụng**, cộng vào **Số dư đang chờ rút** và hiển thị thông báo thành công. Nếu Ban tổ chức chưa có doanh thu, hệ thống hiển thị số dư bằng `0 đ` và lịch sử trống; nếu số tiền `<= 0`, vượt quá số dư khả dụng, thiếu thông tin ngân hàng hoặc hủy ở bước xác nhận, hệ thống từ chối / không tạo yêu cầu.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`), có số dư khả dụng lớn hơn `0` cho luồng tạo yêu cầu rút tiền.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Yêu cầu rút tiền hợp lệ được lưu vào CSDL với trạng thái `PENDING` (*Chờ duyệt*), số dư khả dụng bị trừ tương ứng và gửi cho Admin xét duyệt.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed chính:** `demo20.organizer1@example.test` / `EventHub@123` (số dư khả dụng > 0, đã có sẵn lịch sử yêu cầu rút tiền).
- **Tài khoản Organizer tạo động (kiểm thử chưa có doanh thu):** `auto_empty_wallet_<timestamp>_<seq>@eventhub.test` / `EventHub@123` (số dư `0 đ`, lịch sử trống; được `DatabaseCleaner` tự động dọn sau mỗi test).
- **Tài khoản Customer seed (kiểm thử phân quyền):** `demo20.customer1@example.test` / `EventHub@123`.
- **Dữ liệu rút tiền hợp lệ:** Số tiền `100000` (hoặc `200000`), Ngân hàng `Vietcombank` / `Techcombank`, Số tài khoản `0071001234567` / `19031234567890`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC23_01** | Ban tổ chức xem thông tin ví (số dư khả dụng, tổng đã rút), lịch sử rút tiền và lọc theo trạng thái | Functional (Happy Path) | **High** |
| 2 | **TC_UC23_02** | Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng và tạo trạng thái Chờ duyệt | Functional (Happy Path) | **High** |
| 3 | **TC_UC23_03** | Ban tổ chức chưa có doanh thu hiển thị số dư bằng 0 và lịch sử yêu cầu rút tiền trống | Exception / Empty State | **Medium** |
| 4 | **TC_UC23_04** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng | Exception / Validation | **High** |
| 5 | **TC_UC23_05** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0 | Exception / Validation | **High** |
| 6 | **TC_UC23_06** | Tạo yêu cầu rút tiền thất bại khi Ban tổ chức nhập thiếu thông tin tài khoản ngân hàng | Exception / Validation | **High** |
| 7 | **TC_UC23_07** | Ban tổ chức hủy ở bước xem trước xác nhận, hệ thống không tạo yêu cầu rút tiền và giữ nguyên số dư | Exception / Cancel Flow | **High** |
| 8 | **TC_UC23_08** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Doanh thu & Rút tiền | Security / Authorization | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC23_01: Ban tổ chức xem thông tin ví (số dư khả dụng, tổng đã rút), lịch sử rút tiền và lọc theo trạng thái

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_01` |
| **Tên Test Case** | Ban tổ chức xem thông tin ví (số dư khả dụng, tổng đã rút), lịch sử rút tiền và lọc theo trạng thái |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer (`demo20.organizer1@example.test`) có số dư khả dụng > 0 và có lịch sử rút tiền trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer: `demo20.organizer1@example.test` / `EventHub@123`; Bộ lọc trạng thái: `Chờ duyệt`, `Tất cả` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer và truy cập `/organizer/wallet`.<br/>2. Kiểm tra 4 thẻ chỉ số ví và số lượng dòng lịch sử rút tiền so với CSDL.<br/>3. Chọn tab lọc `Chờ duyệt`, sau đó quay lại tab `Tất cả`. |
| **Kết quả mong đợi** | - Hiển thị đủ 4 thẻ chỉ số tài chính (số dư khả dụng > 0, tổng tiền đã rút hiển thị rõ).<br/>- Số dòng lịch sử ở tab `Tất cả` và tab `Chờ duyệt` khớp chính xác với CSDL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_02: Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng và tạo trạng thái Chờ duyệt

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_02` |
| **Tên Test Case** | Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng và tạo trạng thái Chờ duyệt |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập, số dư khả dụng >= `100.000 đ`. |
| **Dữ liệu đầu vào (Test Data)** | Số tiền: `100000`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567` |
| **Các bước thực hiện** | 1. Mở `/organizer/wallet` và nhấn `+ Tạo yêu cầu rút tiền`.<br/>2. Nhập số tiền, chọn ngân hàng, nhập số tài khoản và nhấn `Tiếp tục kiểm tra`.<br/>3. Kiểm tra màn hình xem trước `Xác nhận thông tin rút tiền` (số tiền, ngân hàng, số tài khoản, số dư còn lại sau khi rút).<br/>4. Nhấn `Xác nhận gửi yêu cầu`. |
| **Kết quả mong đợi** | - Hiển thị thông báo tạo yêu cầu rút tiền thành công và đóng modal.<br/>- CSDL ghi nhận thêm 1 yêu cầu rút tiền mới ở trạng thái `PENDING` (*Chờ duyệt*), `available_balance` giảm `100.000 đ` và `withdrawal_pending_balance` tăng `100.000 đ`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_03: Ban tổ chức chưa có doanh thu hiển thị số dư bằng 0 và lịch sử yêu cầu rút tiền trống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_03` |
| **Tên Test Case** | Ban tổ chức chưa có doanh thu hiển thị số dư bằng 0 và lịch sử yêu cầu rút tiền trống |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tạo tài khoản Organizer mới chưa có doanh thu và chưa có yêu cầu rút tiền nào. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer mới: `auto_empty_wallet_<timestamp>_<seq>@eventhub.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer mới.<br/>2. Truy cập `/organizer/wallet`. |
| **Kết quả mong đợi** | - Hiển thị **Số dư khả dụng** bằng `0 đ` và **Tổng tiền đã rút** bằng `0 đ`.<br/>- Bảng lịch sử yêu cầu rút tiền hiển thị 0 dòng kèm thông báo trạng thái trống. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_04: Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_04` |
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập và mở modal `+ Tạo yêu cầu rút tiền`. |
| **Dữ liệu đầu vào (Test Data)** | Số tiền: `số dư khả dụng + 1.000.000 đ`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567` |
| **Các bước thực hiện** | 1. Nhập số tiền vượt quá số dư khả dụng, chọn ngân hàng và nhập số tài khoản.<br/>2. Nhấn `Tiếp tục kiểm tra`. |
| **Kết quả mong đợi** | - Hiển thị thông báo lỗi vượt quá số dư khả dụng.<br/>- Modal không chuyển sang bước xác nhận và CSDL không phát sinh yêu cầu mới. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_05: Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_05` |
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0 |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập và mở modal `+ Tạo yêu cầu rút tiền`. |
| **Dữ liệu đầu vào (Test Data)** | Số tiền: `0` và `-100000`; Ngân hàng: `Vietcombank`; Số tài khoản: `0071001234567` |
| **Các bước thực hiện** | 1. Nhập số tiền `0`, chọn ngân hàng, nhập số tài khoản và nhấn `Tiếp tục kiểm tra`.<br/>2. Đổi số tiền thành `-100000` và nhấn `Tiếp tục kiểm tra`. |
| **Kết quả mong đợi** | - Cả hai lần đều bị chặn kiểm tra hợp lệ (validation HTML5 hoặc thông báo lỗi), modal không chuyển sang bước xác nhận và CSDL không tạo yêu cầu mới. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_06: Tạo yêu cầu rút tiền thất bại khi Ban tổ chức nhập thiếu thông tin tài khoản ngân hàng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_06` |
| **Tên Test Case** | Tạo yêu cầu rút tiền thất bại khi Ban tổ chức nhập thiếu thông tin tài khoản ngân hàng |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập và mở modal `+ Tạo yêu cầu rút tiền`. |
| **Dữ liệu đầu vào (Test Data)** | Số tiền: `100000`; Ngân hàng: `Vietcombank`; Số tài khoản: rỗng (`""`) và chỉ chứa khoảng trắng (`"     "`) |
| **Các bước thực hiện** | 1. Nhập số tiền hợp lệ, để trống ô số tài khoản và nhấn `Tiếp tục kiểm tra`.<br/>2. Nhập chuỗi khoảng trắng vào ô số tài khoản và nhấn `Tiếp tục kiểm tra`. |
| **Kết quả mong đợi** | - Khi để trống: HTML5 `required` đánh dấu ô số tài khoản không hợp lệ và chặn submit.<br/>- Khi nhập khoảng trắng: hệ thống hiển thị lỗi yêu cầu nhập số tài khoản ngân hàng.<br/>- Modal không chuyển sang bước xác nhận và CSDL không tạo yêu cầu mới. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_07: Ban tổ chức hủy ở bước xem trước xác nhận, hệ thống không tạo yêu cầu rút tiền và giữ nguyên số dư

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_07` |
| **Tên Test Case** | Ban tổ chức hủy ở bước xem trước xác nhận, hệ thống không tạo yêu cầu rút tiền và giữ nguyên số dư |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Exception / Cancel Flow |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập và mở modal `+ Tạo yêu cầu rút tiền`. |
| **Dữ liệu đầu vào (Test Data)** | Số tiền: `200000`; Ngân hàng: `Techcombank`; Số tài khoản: `19031234567890` |
| **Các bước thực hiện** | 1. Nhập thông tin rút tiền hợp lệ và nhấn `Tiếp tục kiểm tra` để tới bước `Xác nhận thông tin rút tiền`.<br/>2. Nhấn `Quay lại sửa` và đóng modal mà không nhấn `Xác nhận gửi yêu cầu`. |
| **Kết quả mong đợi** | - Modal đóng lại, hệ thống không tạo yêu cầu rút tiền mới.<br/>- Số dư khả dụng, số dư đang chờ rút và tổng số yêu cầu trong CSDL giữ nguyên như ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC23_08: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Doanh thu & Rút tiền

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC23_08` |
| **Tên Test Case** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Doanh thu & Rút tiền |
| **Use Case liên quan** | UC23 – Quản lý ví và yêu cầu rút tiền |
| **Phân loại kiểm thử** | Security / Authorization |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập tài khoản Customer (`demo20.customer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | URL mục tiêu: `/organizer/wallet` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Điều hướng trực tiếp đến `/organizer/wallet`. |
| **Kết quả mong đợi** | - Hệ thống chặn truy cập hoặc chuyển hướng ra khỏi `/organizer/wallet`, không hiển thị trang Doanh thu & Quản lý số dư của Ban tổ chức. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

