# UC18: Xem Và Chỉnh Sửa Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC18
- **Tên Use Case:** Xem và chỉnh sửa sự kiện (View & Edit Event)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Theo dõi danh sách sự kiện đã tạo, xem chi tiết và cập nhật thông tin sự kiện để gửi Admin duyệt lại.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Sự kiện của tôi** (`/organizer/events`) để xem toàn bộ sự kiện do mình tạo, kèm thống kê trạng thái, bộ lọc theo trạng thái (**Tất cả**, **Chờ duyệt**, **Đã duyệt**, **Bị từ chối**, **Đang diễn ra**, **Đã kết thúc**, **Chờ hủy**, **Đã hủy**) và ô tìm kiếm theo tên sự kiện. Khi chọn một sự kiện, hệ thống mở trang chi tiết (`/organizer/events/{id}`). Với sự kiện đang ở trạng thái **Chờ duyệt**, **Đã duyệt** hoặc **Bị từ chối** và chưa đến thời gian bắt đầu, Ban tổ chức có thể nhấn **Chỉnh sửa thông tin** để mở biểu mẫu 3 bước có sẵn dữ liệu hiện tại, cập nhật thông tin rồi nhấn **Lưu và gửi duyệt lại**. Hệ thống lưu thay đổi, chuyển sự kiện về trạng thái **Chờ duyệt** (`PENDING_APPROVAL`) và hiển thị thông báo thành công. Các sự kiện đã kết thúc, đang chờ hủy, đã hủy hoặc đã quá giờ bắt đầu không được phép chỉnh sửa.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`) và có sự kiện đã tạo (trừ kịch bản kiểm thử danh sách trống).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Thông tin sự kiện được cập nhật trong bảng `events` và trạng thái sự kiện chuyển về `PENDING_APPROVAL` chờ Admin xét duyệt lại.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123` (có sẵn các sự kiện `APPROVED` tương lai, `COMPLETED`, `PENDING_CANCELLATION`).
- **Tài khoản Organizer tạo động (kiểm thử danh sách sự kiện trống):** `auto_empty_org_<timestamp>@eventhub.test` / `EventHub@123` (được `DatabaseCleaner` tự động dọn sau mỗi test).
- **Khôi phục sự kiện seed:** Sự kiện được chỉnh sửa trong `TC_UC18_04` được `EditEventTestSupport` tự động khôi phục nguyên trạng (`name`, `description`, `status`, `ticket_types.status`) sau khi kết thúc test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC18_01** | Ban tổ chức xem danh sách "Sự kiện của tôi" và kiểm tra thông tin hiển thị trên thẻ sự kiện | Functional (Happy Path) | **High** |
| 2 | **TC_UC18_02** | Tìm kiếm, lọc sự kiện theo trạng thái và hiển thị danh sách trống khi không khớp | Functional / Exception | **High** |
| 3 | **TC_UC18_03** | Hiển thị danh sách trống khi Ban tổ chức chưa tạo sự kiện nào | Exception / Empty State | **Medium** |
| 4 | **TC_UC18_04** | Chỉnh sửa sự kiện thành công qua 3 bước và chuyển sự kiện về trạng thái "Chờ duyệt" | Functional (Happy Path) | **High** |
| 5 | **TC_UC18_05** | Chặn tiếp tục khi xóa trống trường Tên sự kiện bắt buộc ở màn hình chỉnh sửa | Validation (Negative) | **High** |
| 6 | **TC_UC18_06** | Không cho phép chỉnh sửa sự kiện đã kết thúc (`COMPLETED`) hoặc đã qua thời gian bắt đầu | Business Rule / Exception | **High** |
| 7 | **TC_UC18_07** | Không cho phép chỉnh sửa sự kiện đang chờ duyệt hủy (`PENDING_CANCELLATION`) | Business Rule / Exception | **High** |
| 8 | **TC_UC18_08** | Hủy bỏ thay đổi trên màn hình chỉnh sửa sự kiện không làm thay đổi dữ liệu gốc | UI / Alternative Flow | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC18_01: Ban tổ chức xem danh sách "Sự kiện của tôi" và kiểm tra thông tin hiển thị trên thẻ sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_01` |
| **Tên Test Case** | Ban tổ chức xem danh sách "Sự kiện của tôi" và kiểm tra thông tin hiển thị trên thẻ sự kiện |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đã đăng nhập Organizer (`demo20.organizer1@example.test`) có ít nhất 1 sự kiện đã tạo. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer: `demo20.organizer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer và mở `/organizer/events`.<br/>2. Kiểm tra tiêu đề, tab mặc định `Tất cả`, số lượng thẻ sự kiện đối chiếu với CSDL và thông tin hiển thị trên thẻ đầu tiên. |
| **Kết quả mong đợi** | - Hiển thị trang `Sự kiện của tôi`, mặc định chọn `Tất cả`.<br/>- Số thẻ sự kiện khớp với CSDL (tối đa 9 thẻ/trang); mỗi thẻ có mã `#id`, tên sự kiện, thời gian, địa điểm, trạng thái và nút `Xem chi tiết`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_02: Tìm kiếm, lọc sự kiện theo trạng thái và hiển thị danh sách trống khi không khớp

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_02` |
| **Tên Test Case** | Tìm kiếm, lọc sự kiện theo trạng thái và hiển thị danh sách trống khi không khớp |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Functional / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đã đăng nhập và đang ở `/organizer/events`. |
| **Dữ liệu đầu vào (Test Data)** | Bộ lọc trạng thái: `Đã duyệt` (`APPROVED`)<br/>Từ khóa không khớp: `SuKienKhongTonTai_UC18_XYZ` |
| **Các bước thực hiện** | 1. Nhấn bộ lọc `Đã duyệt` và kiểm tra URL + kết quả.<br/>2. Nhập từ khóa `SuKienKhongTonTai_UC18_XYZ` và nhấn `Tìm kiếm`.<br/>3. Nhấn `Bỏ bộ lọc` để khôi phục danh sách ban đầu. |
| **Kết quả mong đợi** | - Lọc `Đã duyệt` cập nhật `?status=APPROVED` và hiển thị đúng sự kiện đã duyệt.<br/>- Tìm từ khóa không tồn tại hiển thị 0 sự kiện và thông báo `Không tìm thấy sự kiện phù hợp`.<br/>- Nhấn `Bỏ bộ lọc` quay về tab `Tất cả` và khôi phục đủ danh sách sự kiện. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_03: Hiển thị danh sách trống khi Ban tổ chức chưa tạo sự kiện nào

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_03` |
| **Tên Test Case** | Hiển thị danh sách trống khi Ban tổ chức chưa tạo sự kiện nào |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Exception / Empty State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Organizer mới đăng ký, chưa tạo bất kỳ sự kiện nào. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer mới: `auto_empty_org_<timestamp>@eventhub.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng ký và đăng nhập tài khoản Organizer mới.<br/>2. Truy cập `/organizer/events`. |
| **Kết quả mong đợi** | - Hiển thị 0 thẻ sự kiện, tiêu đề `Chưa có sự kiện nào` và nút `Tạo sự kiện mới`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_04: Chỉnh sửa sự kiện thành công qua 3 bước và chuyển sự kiện về trạng thái "Chờ duyệt"

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_04` |
| **Tên Test Case** | Chỉnh sửa sự kiện thành công qua 3 bước và chuyển sự kiện về trạng thái "Chờ duyệt" |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện ở trạng thái `APPROVED` và thời gian bắt đầu còn ở tương lai. |
| **Dữ liệu đầu vào (Test Data)** | Tên mới: `Sự kiện Đã Cập Nhật UC18 <id>`<br/>Mô tả mới: `Mô tả đã được Ban tổ chức cập nhật mới và gửi Admin xét duyệt lại.` |
| **Các bước thực hiện** | 1. Mở `/organizer/events`, chọn `Xem chi tiết` của sự kiện hợp lệ rồi nhấn `Chỉnh sửa thông tin`.<br/>2. Sửa Tên và Mô tả ở Bước 1, nhấn `Tiếp tục: Bước 2` -> `Tiếp tục: Bước 3`.<br/>3. Nhấn `Lưu và gửi duyệt lại`.<br/>4. Kiểm tra thông báo, tên mới, nhãn trạng thái và đối chiếu bảng `events` trong CSDL. |
| **Kết quả mong đợi** | - Chuyển về trang chi tiết sự kiện kèm thông báo `Đã lưu thay đổi và gửi sự kiện cho Admin duyệt lại.`.<br/>- Hiển thị tên sự kiện mới và nhãn trạng thái `Chờ duyệt`.<br/>- CSDL cập nhật đúng tên mới và `status = 'PENDING_APPROVAL'`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_05: Chặn tiếp tục khi xóa trống trường Tên sự kiện bắt buộc ở màn hình chỉnh sửa

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_05` |
| **Tên Test Case** | Chặn tiếp tục khi xóa trống trường Tên sự kiện bắt buộc ở màn hình chỉnh sửa |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer đang mở màn hình chỉnh sửa của một sự kiện hợp lệ. |
| **Dữ liệu đầu vào (Test Data)** | Tên sự kiện: `""` (xóa trống) |
| **Các bước thực hiện** | 1. Mở `/organizer/events/{id}/edit/details`.<br/>2. Xóa trắng ô Tên sự kiện và nhấn `Tiếp tục: Bước 2`. |
| **Kết quả mong đợi** | - Hệ thống không cho chuyển sang Bước 2, hiển thị banner lỗi và thông báo lỗi cạnh ô Tên sự kiện. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_06: Không cho phép chỉnh sửa sự kiện đã kết thúc (`COMPLETED`) hoặc đã qua thời gian bắt đầu

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_06` |
| **Tên Test Case** | Không cho phép chỉnh sửa sự kiện đã kết thúc (`COMPLETED`) hoặc đã qua thời gian bắt đầu |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Business Rule / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện ở trạng thái `COMPLETED` (đã qua thời gian bắt đầu). |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện trạng thái `COMPLETED` của `demo20.organizer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện `COMPLETED` (`/organizer/events/{id}`).<br/>2. Kiểm tra sự hiện diện của nút chỉnh sửa.<br/>3. Truy cập trực tiếp URL `/organizer/events/{id}/edit/details`. |
| **Kết quả mong đợi** | - Trang chi tiết không hiển thị nút `Chỉnh sửa thông tin`.<br/>- Truy cập trực tiếp URL chỉnh sửa bị từ chối và hiển thị thông báo `Sự kiện không thể chỉnh sửa`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_07: Không cho phép chỉnh sửa sự kiện đang chờ duyệt hủy (`PENDING_CANCELLATION`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_07` |
| **Tên Test Case** | Không cho phép chỉnh sửa sự kiện đang chờ duyệt hủy (`PENDING_CANCELLATION`) |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | Business Rule / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Organizer có sự kiện đang ở trạng thái `PENDING_CANCELLATION`. |
| **Dữ liệu đầu vào (Test Data)** | Sự kiện trạng thái `PENDING_CANCELLATION` của `demo20.organizer1@example.test` |
| **Các bước thực hiện** | 1. Mở trang chi tiết sự kiện `PENDING_CANCELLATION`.<br/>2. Kiểm tra nút chỉnh sửa.<br/>3. Truy cập trực tiếp URL `/organizer/events/{id}/edit/details`. |
| **Kết quả mong đợi** | - Trang chi tiết không hiển thị nút chỉnh sửa.<br/>- Truy cập trực tiếp trang chỉnh sửa hiển thị `Sự kiện không thể chỉnh sửa`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC18_08: Hủy bỏ thay đổi trên màn hình chỉnh sửa sự kiện không làm thay đổi dữ liệu gốc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC18_08` |
| **Tên Test Case** | Hủy bỏ thay đổi trên màn hình chỉnh sửa sự kiện không làm thay đổi dữ liệu gốc |
| **Use Case liên quan** | UC18 – Xem và chỉnh sửa sự kiện |
| **Phân loại kiểm thử** | UI / Alternative Flow |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Organizer đang mở màn hình chỉnh sửa của một sự kiện hợp lệ. |
| **Dữ liệu đầu vào (Test Data)** | Tên nhập tạm: `Tên Tạm Không Lưu UC18` |
| **Các bước thực hiện** | 1. Mở `/organizer/events/{id}/edit/details`, sửa tạm Tên sự kiện.<br/>2. Nhấn nút `Hủy bỏ thay đổi` ở footer.<br/>3. Trong hộp thoại `Bỏ thay đổi?`, nhấn `Bỏ thay đổi và về chi tiết`. |
| **Kết quả mong đợi** | - Quay về `/organizer/events/{id}` với tên sự kiện gốc giữ nguyên.<br/>- Dữ liệu sự kiện trong bảng `events` không bị thay đổi. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

