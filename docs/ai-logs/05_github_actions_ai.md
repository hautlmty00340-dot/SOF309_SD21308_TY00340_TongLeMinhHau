# Nhật ký AI — CI/CD GitHub Actions (Tuần 5)

## Mục tiêu
Tự động chạy kiểm thử khi push/PR: giữ job Unit Test (Tuần 2) luôn nhanh/ổn định, và thêm job chạy
Selenium/TestNG smoke test ở Chrome headless với một SQL Server thật trong service container, vì
`AuthController`/`BookingsController`/`CourtsController` gọi `JdbcTemplate` trực tiếp (không có lớp Service
giả lập), nên test UI thật cần một database thật, không thể mock như Unit Test Controller.

## Prompt sử dụng
> Cập nhật `.github/workflows/test.yml`: giữ job `test` hiện tại chạy `mvn clean test` (45 Unit Test
> Controller) không đổi. Thêm job `ui-smoke` chạy sau khi job `test` pass, dùng service container SQL
> Server, nạp `docs/database/migration_booking_detail.sql`, khởi chạy app ở background, đợi
> `/api/health`, rồi chạy `mvn test -Pui-smoke -Dgroups=smoke` ở Chrome headless. Upload
> `target/surefire-reports/` và `screenshots/` lên Artifacts dù pass hay fail.

## Kết quả hỗ trợ — thiết kế pipeline

### Job `test` (giữ nguyên từ Tuần 2)
`mvn clean test` → vì `pom.xml` đã cấu hình `maven-surefire-plugin` loại trừ `**/ui/tests/**`, job này chỉ
chạy 45 test Controller (mock `JdbcTemplate`), không cần SQL Server/Chrome, nên luôn nhanh và không flaky.

### Job `ui-smoke` (mới, `needs: test`)
1. **Service container `mssql:2022-latest`**: cấp một SQL Server thật trong CI, mật khẩu `sa` chỉ dùng
   trong phạm vi job CI (biến `MSSQL_SA_PASSWORD`), không phải mật khẩu thật của ai.
2. **Cài `mssql-tools18`** từ repo APT của Microsoft để có `sqlcmd`, dùng ngay script migration có sẵn
   (`docs/database/migration_booking_detail.sql`) — không viết lại schema riêng cho CI, tránh lệch với
   schema thật dùng ở local.
3. **Khởi chạy app ở background** (`nohup mvn spring-boot:run &`), polling `/api/health` tối đa 5 phút
   (30 lần x 10s) trước khi coi là lỗi — vì Spring Boot + kết nối SQL Server lần đầu có thể chậm hơn so
   với lúc chạy Unit Test thuần Java.
4. **`mvn test -Pui-smoke -Dgroups=smoke`**: bật profile `ui-smoke` (gỡ exclude, nạp `testng.xml`), biến
   `CI=true` khiến `BaseUiTest` tự thêm cờ `--headless=new --no-sandbox --disable-dev-shm-usage` cho
   ChromeDriver — đúng khuyến nghị chạy Chrome headless trên Ubuntu runner không có màn hình.
5. **Upload Artifacts dù pass/fail** (`if: always()`): gồm báo cáo Surefire và toàn bộ `screenshots/` do
   `TestListener` (Tuần 4) tự chụp khi có test fail, phục vụ debug nhanh từ tab Actions mà không cần chạy
   lại local.

### Vì sao tách hai job thay vì một job duy nhất
- Nếu chạy chung, một lỗi UI/Selenium (vốn dễ flaky hơn Unit Test) sẽ làm badge Actions đỏ ngay cả khi toàn
  bộ 45 Unit Test Controller vẫn pass, gây khó phân biệt "lỗi logic" và "lỗi UI/môi trường".
- Tách job giúp `needs: test` chặn sớm: nếu Unit Test Controller đã đỏ (ví dụ lỗi `BookingsController` ghi ở
  `docs/ai-logs/04_debug_logs_ai.md`), job `ui-smoke` tốn nhiều phút dựng SQL Server sẽ không chạy vô ích.

## Trạng thái kiểm chứng
**Chưa chạy thật trên GitHub Actions.** File `.github/workflows/test.yml` mới được soạn và được kiểm tra
cú pháp YAML bằng mắt theo chuẩn GitHub Actions, nhưng pipeline này chỉ thực sự "sáng đèn Xanh" sau khi
sinh viên **push code lên GitHub** và mở tab **Actions** để xem kết quả — AI không có quyền tự push/kích
hoạt Actions trong phiên làm việc này. Một số điểm sinh viên cần tự xác nhận khi chạy lần đầu:
- Phiên bản Ubuntu runner thực tế (`ubuntu-latest`) có khớp với repo APT `mssql-tools18` dùng
  `lsb_release -rs` hay không (nếu Microsoft đổi hỗ trợ phiên bản, bước cài `sqlcmd` có thể cần cập nhật).
- Thời gian SQL Server trong container sẵn sàng có vượt quá thời gian chờ `/api/health` (5 phút) không;
  nếu job hay time-out ở bước này, tăng số lần lặp hoặc thêm `--health-retries` cho service `mssql`.
- Nhóm `smoke` trong `testng.xml` có thực sự pass khi chạy headless (khác môi trường Chrome có giao diện
  dùng khi dựng Tuần 3–4 ở local) — ghi lại ở `docs/ai-logs/04_debug_logs_ai.md` nếu phát sinh lỗi mới dạng
  `ElementClickInterceptedException`/`TimeoutException` khi chạy headless.

## Cập nhật kiểm chứng sau khi push

Trạng thái phía trên mô tả đúng lúc cấu hình workflow ở Tuần 5: khi đó pipeline mới được tạo, chưa có lượt chạy Actions để xác nhận. Theo tab **Actions** của repo, từ run **#25** trở đi cả hai job `test` và `ui-smoke` đều xanh sau khi sửa Selenium flakiness ở commit `819ec1e`. Ba lần chạy gần nhất tại thời điểm cập nhật nhật ký đều có trạng thái **Success** và tạo artifact `test-reports` / `test-execution-results`.

**Prompt/yêu cầu thực tế:** giữ pipeline hai job đã cấu hình, xử lý Selenium flakiness sau khi có kết quả chạy CI, và đối chiếu lại các lượt chạy cùng artifact trước khi ghi trạng thái thành công. Đây là tóm tắt yêu cầu theo công việc đã làm, không phải trích nguyên văn prompt.

**Đầu ra được dùng:** giữ nguyên job Unit Test; job Selenium smoke chạy headless với SQL Server service; artifact chứa báo cáo và kết quả thực thi được tải lên kể cả khi job fail.

**Phần sinh viên chỉnh sửa:** sinh viên sửa độ ổn định Selenium trong commit `819ec1e`, push thay đổi, theo dõi Actions và xác nhận artifact. AI hỗ trợ thiết kế cấu hình CI và phân tích lỗi; trạng thái xanh được ghi nhận từ lượt chạy GitHub Actions thật.

**Giới hạn của ghi nhận:** trạng thái này dựa trên thông tin hiển thị trong tab Actions của repo; đây là workflow cụ thể tại thời điểm cập nhật, không khẳng định mọi lần chạy tương lai đều xanh.
