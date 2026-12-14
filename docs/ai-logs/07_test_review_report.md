# Nhật ký AI: rà soát test và báo cáo

## Mục tiêu

Rà soát báo cáo AU Badminton theo mã nguồn hiện có và các yêu cầu trong repo mẫu `SOF309ProjectTestDemo`; không áp dụng nghiệp vụ Mini Shop vào dự án đặt sân.

## Yêu cầu đã giao cho AI

> Kiểm tra báo cáo kiểm thử tự động đã đủ và chuyên nghiệp chưa; dùng repo mẫu của giảng viên để đối chiếu; nếu thiếu test thì bổ sung và hướng dẫn cách chạy; sửa phần sai và chuẩn bị báo cáo DOCX `BAO_CAO_DU_AN`.

## Đầu ra được áp dụng

- Đối chiếu yêu cầu JUnit, TestNG, Selenium, TestNG group, report và screenshot với README của repo mẫu.
- Thêm `ControllerTestNG` gồm 8 test dùng Mockito/mock request; tạo suite riêng `testng-api.xml` và profile Maven `testng`.
- Thêm hai ca Selenium chỉ đọc để kiểm tra danh sách sân và mở trang chi tiết; tổng suite UI hiện có 8 ca.
- Cập nhật `TEST_PLAN.md`, `TEST_CASES.md`, README và báo cáo `BAO_CAO_DU_AN.docx`.

## Kiểm chứng

- `mvn test`: 81 tests, 0 failures, 0 errors, 0 skipped (08/12/2026).
- `mvn test -Ptestng`: 8 tests, 0 failures, 0 errors, 0 skipped (08/12/2026).
- `mvn test -Ptestng -Dgroups=smoke`: 4 tests, 0 failures, 0 errors, 0 skipped (08/12/2026).
- Selenium UI đã biên dịch nhưng chưa chạy trên trình duyệt. Chạy UI sẽ tạo tài khoản và booking, vì vậy cần database kiểm thử riêng.
- GitHub Actions chưa được chạy trong lần rà soát này.

## Giới hạn

AI đã đề xuất và sửa mã test/tài liệu; sinh viên cần tự xem lại từng assertion, chạy Selenium trên môi trường kiểm thử và bổ sung ảnh/report thực tế trước khi bảo vệ. Không xem artifact Selenium lịch sử 39/39 là kết quả của mã hiện tại.

## Cập nhật sau lần rà soát ngày 12/12/2026

Phần kiểm chứng phía trên giữ lại mốc lịch sử ngày 08/12/2026. Sau đó, sinh viên bổ sung/sửa độ ổn định UI và cập nhật báo cáo theo kết quả thật:

- `mvn test -Pui-smoke`: **12/12 pass** trên `RegisterTest`, `LoginTest`, `CrudTest`, `CourtBrowsingTest`, sau sửa click và dữ liệu flakiness ở commit `819ec1e`.
- JUnit 5: báo cáo dự án được cập nhật lên **82/82**; commit `819ec1e` ghi rõ số liệu này.
- GitHub Actions: theo tab Actions của repo, cả hai job chạy xanh từ run #25 trở đi; ba lần gần nhất có trạng thái Success và artifact `test-reports` / `test-execution-results`.

**Prompt/yêu cầu:** dùng repo mẫu để rà thiếu sót, bổ sung phần test/report còn thiếu, chạy lại UI sau khi sửa flakiness và đồng bộ báo cáo với các kết quả thật. Mục này tóm tắt công việc đã giao, không trích nguyên văn prompt.

**Đầu ra được dùng:** `ControllerTestNG`, suite `testng-api.xml`, profile Maven `testng`, hai ca Selenium duyệt sân và cập nhật tài liệu/báo cáo; sau đó báo cáo được cập nhật theo mốc UI 12/12 và JUnit 82/82.

**Phần sinh viên chỉnh sửa:** sinh viên rà lại kết quả, chạy suite UI trên môi trường có app/SQL Server/Chrome, sửa test data/click và cập nhật báo cáo. AI hỗ trợ đối chiếu repo mẫu và đề xuất/bổ sung test, nhưng trạng thái pass chỉ được ghi sau khi có lần chạy xác nhận.

Các số liệu 81/81 JUnit và 8/8 TestNG ở phần trên là ảnh chụp kiểm chứng ngày 08/12, không phải số liệu mới nhất. Selenium 12/12 là số lượt test thực thi của suite UI tại mốc 12/12; hai số đo này thuộc các suite khác nhau.
