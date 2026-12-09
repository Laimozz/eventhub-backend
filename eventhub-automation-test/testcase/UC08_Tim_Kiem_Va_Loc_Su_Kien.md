# UC08: Tìm Kiếm Và Lọc Sự Kiện

## 1. Thông Tin Use Case

- **Mã Use Case:** UC08
- **Tên Use Case:** Tìm kiếm và lọc sự kiện (Search & Filter Events)
- **Tác nhân chính (Actor):** Guest, Customer
- **Mục tiêu (Goal):** Tìm kiếm và lọc danh sách sự kiện phù hợp theo từ khóa, thể loại, thành phố, khoảng thời gian và cách sắp xếp.
- **Mô tả nghiệp vụ:** Từ trang chủ (`/customer`) hoặc trang Khám phá (`/customer/explore`), người dùng nhập từ khóa vào ô tìm kiếm trên thanh điều hướng và nhấn Enter để xem danh sách sự kiện phù hợp. Tại trang Khám phá, người dùng có thể lọc theo **Thời gian** (`Tất cả`, `Hôm nay`, `Tuần này`, `Tháng này`, hoặc chọn `Từ ngày` – `Đến ngày`), **Thể loại** (danh mục sự kiện), **Thành phố** và chọn **Sắp xếp** (`Mới nhất` / `Cũ nhất`). Các tiêu chí đang áp dụng hiển thị dạng thẻ (chip) có nút xóa từng bộ lọc, kèm nút **Xóa bộ lọc** để đặt lại. Người dùng có thể nhấn vào một sự kiện để xem chi tiết (`/customer/events/{id}`).
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng truy cập được vào hệ thống (không bắt buộc đăng nhập).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql` gồm các sự kiện đã duyệt `APPROVED` / `ONGOING`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Hệ thống hiển thị đúng danh sách sự kiện khớp từ khóa và tiêu chí lọc, hoặc hiển thị trạng thái rỗng `Không tìm thấy sự kiện nào` khi không có kết quả phù hợp.

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

- **Sự kiện mẫu:** `Đêm nhạc Thành phố lên đèn` (`Âm nhạc`), `Vietnam AI & Developer Day` (`Công nghệ`, `Hà Nội`).
- **Thể loại mẫu:** `Âm nhạc`, `Công nghệ`.
- **Thành phố mẫu:** `Hồ Chí Minh`, `Hà Nội`, `Đà Nẵng`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC08_01** | Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện | Functional (Happy Path) | **High** |
| 2 | **TC_UC08_02** | Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống | Negative / Boundary | **High** |
| 3 | **TC_UC08_03** | Lọc sự kiện theo Danh mục (Thể loại) | Functional (Happy Path) | **High** |
| 4 | **TC_UC08_04** | Lọc sự kiện theo Thành phố | Functional (Happy Path) | **High** |
| 5 | **TC_UC08_05** | Lọc sự kiện theo Khoảng thời gian và kiểm tra trạng thái không khớp bộ lọc | Functional / Negative | **Medium** |
| 6 | **TC_UC08_06** | Kết hợp nhiều tiêu chí (Từ khóa, Thể loại, Thành phố) và xóa từng chip bộ lọc | Functional (Integration) | **High** |
| 7 | **TC_UC08_07** | Đặt lại toàn bộ bộ lọc bằng nút 'Xóa bộ lọc' | Functional | **Medium** |
| 8 | **TC_UC08_08** | Sắp xếp danh sách sự kiện theo 'Mới nhất' và 'Cũ nhất' | Functional / UI | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC08_01: Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_01` |
| **Tên Test Case** | Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Sự kiện `Đêm nhạc Thành phố lên đèn` đang mở bán trong hệ thống. |
| **Dữ liệu đầu vào (Test Data)** | Từ khóa: `Đêm nhạc` |
| **Các bước thực hiện** | 1. Truy cập trang chủ `/customer`.<br/>2. Nhập `Đêm nhạc` vào ô tìm kiếm trên header và nhấn Enter.<br/>3. Kiểm tra danh sách kết quả và chip `Từ khóa: Đêm nhạc` trên trang `/customer/explore`.<br/>4. Nhấn vào sự kiện đầu tiên trong kết quả. |
| **Kết quả mong đợi** | - Chuyển tới `/customer/explore?search=...`, hiển thị chip `Từ khóa: Đêm nhạc` và ít nhất 1 sự kiện khớp từ khóa.<br/>- Nhấn vào sự kiện mở đúng trang chi tiết `/customer/events/{id}`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_02: Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_02` |
| **Tên Test Case** | Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Negative / Boundary |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Đang ở trang Khám phá (`/customer/explore`). |
| **Dữ liệu đầu vào (Test Data)** | Từ khóa không tồn tại: `SuKienKhongTonTaiXYZ999` |
| **Các bước thực hiện** | 1. Mở `/customer/explore`.<br/>2. Nhập `SuKienKhongTonTaiXYZ999` vào ô tìm kiếm và nhấn Enter. |
| **Kết quả mong đợi** | - Hiển thị `Tìm thấy 0 sự kiện`, không có thẻ sự kiện nào.<br/>- Hiển thị thông báo trạng thái trống `Không tìm thấy sự kiện nào`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_03: Lọc sự kiện theo Danh mục (Thể loại)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_03` |
| **Tên Test Case** | Lọc sự kiện theo Danh mục (Thể loại) |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Danh mục `Âm nhạc` có ít nhất 1 sự kiện công khai. |
| **Dữ liệu đầu vào (Test Data)** | Thể loại: `Âm nhạc` |
| **Các bước thực hiện** | 1. Mở `/customer/explore`.<br/>2. Chọn radio `Âm nhạc` trong mục Thể loại và nhấn `Áp dụng bộ lọc`. |
| **Kết quả mong đợi** | - URL chứa tham số `categoryId=`.<br/>- Hiển thị chip bộ lọc `Âm nhạc` kèm nút xóa.<br/>- Hiển thị danh sách sự kiện thuộc thể loại `Âm nhạc` (số lượng > 0). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_04: Lọc sự kiện theo Thành phố

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_04` |
| **Tên Test Case** | Lọc sự kiện theo Thành phố |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Có sự kiện công khai tại `Hà Nội`. |
| **Dữ liệu đầu vào (Test Data)** | Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở `/customer/explore`.<br/>2. Chọn `Hà Nội` trong dropdown Thành phố và nhấn `Áp dụng bộ lọc`. |
| **Kết quả mong đợi** | - URL chứa tham số `city=`.<br/>- Hiển thị chip bộ lọc `Hà Nội`.<br/>- Danh sách trả về các sự kiện tại Hà Nội (số lượng > 0). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_05: Lọc sự kiện theo Khoảng thời gian và kiểm tra trạng thái không khớp bộ lọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_05` |
| **Tên Test Case** | Lọc sự kiện theo Khoảng thời gian và kiểm tra trạng thái không khớp bộ lọc |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional / Negative |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở trang `/customer/explore`. |
| **Dữ liệu đầu vào (Test Data)** | Lần 1: Bộ lọc nhanh `Tháng này`<br/>Lần 2: Khoảng ngày tùy chọn không có sự kiện: `2020-01-01` đến `2020-01-02` |
| **Các bước thực hiện** | 1. Chọn tùy chọn thời gian `Tháng này` và nhấn `Áp dụng bộ lọc`.<br/>2. Chọn `Từ ngày` = `2020-01-01`, `Đến ngày` = `2020-01-02` và nhấn `Áp dụng bộ lọc`. |
| **Kết quả mong đợi** | - Lần 1: URL cập nhật `time=this_month` và hoàn tất tải danh sách sự kiện.<br/>- Lần 2: URL cập nhật `time=custom`, `fromDate=2020-01-01`, `toDate=2020-01-02`; không có sự kiện khớp nên hiển thị `Tìm thấy 0 sự kiện` và `Không tìm thấy sự kiện nào`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_06: Kết hợp nhiều tiêu chí (Từ khóa, Thể loại, Thành phố) và xóa từng chip bộ lọc

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_06` |
| **Tên Test Case** | Kết hợp nhiều tiêu chí (Từ khóa, Thể loại, Thành phố) và xóa từng chip bộ lọc |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional (Integration) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Sự kiện `Vietnam AI & Developer Day` thuộc thể loại `Công nghệ`, thành phố `Hà Nội`. |
| **Dữ liệu đầu vào (Test Data)** | Từ khóa: `Vietnam AI`<br/>Thể loại: `Công nghệ`<br/>Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở `/customer/explore`, tìm từ khóa `Vietnam AI`.<br/>2. Chọn thêm Thể loại `Công nghệ` và Thành phố `Hà Nội`, nhấn `Áp dụng bộ lọc`.<br/>3. Kiểm tra cả 3 chip đang chọn và kết quả hiển thị.<br/>4. Nhấn lần lượt nút xóa trên chip Thành phố (`Xóa bộ lọc thành phố`), Thể loại (`Xóa bộ lọc thể loại`) và Từ khóa (`Xóa từ khóa`). |
| **Kết quả mong đợi** | - Sau bước 2: URL chứa đủ `search`, `categoryId`, `city`; hiển thị đủ 3 chip và trả về sự kiện phù hợp.<br/>- Sau mỗi lần xóa chip: tham số tương ứng bị gỡ khỏi URL, chip biến mất và danh sách cập nhật lại. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_07: Đặt lại toàn bộ bộ lọc bằng nút 'Xóa bộ lọc'

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_07` |
| **Tên Test Case** | Đặt lại toàn bộ bộ lọc bằng nút 'Xóa bộ lọc' |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở `/customer/explore` với số lượng sự kiện gốc > 0. |
| **Dữ liệu đầu vào (Test Data)** | Thể loại: `Công nghệ`, Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở `/customer/explore` và ghi nhận tổng số sự kiện ban đầu.<br/>2. Chọn Thể loại `Công nghệ` và Thành phố `Hà Nội`, nhấn `Áp dụng bộ lọc`.<br/>3. Nhấn nút `Xóa bộ lọc`. |
| **Kết quả mong đợi** | - Các tham số `categoryId`, `city` bị xóa khỏi URL.<br/>- Các chip bộ lọc biến mất và tổng số sự kiện quay về đúng bằng ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC08_08: Sắp xếp danh sách sự kiện theo 'Mới nhất' và 'Cũ nhất'

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC08_08` |
| **Tên Test Case** | Sắp xếp danh sách sự kiện theo 'Mới nhất' và 'Cũ nhất' |
| **Use Case liên quan** | UC08 – Tìm kiếm và lọc sự kiện |
| **Phân loại kiểm thử** | Functional / UI |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Trang `/customer/explore` có ít nhất 2 sự kiện công khai. |
| **Dữ liệu đầu vào (Test Data)** | Tùy chọn sắp xếp: `Cũ nhất` (`oldest`) → `Mới nhất` (`newest`) |
| **Các bước thực hiện** | 1. Mở `/customer/explore` (mặc định `Mới nhất`), ghi nhận tổng số sự kiện và tên sự kiện đầu tiên.<br/>2. Chọn `Cũ nhất` trong dropdown `Sắp xếp`.<br/>3. Đổi lại `Mới nhất`. |
| **Kết quả mong đợi** | - Khi chọn `Cũ nhất`: URL cập nhật `sort=oldest`, tổng số sự kiện giữ nguyên.<br/>- Khi chọn lại `Mới nhất`: `sort=oldest` bị xóa khỏi URL và danh sách khôi phục thứ tự mặc định. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

