# UC02: Đăng Nhập

## 1. Thông Tin Use Case

- **Mã Use Case:** UC02
- **Tên Use Case:** Đăng nhập tài khoản (Login)
- **Tác nhân chính (Actor):** Guest (Khách vãng lai chưa đăng nhập), đại diện cho 4 vai trò: Customer, Organizer, Staff, Admin
- **Mục tiêu (Goal):** Xác thực danh tính người dùng bằng Email và Mật khẩu để truy cập các chức năng theo đúng phân quyền.
- **Mô tả nghiệp vụ:** Từ trang chủ EventHub (`/customer`), người dùng nhấn nút **Đăng nhập** trên header để mở màn hình `/login`. Biểu mẫu gồm ô **Email \***, ô **Mật khẩu \*** (kèm nút ẩn/hiện mật khẩu), nút **Đăng nhập** và liên kết **Đăng ký ngay** (`/register`) ở phía dưới (không có chức năng Quên mật khẩu). Khi xác thực thành công qua `POST /api/auth/login`, backend phát hành phiên đăng nhập lưu trong cookie `HttpOnly` (`access_token`, `refresh_token`) và ghi bản ghi vào bảng `refresh_tokens`, sau đó chuyển hướng tới trang chủ tương ứng với vai trò:
  - **Customer:** `/customer` (header thay nút `Đăng nhập` / `Đăng ký` bằng avatar và menu tài khoản).
  - **Staff:** `/customer` kèm thanh thông báo **Tài khoản Nhân viên** và liên kết chuyển sang **Bảng làm việc Staff** (`/staff`).
  - **Organizer:** `/organizer`.
  - **Admin:** `/admin/events/pending`.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng chưa đăng nhập (`Guest`).
  - Frontend (`base.url`), Backend (`api.base.url`) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Người dùng được xác thực thành công, có phiên hoạt động trong bảng `refresh_tokens` (`revoked = false`), không lưu token ở `localStorage`, duy trì trạng thái đăng nhập khi tải lại trang và được điều hướng về đúng trang chủ theo vai trò.

### Dữ liệu thử nghiệm (seed `seeddata.sql`)

| Vai trò | Email | Mật khẩu | Trạng thái | Trang đích sau đăng nhập |
|:---|:---|:---|:---|:---|
| Customer | `demo20.customer1@example.test` | `EventHub@123` | `ACTIVE` | `/customer` |
| Organizer | `demo20.organizer1@example.test` | `EventHub@123` | `ACTIVE` | `/organizer` |
| Staff | `demo20.staff1@example.test` | `EventHub@123` | `ACTIVE` | `/customer` (có lối vào `/staff`) |
| Admin | `demo20.admin@example.test` | `EventHub@123` | `ACTIVE` | `/admin/events/pending` |
| Customer (Bị khóa) | `demo20.customer12@example.test` | `EventHub@123` | `LOCKED` | Từ chối đăng nhập (`401`) |

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC02_01** | Đăng nhập thành công với vai trò Customer từ trang chủ, xác minh header và duy trì phiên | Functional (Happy Path) | **High** |
| 2 | **TC_UC02_02** | Đăng nhập thành công với vai trò Organizer và điều hướng tới cổng Ban tổ chức | Functional (Happy Path) | **High** |
| 3 | **TC_UC02_03** | Đăng nhập thành công với vai trò Admin và điều hướng tới cổng Quản trị | Functional (Happy Path) | **High** |
| 4 | **TC_UC02_04** | Đăng nhập thất bại khi nhập sai Mật khẩu | Security / Negative | **High** |
| 5 | **TC_UC02_05** | Đăng nhập thất bại khi Email chưa tồn tại trong hệ thống | Security / Negative | **High** |
| 6 | **TC_UC02_06** | Đăng nhập thất bại khi bỏ trống Email, Mật khẩu hoặc mật khẩu chỉ chứa khoảng trắng | Validation (Negative) | **Medium** |
| 7 | **TC_UC02_07** | Đăng nhập thất bại với tài khoản đang ở trạng thái Bị khóa (`LOCKED`) | Business Rule / Security | **High** |
| 8 | **TC_UC02_08** | Kiểm tra giao diện trang Đăng nhập, nút ẩn/hiện mật khẩu và liên kết chuyển sang Đăng ký | UI / Navigation | **Low** |
| 9 | **TC_UC02_09** | Đăng nhập thành công với vai trò Staff, hiển thị thanh kênh Staff và truy cập `/staff` | Functional (Happy Path) | **High** |
| 10 | **TC_UC02_10** | Chuẩn hóa Email (chữ hoa, khoảng trắng) khi đăng nhập và chặn truy cập `/login` khi đã đăng nhập | Functional / Security | **Medium** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC02_01: Đăng nhập thành công với vai trò Customer từ trang chủ, xác minh header và duy trì phiên

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_01` |
| **Tên Test Case** | Đăng nhập thành công với vai trò Customer từ trang chủ, xác minh header và duy trì phiên |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` tồn tại với vai trò `CUSTOMER` và trạng thái `ACTIVE`. Người dùng chưa đăng nhập. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.customer1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Truy cập trang chủ EventHub (`/customer`) và nhấn nút `Đăng nhập` trên header.<br/>2. Nhập Email và Mật khẩu hợp lệ của Customer.<br/>3. Nhấn nút `Đăng nhập`.<br/>4. Kiểm tra trang đích, thanh header, `localStorage` và bảng `refresh_tokens` trong CSDL.<br/>5. Tải lại trang (`F5` / refresh) để kiểm tra duy trì phiên đăng nhập. |
| **Kết quả mong đợi** | - Bước 3–4: Chuyển hướng về `/customer`; nút `Đăng nhập` / `Đăng ký` được thay bằng avatar và menu tài khoản; bảng `refresh_tokens` có phiên active mới cho user; `localStorage` không lưu token.<br/>- Bước 5: Sau khi tải lại trang, người dùng vẫn ở trạng thái đã đăng nhập trên `/customer`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_02: Đăng nhập thành công với vai trò Organizer và điều hướng tới cổng Ban tổ chức

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_02` |
| **Tên Test Case** | Đăng nhập thành công với vai trò Organizer và điều hướng tới cổng Ban tổ chức |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.organizer1@example.test` tồn tại với vai trò `ORGANIZER` và trạng thái `ACTIVE`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.organizer1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang `/login`.<br/>2. Nhập Email và Mật khẩu của Organizer.<br/>3. Nhấn nút `Đăng nhập`.<br/>4. Kiểm tra URL, phiên trong CSDL và tải lại trang. |
| **Kết quả mong đợi** | - Đăng nhập thành công, tự động chuyển hướng sang `/organizer`.<br/>- Bảng `refresh_tokens` ghi nhận phiên active mới cho tài khoản Organizer.<br/>- Sau khi tải lại trang, vẫn duy trì phiên tại `/organizer`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_03: Đăng nhập thành công với vai trò Admin và điều hướng tới cổng Quản trị

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_03` |
| **Tên Test Case** | Đăng nhập thành công với vai trò Admin và điều hướng tới cổng Quản trị |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.admin@example.test` tồn tại với vai trò `ADMIN` và trạng thái `ACTIVE`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.admin@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở trang `/login`.<br/>2. Nhập Email và Mật khẩu của Admin.<br/>3. Nhấn nút `Đăng nhập`.<br/>4. Kiểm tra URL trang quản trị, phiên trong CSDL và tải lại trang. |
| **Kết quả mong đợi** | - Đăng nhập thành công, tự động chuyển hướng vào `/admin/events/pending`.<br/>- Bảng `refresh_tokens` ghi nhận phiên active mới cho tài khoản Admin.<br/>- Sau khi tải lại trang, vẫn duy trì phiên trong cổng `/admin`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_04: Đăng nhập thất bại khi nhập sai Mật khẩu

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_04` |
| **Tên Test Case** | Đăng nhập thất bại khi nhập sai Mật khẩu |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Security / Negative |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` tồn tại và đang hoạt động. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.customer1@example.test`<br/>Mật khẩu sai: `SaiMatKhau123@` |
| **Các bước thực hiện** | 1. Ghi nhận số phiên active của tài khoản trong `refresh_tokens`.<br/>2. Mở `/login`, nhập Email hợp lệ và Mật khẩu sai `SaiMatKhau123@`.<br/>3. Nhấn nút `Đăng nhập`. |
| **Kết quả mong đợi** | - Backend trả `401 Unauthorized`; trình duyệt giữ nguyên tại `/login`.<br/>- Hiển thị thông báo lỗi chung `[role='alert']`: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.` (không tiết lộ riêng là sai mật khẩu).<br/>- Giá trị email đã nhập được giữ nguyên, nút `Đăng nhập` bật lại và không tạo thêm phiên mới trong `refresh_tokens`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_05: Đăng nhập thất bại khi Email chưa tồn tại trong hệ thống

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_05` |
| **Tên Test Case** | Đăng nhập thất bại khi Email chưa tồn tại trong hệ thống |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Security / Negative |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Email `notfound_user_99999@eventhub.test` chưa tồn tại trong bảng `users`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `notfound_user_99999@eventhub.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở `/login`.<br/>2. Nhập Email chưa đăng ký và Mật khẩu bất kỳ.<br/>3. Nhấn nút `Đăng nhập`. |
| **Kết quả mong đợi** | - Backend trả `401 Unauthorized`; trình duyệt giữ nguyên tại `/login`.<br/>- Hiển thị cùng thông báo chung `[role='alert']`: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.` (tránh lộ thông tin tài khoản tồn tại hay chưa).<br/>- Nút `Đăng nhập` bật lại để người dùng nhập lại. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_06: Đăng nhập thất bại khi bỏ trống Email, Mật khẩu hoặc mật khẩu chỉ chứa khoảng trắng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_06` |
| **Tên Test Case** | Đăng nhập thất bại khi bỏ trống Email, Mật khẩu hoặc mật khẩu chỉ chứa khoảng trắng |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Đang ở màn hình Đăng nhập (`/login`). |
| **Dữ liệu đầu vào (Test Data)** | Trường hợp 1: Bỏ trống cả Email và Mật khẩu.<br/>Trường hợp 2: Nhập Email `demo20.customer1@example.test`, bỏ trống Mật khẩu.<br/>Trường hợp 3: Nhập Email hợp lệ, Mật khẩu chỉ gồm khoảng trắng `"   "`. |
| **Các bước thực hiện** | 1. Mở `/login`, bấm `Đăng nhập` khi để trống cả hai ô.<br/>2. Nhập Email, để trống Mật khẩu rồi bấm `Đăng nhập`.<br/>3. Nhập Mật khẩu = `"   "` rồi bấm `Đăng nhập`. |
| **Kết quả mong đợi** | - Trường hợp 1 & 2: Trình duyệt chặn submit theo HTML5 `required` (`validity.valueMissing = true` tại ô trống), giữ nguyên tại `/login`, không gọi API.<br/>- Trường hợp 3: Hệ thống chặn ở phía client, giữ nguyên tại `/login` và hiển thị `[role='alert']` cảnh báo mật khẩu không được để trống. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_07: Đăng nhập thất bại với tài khoản đang ở trạng thái Bị khóa (`LOCKED`)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_07` |
| **Tên Test Case** | Đăng nhập thất bại với tài khoản đang ở trạng thái Bị khóa (`LOCKED`) |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Business Rule / Security |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.customer12@example.test` tồn tại trong bảng `users` với `status = 'LOCKED'` (seed `seeddata.sql`). |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.customer12@example.test`<br/>Mật khẩu: `EventHub@123` (đúng mật khẩu nhưng tài khoản đang bị khóa) |
| **Các bước thực hiện** | 1. Xác nhận tài khoản `demo20.customer12@example.test` có `status = 'LOCKED'` trong CSDL và ghi nhận số phiên `refresh_tokens`.<br/>2. Mở `/login`, nhập Email và Mật khẩu đúng của tài khoản bị khóa.<br/>3. Nhấn nút `Đăng nhập`. |
| **Kết quả mong đợi** | - Backend từ chối đăng nhập (`401 Unauthorized`); trình duyệt vẫn ở `/login`.<br/>- Hiển thị thông báo lỗi `[role='alert']`: `Email hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.`.<br/>- Không tạo phiên mới trong bảng `refresh_tokens`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_08: Kiểm tra giao diện trang Đăng nhập, nút ẩn/hiện mật khẩu và liên kết chuyển sang Đăng ký

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_08` |
| **Tên Test Case** | Kiểm tra giao diện trang Đăng nhập, nút ẩn/hiện mật khẩu và liên kết chuyển sang Đăng ký |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | UI / Navigation |
| **Mức độ ưu tiên** | **Low** |
| **Tiền điều kiện** | Người dùng chưa đăng nhập (`Guest`). |
| **Dữ liệu đầu vào (Test Data)** | Mật khẩu thử nghiệm UI: `EventHub@123` |
| **Các bước thực hiện** | 1. Truy cập trang chủ `/customer` và nhấn nút `Đăng nhập` trên header.<br/>2. Kiểm tra tiêu đề `Đăng nhập`, form chỉ gồm 2 ô nhập (`Email`, `Mật khẩu`), không có liên kết `Quên mật khẩu`.<br/>3. Nhập mật khẩu, nhấn nút `Hiện mật khẩu` rồi nhấn `Ẩn mật khẩu`.<br/>4. Nhấn liên kết `Đăng ký ngay` ở cuối form. |
| **Kết quả mong đợi** | - Bước 1–2: Mở đúng `/login`, hiển thị tiêu đề `Đăng nhập`, đúng 2 ô nhập liệu, không hiển thị `Quên mật khẩu`.<br/>- Bước 3: Kiểu ô mật khẩu đổi `password` → `text` → `password` cùng thuộc tính `aria-pressed` tương ứng.<br/>- Bước 4: Điều hướng sang trang Đăng ký (`/register`). |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_09: Đăng nhập thành công với vai trò Staff, hiển thị thanh kênh Staff và truy cập `/staff`

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_09` |
| **Tên Test Case** | Đăng nhập thành công với vai trò Staff, hiển thị thanh kênh Staff và truy cập `/staff` |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản `demo20.staff1@example.test` tồn tại với vai trò `STAFF` và trạng thái `ACTIVE`. |
| **Dữ liệu đầu vào (Test Data)** | Email: `demo20.staff1@example.test`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở `/login`, nhập Email và Mật khẩu của Staff.<br/>2. Nhấn nút `Đăng nhập`.<br/>3. Kiểm tra trang đích `/customer`, thanh thông báo vai trò Staff và nút chuyển sang `/staff`.<br/>4. Nhấn liên kết `Bảng làm việc Staff` (hoặc `Kênh Staff`) trên header. |
| **Kết quả mong đợi** | - Bước 2–3: Đăng nhập thành công, chuyển về `/customer`, hiển thị menu tài khoản, thanh thông báo `Tài khoản Nhân viên` và liên kết dẫn tới `/staff`; có phiên active trong `refresh_tokens`.<br/>- Bước 4: Chuyển sang giao diện làm việc của nhân viên tại `/staff`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC02_10: Chuẩn hóa Email (chữ hoa, khoảng trắng) khi đăng nhập và chặn truy cập `/login` khi đã đăng nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC02_10` |
| **Tên Test Case** | Chuẩn hóa Email (chữ hoa, khoảng trắng) khi đăng nhập và chặn truy cập `/login` khi đã đăng nhập |
| **Use Case liên quan** | UC02 – Đăng nhập tài khoản (Login) |
| **Phân loại kiểm thử** | Functional / Security |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản `demo20.customer1@example.test` tồn tại và đang `ACTIVE`. |
| **Dữ liệu đầu vào (Test Data)** | Email có chữ hoa và khoảng trắng đầu cuối: `"  DEMO20.CUSTOMER1@EXAMPLE.TEST  "`<br/>Mật khẩu: `EventHub@123` |
| **Các bước thực hiện** | 1. Mở `/login`, nhập Email = `"  DEMO20.CUSTOMER1@EXAMPLE.TEST  "` và Mật khẩu = `EventHub@123`.<br/>2. Nhấn nút `Đăng nhập`.<br/>3. Sau khi vào `/customer`, điều hướng trực tiếp trên thanh địa chỉ tới `/login`. |
| **Kết quả mong đợi** | - Bước 2: Hệ thống tự cắt khoảng trắng, chuyển chữ thường và đăng nhập thành công về `/customer`.<br/>- Bước 3: Do đã có phiên đăng nhập hợp lệ, `GuestRoute` tự động chuyển hướng khỏi `/login` về `/customer`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
