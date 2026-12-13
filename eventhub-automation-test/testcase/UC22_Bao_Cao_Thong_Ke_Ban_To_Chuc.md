# UC22: Xem Dashboard Và Báo Cáo

## 1. Thông Tin Use Case

- **Mã Use Case:** UC22
- **Tên Use Case:** Xem dashboard và báo cáo (Organizer Dashboard & Reports)
- **Tác nhân chính (Actor):** Organizer (Ban tổ chức)
- **Mục tiêu (Goal):** Nắm tình hình kinh doanh, hiệu suất bán vé, tiến độ check-in và báo cáo thống kê của các sự kiện.
- **Mô tả nghiệp vụ:** Từ cổng Ban tổ chức, người dùng chọn **Tổng quan** (`/organizer`) để xem dashboard gồm thống kê doanh thu và lượng vé bán theo tháng (kèm bộ lọc `6 tháng gần nhất`, `Năm nay`, `Toàn thời gian`), hiệu suất bán vé theo sự kiện và khối cảnh báo / tiến độ soát vé check-in. Khi chọn **Báo cáo thống kê** (`/organizer/reports`), hệ thống hiển thị 4 thẻ KPI (**Tổng doanh thu**, **Vé đã bán / Mở bán**, **Đơn hàng thành công**, **Lượt Check-in thực tế**) cùng bộ lọc theo **Sự kiện** và **khoảng thời gian** (`7 ngày`, `30 ngày` mặc định, `Tháng này`, `Năm nay`, `Tất cả`, `Tùy chọn ngày`). Ban tổ chức có thể chọn sự kiện và khoảng thời gian cần xem để cập nhật số liệu; khi không có dữ liệu trong khoảng thời gian đã chọn, hệ thống hiển thị các số liệu báo cáo bằng `0`.
- **Tiền điều kiện (Pre-conditions):**
  - Ban tổ chức đã đăng nhập vào hệ thống (`role = 'ORGANIZER'`, `status = 'ACTIVE'`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Ban tổ chức xem được dashboard tổng quan và số liệu báo cáo chính xác theo điều kiện lọc đã chọn.

### Dữ liệu thử nghiệm

- **Tài khoản Organizer seed:** `demo20.organizer1@example.test` / `EventHub@123`.
- **Khoảng thời gian có dữ liệu:** Mặc định `30 ngày`, bộ lọc `Tất cả` kết hợp sự kiện đầu tiên trong danh sách sự kiện của Ban tổ chức.
- **Khoảng thời gian không có dữ liệu:** `Tùy chọn ngày` từ `2020-01-01` đến `2020-01-02`.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC22_01** | Ban tổ chức mở "Tổng quan" (Dashboard), hiển thị thống kê theo tháng, hiệu suất sự kiện và cảnh báo check-in | Functional (Happy Path) | **High** |
| 2 | **TC_UC22_02** | Ban tổ chức mở "Báo cáo thống kê", hiển thị 4 thẻ KPI kèm bộ lọc sự kiện và khoảng thời gian mặc định 30 ngày | Functional (Happy Path) | **High** |
| 3 | **TC_UC22_03** | Ban tổ chức lọc báo cáo theo sự kiện và khoảng thời gian khác, hệ thống hiển thị số liệu theo điều kiện đã chọn | Functional / Filter | **High** |
| 4 | **TC_UC22_04** | Không có dữ liệu trong khoảng thời gian đã chọn, hệ thống hiển thị các số liệu báo cáo bằng 0 | Exception / Empty Data | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC22_01: Ban tổ chức mở "Tổng quan" (Dashboard), hiển thị thống kê theo tháng, hiệu suất sự kiện và cảnh báo check-in

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC22_01` |
| **Tên Test Case** | Ban tổ chức mở "Tổng quan" (Dashboard), hiển thị thống kê theo tháng, hiệu suất sự kiện và cảnh báo check-in |
| **Use Case liên quan** | UC22 – Xem dashboard và báo cáo |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đã đăng nhập (`demo20.organizer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Organizer: `demo20.organizer1@example.test` / `EventHub@123` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer.<br/>2. Truy cập trang Tổng quan (`/organizer`). |
| **Kết quả mong đợi** | - Trang Tổng quan tải thành công, hiển thị biểu đồ doanh thu và lượng vé bán theo tháng, khối hiệu suất bán vé theo sự kiện, khối cảnh báo / tiến độ check-in và đủ 3 nút lọc thời gian. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC22_02: Ban tổ chức mở "Báo cáo thống kê", hiển thị 4 thẻ KPI kèm bộ lọc sự kiện và khoảng thời gian mặc định 30 ngày

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC22_02` |
| **Tên Test Case** | Ban tổ chức mở "Báo cáo thống kê", hiển thị 4 thẻ KPI kèm bộ lọc sự kiện và khoảng thời gian mặc định 30 ngày |
| **Use Case liên quan** | UC22 – Xem dashboard và báo cáo |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đã đăng nhập (`demo20.organizer1@example.test`). |
| **Dữ liệu đầu vào (Test Data)** | URL mục tiêu: `/organizer/reports` |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Organizer.<br/>2. Truy cập trang Báo cáo thống kê (`/organizer/reports`). |
| **Kết quả mong đợi** | - Hiển thị đủ 4 thẻ KPI (*Tổng doanh thu*, *Vé đã bán / Mở bán*, *Đơn hàng thành công*, *Lượt Check-in thực tế*).<br/>- Nút lọc thời gian đang chọn mặc định là `30 ngày` và dropdown sự kiện đã nạp danh sách sự kiện của Ban tổ chức. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC22_03: Ban tổ chức lọc báo cáo theo sự kiện và khoảng thời gian khác, hệ thống hiển thị số liệu theo điều kiện đã chọn

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC22_03` |
| **Tên Test Case** | Ban tổ chức lọc báo cáo theo sự kiện và khoảng thời gian khác, hệ thống hiển thị số liệu theo điều kiện đã chọn |
| **Use Case liên quan** | UC22 – Xem dashboard và báo cáo |
| **Phân loại kiểm thử** | Functional / Filter |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Ban tổ chức đang ở trang `/organizer/reports`. |
| **Dữ liệu đầu vào (Test Data)** | Khoảng thời gian: `Tất cả`; Sự kiện: Sự kiện đầu tiên trong dropdown lọc |
| **Các bước thực hiện** | 1. Nhấn nút lọc khoảng thời gian `Tất cả`.<br/>2. Chọn sự kiện đầu tiên trong dropdown lọc sự kiện. |
| **Kết quả mong đợi** | - Nút lọc thời gian chuyển trạng thái đang chọn sang `Tất cả`.<br/>- Hệ thống tải lại và hiển thị đầy đủ 4 thẻ KPI tương ứng với sự kiện và khoảng thời gian đã chọn. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC22_04: Không có dữ liệu trong khoảng thời gian đã chọn, hệ thống hiển thị các số liệu báo cáo bằng 0

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC22_04` |
| **Tên Test Case** | Không có dữ liệu trong khoảng thời gian đã chọn, hệ thống hiển thị các số liệu báo cáo bằng 0 |
| **Use Case liên quan** | UC22 – Xem dashboard và báo cáo |
| **Phân loại kiểm thử** | Exception / Empty Data |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Ban tổ chức đang ở trang `/organizer/reports`. |
| **Dữ liệu đầu vào (Test Data)** | Chế độ lọc: `Tùy chọn ngày`; Từ ngày: `2020-01-01`; Đến ngày: `2020-01-02` |
| **Các bước thực hiện** | 1. Chọn nút `Tùy chọn ngày`.<br/>2. Nhập khoảng ngày `2020-01-01` đến `2020-01-02` (không có giao dịch phát sinh). |
| **Kết quả mong đợi** | - Các số liệu trên 4 thẻ KPI (*Tổng doanh thu*, *Vé đã bán*, *Đơn hàng thành công*, *Lượt Check-in thực tế*) đều hiển thị bằng `0`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
