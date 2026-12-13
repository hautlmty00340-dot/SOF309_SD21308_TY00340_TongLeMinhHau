# THƯ MỤC MINH CHỨNG SỬ DỤNG AI (Y6 - ĐIỂM A)

Lưu nhật ký AI theo từng giai đoạn của ứng dụng AU Badminton:

* `01_test_design_ai.md`: đặc tả, test plan và test cases Tuần 1.
* `02_junit_script_ai.md`: ghi lại test JUnit tái hiện và sửa lỗi cấu hình giờ mở cửa trong booking ở Tuần 2.
* `03_selenium_pom_ai.md`: khung Page Object Model (Tuần 3) và nâng cấp TestNG groups/data-driven/chụp ảnh lỗi (Tuần 4). Tại thời điểm viết log này Selenium/TestNG mới biên dịch sạch, chưa chạy thật (xem lý do ở `04_debug_logs_ai.md`); **đã chạy thật và ổn định từ Tuần 6** sau khi sửa lỗi click/data flakiness (commit `819ec1e`) — `mvn test -Pui-smoke` đạt 12/12 trên `RegisterTest`, `LoginTest`, `CrudTest`, `CourtBrowsingTest`.
* `04_debug_logs_ai.md`: nhật ký phân tích lỗi — vì sao chưa chạy được Selenium thật trong phiên dựng khung, và lỗi JUnit còn tồn đọng từ Tuần 2.
* `05_github_actions_ai.md`: cấu hình CI/CD hai job (Unit Test + Selenium smoke headless với SQL Server thật) ở Tuần 5. Tại thời điểm viết log này pipeline chưa chạy thật trên GitHub Actions; **đã chạy xanh (cả 2 job) từ run #25 trở đi** sau khi sửa Selenium flakiness — xem tab Actions của repo, 3 lần chạy gần nhất đều "Success" kèm artifact `test-reports`/`test-execution-results`.
* `06_code_review_ai.md`: AI review code thật (Tuần 6) — danh sách đề xuất cải tiến từ `AuthController`/`BookingsController` và quyết định của sinh viên cho từng đề xuất.
* `07_test_review_report.md`: đối chiếu repo mẫu, bổ sung TestNG controller và Selenium duyệt sân, xác minh hai bộ test mock và cập nhật báo cáo.

Các bản nháp test và nhật ký JUnit cũ của ShopPulse được lưu trong `docs/legacy-shop-pulse-tests/` để tham khảo; chúng không thuộc bộ test đang chạy của AU Badminton.

Mỗi nhật ký mới nên ghi mục tiêu, prompt thực tế, phần đầu ra đã dùng, chỉnh sửa của sinh viên và trạng thái kiểm chứng. Không khẳng định test đã pass nếu chưa chạy.
