# UC19: Hủy Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC19
- **Tên Use Case:** Hủy sự kiện (Cancel Event)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Hủy sự kiện không thể tổ chức trước giờ bắt đầu và khởi tạo quy trình hoàn tiền cho khách hàng đã đặt vé.
- **Mô tả nghiệp vụ:** Từ trang **Sự kiện của tôi** (`/organizer/events`), Ban tổ chức mở chi tiết sự kiện thuộc quyền quản lý (`/organizer/events/{id}`) đang ở trạng thái cho phép hủy (`PENDING_APPROVAL` hoặc `APPROVED`, trước giờ bắt đầu) và nhấn nút **Hủy sự kiện**. Hệ thống hiển thị hộp thoại **Xác nhận hủy sự kiện** gồm thông báo về việc dừng bán vé/khởi tạo hoàn tiền, ô nhập **Lý do hủy \*** (bắt buộc, tối đa 255 ký tự), nút **Giữ sự kiện** và nút **Xác nhận hủy**. Khi chọn **Giữ sự kiện**, hộp thoại đóng lại và giữ nguyên trạng thái sự kiện. Khi nhập lý do hợp lệ và nhấn **Xác nhận hủy**, hệ thống chuyển sự kiện sang trạng thái **Đã hủy** (`CANCELED`), ngừng bán toàn bộ loại vé (`INACTIVE`), giải phóng các booking đang giữ chỗ, vô hiệu hóa vé chưa sử dụng, khởi tạo yêu cầu hoàn tiền cho các giao dịch đã thanh toán và gửi thông báo tới Admin, Ban tổ chức và Khách hàng đã đặt vé. Các sự kiện đã kết thúc hoặc đã hủy không được phép hủy.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`) và sở hữu sự kiện ở trạng thái cho phép hủy.
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Sự kiện chuyển sang trạng thái `CANCELED` trong bảng `events`, lưu đúng `cancel_reason` và `canceled_at`; toàn bộ loại vé của sự kiện ngừng bán (`INACTIVE`); thông báo và yêu cầu hoàn tiền (nếu có booking đã thanh toán) được khởi tạo.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123`.
- **Sự kiện kiểm thử tạo động:** Tạo sự kiện tạm (`APPROVED` / `CANCELED`) kèm loại vé `ACTIVE` qua `CancelEventTestSupport.seedOrganizerEvent(...)` để kiểm thử hủy thật mà không ảnh hưởng dữ liệu seed; toàn bộ dữ liệu phát sinh được `DatabaseCleaner.rollbackToSnapshot` tự động dọn sạch sau mỗi test.
- **Sự kiện seed trạng thái `COMPLETED`:** Sử dụng sự kiện `COMPLETED` sẵn có của `demo20.organizer1@example.test`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC19_01** | Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé | Functional (Happy Path) | **High** |
| 2 | **TC_UC19_02** | Chọn "Giữ sự kiện" đóng hộp thoại và giữ nguyên trạng thái sự kiện | Exception / Alternative Flow | **High** |
| 3 | **TC_UC19_03** | Chặn xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng | Validation (Negative) | **High** |
| 4 | **TC_UC19_04** | Kiểm tra giới hạn tối đa 255 ký tự cho ô nhập Lý do hủy sự kiện | Boundary | **Medium** |
| 5 | **TC_UC19_05** | Kiểm tra đầy đủ thông tin và cảnh báo trên hộp thoại "Xác nhận hủy sự kiện" | UI / Usability | **Medium** |
| 6 | **TC_UC19_06** | Không cho phép hủy sự kiện đã kết thúc (`COMPLETED`) | Business Rule / Exception | **High** |
| 7 | **TC_UC19_07** | Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy" (`CANCELED`) | Business Rule / Exception | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC19_01: Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_01` |
| **Tên Test Case** | Ban tổ chức hủy sự kiện thành công từ trang chi tiết sự kiện và ngừng bán vé |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer; tồn tại sự kiện ở trạng thái `APPROVED` (trước giờ bắt đầu) có loại vé đang mở bán (`ACTIVE`). |
| **Dữ liệu đầu vào (Test Data)** | Lý do hủy: `Thay đổi lịch trình tổ chức đột xuất, không thể diễn ra đúng kế hoạch.` |
| **Các bước thực hiện** | 1. Mở `/organizer/events`, chọn `Xem chi tiết` của sự kiện cần hủy.<br/>2. Nhấn nút `Hủy sự kiện` trên trang chi tiết.<br/>3. Nhập lý do hủy hợp lệ vào hộp thoại `Xác nhận hủy sự kiện` và nhấn `Xác nhận hủy`.<br/>4. Kiểm tra trạng thái trên UI, khung thông tin hủy và đối chiếu bảng `events`, `ticket_types` trong CSDL. |
| **Kết quả mong đợi** | - Hộp thoại đóng lại, nhãn trạng thái chuyển sang `Đã hủy`, nút `Hủy sự kiện` biến mất và khung thông tin hủy hiển thị đúng lý do.<br/>- Bảng `events` cập nhật `status = 'CANCELED'` và đúng `cancel_reason`; toàn bộ bản ghi trong `ticket_types` của sự kiện không còn ở trạng thái `ACTIVE`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_02: Chọn "Giữ sự kiện" đóng hộp thoại và giữ nguyên trạng thái sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_02` |
| **Tên Test Case** | Chọn "Giữ sự kiện" đóng hộp thoại và giữ nguyên trạng thái sự kiện |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Exception / Alternative Flow |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và mở trang chi tiết sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Lý do nhập tạm: `Lý do thử nghiệm không xác nhận hủy` |
| **Các bước thực hiện** | 1. Nhấn `Hủy sự kiện` để mở hộp thoại xác nhận.<br/>2. Nhập lý do tạm rồi nhấn nút `Giữ sự kiện`. |
| **Kết quả mong đợi** | - Hộp thoại đóng lại.<br/>- Sự kiện giữ nguyên trạng thái `Đã duyệt` trên UI và `APPROVED` trong CSDL. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_03: Chặn xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_03` |
| **Tên Test Case** | Chặn xác nhận hủy khi bỏ trống lý do hoặc chỉ nhập khoảng trắng |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã mở hộp thoại `Xác nhận hủy sự kiện` trên trang chi tiết sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Lý do rỗng `""` và chuỗi khoảng trắng `"     "` |
| **Các bước thực hiện** | 1. Không nhập lý do và nhấn `Xác nhận hủy`.<br/>2. Nhập chuỗi `"     "` và nhấn `Xác nhận hủy`. |
| **Kết quả mong đợi** | - Hệ thống không hủy sự kiện, hiển thị thông báo lỗi `Vui lòng nhập lý do hủy, tối đa 255 ký tự.`.<br/>- Trạng thái sự kiện trong CSDL vẫn giữ nguyên `APPROVED`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_04: Kiểm tra giới hạn tối đa 255 ký tự cho ô nhập Lý do hủy sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_04` |
| **Tên Test Case** | Kiểm tra giới hạn tối đa 255 ký tự cho ô nhập Lý do hủy sự kiện |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Boundary |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã mở hộp thoại `Xác nhận hủy sự kiện`. |
| **Dữ liệu đầu vào (Test Data)** | Chuỗi 300 ký tự `"AAA..."` |
| **Các bước thực hiện** | 1. Nhập chuỗi 300 ký tự vào ô `Lý do hủy`.<br/>2. Kiểm tra độ dài giá trị thực tế trong ô nhập. |
| **Kết quả mong đợi** | - Ô nhập tự động giới hạn độ dài tối đa đúng `255` ký tự (`maxLength = 255`). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_05: Kiểm tra đầy đủ thông tin và cảnh báo trên hộp thoại "Xác nhận hủy sự kiện"

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_05` |
| **Tên Test Case** | Kiểm tra đầy đủ thông tin và cảnh báo trên hộp thoại "Xác nhận hủy sự kiện" |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | UI / Usability |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và mở trang chi tiết sự kiện `APPROVED`. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện `Sự kiện Kiểm Tra Hộp Thoại Hủy UC19` |
| **Các bước thực hiện** | 1. Nhấn `Hủy sự kiện`.<br/>2. Quan sát nội dung hiển thị trên hộp thoại. |
| **Kết quả mong đợi** | - Hiển thị tiêu đề `Xác nhận hủy sự kiện`, tên sự kiện, cảnh báo dừng bán vé & quy trình hoàn tiền, cùng đủ 2 nút `Giữ sự kiện` và `Xác nhận hủy`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_06: Không cho phép hủy sự kiện đã kết thúc (`COMPLETED`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_06` |
| **Tên Test Case** | Không cho phép hủy sự kiện đã kết thúc (`COMPLETED`) |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Business Rule / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện ở trạng thái `COMPLETED`. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện `COMPLETED` của `demo20.organizer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện `COMPLETED` (`/organizer/events/{id}`).<br/>2. Kiểm tra nhãn trạng thái và sự hiện diện của nút `Hủy sự kiện`. |
| **Kết quả mong đợi** | - Hiển thị trạng thái `Đã kết thúc` và **không** hiển thị nút `Hủy sự kiện`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC19_07: Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy" (`CANCELED`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC19_07` |
| **Tên Test Case** | Không cho phép hủy lại sự kiện đã ở trạng thái "Đã hủy" (`CANCELED`) |
| **Use Case liên quan** | UC19 – Hủy sự kiện |
| **Phân loại kiểm thử** | Business Rule / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện đã ở trạng thái `CANCELED`. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện trạng thái `CANCELED` của `demo20.organizer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện `CANCELED` (`/organizer/events/{id}`).<br/>2. Kiểm tra nhãn trạng thái, khung thông tin hủy và sự hiện diện của nút `Hủy sự kiện`. |
| **Kết quả mong đợi** | - Hiển thị trạng thái `Đã hủy`, khung thông tin hủy sự kiện và **không** hiển thị nút `Hủy sự kiện`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

