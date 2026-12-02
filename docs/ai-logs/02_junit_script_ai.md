# Nhật ký AI — Unit Test Controller với JUnit 5 (Tuần 2)

## Mục tiêu
Viết Unit Test cho toàn bộ Controller thật của AU Badminton (`AuthController`, `CourtsController`,
`BookingsController`, `HealthController`, `SettingsController`), áp dụng `@ParameterizedTest`/`@CsvSource`
cho kiểm tra giá trị biên, `assertThrows` cho kiểm tra ngoại lệ, và `@Timeout` cho các luồng không được treo.

## Prompt sử dụng
> Đọc mã nguồn thật trong `src/main/java/com/aubadminton/controller/`, đối chiếu với
> `docs/TEST_CASES.md` (Tuần 1), rồi viết Unit Test JUnit 5 cho các Controller bằng Mockito để giả lập
> `JdbcTemplate` (không cần SQL Server thật). Áp dụng Parameterized Test cho validate biên, Exception
> Testing bằng `assertThrows` cho các đường dẫn không được try-catch bắt, và `@Timeout` để đảm bảo không
> bị treo luồng. Chỉ coi là xong khi `mvn test` báo BUILD SUCCESS thật.

## Kết quả hỗ trợ
- AI đọc trực tiếp 5 class Controller (không có tầng Service riêng, Controller gọi thẳng `JdbcTemplate`),
  nên chiến lược test là mock `JdbcTemplate` bằng Mockito và dựng `HttpServletRequest`/`HttpSession` bằng
  `org.springframework.mock.web.MockHttpServletRequest/MockHttpSession` (có sẵn trong `spring-boot-starter-test`).
- `CourtsController` dùng field injection (`@Autowired private JdbcTemplate`), nên phải gán mock bằng
  `ReflectionTestUtils.setField(...)` thay vì qua constructor.
- Đã tạo 5 file test trong `src/test/java/com/aubadminton/controller/`:
  `AuthControllerTest`, `CourtsControllerTest`, `BookingsControllerTest`, `HealthControllerTest`,
  `SettingsControllerTest` — tổng cộng 45 test case, ánh xạ trực tiếp tới các ca trong `docs/TEST_CASES.md`
  (W1-AUTH-01..06, W1-COURT-01..03, W1-BOOK-01..06, W1-ADMIN-01..03, W1-ENV-03).
- Áp dụng `@ParameterizedTest` + `@CsvSource` cho: validate đăng ký (fullname/username/password/phone biên),
  validate giá sân khi thêm sân, validate trạng thái đèn IoT, validate thời lượng đặt sân.
- Áp dụng `@Timeout(2, SECONDS)` trên các test luồng chính (login, tạo booking, health check, lấy danh sách sân).

## Phát hiện quan trọng (AI phân tích, sinh viên xác nhận lại bằng cách chạy test thật)
Trong `BookingsController.createBooking()`, đoạn:
```java
Map<String, String> options = settings.values();
LocalTime opening = LocalTime.parse(options.get("open_time"));
LocalTime closing = LocalTime.parse(options.get("close_time"));
```
nằm **ngoài** khối `try { ... } catch (Exception e) { ... 500 có JSON }` phía dưới. Nếu dữ liệu
`open_time`/`close_time` trong bảng `app_settings` bị sai định dạng giờ (ví dụ do admin nhập nhầm qua
`SettingsController.update()` nếu validate đó bị bỏ qua, hoặc do sửa tay trong DB), request đặt sân sẽ
văng `DateTimeParseException` không được bắt, trả về trang lỗi Whitelabel mặc định của Spring Boot (500)
thay vì JSON lỗi nhất quán như các nhánh khác. Được viết thành test
`testCreateBookingThrowsWhenOpeningHoursAreMisconfigured` bằng `assertThrows(DateTimeParseException.class, ...)`
trong `BookingsControllerTest.java` để ghi nhận hành vi hiện tại; đây là một lỗ hổng xử lý lỗi thật,
chưa được sửa trong phạm vi Tuần 2 (chỉ viết test, không refactor code nghiệp vụ) — đề xuất đưa đoạn
parse giờ vào trong khối try-catch chung ở Tuần 6 (AI Code Review).

## Kết quả chạy thực tế
```
mvn test -Dtest=*ControllerTest
Tests run: 45, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
Chạy ngày 19/11/2026 trên máy local (JDK 17, Maven 3.10.0), không cần SQL Server đang chạy vì toàn bộ
`JdbcTemplate` đã được mock.

## Ghi chú
Không mock nghiệp vụ giả định ngoài những gì đọc được trong code thật; mọi quy tắc biên (độ dài username,
khoảng giá sân, khoảng thời lượng đặt sân...) được lấy trực tiếp từ điều kiện `if` trong Controller.

## Bổ sung: Test bug cấu hình giờ mở cửa (W2-BOOK-SETTINGS-01)

### Test case
- **Đối tượng:** `BookingsController.createBooking`.
- **Tiền điều kiện:** User đã đăng nhập; dữ liệu booking hợp lệ; `SettingsController.values()` trả `open_time=not-a-time`, `close_time=23:00`.
- **Các bước:** Gọi tạo booking sân `1`, ngày tương lai, giờ `10:00–11:00`, thanh toán `CASH`.
- **Kỳ vọng:** HTTP 500; body JSON có `success=false` và thông báo lỗi có kiểm soát. Đây là lỗi cấu hình phía server.
- **Unit test:** `BookingsControllerTest.testCreateBookingReturnsControlledErrorWhenOpeningHoursAreMisconfigured`.

### Bug, sửa lỗi và kết quả
Test đỏ ban đầu với **Errors: 1**: `DateTimeParseException` phát sinh tại `BookingsController.java:130` do `LocalTime.parse("not-a-time")` thoát khỏi controller, không được try-catch nào bắt.

Lệnh chạy: `mvn -o "-Dtest=BookingsControllerTest#testCreateBookingReturnsControlledErrorWhenOpeningHoursAreMisconfigured" test`. Khi chạy với code ứng dụng chưa sửa, test thất bại tại bước parse giờ như mô tả trên. `-o` chạy Maven offline.

**Đã sửa (02/12/2026, trong phiên dựng Tuần 3–5):** bọc hai lệnh `LocalTime.parse(open_time/close_time)` trong một khối `try-catch` riêng ngay sau khi đọc `settings.values()`; khi parse lỗi, controller ghi log bằng `LOG.error(...)` rồi trả `ResponseEntity.internalServerError()` với JSON `success=false` và thông báo "Cấu hình giờ mở cửa không hợp lệ...", đúng hợp đồng mà test đã viết sẵn. Không đổi logic nghiệp vụ nào khác trong `createBooking`.

**Xác nhận chạy thật trên máy sinh viên (02/12/2026, 12:10:48, JDK 17, Maven 3.10.0):**
```
mvn test
...
Tests run: 45, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time:  52.649 s
```
Dòng `ERROR ... Invalid opening hours configuration` xuất hiện trong log là `LOG.error(...)` cố ý ghi lại bên trong khối catch của `testCreateBookingReturnsControlledErrorWhenOpeningHoursAreMisconfigured`, không phải test thất bại — test case này vẫn nằm trong 13/13 pass của `BookingsControllerTest`.

### Prompt sử dụng
> Viết unit test JUnit tái hiện lỗi cấu hình giờ mở cửa sai định dạng trong `BookingsController.createBooking`. Test mong đợi HTTP 500 cùng JSON `success=false`. Chạy test để xác nhận lỗi, sửa lỗi tối thiểu, rồi chạy lại unit test controller.

> (Tiếp, 02/12/2026) Tìm và sửa bug đã ghi nhận ở trên cho đúng hợp đồng mà test đang chờ, sửa tối thiểu, không refactor phần khác của controller, rồi chạy lại `mvn test` để xác nhận cả 45 test đều pass.
