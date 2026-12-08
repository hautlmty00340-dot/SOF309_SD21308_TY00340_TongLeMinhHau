# THƯ MỤC MINH CHỨNG SỬ DỤNG AI (Y6 - ĐIỂM A)

Lưu nhật ký AI theo từng giai đoạn của ứng dụng AU Badminton:

* `01_test_design_ai.md`: đặc tả, test plan và test cases Tuần 1.
* `02_junit_script_ai.md`: ghi lại test JUnit tái hiện và sửa lỗi cấu hình giờ mở cửa trong booking ở Tuần 2.
* `03_selenium_pom_ai.md`: khung Page Object Model (Tuần 3) và nâng cấp TestNG groups/data-driven/chụp ảnh lỗi (Tuần 4). Selenium/TestNG đã viết và biên dịch sạch, **chưa chạy thật** (xem lý do ở `04_debug_logs_ai.md`).
* `04_debug_logs_ai.md`: nhật ký phân tích lỗi — vì sao chưa chạy được Selenium thật trong phiên dựng khung, và lỗi JUnit còn tồn đọng từ Tuần 2.
* `05_github_actions_ai.md`: cấu hình CI/CD hai job (Unit Test + Selenium smoke headless với SQL Server thật) ở Tuần 5, **chưa chạy thật trên GitHub Actions**.
* `06_code_review_ai.md`: code review và tối ưu.
* `07_test_review_report.md`: đối chiếu repo mẫu, bổ sung TestNG controller và Selenium duyệt sân, xác minh hai bộ test mock và cập nhật báo cáo.

Các bản nháp test và nhật ký JUnit cũ của ShopPulse được lưu trong `docs/legacy-shop-pulse-tests/` để tham khảo; chúng không thuộc bộ test đang chạy của AU Badminton.

Mỗi nhật ký mới nên ghi mục tiêu, prompt thực tế, phần đầu ra đã dùng, chỉnh sửa của sinh viên và trạng thái kiểm chứng. Không khẳng định test đã pass nếu chưa chạy.
