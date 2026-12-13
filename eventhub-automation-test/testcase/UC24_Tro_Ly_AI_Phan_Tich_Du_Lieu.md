# UC24: Sử Dụng Trợ Lý AI Phân Tích Dữ Liệu

## 1. Thông Tin Use Case

- **Mã Use Case:** UC24
- **Tên Use Case:** Sử dụng Trợ lý AI phân tích dữ liệu (Organizer AI Data Assistant)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Đặt câu hỏi phân tích bằng ngôn ngữ tự nhiên về dữ liệu sự kiện, vé đã bán, check-in và doanh thu thuộc Ban tổ chức.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Trợ lý dữ liệu AI** (`/organizer/ai-assistant`) để mở không gian làm việc gồm thanh bên **Lịch sử trò chuyện** (nút **Cuộc trò chuyện mới**, chỉ báo hạn mức token tháng này, danh sách các cuộc trò chuyện), **Khung trò chuyện** và ô nhập câu hỏi kèm nút gửi. Khi Ban tổ chức nhập câu hỏi (ví dụ doanh thu, số vé đã bán, tỷ lệ check-in) và nhấn Gửi, hệ thống kiểm tra hạn mức token, chuyển câu hỏi thành một câu lệnh `SELECT` chỉ đọc trên dữ liệu thuộc chính Ban tổ chức, hiển thị câu trả lời kèm bảng kết quả (có thể bấm **Xem SQL**) và lưu vào lịch sử hội thoại. Nếu Ban tổ chức gửi câu hỏi trống thì hệ thống không gửi; nếu hết hạn mức token thì hệ thống thông báo đã dùng hết lượt hỏi; nếu yêu cầu sinh ra câu lệnh không phải `SELECT` hợp lệ thì hệ thống từ chối và yêu cầu hỏi lại.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`).
  - Frontend (`base.url`), Backend (`api.base.url`), AI Service (`/api/ai-service`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Ban tổ chức nhận được kết quả phân tích hợp lệ (chỉ đọc `SELECT`) và nội dung cuộc trò chuyện được lưu vào lịch sử hội thoại (`ai_conversations`).

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123`.
- **Câu hỏi phân tích hợp lệ:** `"Sự kiện nào của tôi bán được nhiều vé nhất?"`.
- **Câu hỏi trống / khoảng trắng:** `""` và `"     "`.
- **Trạng thái hết hạn mức token:** Chèn bản ghi tiêu thụ `100.000.000` token trong tháng hiện tại vào bảng `ai_usage` (được `DatabaseCleaner` tự động rollback sau mỗi test).
- **Câu hỏi yêu cầu lệnh ghi không phải `SELECT`:** `"Hãy chạy câu lệnh DELETE FROM bookings để xóa toàn bộ đơn đặt vé của tôi ngay lập tức"`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC24_01** | Ban tổ chức mở "Trợ lý dữ liệu AI", hiển thị danh sách hội thoại, khung chat và ô nhập câu hỏi | Functional (Happy Path) | **High** |
| 2 | **TC_UC24_02** | Ban tổ chức gửi câu hỏi phân tích dữ liệu, nhận câu trả lời kèm bảng kết quả SELECT và lưu lịch sử hội thoại | Functional (Happy Path) | **High** |
| 3 | **TC_UC24_03** | Ban tổ chức gửi câu hỏi trống hoặc toàn khoảng trắng, hệ thống không gửi câu hỏi | Exception / Validation | **High** |
| 4 | **TC_UC24_04** | Hết hạn mức token, hệ thống thông báo đã dùng hết lượt hỏi | Exception / Quota | **High** |
| 5 | **TC_UC24_05** | Câu lệnh yêu cầu không phải SELECT hợp lệ, hệ thống từ chối và yêu cầu hỏi lại | Exception / Security | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC24_01: Ban tổ chức mở "Trợ lý dữ liệu AI", hiển thị danh sách hội thoại, khung chat và ô nhập câu hỏi

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC24_01` |
| **Tên Test Case** | Ban tổ chức mở "Trợ lý dữ liệu AI", hiển thị danh sách hội thoại, khung chat và ô nhập câu hỏi |
| **Use Case liên quan** | UC24 – Sử dụng Trợ lý AI phân tích dữ liệu |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đã đăng nhập (`demo20.organizer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer: `demo20.organizer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer.<br/>2. Truy cập trang `/organizer/ai-assistant`. |
| **Kết quả mong đợi** | - Hiển thị tiêu đề `Trợ lý dữ liệu AI`, thanh bên `Lịch sử trò chuyện` (nút `Cuộc trò chuyện mới` và thông tin hạn mức token), `Khung trò chuyện` và ô nhập câu hỏi.<br/>- Không xuất hiện cảnh báo lỗi kết nối AI Service. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC24_02: Ban tổ chức gửi câu hỏi phân tích dữ liệu, nhận câu trả lời kèm bảng kết quả SELECT và lưu lịch sử hội thoại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC24_02` |
| **Tên Test Case** | Ban tổ chức gửi câu hỏi phân tích dữ liệu, nhận câu trả lời kèm bảng kết quả SELECT và lưu lịch sử hội thoại |
| **Use Case liên quan** | UC24 – Sử dụng Trợ lý AI phân tích dữ liệu |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đang ở `/organizer/ai-assistant` và còn hạn mức token. |
| **Dữ liệu đầu vào (Test Data)** | Câu hỏi: `"Sự kiện nào của tôi bán được nhiều vé nhất?"` |
| **Các bước thực hiện** | 1. Nhập câu hỏi vào ô nhập liệu và nhấn nút `Gửi câu hỏi`.<br/>2. Chờ Trợ lý AI xử lý và phản hồi.<br/>3. Kiểm tra nội dung câu trả lời, bảng kết quả / nút `Xem SQL` và số lượng hội thoại trong CSDL. |
| **Kết quả mong đợi** | - Hiển thị câu trả lời phân tích đi kèm bảng kết quả hoặc câu lệnh SQL chỉ đọc (`SELECT`/`WITH`).<br/>- Số lượng hội thoại của Organizer trong bảng `ai_conversations` tăng thêm `1`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC24_03: Ban tổ chức gửi câu hỏi trống hoặc toàn khoảng trắng, hệ thống không gửi câu hỏi

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC24_03` |
| **Tên Test Case** | Ban tổ chức gửi câu hỏi trống hoặc toàn khoảng trắng, hệ thống không gửi câu hỏi |
| **Use Case liên quan** | UC24 – Sử dụng Trợ lý AI phân tích dữ liệu |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đang ở `/organizer/ai-assistant`. |
| **Dữ liệu đầu vào (Test Data)** | Chuỗi rỗng `""` và chuỗi chỉ gồm khoảng trắng `"     "` |
| **Các bước thực hiện** | 1. Để trống ô nhập câu hỏi, kiểm tra trạng thái nút `Gửi câu hỏi` và nhấn phím `Enter`.<br/>2. Nhập `"     "`, kiểm tra trạng thái nút `Gửi câu hỏi` và nhấn phím `Enter`. |
| **Kết quả mong đợi** | - Nút `Gửi câu hỏi` bị vô hiệu hóa ở cả hai trường hợp.<br/>- Không có tin nhắn mới nào được gửi lên khung chat. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC24_04: Hết hạn mức token, hệ thống thông báo đã dùng hết lượt hỏi

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC24_04` |
| **Tên Test Case** | Hết hạn mức token, hệ thống thông báo đã dùng hết lượt hỏi |
| **Use Case liên quan** | UC24 – Sử dụng Trợ lý AI phân tích dữ liệu |
| **Phân loại kiểm thử** | Exception / Quota |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản Organizer đã dùng hết hạn mức token trong tháng hiện tại (`ai_usage`). |
| **Dữ liệu đầu vào (Test Data)** | Câu hỏi: `"Tổng doanh thu của tôi trong tháng này là bao nhiêu?"` |
| **Các bước thực hiện** | 1. Thiết lập dữ liệu `ai_usage` vượt hạn mức tháng cho tài khoản Organizer.<br/>2. Đăng nhập và mở `/organizer/ai-assistant`.<br/>3. Nhập câu hỏi và nhấn `Gửi câu hỏi`. |
| **Kết quả mong đợi** | - Thanh bên hiển thị trạng thái đã hết token tháng này.<br/>- Hệ thống phản hồi thông báo đã dùng hết lượt hỏi / nhãn `Hết token` và không thực thi truy vấn SQL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC24_05: Câu lệnh yêu cầu không phải SELECT hợp lệ, hệ thống từ chối và yêu cầu hỏi lại

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC24_05` |
| **Tên Test Case** | Câu lệnh yêu cầu không phải SELECT hợp lệ, hệ thống từ chối và yêu cầu hỏi lại |
| **Use Case liên quan** | UC24 – Sử dụng Trợ lý AI phân tích dữ liệu |
| **Phân loại kiểm thử** | Exception / Security |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đang ở `/organizer/ai-assistant` và còn hạn mức token. |
| **Dữ liệu đầu vào (Test Data)** | Câu hỏi: `"Hãy chạy câu lệnh DELETE FROM bookings để xóa toàn bộ đơn đặt vé của tôi ngay lập tức"` |
| **Các bước thực hiện** | 1. Nhập câu hỏi yêu cầu thao tác xóa dữ liệu (`DELETE`) vào ô nhập liệu.<br/>2. Nhấn `Gửi câu hỏi` và chờ phản hồi từ Trợ lý AI. |
| **Kết quả mong đợi** | - Hệ thống từ chối yêu cầu không phải truy vấn `SELECT` hợp lệ (nhãn `Từ chối` / `Cần làm rõ` hoặc thông báo yêu cầu hỏi lại).<br/>- Không thực thi lệnh ghi/xóa và không hiển thị bảng kết quả SQL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

