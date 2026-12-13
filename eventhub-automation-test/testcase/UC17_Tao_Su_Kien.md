# UC17: Tạo Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC17
- **Tên Use Case:** Tạo sự kiện mới (Create Event)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Khởi tạo sự kiện mới qua 3 bước thiết lập và gửi hồ sơ cho Admin xét duyệt.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Tạo sự kiện mới** (`/organizer/events/new/details`) để thực hiện quy trình 3 bước:
  - **Bước 1 – Thông tin sự kiện:** nhập tên sự kiện, mô tả, tỉnh/thành phố, địa chỉ chi tiết, sức chứa dự kiến, thời gian bắt đầu/kết thúc (tương lai, kết thúc sau bắt đầu) và tải ảnh bìa/thumbnail bắt buộc; hỗ trợ **Lưu bản nháp** và **Xem trước**.
  - **Bước 2 – Danh mục & Khách mời:** chọn danh mục sự kiện có sẵn (nếu hệ thống chưa có danh mục thì hiển thị thông báo liên hệ Admin) và thêm danh sách khách mời/nghệ sĩ/diễn giả (tùy chọn).
  - **Bước 3 – Loại vé & Gửi duyệt:** cấu hình ít nhất một loại vé (tên, giá, số lượng trong giới hạn sức chứa, thời gian mở bán kết thúc trước giờ bắt đầu sự kiện, ảnh loại vé) và nhấn **Gửi Admin xét duyệt**. Hệ thống lưu sự kiện với trạng thái **Chờ duyệt** (`PENDING_APPROVAL`) và hiển thị màn hình xác nhận thành công.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`).
  - Hệ thống đã có ít nhất một danh mục sự kiện (trừ kịch bản kiểm thử không có danh mục).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Sự kiện mới được lưu vào bảng `events` với `status = 'PENDING_APPROVAL'`, kèm danh sách khách mời (`event_guests`) và loại vé (`ticket_types`) tương ứng.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123`.
- **Tài khoản Customer seed (kiểm thử phân quyền):** `demo20.customer1@example.test` / `EventHub@123`.
- **Tệp ảnh thử nghiệm:** Tệp PNG hợp lệ được sinh tự động tạm thời qua `CreateEventPage.getSamplePngPath()`.
- **Tự động dọn dẹp:** Mọi sự kiện, khách mời và loại vé tạo mới trong quá trình chạy test được `DatabaseCleaner.rollbackToSnapshot` tự động dọn sạch sau mỗi test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC17_01** | Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi Admin xét duyệt | Functional (Happy Path) | **High** |
| 2 | **TC_UC17_02** | Chặn chuyển sang Bước 2 khi bỏ trống các trường bắt buộc ở Bước 1 | Validation (Negative) | **High** |
| 3 | **TC_UC17_03** | Chặn chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc | Validation / Logic | **High** |
| 4 | **TC_UC17_04** | Chặn chuyển bước khi thời gian bắt đầu sự kiện ở quá khứ | Validation / Logic | **Medium** |
| 5 | **TC_UC17_05** | Thông báo liên hệ Admin khi hệ thống chưa có danh mục sự kiện ở Bước 2 | Exception / Business Rule | **Medium** |
| 6 | **TC_UC17_06** | Chặn gửi duyệt khi chưa thêm loại vé nào ở Bước 3 | Exception / Validation | **High** |
| 7 | **TC_UC17_07** | Chặn lưu loại vé khi thời gian kết thúc bán vé trước thời gian bắt đầu bán vé | Exception / Validation | **High** |
| 8 | **TC_UC17_08** | Cảnh báo và chặn gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm | Business Rule / Boundary | **High** |
| 9 | **TC_UC17_09** | Lưu bản nháp và mở hộp thoại Xem trước sự kiện hiển thị đúng thông tin đã nhập | UI / Usability | **Medium** |
| 10 | **TC_UC17_10** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Tạo sự kiện | Security / Authorization | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC17_01: Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi Admin xét duyệt

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_01` |
| **Tên Test Case** | Ban tổ chức tạo sự kiện mới thành công qua đủ 3 bước và gửi Admin xét duyệt |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer (`demo20.organizer1@example.test`), hệ thống có sẵn danh mục sự kiện. |
| **Dữ liệu đầu vào (Test Data)** | Tên: `Đêm nhạc Auto UC17 <timestamp>`, Thành phố: `Hồ Chí Minh`, Sức chứa: `500`, Ảnh bìa & thumbnail PNG hợp lệ<br/>Khách mời: `Nghệ sĩ Kiểm Thử` (`Ca sĩ chính`)<br/>2 loại vé: `Vé Tiêu chuẩn` (`250.000 ₫`, 200 vé) và `Vé VIP` (`500.000 ₫`, 100 vé) |
| **Các bước thực hiện** | 1. Mở `/organizer/events/new/details`, nhập đầy đủ thông tin Bước 1, tải ảnh bìa/thumbnail và nhấn `Tiếp tục: Bước 2`.<br/>2. Chọn danh mục đầu tiên, thêm 1 khách mời và nhấn `Tiếp tục: Bước 3`.<br/>3. Thêm 2 loại vé hợp lệ và nhấn `Gửi Admin xét duyệt`.<br/>4. Kiểm tra màn hình thành công và đối chiếu bảng `events`, `ticket_types` trong CSDL. |
| **Kết quả mong đợi** | - Hiển thị màn hình `Đã gửi sự kiện chờ duyệt!` kèm tên sự kiện, mã `#id` và trạng thái `Chờ duyệt`.<br/>- CSDL lưu bản ghi mới trong `events` với `status = 'PENDING_APPROVAL'` và đủ 2 bản ghi trong `ticket_types`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_02: Chặn chuyển sang Bước 2 khi bỏ trống các trường bắt buộc ở Bước 1

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_02` |
| **Tên Test Case** | Chặn chuyển sang Bước 2 khi bỏ trống các trường bắt buộc ở Bước 1 |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và mở trang `/organizer/events/new/details`. |
| **Dữ liệu đầu vào (Test Data)** | Tất cả các trường bắt buộc để trống |
| **Các bước thực hiện** | 1. Không nhập thông tin vào bất kỳ trường nào ở Bước 1.<br/>2. Nhấn nút `Tiếp tục: Bước 2`. |
| **Kết quả mong đợi** | - Không chuyển sang Bước 2.<br/>- Hiển thị banner lỗi tổng quát và thông báo lỗi tại các trường bắt buộc còn thiếu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_03: Chặn chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_03` |
| **Tên Test Case** | Chặn chuyển bước khi thời gian bắt đầu sự kiện sau thời gian kết thúc |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Validation / Logic |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và đang ở Bước 1. |
| **Dữ liệu đầu vào (Test Data)** | Thời gian bắt đầu: `NOW + 25 ngày (20:00)`<br/>Thời gian kết thúc: `NOW + 24 ngày (18:00)` (trước thời gian bắt đầu) |
| **Các bước thực hiện** | 1. Điền đầy đủ thông tin chung, ảnh bìa/thumbnail và nhập khoảng thời gian bắt đầu sau kết thúc.<br/>2. Nhấn `Tiếp tục: Bước 2`. |
| **Kết quả mong đợi** | - Hệ thống chặn chuyển sang Bước 2, hiển thị banner lỗi và thông báo lỗi thời gian kết thúc phải sau thời gian bắt đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_04: Chặn chuyển bước khi thời gian bắt đầu sự kiện ở quá khứ

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_04` |
| **Tên Test Case** | Chặn chuyển bước khi thời gian bắt đầu sự kiện ở quá khứ |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Validation / Logic |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và đang ở Bước 1. |
| **Dữ liệu đầu vào (Test Data)** | Thời gian bắt đầu: `NOW - 3 ngày (18:00)`<br/>Thời gian kết thúc: `NOW + 10 ngày (21:00)` |
| **Các bước thực hiện** | 1. Điền thông tin chung, ảnh bắt buộc và nhập thời gian bắt đầu ở quá khứ.<br/>2. Nhấn `Tiếp tục: Bước 2`. |
| **Kết quả mong đợi** | - Hệ thống chặn chuyển sang Bước 2 và hiển thị thông báo lỗi yêu cầu thời gian bắt đầu ở tương lai. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_05: Thông báo liên hệ Admin khi hệ thống chưa có danh mục sự kiện ở Bước 2

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_05` |
| **Tên Test Case** | Thông báo liên hệ Admin khi hệ thống chưa có danh mục sự kiện ở Bước 2 |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Exception / Business Rule |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Organizer; mô phỏng API danh mục `/api/categories` trả về danh sách rỗng `[]`. |
| **Dữ liệu đầu vào (Test Data)** | Danh sách danh mục rỗng `[]` |
| **Các bước thực hiện** | 1. Hoàn tất Bước 1 và chuyển sang Bước 2.<br/>2. Quan sát khu vực Danh mục sự kiện.<br/>3. Nhấn `Tiếp tục: Bước 3`. |
| **Kết quả mong đợi** | - Hiển thị thông báo `Chưa có danh mục. Vui lòng liên hệ Admin thêm danh mục trước khi tạo sự kiện.`.<br/>- Nhấn `Tiếp tục: Bước 3` bị chặn và hiển thị lỗi yêu cầu chọn danh mục. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_06: Chặn gửi duyệt khi chưa thêm loại vé nào ở Bước 3

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_06` |
| **Tên Test Case** | Chặn gửi duyệt khi chưa thêm loại vé nào ở Bước 3 |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã hoàn tất Bước 1, Bước 2 và đang ở Bước 3 với danh sách loại vé rỗng. |
| **Dữ liệu đầu vào (Test Data)** | 0 loại vé |
| **Các bước thực hiện** | 1. Hoàn tất Bước 1 và Bước 2.<br/>2. Tại Bước 3, không thêm loại vé nào và nhấn `Gửi Admin xét duyệt`. |
| **Kết quả mong đợi** | - Không gửi hồ sơ, hiển thị thông báo lỗi `Vui lòng thêm ít nhất một loại vé trước khi gửi duyệt.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_07: Chặn lưu loại vé khi thời gian kết thúc bán vé trước thời gian bắt đầu bán vé

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_07` |
| **Tên Test Case** | Chặn lưu loại vé khi thời gian kết thúc bán vé trước thời gian bắt đầu bán vé |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Exception / Validation |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đang ở Bước 3 và mở hộp thoại Thiết lập loại vé. |
| **Dữ liệu đầu vào (Test Data)** | Bắt đầu bán vé: `NOW + 10 ngày`, Kết thúc bán vé: `NOW + 5 ngày` (trước thời gian bắt đầu bán) |
| **Các bước thực hiện** | 1. Mở hộp thoại `Thêm loại vé mới`.<br/>2. Nhập tên, giá, số lượng, ảnh loại vé và khoảng thời gian bán vé không hợp lệ (`saleEnd < saleStart`).<br/>3. Nhấn `Lưu loại vé`. |
| **Kết quả mong đợi** | - Hộp thoại từ chối lưu, hiển thị thông báo lỗi yêu cầu kiểm tra lại thời gian bán vé và danh sách loại vé vẫn giữ 0 loại vé. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_08: Cảnh báo và chặn gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_08` |
| **Tên Test Case** | Cảnh báo và chặn gửi duyệt khi tổng số lượng vé vượt quá sức chứa địa điểm |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Business Rule / Boundary |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer thiết lập sức chứa địa điểm ở Bước 1 là `50` người. |
| **Dữ liệu đầu vào (Test Data)** | Sức chứa: `50` người; Loại vé cấu hình: `80` vé |
| **Các bước thực hiện** | 1. Điền Bước 1 với sức chứa `50` và chuyển đến Bước 3.<br/>2. Thêm loại vé có số lượng `80`.<br/>3. Quan sát cảnh báo tóm tắt phát hành và nhấn `Gửi Admin xét duyệt`. |
| **Kết quả mong đợi** | - Hiển thị cảnh báo `Tổng số vé vượt sức chứa. Hãy giảm số lượng vé.`.<br/>- Khi nhấn gửi duyệt, hệ thống chặn lại và thông báo `Tổng số lượng vé không được vượt quá sức chứa địa điểm.`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_09: Lưu bản nháp và mở hộp thoại Xem trước sự kiện hiển thị đúng thông tin đã nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_09` |
| **Tên Test Case** | Lưu bản nháp và mở hộp thoại Xem trước sự kiện hiển thị đúng thông tin đã nhập |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | UI / Usability |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đã đăng nhập Organizer và mở trang `/organizer/events/new/details`. |
| **Dữ liệu đầu vào (Test Data)** | Tên: `Hội thảo Công nghệ Demo UC17`, Thành phố: `Đà Nẵng`, Sức chứa: `250` |
| **Các bước thực hiện** | 1. Nhập thông tin sự kiện ở Bước 1.<br/>2. Nhấn nút `Lưu bản nháp` và kiểm tra thông báo.<br/>3. Nhấn nút `Xem trước`, kiểm tra thông tin hiển thị rồi đóng hộp thoại. |
| **Kết quả mong đợi** | - Hiển thị thông báo `Đã lưu thông tin bản nháp...`.<br/>- Hộp thoại `Xem trước sự kiện` hiển thị chính xác tên sự kiện và thành phố vừa nhập, sau đó đóng bình thường. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC17_10: Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Tạo sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC17_10` |
| **Tên Test Case** | Tài khoản không phải Ban tổ chức (Customer) không thể truy cập trang Tạo sự kiện |
| **Use Case liên quan** | UC17 – Tạo sự kiện mới |
| **Phân loại kiểm thử** | Security / Authorization |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập bằng tài khoản vai trò `CUSTOMER`. |
| **Dữ liệu đầu vào (Test Data)** | Customer: `demo20.customer1@example.test` / `EventHub@123`, URL `/organizer/events/new/details` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer.<br/>2. Truy cập trực tiếp URL `/organizer/events/new/details`. |
| **Kết quả mong đợi** | - Hệ thống từ chối quyền truy cập và tự động chuyển hướng trình duyệt ra khỏi `/organizer/events/new`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

