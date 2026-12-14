# Nhật ký AI — Khung Selenium Page Object Model (Tuần 3) & Nâng cấp TestNG (Tuần 4)

## Mục tiêu
Xây khung tự động hóa UI bằng Selenium WebDriver theo mô hình Page Object Model (POM) cho đúng các màn
hình thật của AU Badminton (`login.html`, `signup.html`, `courts.html`, `court-detail.html`), tách biệt
locator (trong `pages/`) khỏi kịch bản test (trong `tests/`).

## Prompt sử dụng
> Đọc mã nguồn HTML thật trong `src/main/resources/static/` (login, signup, courts, court-detail) để lấy
> đúng id/class locator, không bịa locator. Xây Page Object cho các trang đó dưới
> `src/test/java/com/aubadminton/ui/pages/`, dùng `WebDriverWait` + `ExpectedConditions`, tuyệt đối không
> `Thread.sleep()`. Viết kịch bản test ở `src/test/java/com/aubadminton/ui/tests/` cho luồng đăng nhập và
> luồng đặt sân. Đảm bảo `mvn test` (không bật profile UI) vẫn chỉ chạy 45 Unit Test Controller của Tuần 2,
> không được làm đỏ build mặc định vì thiếu Chrome/SQL Server.

## Kết quả hỗ trợ

### Locator lấy từ HTML thật (không suy đoán)
- `login.html`: `#username`, `#password`, `#loginBtn`, thông báo lỗi `#login-error-global` (được JS tạo
  động khi đăng nhập thất bại).
- `signup.html`: `#fullname`, `#username`, `#phone`, `#password`, `#confirmPassword`, `#signupBtn`. Quốc
  gia mặc định là Việt Nam (+84) nên số điện thoại nhập vào phải khớp `^[35789]\d{8}$` (9 số, không có số 0
  đầu) theo đúng validate phía client trong `signup.html`.
- `courts.html`: danh sách sân `#customerCourtsList .court-card`, nút "Đặt Sân Ngay" là
  `#customerCourtsList .court-card a.btn-au-primary`.
- `court-detail.html`: form `#bookingForm`, `#bookDate`, khung giờ gợi ý nhanh (div `.time-slot` chứa text
  "06:00" — bấm vào đây để tránh gõ trực tiếp vào `<input type="time">`, vì cách các driver xử lý input
  type=time không đồng nhất), nút submit `#bookingForm button[type='submit']`, modal thành công có tiêu đề
  "Đặt Sân Thành Công!" (không có id riêng nên dùng XPath theo text).

### Page Object đã tạo
`src/test/java/com/aubadminton/ui/pages/`: `LoginPage`, `RegisterPage`, `CourtsPage`, `CourtDetailPage`.
Mỗi class chỉ chứa `By` locator và hành động (`login(...)`, `register(...)`, `openFirstCourtDetail()`,
`bookDaysFromNow(...)`), không chứa assertion — assertion nằm ở test class, đúng tinh thần POM.

`src/test/java/com/aubadminton/ui/BaseUiTest.java`: mở một `ChromeDriver` dùng chung cho cả class test (để
các bước phụ thuộc nhau qua `dependsOnMethods` ở Tuần 4 giữ nguyên session đăng nhập), tự bật
`--headless=new` khi biến môi trường `CI` tồn tại.

### Quyết định kỹ thuật quan trọng
1. **Viết thẳng bằng TestNG thay vì JUnit5 rồi chuyển đổi ở Tuần 4.** Vì Tuần 4 yêu cầu `@Test(groups=...)`,
   `dependsOnMethods`, `@DataProvider` — đều là annotation riêng của TestNG, nếu viết JUnit5 ở Tuần 3 sẽ
   phải viết lại toàn bộ ở Tuần 4. AI đề xuất và sinh viên đồng ý viết trực tiếp bằng TestNG ngay từ Tuần 3
   để tránh công việc trùng lặp; phần "POM cơ bản" của Tuần 3 vẫn được tuân thủ đầy đủ (tách `pages/`/`tests/`,
   `WebDriverWait`, không `Thread.sleep()`).
2. **Không đăng nhập bằng tài khoản demo có sẵn (`admin`, `khach01`...).** Mật khẩu thật của các tài khoản
   này chỉ có hash PBKDF2 trong `docs/database/migration_booking_detail.sql`, không ai biết plaintext. Thay
   vào đó, mỗi lần chạy kịch bản tự đăng ký một tài khoản mới qua UI (username có suffix theo timestamp,
   giống cách Tuần 1 dùng `<suffix>` cho dữ liệu test), rồi đăng nhập bằng tài khoản đó. Việc này cũng kiểm
   thử luôn luồng đăng ký qua UI.
3. **Không sửa `pom.xml` theo cách làm hỏng `mvn test` mặc định.** Thêm cấu hình `maven-surefire-plugin`
   loại trừ `**/ui/tests/**` khi chạy mặc định, và một profile `ui-smoke` (dùng ở Tuần 4–5) để bật lại các
   test này kèm `testng.xml`. Đã xác minh lại bằng cách chạy `mvn test` thật: vẫn ra đúng 45 test Controller
   của Tuần 2, không đụng tới package `ui`.

## Giới hạn và rủi ro đã biết
- Kịch bản `CrudTest.testCreateBookingSuccess` đặt sân cố định vào khung giờ gợi ý "06:00" của ngày
  "hôm nay + 20 ngày". Nếu chạy lại nhiều lần liên tiếp trên cùng một `AuDB` chưa được dọn dữ liệu, về lý
  thuyết vẫn có khả năng (rất thấp) trùng lịch với một booking khác ở đúng sân/ngày/giờ đó và nhận HTTP 409
  thay vì tạo thành công. Chưa xử lý retry/slot khác tự động trong phạm vi Tuần 3–4; ghi nhận làm cải tiến
  cho Tuần 6 nếu phát hiện flaky khi chạy thật nhiều lần.
- Môi trường sandbox dùng để soạn phiên làm việc này **chặn việc mở loopback socket** của Tomcat
  (`java.net.SocketException: Invalid argument: connect` khi Spring Boot cố bind cổng 8080), nên **chưa thể
  khởi chạy ứng dụng thật và chạy Selenium thật trong phiên này**. Đã xác minh được: mã nguồn Page
  Object/TestNG biên dịch sạch (`mvn test-compile` thành công) và `mvn test` mặc định vẫn chỉ chạy 45 test
  Controller (không bị ảnh hưởng). **Chưa chạy** phần Selenium thật — sinh viên cần tự chạy trên máy có SQL
  Server + Chrome để lấy bằng chứng theo đúng quy tắc của repo ("không khẳng định test đã pass nếu chưa
  chạy").

### Cập nhật sau khi chạy thật (Tuần 6)

Phần giới hạn phía trên phản ánh đúng trạng thái lúc dựng khung ở Tuần 3–4. Sau đó, sinh viên chạy suite trên máy có ứng dụng, SQL Server và Chrome, phát hiện rồi sửa lỗi click/data flakiness trong commit `819ec1e` (`Fix Selenium UI click/data flakiness, update report with passing results`, 12/12/2026).

**Prompt/yêu cầu dùng khi xử lý lỗi:** điều tra lỗi click Selenium và dữ liệu trùng khi chạy lại; sửa thao tác cuộn/click và tạo dữ liệu đăng ký/booking duy nhất theo lần chạy; chạy lại `mvn test -Pui-smoke` và chỉ ghi nhận pass nếu có kết quả thật. Đây là tóm tắt yêu cầu theo phần việc được commit, không phải trích dẫn nguyên văn prompt.

**Đầu ra được dùng:** sửa `scrollIntoView` sang `behavior:'instant'` trong `RegisterPage`, `CourtsPage`, `CourtDetailPage` để tránh click khi CSS `scroll-behavior:smooth` còn đang cuộn; đặt viewport 1366×900 cố định trong `BaseUiTest`; tạo số điện thoại duy nhất trong `RegisterTest`; tính ngày đặt sân theo timestamp trong `CrudTest` để tránh trùng dữ liệu cũ.

**Phần sinh viên chỉnh sửa:** các thay đổi trên nằm trong commit do sinh viên thực hiện; sinh viên cập nhật code test và báo cáo sau khi quan sát lỗi thực tế. AI hỗ trợ phân tích và đề xuất cách sửa, còn quyết định chạy lại và ghi nhận kết quả dựa trên lần chạy của sinh viên.

**Trạng thái kiểm chứng:** đã chạy thật `mvn test -Pui-smoke`, đạt **12/12** trên `RegisterTest`, `LoginTest`, `CrudTest`, `CourtBrowsingTest`. Đây là kết quả sau sửa flakiness ở Tuần 6; không thay đổi sự thật lịch sử rằng trong phiên dựng khung ban đầu, Selenium mới chỉ biên dịch sạch.

## Cách chạy thật (để sinh viên tự xác nhận)
```
# 1) Bảo đảm AuDB đã migrate và SQL Server đang chạy, rồi khởi động app:
mvn spring-boot:run
# hoặc chạy START_AU_BADMINTON.bat

# 2) Ở terminal khác, chạy smoke suite Selenium/TestNG (Chrome có giao diện, không headless):
mvn test -Pui-smoke -Dgroups=smoke

# 3) Chạy đầy đủ cả nhóm "regression":
mvn test -Pui-smoke
```

---

## Bổ sung Tuần 4 — TestNG Groups, Data-Driven, chụp ảnh lỗi

### Mục tiêu
Nâng kịch bản Selenium ở trên thành framework có nhóm test, dữ liệu hóa và tự chụp ảnh khi fail.

### Prompt sử dụng
> Gắn `groups = "smoke"` cho luồng đăng nhập/đặt sân chính, `groups = "regression"` cho luồng phụ. Dùng
> `dependsOnMethods` để luồng đặt sân chỉ chạy sau khi đăng ký + đăng nhập thành công. Thêm
> `@DataProvider` để test đăng nhập sai hàng loạt. Viết `TestListener implements ITestListener` tự chụp ảnh
> khi fail, lưu vào `screenshots/`. Tạo `testng.xml` quản lý suite + listener.

### Kết quả hỗ trợ
- `LoginTest` (`groups="smoke"`): `testRegisterThenLoginSuccess` (đăng ký qua UI rồi đăng nhập, assert
  chuyển về `index.html`) và `testLoginDataDrivenInvalid` dùng `@DataProvider(name="invalidLoginAccounts")`
  chạy 2 bộ dữ liệu (sai mật khẩu của `admin`; username không tồn tại) — assert hiện `#login-error-global`
  và vẫn ở lại `login.html`.
- `CrudTest` (chuỗi phụ thuộc, `groups` gồm `regression` và `smoke`):
  `testRegisterAccountForBooking` → `testLoginWithBookingAccount` (`dependsOnMethods` bước trước) →
  `testCreateBookingSuccess` (`dependsOnMethods` bước trước), vì cả ba bước dùng chung một `ChromeDriver`/
  session nên phải chạy tuần tự đúng thứ tự.
- `com.aubadminton.ui.TestListener`: bắt `onTestFailure`, lấy `WebDriver` hiện tại qua
  `BaseUiTest.currentDriver()` (ThreadLocal), chụp ảnh bằng `TakesScreenshot`, lưu vào `screenshots/` với
  tên `<Class>_<method>_<timestamp>.png`.
- `testng.xml` ở gốc repo: khai báo `<listener class-name="com.aubadminton.ui.TestListener"/>`, một `<test>`
  chỉ chạy nhóm `smoke`, một `<test>` chạy nhóm `regression`.
- `.gitignore` thêm `screenshots/*.png` (giữ `.gitkeep` để commit cấu trúc thư mục, không commit ảnh lỗi
  thật của từng lần chạy).

### Giới hạn đã biết (giống ghi chú ở phần Tuần 3)
Chưa chạy được `mvn test -Pui-smoke` thật trong phiên làm việc này do sandbox chặn Tomcat bind cổng 8080
(xem chi tiết lỗi gốc ở `docs/ai-logs/04_debug_logs_ai.md`). Mới xác nhận được: `testng.xml` đúng cú pháp XML
hợp lệ với DTD chuẩn của TestNG, và toàn bộ class biên dịch sạch cùng `mvn test-compile`. Cần sinh viên tự
chạy `mvn test -Pui-smoke` trên máy có Chrome + SQL Server để lấy ảnh chụp thật trong `screenshots/` và cập
nhật trạng thái "Đạt"/"Chưa đạt" vào bảng ghi nhận.
