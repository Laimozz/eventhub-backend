# Đăng Ký Tài Khoản

## 1. Thông Tin Chung

- **Chức năng:** Đăng ký tài khoản mới trên hệ thống EventHub
- **Người dùng:** Khách chưa đăng nhập (đăng ký làm Khách mua vé hoặc Ban tổ chức)
- **Mô tả:** Người dùng mở trang đăng ký, chọn loại tài khoản (Khách mua vé hoặc Ban tổ chức), nhập họ tên, email, số điện thoại (không bắt buộc) và mật khẩu để tạo tài khoản. Đăng ký thành công sẽ chuyển về trang đăng nhập kèm thông báo để người dùng tự đăng nhập.
- **Tài khoản mẫu dùng để test:**
  - Email mới chưa tồn tại: tự tạo theo từng lần test (ví dụ: `auto_01@eventhub.test`)
  - Email đã tồn tại: `demo20.customer1@example.test` / `EventHub@123`

---

## 2. Danh Sách Test Case

| STT | Tên Test Case | Loại kiểm thử | Mức độ ưu tiên |
|:---:|:---|:---|:---:|
| 1 | Đăng ký thành công tài khoản Khách mua vé từ trang chủ và kiểm tra đăng nhập | Chức năng chính | Cao |
| 2 | Đăng ký thành công tài khoản Ban tổ chức khi bỏ trống số điện thoại và kiểm tra đăng nhập | Chức năng chính | Cao |
| 3 | Đăng ký thất bại khi email đã tồn tại trên hệ thống (kể cả khác chữ hoa/thường) | Báo lỗi | Cao |
| 4 | Đăng ký thất bại khi bỏ trống các trường bắt buộc | Kiểm tra dữ liệu | Cao |
| 5 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Kiểm tra dữ liệu | Cao |
| 6 | Đăng ký thất bại khi nhập email sai định dạng | Kiểm tra dữ liệu | Cao |
| 7 | Đăng ký thất bại khi mật khẩu quá ngắn (dưới 8 ký tự) | Kiểm tra dữ liệu | Cao |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### 1. Đăng ký thành công tài khoản Khách mua vé từ trang chủ và kiểm tra đăng nhập

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thành công tài khoản Khách mua vé từ trang chủ và kiểm tra đăng nhập |
| **Điều kiện trước** | Người dùng chưa đăng nhập; email dùng để đăng ký chưa tồn tại trong hệ thống. |
| **Dữ liệu đầu vào** | Loại tài khoản: `Khách mua vé`<br/>Họ và tên: `Nguyễn Minh Bảo`<br/>Email: email mới chưa tồn tại (VD: `auto_01@eventhub.test`)<br/>Số điện thoại: `0912345678`<br/>Mật khẩu và Xác nhận mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang chủ và bấm nút **Đăng ký** trên thanh đầu trang.<br/>2. Giữ lựa chọn mặc định **Khách mua vé**, nhập đầy đủ họ tên, email, số điện thoại, mật khẩu và xác nhận mật khẩu.<br/>3. Bấm nút **Đăng ký**.<br/>4. Tại trang đăng nhập vừa mở ra, đăng nhập bằng tài khoản vừa tạo. |
| **Kết quả mong đợi** | - Chuyển về trang đăng nhập kèm thông báo: `Đăng ký thành công! Hãy đăng nhập để tiếp tục.` (chưa tự đăng nhập).<br/>- Tài khoản mới được lưu đúng vai trò Khách mua vé.<br/>- Đăng nhập thành công và chuyển về trang chủ Khách hàng, hiển thị menu tài khoản. |

### 2. Đăng ký thành công tài khoản Ban tổ chức khi bỏ trống số điện thoại và kiểm tra đăng nhập

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thành công tài khoản Ban tổ chức khi bỏ trống số điện thoại và kiểm tra đăng nhập |
| **Điều kiện trước** | Người dùng chưa đăng nhập; email dùng để đăng ký chưa tồn tại trong hệ thống. |
| **Dữ liệu đầu vào** | Loại tài khoản: `Ban tổ chức`<br/>Họ và tên: `Công Ty Tổ Chức Sự Kiện Auto`<br/>Email: email mới chưa tồn tại (VD: `auto_org@eventhub.test`)<br/>Số điện thoại: bỏ trống<br/>Mật khẩu và Xác nhận mật khẩu: `OrganizerPass123@` |
| **Các bước thực hiện** | 1. Mở trang đăng ký.<br/>2. Chọn loại tài khoản **Ban tổ chức**.<br/>3. Nhập họ tên, email, bỏ trống số điện thoại, nhập mật khẩu và xác nhận mật khẩu.<br/>4. Bấm nút **Đăng ký**.<br/>5. Đăng nhập bằng tài khoản vừa tạo. |
| **Kết quả mong đợi** | - Chuyển về trang đăng nhập kèm thông báo: `Đăng ký thành công! Hãy đăng nhập để tiếp tục.`<br/>- Tài khoản mới được lưu với vai trò Ban tổ chức, không cần số điện thoại.<br/>- Đăng nhập thành công và tự chuyển sang trang quản lý của Ban tổ chức. |

### 3. Đăng ký thất bại khi email đã tồn tại trên hệ thống (kể cả khác chữ hoa/thường)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thất bại khi email đã tồn tại trên hệ thống (kể cả khác chữ hoa/thường) |
| **Điều kiện trước** | Tài khoản `demo20.customer1@example.test` đã tồn tại trong hệ thống. |
| **Dữ liệu đầu vào** | Lần 1: `demo20.customer1@example.test`<br/>Lần 2: `  DEMO20.CUSTOMER1@EXAMPLE.TEST  `<br/>Họ tên: `Người Dùng Trùng Email`, Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang đăng ký, điền đầy đủ thông tin với email `demo20.customer1@example.test` rồi bấm **Đăng ký**.<br/>2. Đổi email thành `  DEMO20.CUSTOMER1@EXAMPLE.TEST  ` và bấm **Đăng ký** lần nữa. |
| **Kết quả mong đợi** | - Cả 2 lần đều không cho đăng ký, vẫn ở trang đăng ký.<br/>- Hiện thông báo lỗi: `Email này đã được đăng ký. Vui lòng sử dụng email khác hoặc đăng nhập.`<br/>- Thông tin đã nhập trên màn hình vẫn được giữ lại và nút **Đăng ký** vẫn bấm được để người dùng sửa lại. |

### 4. Đăng ký thất bại khi bỏ trống các trường bắt buộc

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thất bại khi bỏ trống các trường bắt buộc |
| **Điều kiện trước** | Đang ở trang đăng ký. |
| **Dữ liệu đầu vào** | - Trường hợp 1: Bỏ trống tất cả các ô.<br/>- Trường hợp 2: Họ và tên chỉ nhập dấu cách (`"   "`), các ô còn lại hợp lệ.<br/>- Trường hợp 3: Chỉ bỏ trống ô email, các ô còn lại hợp lệ. |
| **Các bước thực hiện** | 1. Mở trang đăng ký, không nhập gì và bấm **Đăng ký**.<br/>2. Nhập họ tên toàn dấu cách, điền các ô còn lại hợp lệ rồi bấm **Đăng ký**.<br/>3. Nhập họ tên và mật khẩu hợp lệ, xóa trống ô email rồi bấm **Đăng ký**. |
| **Kết quả mong đợi** | - Trường hợp 1: Hiện lỗi yêu cầu nhập họ tên (`Vui lòng nhập họ và tên.`) và mật khẩu (`Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.`).<br/>- Trường hợp 2: Hiện lỗi `Vui lòng nhập họ và tên.`<br/>- Trường hợp 3: Hiện thông báo lỗi `Thông tin chưa hợp lệ. Vui lòng kiểm tra lại các trường đã nhập.`<br/>- Không tạo tài khoản mới trong hệ thống. |

### 5. Đăng ký thất bại khi xác nhận mật khẩu không khớp

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thất bại khi xác nhận mật khẩu không khớp |
| **Điều kiện trước** | Đang ở trang đăng ký. |
| **Dữ liệu đầu vào** | Mật khẩu: `EventHub@123`<br/>Xác nhận mật khẩu: `EventHub@456`<br/>Họ tên và email nhập hợp lệ. |
| **Các bước thực hiện** | 1. Mở trang đăng ký, nhập họ tên và email hợp lệ.<br/>2. Nhập mật khẩu là `EventHub@123` và xác nhận mật khẩu là `EventHub@456`.<br/>3. Bấm nút **Đăng ký**. |
| **Kết quả mong đợi** | - Không cho đăng ký, vẫn ở trang đăng ký.<br/>- Hiện thông báo lỗi dưới ô xác nhận mật khẩu: `Mật khẩu xác nhận chưa khớp.`<br/>- Không tạo tài khoản mới trong hệ thống. |

### 6. Đăng ký thất bại khi nhập email sai định dạng

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thất bại khi nhập email sai định dạng |
| **Điều kiện trước** | Đang ở trang đăng ký. |
| **Dữ liệu đầu vào** | Họ và tên: `Nguyễn Văn Kiểm Thử`, Số điện thoại: `0909123456`, Mật khẩu và Xác nhận mật khẩu: `EventHub@123`<br/>Các email sai định dạng: `email_sai_dinh_dang`, `phucna@`, `@eventhub.test`, `phuc na@eventhub.test` |
| **Các bước thực hiện** | 1. Mở trang đăng ký, chọn loại tài khoản **Khách mua vé**, nhập họ tên, số điện thoại và mật khẩu hợp lệ.<br/>2. Lần lượt nhập từng email sai định dạng ở trên rồi bấm nút **Đăng ký**. |
| **Kết quả mong đợi** | - Ở mọi lần thử đều không cho đăng ký, vẫn ở trang đăng ký.<br/>- Hiện thông báo lỗi: `Thông tin chưa hợp lệ. Vui lòng kiểm tra lại các trường đã nhập.`<br/>- Nút **Đăng ký** vẫn bấm được để người dùng sửa lại và không tạo tài khoản mới trong hệ thống. |

### 7. Đăng ký thất bại khi mật khẩu quá ngắn (dưới 8 ký tự)

| Mục | Nội dung |
|:---|:---|
| **Tên Test Case** | Đăng ký thất bại khi mật khẩu quá ngắn (dưới 8 ký tự) |
| **Điều kiện trước** | Đang ở trang đăng ký. |
| **Dữ liệu đầu vào** | Họ và tên: `Nguyễn Văn Kiểm Thử`, Email mới hợp lệ.<br/>Các mật khẩu dưới 8 ký tự (nhập giống nhau ở cả 2 ô mật khẩu): `Pass12@` (7 ký tự) và `Abc12@` (6 ký tự). |
| **Các bước thực hiện** | 1. Mở trang đăng ký, chọn loại tài khoản **Khách mua vé**, nhập họ tên và email hợp lệ.<br/>2. Lần lượt nhập từng mật khẩu dưới 8 ký tự vào cả ô mật khẩu và xác nhận mật khẩu, rồi bấm nút **Đăng ký**. |
| **Kết quả mong đợi** | - Không cho đăng ký, vẫn ở trang đăng ký.<br/>- Hiện thông báo lỗi dưới ô mật khẩu: `Mật khẩu cần ít nhất 8 ký tự, không được chỉ chứa khoảng trắng.`<br/>- Không tạo tài khoản mới trong hệ thống. |
