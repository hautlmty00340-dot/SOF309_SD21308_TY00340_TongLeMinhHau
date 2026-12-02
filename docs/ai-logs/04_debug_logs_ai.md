# Nhật ký AI — Debug (Tuần 5, một phần Y6)

## Mục tiêu
Ghi lại lỗi thật gặp phải khi cố chạy ứng dụng/kịch bản Selenium trong phiên làm việc với AI, cách AI phân
tích log, và hướng xử lý. Theo quy tắc của repo: không khẳng định đã sửa/pass nếu chưa chạy lại để xác nhận.

## Lỗi 1 — Tomcat không bind được cổng 8080 trong môi trường chạy AI (không phải máy sinh viên)

### Log lỗi thật
```
java.io.IOException: Unable to establish loopback connection
  at java.base/sun.nio.ch.PipeImpl$Initializer.run(PipeImpl.java:103)
  at java.base/sun.nio.ch.WEPollSelectorImpl.<init>(WEPollSelectorImpl.java:78)
  at java.base/java.nio.channels.Selector.open(Selector.java:295)
  at org.apache.tomcat.util.net.NioEndpoint$Poller.<init>(NioEndpoint.java:613)
Caused by: java.net.SocketException: Invalid argument: connect
  at java.base/sun.nio.ch.UnixDomainSockets.connect0(Native Method)
```
→ `org.springframework.boot.web.server.WebServerException: Unable to start embedded Tomcat server`
→ `ApplicationContextException: Failed to start bean 'webServerStartStop'` → `mvn spring-boot:run` BUILD FAILURE.

### Prompt gửi AI phân tích
> Đây là log lỗi khi chạy `mvn spring-boot:run`. Tomcat không start được, nguyên nhân gốc là
> `SocketException: Invalid argument: connect` khi mở `Selector` qua `PipeImpl.Initializer.run`. Đây là lỗi
> code của app hay lỗi môi trường?

### Phân tích của AI
Đây **không phải lỗi trong mã nguồn AU Badminton**. NIO `Selector.open()` trên Windows tạo một cặp socket
loopback nội bộ (`127.0.0.1`) để Tomcat NioEndpoint hoạt động; `Invalid argument: connect` ở tầng
`UnixDomainSockets`/`SocketChannel` cho thấy tiến trình đang chạy trong một môi trường có **chính sách mạng
hạn chế việc tự kết nối loopback** (sandbox của phiên làm việc AI trong trường hợp này), không liên quan gì
đến `application.properties`, cấu hình DB hay code controller. Trên máy cá nhân của sinh viên (không có hạn
chế mạng dạng sandbox), Tomcat bind cổng 8080 bình thường như đã từng chạy thành công ở Tuần 1–2 (ghi trong
`docs/ai-logs/01_test_design_ai.md`, `02_junit_script_ai.md`).

### Kết luận và trạng thái
- Không có thay đổi mã nguồn nào được thực hiện để "sửa" lỗi này, vì không phải lỗi của ứng dụng.
- Hệ quả thực tế: trong phiên làm việc dùng AI dựng khung Selenium/TestNG/CI (Tuần 3–5), AI **không thể tự
  khởi động ứng dụng thật để chạy Selenium thật và xác nhận bằng chứng**. Toàn bộ phần Selenium/TestNG/CI
  được viết và biên dịch sạch (`mvn test-compile` pass) nhưng **chưa chạy thực tế** — sinh viên cần tự chạy
  trên máy mình (có Chrome + SQL Server, không có hạn chế mạng sandbox) theo hướng dẫn ở
  `docs/ai-logs/03_selenium_pom_ai.md` để lấy bằng chứng Pass/Fail thật và điền vào bảng ghi nhận.
- Không đổi `Caused by` thành đã sửa; mục này chỉ ghi nhận **nguyên nhân môi trường**, không phải bug cần
  fix trong code.

## Lỗi 2 — Test JUnit `testCreateBookingReturnsControlledErrorWhenOpeningHoursAreMisconfigured` (kế thừa từ Tuần 2, đã sửa 02/12/2026)

### Hiện trạng ban đầu
Khi chạy `mvn test` mặc định (không đụng tới UI), 44/45 test Controller pass, 1 test lỗi:
```
DateTimeParseException: Text 'not-a-time' could not be parsed at index 0
  at com.aubadminton.controller.BookingsControllerTest.testCreateBookingReturnsControlledErrorWhenOpeningHoursAreMisconfigured
```

### Phân tích
Đây là hành vi **đã được ghi nhận có chủ đích** ở Tuần 2
(`docs/ai-logs/02_junit_script_ai.md`, mục "Bổ sung: Test bug cấu hình giờ mở cửa — W2-BOOK-SETTINGS-01"):
`BookingsController.createBooking()` parse `open_time`/`close_time` bằng `LocalTime.parse(...)` **ngoài**
khối try-catch, nên dữ liệu `app_settings` sai định dạng sẽ làm lộ `DateTimeParseException` thô (HTTP 500
whitelabel) thay vì JSON lỗi có kiểm soát.

### Trạng thái — đã sửa
Trong phiên làm việc Tuần 3–5 (02/12/2026), người dùng yêu cầu rà lại bug còn tồn đọng; AI xác nhận lại đúng
vị trí lỗi (`BookingsController.java:129-131`) và bọc hai lệnh `LocalTime.parse` trong một `try-catch` riêng,
trả `ResponseEntity.internalServerError()` kèm JSON `success=false` khi parse lỗi — đúng hợp đồng mà test đã
viết sẵn, không đổi logic nghiệp vụ nào khác. Chạy lại `mvn test`: **45/45 pass, BUILD SUCCESS**. Chi tiết fix
xem `docs/ai-logs/02_junit_script_ai.md`.
