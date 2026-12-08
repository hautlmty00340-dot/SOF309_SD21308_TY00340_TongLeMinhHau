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
