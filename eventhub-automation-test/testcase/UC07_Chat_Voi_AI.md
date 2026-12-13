# UC07: Trò Chuyện Với Chatbot EventHub

## 1. Thông Tin Use Case

- **Mã Use Case:** UC07
- **Tên Use Case:** Trò chuyện với Chatbot EventHub (EventHub AI)
- **Tác nhân chính (Actor):** Customer, Staff, Organizer, Admin
- **Mục tiêu (Goal):** Hỏi đáp về sự kiện và dữ liệu trong phạm vi quyền của người dùng thông qua trợ lý EventHub AI.
- **Mô tả nghiệp vụ:** Cho phép người dùng đã đăng nhập mở trợ lý ảo EventHub AI ở góc dưới bên phải giao diện để hỏi đáp về sự kiện, vé, quy trình và dữ liệu trong phạm vi quyền của mình; quản lý lịch sử hội thoại, tạo hội thoại mới và xóa hội thoại.
- **Tiền điều kiện (Pre-conditions):**
  - Người dùng đã đăng nhập vào hệ thống EventHub.
  - Frontend (`base.url`), Backend (`api.base.url`, đã cấu hình nhà cung cấp AI) và PostgreSQL (`db.url`, đã nạp `seeddata.sql`) đang hoạt động.
- **Hậu điều kiện (Post-conditions):**
  - Người dùng nhận được câu trả lời phù hợp với phạm vi quyền của mình và nội dung trao đổi được lưu vào lịch sử hội thoại (`ai_conversations`, `ai_messages`) trong cơ sở dữ liệu.

### Dữ liệu thử nghiệm

- **Tài khoản seed:**
  - Customer: `demo20.customer1@example.test` / `EventHub@123`
  - Organizer: `demo20.organizer1@example.test` / `EventHub@123`
- **Hội thoại thử nghiệm (kiểm thử lịch sử, xóa hội thoại, tạo mới & giới hạn 100 tin nhắn):** Tạo động qua `AiChatTestData.seedConversation(...)` và được `AiChatTestSupport` tự động dọn sạch trong bảng `ai_conversations` / `ai_messages` sau mỗi test.

---

## 2. Danh Sách Test Cases Tổng Hợp

| STT | Mã Test Case | Tên / Mục Tiêu Test Case | Phân Loại | Mức Độ Ưu Tiên |
|:---:|:---|:---|:---|:---:|
| 1 | **TC_UC07_01** | Khách chưa đăng nhập không thấy Chatbot; người dùng đăng nhập mở và đóng cửa sổ Chatbot AI | Functional (Happy Path) | **High** |
| 2 | **TC_UC07_02** | Hiển thị không gian vai trò, lời chào và 4 câu hỏi gợi ý nhanh (Quick Prompts) theo vai trò | Functional / Authorization | **High** |
| 3 | **TC_UC07_03** | Chặn gửi tin nhắn khi ô nhập trống hoặc chỉ chứa khoảng trắng | Validation (Negative) | **Medium** |
| 4 | **TC_UC07_04** | Gửi câu hỏi gợi ý nhanh (Quick Prompt), nhận phản hồi AI và lưu vào CSDL | Functional (Happy Path) | **High** |
| 5 | **TC_UC07_05** | Nhập câu hỏi thủ công, nhận phản hồi từ trợ lý AI và làm sạch ô nhập | Functional (Happy Path) | **High** |
| 6 | **TC_UC07_06** | Phóng to và thu nhỏ cửa sổ Chatbot AI | UI / Usability | **Low** |
| 7 | **TC_UC07_07** | Xem lịch sử hội thoại, mở lại hội thoại cũ và xóa hội thoại khỏi lịch sử | Functional / State | **High** |
| 8 | **TC_UC07_08** | Tạo hội thoại mới làm sạch khung chat nhưng vẫn giữ hội thoại cũ trong lịch sử | Functional / State | **Medium** |
| 9 | **TC_UC07_09** | Chặn gửi thêm tin nhắn khi hội thoại đã đạt giới hạn 100 tin nhắn (50 lượt trao đổi) | Boundary / Exception | **High** |
| 10 | **TC_UC07_10** | Xử lý khi dịch vụ AI gặp sự cố (hiển thị thông báo lỗi, giữ lại câu hỏi và nút "Đóng và thử lại") | Exception / Reliability | **High** |

---

## 3. Thiết Kế Chi Tiết Từng Test Case

### TC_UC07_01: Khách chưa đăng nhập không thấy Chatbot; người dùng đăng nhập mở và đóng cửa sổ Chatbot AI

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_01` |
| **Tên Test Case** | Khách chưa đăng nhập không thấy Chatbot; người dùng đăng nhập mở và đóng cửa sổ Chatbot AI |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Trình duyệt mở trang chủ ở trạng thái chưa đăng nhập; có tài khoản khách hàng hợp lệ. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer (`demo20.customer1@example.test`) |
| **Các bước thực hiện** | 1. Truy cập trang chủ khi chưa đăng nhập và kiểm tra góc dưới bên phải.<br/>2. Đăng nhập bằng tài khoản Customer.<br/>3. Nhấp nút launcher **"Hỏi EventHub AI"** để mở cửa sổ chat.<br/>4. Nhấp nút **Đóng (`X`)** để đóng cửa sổ chat.<br/>5. Mở lại cửa sổ chat rồi nhấn phím **Escape**. |
| **Kết quả mong đợi** | 1. Khách chưa đăng nhập không thấy nút launcher Chatbot AI.<br/>2. Sau khi đăng nhập, nút launcher hiển thị và mở được cửa sổ có tiêu đề **EventHub AI**.<br/>3. Đóng được cửa sổ bằng cả nút `X` lẫn phím `Escape`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_02: Hiển thị không gian vai trò, lời chào và 4 câu hỏi gợi ý nhanh (Quick Prompts) theo vai trò

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_02` |
| **Tên Test Case** | Hiển thị không gian vai trò, lời chào và 4 câu hỏi gợi ý nhanh (Quick Prompts) theo vai trò |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional / Authorization |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Có tài khoản Customer và Organizer hợp lệ. |
| **Dữ liệu đầu vào (Test Data)** | Tài khoản Customer (`demo20.customer1@example.test`) và Organizer (`demo20.organizer1@example.test`) |
| **Các bước thực hiện** | 1. Đăng nhập tài khoản Customer và mở cửa sổ Chatbot AI.<br/>2. Quan sát nhãn không gian vai trò, tiêu đề chào mừng và số lượng thẻ gợi ý nhanh.<br/>3. Xóa phiên, đăng nhập tài khoản Organizer và mở cửa sổ Chatbot AI.<br/>4. Quan sát lại nhãn vai trò, tiêu đề chào mừng và danh sách thẻ gợi ý nhanh. |
| **Kết quả mong đợi** | - Customer hiển thị nhãn **"Khách hàng"**, lời chào *"Trải nghiệm tiếp theo của bạn là gì?"* và đủ 4 thẻ gợi ý.<br/>- Organizer hiển thị nhãn **"Nhà tổ chức"**, lời chào *"Cùng tạo nên sự kiện đáng nhớ."* và đủ 4 thẻ gợi ý tương ứng. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_03: Chặn gửi tin nhắn khi ô nhập trống hoặc chỉ chứa khoảng trắng

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_03` |
| **Tên Test Case** | Chặn gửi tin nhắn khi ô nhập trống hoặc chỉ chứa khoảng trắng |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Validation (Negative) |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Người dùng đã đăng nhập và mở cửa sổ Chatbot AI. |
| **Dữ liệu đầu vào (Test Data)** | Chuỗi rỗng `""` và chuỗi khoảng trắng `"     "` |
| **Các bước thực hiện** | 1. Quan sát trạng thái nút **"Gửi câu hỏi"** khi ô nhập đang trống.<br/>2. Nhập chuỗi `"     "` vào ô nhập.<br/>3. Kiểm tra lại trạng thái nút gửi và khung hiển thị tin nhắn. |
| **Kết quả mong đợi** | Nút **"Gửi câu hỏi"** luôn ở trạng thái vô hiệu hóa (`disabled`) và không phát sinh tin nhắn nào trong khung chat. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_04: Gửi câu hỏi gợi ý nhanh (Quick Prompt), nhận phản hồi AI và lưu vào CSDL

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_04` |
| **Tên Test Case** | Gửi câu hỏi gợi ý nhanh (Quick Prompt), nhận phản hồi AI và lưu vào CSDL |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Người dùng Customer đã đăng nhập, dịch vụ AI đang sẵn sàng. |
| **Dữ liệu đầu vào (Test Data)** | Thẻ gợi ý đầu tiên: *"Gợi ý cho tôi những sự kiện sắp diễn ra còn bán vé."* |
| **Các bước thực hiện** | 1. Mở cửa sổ Chatbot AI.<br/>2. Nhấp vào thẻ gợi ý nhanh đầu tiên (**01 Khám phá sự kiện**).<br/>3. Chờ trợ lý AI phản hồi.<br/>4. Kiểm tra dữ liệu bảng `ai_conversations` trong CSDL. |
| **Kết quả mong đợi** | 1. Tin nhắn câu hỏi xuất hiện trong khung chat.<br/>2. Trợ lý AI trả về câu trả lời có nội dung hợp lệ.<br/>3. Số lượng cuộc hội thoại của tài khoản trong bảng `ai_conversations` tăng thêm 1. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_05: Nhập câu hỏi thủ công, nhận phản hồi từ trợ lý AI và làm sạch ô nhập

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_05` |
| **Tên Test Case** | Nhập câu hỏi thủ công, nhận phản hồi từ trợ lý AI và làm sạch ô nhập |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional (Happy Path) |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Người dùng Customer đã đăng nhập, dịch vụ AI đang sẵn sàng. |
| **Dữ liệu đầu vào (Test Data)** | `"Hướng dẫn tôi cách xem lại vé điện tử sau khi đặt vé thành công?"` |
| **Các bước thực hiện** | 1. Mở cửa sổ Chatbot AI.<br/>2. Nhập câu hỏi vào ô nhập và kiểm tra nút gửi được kích hoạt.<br/>3. Nhấn nút **"Gửi câu hỏi"**.<br/>4. Kiểm tra ô nhập, tin nhắn người dùng, phản hồi AI và CSDL. |
| **Kết quả mong đợi** | 1. Tin nhắn người dùng hiển thị đúng nội dung đã nhập.<br/>2. Ô nhập câu hỏi được làm sạch về rỗng ngay sau khi gửi.<br/>3. Trợ lý AI phản hồi có nội dung và cuộc hội thoại được lưu vào `ai_conversations`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_06: Phóng to và thu nhỏ cửa sổ Chatbot AI

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_06` |
| **Tên Test Case** | Phóng to và thu nhỏ cửa sổ Chatbot AI |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | UI / Usability |
| **Mức độ ưu tiên** | **Low** |
| **Tiền điều kiện** | Người dùng đã đăng nhập và mở cửa sổ Chatbot AI. |
| **Dữ liệu đầu vào (Test Data)** | N/A |
| **Các bước thực hiện** | 1. Kiểm tra trạng thái mặc định của cửa sổ chat.<br/>2. Nhấp nút **"Mở rộng"** trên thanh tiêu đề.<br/>3. Nhấp nút **"Thu nhỏ"** để trở lại kích thước ban đầu. |
| **Kết quả mong đợi** | Cửa sổ chat chuyển sang trạng thái phóng to (`expanded`) khi mở rộng và quay lại kích thước mặc định khi thu nhỏ. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_07: Xem lịch sử hội thoại, mở lại hội thoại cũ và xóa hội thoại khỏi lịch sử

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_07` |
| **Tên Test Case** | Xem lịch sử hội thoại, mở lại hội thoại cũ và xóa hội thoại khỏi lịch sử |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional / State |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản Customer đã có sẵn 1 hội thoại gồm 4 tin nhắn (2 lượt hỏi-đáp) trong CSDL. |
| **Dữ liệu đầu vào (Test Data)** | Tiêu đề hội thoại: `"Hội thoại kiểm thử lịch sử UC07"` |
| **Các bước thực hiện** | 1. Mở cửa sổ Chatbot AI và nhấp nút **"Lịch sử hội thoại"**.<br/>2. Chọn hội thoại `"Hội thoại kiểm thử lịch sử UC07"` để mở lại.<br/>3. Mở lại danh sách lịch sử, nhấp nút xóa hội thoại và xác nhận **"Xóa"**.<br/>4. Nhấp nút **"Quay lại trò chuyện"**. |
| **Kết quả mong đợi** | 1. Danh sách lịch sử hiển thị hội thoại đã lưu.<br/>2. Khi chọn hội thoại, khung chat tải đầy đủ 2 tin nhắn người dùng và 2 phản hồi của trợ lý.<br/>3. Sau khi xác nhận xóa, hội thoại biến mất khỏi danh sách và bị xóa khỏi `ai_conversations`.<br/>4. Quay lại khung chat hiển thị màn hình chào mừng ban đầu. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_08: Tạo hội thoại mới làm sạch khung chat nhưng vẫn giữ hội thoại cũ trong lịch sử

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_08` |
| **Tên Test Case** | Tạo hội thoại mới làm sạch khung chat nhưng vẫn giữ hội thoại cũ trong lịch sử |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Functional / State |
| **Mức độ ưu tiên** | **Medium** |
| **Tiền điều kiện** | Tài khoản Organizer đang mở một hội thoại cũ có sẵn tin nhắn. |
| **Dữ liệu đầu vào (Test Data)** | Tiêu đề hội thoại cũ: `"Hội thoại cũ trước khi tạo mới"` |
| **Các bước thực hiện** | 1. Mở cửa sổ Chatbot AI và chọn hội thoại cũ từ lịch sử.<br/>2. Nhấp nút **"Hội thoại mới"** (`+`) trên thanh tiêu đề.<br/>3. Kiểm tra khung chat và trạng thái hội thoại cũ trong CSDL. |
| **Kết quả mong đợi** | Khung chat trở về màn hình chào mừng, không còn tin nhắn của hội thoại cũ, nhưng hội thoại cũ vẫn được giữ nguyên trong bảng `ai_conversations`. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_09: Chặn gửi thêm tin nhắn khi hội thoại đã đạt giới hạn 100 tin nhắn (50 lượt trao đổi)

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_09` |
| **Tên Test Case** | Chặn gửi thêm tin nhắn khi hội thoại đã đạt giới hạn 100 tin nhắn (50 lượt trao đổi) |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Boundary / Exception |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Tài khoản Customer có sẵn 1 hội thoại đã chứa đúng 100 tin nhắn (50 lượt hỏi-đáp). |
| **Dữ liệu đầu vào (Test Data)** | Câu hỏi thứ 101: `"Cho tôi hỏi thêm về sự kiện âm nhạc cuối tuần?"` |
| **Các bước thực hiện** | 1. Mở hội thoại đã đạt 100 tin nhắn từ danh sách lịch sử.<br/>2. Nhập câu hỏi vào ô nhập và nhấn **"Gửi câu hỏi"**.<br/>3. Quan sát thông báo lỗi, nội dung ô nhập và số tin nhắn trong CSDL. |
| **Kết quả mong đợi** | 1. Hệ thống từ chối gửi thêm và hiển thị thông báo **"Hội thoại đã đạt 50 lượt trao đổi. Vui lòng tạo hội thoại mới."**.<br/>2. Câu hỏi chưa gửi được vẫn giữ lại trong ô nhập.<br/>3. Số tin nhắn của hội thoại trong CSDL vẫn giữ nguyên là 100. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |

### TC_UC07_10: Xử lý khi dịch vụ AI gặp sự cố (hiển thị thông báo lỗi, giữ lại câu hỏi và nút "Đóng và thử lại")

| Thuộc tính | Chi tiết |
|:---|:---|
| **Mã Test Case** | `TC_UC07_10` |
| **Tên Test Case** | Xử lý khi dịch vụ AI gặp sự cố (hiển thị thông báo lỗi, giữ lại câu hỏi và nút "Đóng và thử lại") |
| **Use Case liên quan** | UC07 - Trò chuyện với Chatbot EventHub |
| **Phân loại kiểm thử** | Exception / Reliability |
| **Mức độ ưu tiên** | **High** |
| **Tiền điều kiện** | Người dùng Customer đã đăng nhập; mô phỏng dịch vụ AI trả mã lỗi HTTP 503. |
| **Dữ liệu đầu vào (Test Data)** | Câu hỏi: `"Có sự kiện nào diễn ra vào cuối tuần không?"` |
| **Các bước thực hiện** | 1. Mở cửa sổ Chatbot AI, mô phỏng `/api/ai/chat` trả lỗi `503` rồi gửi câu hỏi.<br/>2. Quan sát banner thông báo lỗi và nội dung còn lại trong ô nhập.<br/>3. Tải lại trang, mô phỏng `/api/ai/status` trả lỗi `503` rồi mở cửa sổ Chatbot AI.<br/>4. Quan sát nút **"Đóng và thử lại"** và nhấp vào nút đó. |
| **Kết quả mong đợi** | 1. Khi gửi câu hỏi lỗi: Chatbot không bị treo, hiển thị thông báo lỗi rõ ràng và giữ lại nội dung câu hỏi trong ô nhập.<br/>2. Khi lỗi kết nối lúc khởi tạo: hiển thị thông báo lỗi kèm nút **"Đóng và thử lại"**; nhấp nút sẽ đóng cửa sổ Chatbot AI. |
| **Kết quả thực tế** | *(Chờ thực thi kiểm thử)* |
| **Trạng thái** | Ready - Automated |
