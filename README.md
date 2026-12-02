# AU Badminton — SOF309

Ứng dụng đặt sân cầu lông gồm trang khách hàng, đăng ký/đăng nhập, danh sách và chi tiết sân, đặt sân, lịch sử đặt sân, trang tài khoản và khu vực quản trị. Giao diện được phục vụ trực tiếp bởi Spring Boot.

## Chạy local (Tuần 1)

Yêu cầu: JDK 17, Maven 3.8+, Microsoft SQL Server đang chạy.

1. Mở SQL Server Management Studio và chạy toàn bộ script [`docs/database/migration_booking_detail.sql`](docs/database/migration_booking_detail.sql). Script tạo database `AuDB`, các bảng cơ bản và dữ liệu demo nếu bảng đang trống. Không chạy script lặp lại trên dữ liệu quan trọng nếu bạn chưa sao lưu.
2. Nếu dùng SQL Server Authentication, cấu hình thông tin kết nối trong PowerShell (thay mật khẩu bằng mật khẩu SQL Server của bạn):

   ```powershell
   $env:DB_AUTH_MODE = 'sql'
   $env:DB_URL = 'jdbc:sqlserver://localhost;databaseName=AuDB;encrypt=false;trustServerCertificate=true'
   $env:DB_USER = 'sa'
   $env:DB_PASSWORD = 'mat-khau-SQL-Server'
   ```

   `START_AU_BADMINTON.bat` mặc định tự chọn Windows Authentication nếu file `target/auth/mssql-jdbc_auth-12.4.2.x64.dll` có sẵn; nếu không, script dùng SQL Authentication. Đặt `DB_AUTH_MODE=windows` để yêu cầu Windows Authentication rõ ràng. Không commit mật khẩu thật vào repo.

3. Khởi động ứng dụng:

   ```powershell
   mvn spring-boot:run
   ```

   Hoặc chạy `START_AU_BADMINTON.bat` trên Windows sau khi đã thiết lập biến môi trường database.
4. Mở <http://localhost:8080/>. Dùng `Ctrl+C` trong terminal để dừng server.

Cấu hình mặc định đọc `DB_URL`, `DB_USER`, `DB_PASSWORD`; xem [`application.properties`](src/main/resources/application.properties). Nếu kết nối thất bại, kiểm tra SQL Server đang chạy, database `AuDB` đã được tạo và thông tin đăng nhập đúng.

## Các trang chính

- `index.html`: trang chủ.
- `courts.html`, `court-detail.html`: danh sách sân, chi tiết sân và đặt sân.
- `signup.html`, `login.html`, `account.html`: đăng ký, đăng nhập, quản lý tài khoản.
- `booking-history.html`: lịch đặt sân của khách hàng (xem, hủy lịch).
- `admin/*.html`: khu vực quản trị (sân, lịch đặt, khách hàng, báo cáo, cài đặt) — chỉ tài khoản admin vào được.

Mô tả nghiệp vụ ở [`docs/SPECIFICATIONS.md`](docs/SPECIFICATIONS.md); kế hoạch và ca kiểm thử ở [`docs/TEST_PLAN.md`](docs/TEST_PLAN.md), [`docs/TEST_CASES.md`](docs/TEST_CASES.md).

## Kiểm thử tự động bằng Selenium

Các test giao diện nằm ở [`src/test/java/com/aubadminton/ui`](src/test/java/com/aubadminton/ui), viết theo mô hình Page Object (thư mục `pages/`). Mỗi test được đặt tên theo mã test case trong [`docs/TEST_CASES.md`](docs/TEST_CASES.md) (ví dụ `W1-BOOK-01`).

Yêu cầu: ứng dụng đang chạy ở <http://127.0.0.1:8080> (xem phần Chạy local) và máy đã cài Google Chrome. Selenium tự tải ChromeDriver phù hợp ở lần chạy đầu.

1. Khởi động ứng dụng ở một cửa sổ terminal (`mvn spring-boot:run` hoặc `START_AU_BADMINTON.bat`).
2. Mở terminal thứ hai và chạy toàn bộ test:

   ```powershell
   mvn test
   ```

   Muốn xem trình duyệt tự thao tác thì tắt chế độ ẩn:

   ```powershell
   mvn test "-Dselenium.headless=false"
   ```

   Chỉ chạy một nhóm, ví dụ đặt sân:

   ```powershell
   mvn test "-Dtest=BookingSeleniumTest"
   ```

   Các test cần tài khoản admin (lớp `AdminSeleniumTest`) chỉ chạy khi truyền mật khẩu admin, nếu không sẽ được bỏ qua:

   ```powershell
   mvn test "-Dau.adminPassword=mat-khau-admin"
   ```

3. Xem kết quả:
   - Báo cáo JUnit: `target/surefire-reports/`.
   - Ảnh chụp màn hình cuối mỗi test (đuôi `_PASS`/`_FAIL`): `target/selenium-screenshots/`.

Ghi chú:
- Test tự tạo tài khoản tạm `sel_...`, rồi tự hủy lịch đặt và xóa tài khoản sau khi chạy xong. Lịch đặt test được đặt vào một ngày ngẫu nhiên cách hiện tại 4–13 tháng để không trùng lịch thật.
- Nếu ứng dụng chưa chạy, các test Selenium được bỏ qua (không báo lỗi). Vì vậy `mvn clean test` trên GitHub Actions vẫn xanh.
- Đổi địa chỉ ứng dụng bằng `-Dau.baseUrl=http://localhost:8080`.
