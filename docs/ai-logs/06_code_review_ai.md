# Nhật ký AI — Review code và tối ưu (Tuần 6)

## Mục tiêu
Yêu cầu AI đọc lại code controller thật (không phải test) để tìm lỗi tiềm ẩn, chỗ không nhất quán và code trùng lặp, trước khi nộp bài — đúng giai đoạn "Tối ưu & Review" của Y6.

## Prompt sử dụng
> Đọc toàn bộ `src/main/java/com/aubadminton/controller/AuthController.java` và `BookingsController.java`. Tìm: (1) endpoint nào thiếu try-catch nhất quán so với các endpoint khác trong cùng class — nhất là lỗi tương tự bug giờ mở cửa đã sửa ở Tuần 2; (2) đoạn code trùng lặp giữa các file; (3) chỗ ép kiểu hoặc truy cập dữ liệu không an toàn. Liệt kê từng phát hiện kèm số dòng, không tự sửa code nghiệp vụ khi chưa được xác nhận.

## Phát hiện và đề xuất của AI

| # | Vị trí | Phát hiện | Đề xuất |
|---|---|---|---|
| 1 | `BookingsController.revenue()` (dòng 185–228) | Đây là endpoint duy nhất trong file không có khối `try-catch` bao quanh truy vấn DB, trong khi mọi endpoint khác (`getBookings`, `createBooking`, `getSummary`...) đều bắt `Exception` và trả JSON `success=false`. Nếu DB lỗi hoặc tham số gây lỗi SQL, request sẽ văng lỗi 500 Whitelabel mặc định thay vì JSON nhất quán — **cùng dạng bug đã sửa ở Tuần 2 cho `createBooking`**, nhưng chưa được áp dụng lại ở đây. | Bọc phần truy vấn trong try-catch, log lỗi bằng `LOG.error(...)`, trả `internalServerError()` với JSON lỗi giống các endpoint khác. |
| 2 | `AuthController.uploadAvatar()` (dòng 208–219) và `BookingsController.uploadDepositImage()` (dòng 277–289) | Đoạn kiểm tra magic byte PNG/JPEG/WebP được viết lặp lại gần như y hệt ở hai class khác nhau. | Tách thành một class tiện ích dùng chung, ví dụ `ImageSniffer.detect(byte[])`, trả về enum/`Optional<String>` loại ảnh, dùng chung cho cả hai nơi upload. |
| 3 | `BookingsController.updateStatus()` (dòng 259–260) | Ép kiểu trực tiếp `booking.get("date")` sang `java.sql.Date` và `booking.get("start_time")` sang `java.sql.Time` không có kiểm tra `instanceof` trước; nếu driver JDBC trả kiểu khác (ví dụ sau khi nâng cấp driver hoặc đổi cấu hình mapping) sẽ ném `ClassCastException` không rõ ràng thay vì lỗi nghiệp vụ dễ hiểu. | Kiểm tra `instanceof` trước khi ép kiểu, hoặc chuẩn hóa qua `RowMapper` riêng để tránh ép kiểu rải rác trong controller. |
| 4 | `AuthController.uploadAvatar()` dòng 222 | Biến cục bộ đặt tên `result` trùng tên với phương thức tĩnh `result(boolean, String)` của chính class — hợp lệ về cú pháp nhưng dễ gây nhầm khi đọc code. | Đổi tên biến cục bộ thành `response` cho khỏi trùng, giữ nguyên tên phương thức `result(...)`. |
| 5 | `AuthController.matchPassword()` dòng 58–60 | Nhánh so sánh mật khẩu dạng plaintext cho "tài khoản demo cũ" (không có tiền tố `pbkdf2$`) là một lối thoát bảo mật có chủ đích, đã được ghi chú rõ trong code. AI không tự xoá vì không biết các tài khoản demo đó có còn cần dùng cho việc chấm bài hay không. | Nếu không còn cần tài khoản demo plaintext, nên xoá nhánh này và migrate toàn bộ sang PBKDF2; nếu vẫn cần cho demo, nên ghi rõ trong báo cáo đây là giới hạn đã biết, không phải lỗi sót. |

## Quyết định của sinh viên

| # | Quyết định | Lý do |
|---|---|---|
| 1 | **Đã áp dụng** (commit `8df5711`). Đây là bug thật cùng loại với lỗi đã tìm thấy và sửa ở Tuần 2, để nguyên sẽ bị giáo viên hỏi "tại sao chỉ sửa 1 chỗ mà không rà soát toàn bộ file". | Rủi ro cao, sửa đơn giản (thêm try-catch), không đổi hành vi khi không có lỗi. |
| 2 | **Không áp dụng ngay.** Tách class dùng chung là refactor đúng nhưng không bắt buộc để chấm điểm Y1-Y6; để tránh phá vỡ test hiện có sát ngày nộp. Ghi nhận lại để làm sau nếu còn thời gian. | Đúng tinh thần "không chú trọng lập trình" của đề bài — ưu tiên kiểm thử hơn refactor. |
| 3 | **Không áp dụng ngay**, nhưng ghi nhận là rủi ro đã biết. Trong môi trường hiện tại (SQL Server + driver cố định), hành vi ép kiểu vẫn đúng; chỉ rủi ro nếu đổi driver/cấu hình sau này. | Không có bằng chứng lỗi xảy ra thật trong môi trường đang test. |
| 4 | **Không áp dụng.** Chỉ là nit về đặt tên, không ảnh hưởng hành vi hay điểm số; để nguyên tránh thay đổi không cần thiết sát ngày nộp. | Rủi ro thấp nhất trong 5 đề xuất, không đáng để đổi code đã test pass. |
| 5 | **Giữ nguyên nhánh plaintext**, ghi rõ trong báo cáo đây là giới hạn đã biết của bản demo, không phải lỗi sót khi bảo vệ bị hỏi. | Không rõ các tài khoản demo cũ (nếu có) có đang được dùng để chấm bài hay không; xoá nhầm có thể khiến tài khoản demo không đăng nhập được giữa buổi bảo vệ. |

## Xác minh sau khi áp dụng mục #1
Đã bọc `revenue()` trong try-catch, log lỗi bằng `LOG.error(...)` và trả `internalServerError()` với JSON `success=false` giống các endpoint khác (commit `8df5711`). Chạy lại `mvn test`: `BUILD SUCCESS`, `BookingsControllerTest` vẫn 27/27 pass, tổng 82/82 — không có test nào bị vỡ do thay đổi này.

## Ghi chú
Không tự ý sửa code nghiệp vụ khi AI chỉ mới đề xuất; mọi thay đổi thật trong file `.java` đều phải chạy lại `mvn test` để xác nhận còn pass trước khi commit.
