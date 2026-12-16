# EventHub Selenium Automation Testing Framework

Framework kiểm thử tự động giao diện (UI Automation Testing) cho hệ thống **EventHub**, sử dụng **Java 21, Selenium WebDriver 4.x, TestNG và mô hình Page Object Model (POM)** — tập trung vào **13 nhóm chức năng cốt lõi** của bài toán (**88 Test Cases** + kiểm thử tải JMeter).

> **Quy chuẩn thiết kế:**
> - **Mỗi Test Case là 1 class Java độc lập** đặt trong package theo đúng tên chức năng (`src/test/java/com/eventhub/automation/tests/<chuc_nang>/`).
> - Tài liệu đặc tả test case đặt tại `testcase/*.md`, chỉ ghi **tên chức năng và tên test case** (không dùng mã UC/TC), khớp 1-1 với code test.
> - **Chế độ quan sát trực quan:** Tự động làm chậm thao tác theo `step.delay` trong `config.properties` và tô viền nổi bật phần tử thao tác (`highlightElement`).
> - **Tự động dọn dẹp dữ liệu:** `DatabaseCleaner` chụp snapshot trước khi chạy và tự động rollback các bản ghi phát sinh sau mỗi test.

---

## 1. Cấu Trúc Dự Án

```text
eventhub-automation-test/
├── pom.xml                                   # Selenium 4.x, TestNG 7.x, PostgreSQL JDBC, SLF4J
├── testng.xml                                # Suite cấu hình chạy toàn bộ 13 nhóm chức năng cốt lõi
├── mvnw / mvnw.cmd                           # Maven Wrapper tích hợp CLI chạy test nhanh
├── testcase/                                 # 13 tài liệu đặc tả test case (*.md) + README_DATA.md
├── load-test/                                # Kịch bản kiểm thử tải JMeter (10 vé / 1.000 người đặt)
└── src/
    ├── main/
    │   ├── resources/config.properties       # URL FE/BE, kết nối DB, trình duyệt, step.delay, tài khoản mẫu
    │   └── java/com/eventhub/automation/
    │       ├── config/ConfigurationManager.java
    │       ├── driver/DriverManager.java
    │       ├── pages/                        # Page Objects cho các màn hình Web & VNPay Sandbox
    │       └── utils/                        # DataHelper, DatabaseCleaner, VnPaySimulator
    └── test/java/com/eventhub/automation/
        ├── BaseTest.java                     # Khởi tạo WebDriver, chụp ảnh khi fail, rollback DB
        └── tests/                            # 88 Test Cases cốt lõi trong 13 package + CheckEnvironmentTest
```

---

## 2. Danh Mục 13 Nhóm Chức Năng Cốt Lõi (Đánh Số Thứ Tự Chạy 01 – 13)

| STT | Vai trò | Chức năng | Số Test | Package Java | Tài liệu Test Case | Lệnh chạy nhanh |
|:---:|:---|:---|:---:|:---|:---|:---|
| **01** | Guest | Đăng ký tài khoản | 7 | `register` | [Dang_Ky_Tai_Khoan.md](testcase/Dang_Ky_Tai_Khoan.md) | `.\mvnw test 1` |
| **02** | Guest | Đăng nhập | 8 | `login` | [Dang_Nhap.md](testcase/Dang_Nhap.md) | `.\mvnw test 2` |
| **03** | Customer | Tìm kiếm và lọc sự kiện | 7 | `explore` | [Tim_Kiem_Va_Loc_Su_Kien.md](testcase/Tim_Kiem_Va_Loc_Su_Kien.md) | `.\mvnw test 3` |
| **04** | Customer | Đặt vé và thanh toán | 8 | `booking` | [Dat_Ve_Va_Thanh_Toan.md](testcase/Dat_Ve_Va_Thanh_Toan.md) | `.\mvnw test 4` |
| **05** | Customer | Xem vé điện tử và mã QR | 6 | `my_tickets` | [Xem_Ve_Dien_Tu_Va_Ma_QR.md](testcase/Xem_Ve_Dien_Tu_Va_Ma_QR.md) | `.\mvnw test 5` |
| **06** | Staff | Soát vé (Check-in) | 9 | `staff_checkin` | [Soat_Ve_Check_In.md](testcase/Soat_Ve_Check_In.md) | `.\mvnw test 6` |
| **07** | Organizer | Tạo sự kiện | 8 | `create_event` | [Tao_Su_Kien.md](testcase/Tao_Su_Kien.md) | `.\mvnw test 7` |
| **08** | Organizer | Hủy sự kiện | 6 | `cancel_event` | [Huy_Su_Kien.md](testcase/Huy_Su_Kien.md) | `.\mvnw test 8` |
| **09** | Organizer | Quản lý đơn đặt vé | 6 | `organizer_bookings` | [Quan_Ly_Don_Dat_Ve.md](testcase/Quan_Ly_Don_Dat_Ve.md) | `.\mvnw test 9` |
| **10** | Organizer | Quản lý ví và yêu cầu rút tiền | 7 | `organizer_wallet` | [Quan_Ly_Vi_Va_Yeu_Cau_Rut_Tien.md](testcase/Quan_Ly_Vi_Va_Yeu_Cau_Rut_Tien.md) | `.\mvnw test 10` |
| **11** | Admin | Xét duyệt sự kiện | 6 | `admin_event_approval` | [Xet_Duyet_Su_Kien.md](testcase/Xet_Duyet_Su_Kien.md) | `.\mvnw test 11` |
| **12** | Admin | Xét duyệt yêu cầu rút tiền | 6 | `admin_payout` | [Xet_Duyet_Yeu_Cau_Rut_Tien.md](testcase/Xet_Duyet_Yeu_Cau_Rut_Tien.md) | `.\mvnw test 12` |
| **13** | Admin | Hoàn tiền sự kiện đã hủy | 4 | `admin_refunds` | [Hoan_Tien_Su_Kien_Da_Huy.md](testcase/Hoan_Tien_Su_Kien_Da_Huy.md) | `.\mvnw test 13` |

**Tổng cộng:** **88 Test Cases cốt lõi** trong **13 nhóm chức năng** (+ `CheckEnvironmentTest` và kịch bản tải JMeter `load-test/eventhub-booking-1000-users.jmx`).

---

## 3. Hướng Dẫn Chạy Test

### 3.1. Điều kiện tiên quyết
- Frontend (`http://localhost:5173`), Backend (`http://localhost:8080`) và PostgreSQL (`eventhub_db` đã nạp dữ liệu `seeddata.sql`) đang hoạt động.
- Mở PowerShell / Terminal tại thư mục `eventhub-automation-test`:

```powershell
cd E:\Coding\Do_an\Code\eventhub-backend\eventhub-automation-test
```

### 3.2. Các lệnh chạy nhanh qua CLI (`mvnw`)

`mvnw` / `mvnw.cmd` tích hợp sẵn bộ phân giải lệnh (`.mvn/test-cli.ps1` cho Windows và `.mvn/test-cli.sh` cho Git Bash/Linux/macOS):

```powershell
# 1. Xem danh sách 13 nhóm chức năng cốt lõi và số lượng test:
.\mvnw test list

# 2. Xem danh sách chi tiết từng test case trong 1 nhóm (theo STT hoặc tên package):
.\mvnw test list 4
.\mvnw test list booking

# 3. Chạy toàn bộ test của 1 nhóm theo STT (01 - 13) hoặc tên package:
.\mvnw test 1
.\mvnw test 4
.\mvnw test booking
.\mvnw test admin_refunds

# 4. Chạy nhiều nhóm hoặc theo khoảng STT:
.\mvnw test 1 2
.\mvnw test 3-5
.\mvnw test 11-13

# 5. Chạy ĐÚNG 1 test case cụ thể (theo <STT nhóm>.<STT test> hoặc tên class):
.\mvnw test 4.1
.\mvnw test 7.1
.\mvnw test BookSingleTicketSuccessTest

# 6. Chạy theo Vai trò (Actor) hoặc bộ kiểm tra nhanh:
.\mvnw test env          # Kiểm tra kết nối Backend, Frontend & Database
.\mvnw test smoke        # Chạy CheckEnvironment + test đầu tiên của mỗi nhóm
.\mvnw test guest        # Nhóm Guest (01 - 02)
.\mvnw test customer     # Nhóm Customer (03 - 05)
.\mvnw test staff        # Nhóm Staff (06)
.\mvnw test organizer    # Nhóm Organizer (07 - 10)
.\mvnw test admin        # Nhóm Admin (11 - 13)
.\mvnw test all          # Chạy toàn bộ 88 test case (testng.xml)
```

### 3.3. Tùy chọn kết hợp (không cần gõ `-D`)

```powershell
.\mvnw test 4 headless            # Chạy ngầm Chrome (không hiện cửa sổ trình duyệt)
.\mvnw test 4 fast                # Tắt delay giữa các bước (step.delay=0)
.\mvnw test 4 headless fast       # Chạy ngầm siêu nhanh
.\mvnw test 4 slow                # Chạy chậm 2s/bước để trình diễn/quan sát
.\mvnw test 4 edge                # Đổi sang trình duyệt Microsoft Edge
.\mvnw test 4 docker              # Ép dùng DB Docker (localhost:5433) — mặc định CLI tự nhận diện
.\mvnw test 4 local               # Ép dùng DB Local (localhost:5432) — mặc định CLI tự nhận diện
.\mvnw test 4 no-rollback         # Tạm tắt tự động rollback DB để debug dữ liệu
.\mvnw test 4 ignore-fail         # Không dừng BUILD FAILURE khi có test fail
```

---

## 4. Lưu Ý Riêng Cho Nhóm 04 – Đặt Vé Và Thanh Toán (`booking`)

- Dữ liệu `seeddata.sql` cần được nạp trong vòng 2 tuần gần nhất (để sự kiện còn trong thời gian mở bán).
- Các kịch bản thanh toán qua VNPay điều hướng thật sang cổng **VNPay Sandbox** (`sandbox.vnpayment.vn`), chọn phương thức **App Ngân hàng và Ví điện tử (VNPAYQR)** mở tới màn hình quét mã QR rồi mới ký **HMAC-SHA512** bằng `VNPAY_HASH_SECRET` để gửi IPN (`/api/payments/vnpay/ipn`) và mở Return URL về EventHub.
- Kịch bản tải **10 vé / 1.000 người đặt đồng thời** được chạy riêng trên Apache JMeter với file [eventhub-booking-1000-users.jmx](load-test/eventhub-booking-1000-users.jmx) (xem hướng dẫn tại [README_JMETER.md](load-test/README_JMETER.md)).
