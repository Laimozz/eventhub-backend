# Tìm Kiếm Và Lọc Sự Kiện

## 1. Thông Tin Chung

- **Chức năng:** Tìm kiếm và lọc danh sách sự kiện trên hệ thống EventHub
- **Người dùng:** Khách chưa đăng nhập và Khách hàng đã đăng nhập
- **Mô tả:** Người dùng có thể nhập từ khóa trên thanh tìm kiếm để tìm sự kiện, hoặc lọc danh sách sự kiện theo thể loại, thành phố và khoảng thời gian. Các bộ lọc đang chọn được hiển thị dạng thẻ để dễ xóa từng mục hoặc đặt lại toàn bộ bộ lọc. Bấm vào một sự kiện sẽ mở trang xem chi tiết sự kiện đó.
- **Dữ liệu mẫu dùng để test:**
  - Sự kiện mẫu: `Đêm nhạc Thành phố lên đèn` (Thể loại: Âm nhạc), `Vietnam AI & Developer Day` (Thể loại: Công nghệ, Thành phố: Hà Nội)
  - Thể loại mẫu: `Âm nhạc`, `Công nghệ`
  - Thành phố mẫu: `Hà Nội`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện | Chức năng chính | Cao |
| 2 | Lọc sự kiện theo thể loại | Chức năng chính | Cao |
| 3 | Kết hợp nhiều bộ lọc (từ khóa, thể loại, thành phố) và xóa từng thẻ lọc | Chức năng chính | Cao |
| 4 | Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống | Báo lỗi | Cao |
| 5 | Lọc sự kiện theo thành phố | Chức năng chính | Cao |
| 6 | Lọc sự kiện theo khoảng thời gian | Chức năng chính | Trung bình |
| 7 | Đặt lại toàn bộ bộ lọc về danh sách ban đầu | Chức năng phụ | Trung bình |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện |
| **Điều kiện trước** | Sự kiện `Đêm nhạc Thành phố lên đèn` đang mở bán trên hệ thống. |
| **Dữ liệu đầu vào** | Từ khóa: `Đêm nhạc` |
| **Các bước thực hiện** | 1. Mở trang chủ.<br/>2. Nhập `Đêm nhạc` vào ô tìm kiếm trên thanh điều hướng và nhấn Enter.<br/>3. Kiểm tra thẻ bộ lọc đang chọn và danh sách kết quả ở trang Khám phá.<br/>4. Bấm vào sự kiện đầu tiên trong danh sách kết quả. |
| **Kết quả mong đợi** | - Chuyển sang trang Khám phá, hiện thẻ lọc `Từ khóa: Đêm nhạc` và ít nhất 1 sự kiện phù hợp.<br/>- Bấm vào sự kiện sẽ mở đúng trang chi tiết của sự kiện đó. |

### 2. Lọc sự kiện theo thể loại

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc sự kiện theo thể loại |
| **Điều kiện trước** | Thể loại `Âm nhạc` có ít nhất 1 sự kiện đang hiển thị công khai. |
| **Dữ liệu đầu vào** | Thể loại: `Âm nhạc` |
| **Các bước thực hiện** | 1. Mở trang Khám phá.<br/>2. Chọn mục `Âm nhạc` trong phần Thể loại.<br/>3. Bấm nút **Áp dụng bộ lọc**. |
| **Kết quả mong đợi** | - Hiện thẻ lọc `Âm nhạc` kèm nút xóa.<br/>- Danh sách chỉ hiển thị các sự kiện thuộc thể loại `Âm nhạc` (có ít nhất 1 kết quả). |

### 3. Kết hợp nhiều bộ lọc (từ khóa, thể loại, thành phố) và xóa từng thẻ lọc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Kết hợp nhiều bộ lọc (từ khóa, thể loại, thành phố) và xóa từng thẻ lọc |
| **Điều kiện trước** | Sự kiện `Vietnam AI & Developer Day` thuộc thể loại `Công nghệ` và diễn ra tại `Hà Nội`. |
| **Dữ liệu đầu vào** | Từ khóa: `Vietnam AI`<br/>Thể loại: `Công nghệ`<br/>Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở trang Khám phá và tìm từ khóa `Vietnam AI`.<br/>2. Chọn thêm thể loại `Công nghệ` và thành phố `Hà Nội`, sau đó bấm **Áp dụng bộ lọc**.<br/>3. Kiểm tra 3 thẻ lọc đang chọn và kết quả hiển thị.<br/>4. Lần lượt bấm nút xóa trên thẻ Thành phố, thẻ Thể loại và thẻ Từ khóa. |
| **Kết quả mong đợi** | - Sau bước 2: Hiện đủ 3 thẻ lọc và trả về sự kiện phù hợp.<br/>- Sau mỗi lần xóa một thẻ lọc, thẻ đó biến mất và danh sách sự kiện tự cập nhật lại. |

### 4. Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống |
| **Điều kiện trước** | Đang ở trang Khám phá sự kiện. |
| **Dữ liệu đầu vào** | Từ khóa không tồn tại: `SuKienKhongTonTaiXYZ999` |
| **Các bước thực hiện** | 1. Mở trang Khám phá.<br/>2. Nhập `SuKienKhongTonTaiXYZ999` vào ô tìm kiếm và nhấn Enter. |
| **Kết quả mong đợi** | - Hiển thị `Tìm thấy 0 sự kiện`, không có thẻ sự kiện nào.<br/>- Hiện thông báo `Không tìm thấy sự kiện nào`. |

### 5. Lọc sự kiện theo thành phố

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc sự kiện theo thành phố |
| **Điều kiện trước** | Thành phố `Hà Nội` có ít nhất 1 sự kiện đang hiển thị công khai. |
| **Dữ liệu đầu vào** | Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở trang Khám phá.<br/>2. Chọn `Hà Nội` trong bộ lọc Thành phố và áp dụng bộ lọc. |
| **Kết quả mong đợi** | - Hiện thẻ lọc `Hà Nội` kèm nút xóa.<br/>- Danh sách chỉ hiển thị các sự kiện diễn ra tại `Hà Nội` (có ít nhất 1 kết quả). |

### 6. Lọc sự kiện theo khoảng thời gian

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Lọc sự kiện theo khoảng thời gian |
| **Điều kiện trước** | Đang ở trang Khám phá sự kiện. |
| **Dữ liệu đầu vào** | - Lần 1: Lọc nhanh `Tháng này`.<br/>- Lần 2: Khoảng ngày tùy chọn từ `01/01/2020` đến `02/01/2020` (không có sự kiện nào). |
| **Các bước thực hiện** | 1. Mở trang Khám phá.<br/>2. Chọn mục lọc nhanh **Tháng này** và kiểm tra danh sách sự kiện.<br/>3. Nhập khoảng ngày tùy chọn từ `01/01/2020` đến `02/01/2020` rồi bấm nút **Áp dụng bộ lọc**. |
| **Kết quả mong đợi** | - Lần 1: Bộ lọc thời gian được áp dụng theo tháng hiện tại.<br/>- Lần 2: Hiển thị `Tìm thấy 0 sự kiện` và hiện thông báo `Không tìm thấy sự kiện nào`. |

### 7. Đặt lại toàn bộ bộ lọc về danh sách ban đầu

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đặt lại toàn bộ bộ lọc về danh sách ban đầu |
| **Điều kiện trước** | Hệ thống có sẵn các sự kiện đang hiển thị công khai trên trang Khám phá. |
| **Dữ liệu đầu vào** | Thể loại: `Công nghệ`<br/>Thành phố: `Hà Nội` |
| **Các bước thực hiện** | 1. Mở trang Khám phá và ghi nhận tổng số sự kiện ban đầu.<br/>2. Chọn thể loại `Công nghệ` và thành phố `Hà Nội`, sau đó bấm nút **Áp dụng bộ lọc**.<br/>3. Kiểm tra 2 thẻ lọc `Công nghệ` và `Hà Nội` đang hiển thị.<br/>4. Bấm nút **Xóa bộ lọc**. |
| **Kết quả mong đợi** | - Cả 2 thẻ lọc `Công nghệ` và `Hà Nội` đều biến mất.<br/>- Danh sách và tổng số sự kiện quay về đúng như ban đầu. |
