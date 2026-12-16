# Hướng Dẫn Chạy Kiểm Thử Tải 1.000 Người Đặt 10 Vé Bằng Apache JMeter

File kịch bản đã cấu hình sẵn: **`eventhub-booking-1000-users.jmx`** (dùng cho Sự kiện `#21` – *Đêm nhạc Thành phố lên đèn*, loại vé `#62` – *VIP*).

---

## Bước 1: Cài đặt Apache JMeter trên Windows
1. Tải bản mới nhất tại https://jmeter.apache.org/download_jmeter.cgi (chọn file `apache-jmeter-5.6.3.zip` ở mục **Binaries**).
2. Giải nén ra ổ `D:\Program\apache-jmeter-5.6.3` (máy bạn đã có sẵn Java 21 nên không cần cài thêm Java).
3. Chạy file `D:\Program\apache-jmeter-5.6.3\bin\jmeter.bat` để mở giao diện JMeter.

---

## Bước 2: Đặt số lượng vé VIP (`#62`) về đúng `10` vé trước khi bắn tải
Chạy 1 dòng lệnh PowerShell sau (nếu đang chạy **Docker**):

```powershell
docker exec eventhub-postgres-1 psql -U postgres -d eventhub_db -c "UPDATE ticket_types SET remaining_quantity = 10, reserved_quantity = 0 WHERE id = 62;"
```
*(Nếu chạy DB **Local** cổng `5432`, dùng: `$env:PGPASSWORD="30032004"; psql -h localhost -p 5432 -U postgres -d eventhub_db -c "UPDATE ticket_types SET remaining_quantity = 10, reserved_quantity = 0 WHERE id = 62;"`)*

---

## Bước 3: Mở kịch bản và bấm Chạy trong JMeter
1. Trong JMeter chọn **File → Open** → mở file:
   `E:\Coding\Do_an\Code\eventhub-backend\eventhub-automation-test\load-test\eventhub-booking-1000-users.jmx`
2. Bấm nút **Start (mũi tên màu xanh lá ▶)** trên thanh công cụ.
3. JMeter sẽ tự động:
   - **Step 1 (`setUp`):** Đăng nhập lấy cookie `access_token`.
   - **Step 2 (`1000 Threads` + `Synchronizing Timer`):** Gom đủ **1.000 người dùng ảo** rồi đồng loạt bắn `POST /api/bookings` vào cùng 1 thời điểm.

---

## Bước 4: Xem kết quả trực quan ngay trên giao diện JMeter & CSDL
1. **Summary Report (Bảng tổng hợp):**
   - `Samples`: **`1000`**
   - `Error %`: **`99.00%`** *(vì JMeter coi `HTTP 409 Conflict` là lỗi — tức là **10 request `201 Created` (1%) thành công** và **990 request `409 Conflict` (99%) bị từ chối hết vé**!)*
   - Xem được **Throughput** (số request/giây) và thời gian phản hồi **Average / Min / Max**.
2. **View Results Tree (Xem chi tiết từng request):**
   - **10 dòng màu xanh lá** → `Response code: 201` (giữ vé thành công).
   - **990 dòng màu đỏ** → `Response code: 409`, nội dung `"Not enough tickets available"`.
3. **Kiểm chứng kho vé trong PostgreSQL (chứng minh 0% bán vượt kho):**
   ```powershell
   docker exec eventhub-postgres-1 psql -U postgres -d eventhub_db -c "SELECT id, name, quantity, remaining_quantity, reserved_quantity FROM ticket_types WHERE id = 62;"
   ```
   Kết quả phải hiển thị: **`remaining_quantity = 0`**, **`reserved_quantity = 10`** (không bao giờ âm kho!).

---

## Bước 5: Dọn lại dữ liệu sau khi demo xong
```powershell
docker exec eventhub-postgres-1 psql -U postgres -d eventhub_db -c "DELETE FROM booking_items WHERE ticket_types_id = 62 AND bookings_id IN (SELECT id FROM bookings WHERE status = 'PENDING'); DELETE FROM bookings WHERE status = 'PENDING' AND events_id = 21; UPDATE ticket_types SET remaining_quantity = 56, reserved_quantity = 0 WHERE id = 62;"
```

> **Mẹo trình bày khi báo cáo đồ án:** Bạn có thể xuất hẳn báo cáo HTML có biểu đồ đẹp bằng dòng lệnh JMeter (chế độ không giao diện):
> ```powershell
> D:\Program\apache-jmeter-5.6.3\bin\jmeter.bat -n -t load-test\eventhub-booking-1000-users.jmx -l load-test\results.jtl -e -o load-test\html-report
> ```
> Sau đó mở `load-test\html-report\index.html` trên trình duyệt sẽ có đầy đủ biểu đồ **Response Code, Throughput, Latency Over Time** để chụp đưa vào slide/báo cáo!

