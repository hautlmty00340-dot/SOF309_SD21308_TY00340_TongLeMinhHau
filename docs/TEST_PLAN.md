# Test Plan — AU Badminton (Tuần 1)

## Mục tiêu

Xác nhận web AU Badminton chạy được trên máy local và các luồng chính trên giao diện — tài khoản, xem sân, đặt sân, quản trị — hoạt động đúng. Kiểm thử được thực hiện trên trình duyệt, một phần tự động bằng Selenium.

## Phạm vi

- Khởi động web và mở được trang chủ.
- Trang chủ, trang Danh Sách Sân, trang chi tiết sân.
- Đăng ký (kèm kiểm tra trùng tên đăng nhập/số điện thoại), đăng nhập, đăng xuất.
- Đặt sân (chỉ tài khoản khách hàng, khung giờ ở tương lai, không trùng lịch), xem và hủy lịch trong trang Lịch Đặt Sân.
- Quản trị: khách và khách hàng không vào được trang quản trị; admin quản lý sân, xác nhận lịch đặt; khách hàng chỉ được hủy lịch của mình.

## Ngoài phạm vi

Cổng thanh toán thật, SMS/email, phần cứng IoT, triển khai production, hiệu năng và bảo mật chuyên sâu.

## Môi trường kiểm thử dự kiến

- Windows 10/11, JDK 17, Maven 3.8+, Microsoft SQL Server và SQL Server Management Studio.
- Database `AuDB` được khởi tạo bằng `docs/database/migration_booking_detail.sql`.
- Web tại `http://localhost:8080/`; trình duyệt Chrome bản mới (Selenium dùng Chrome).
- Tài khoản và dữ liệu demo được tạo theo migration; không ghi mật khẩu thực vào test log.

## Chiến lược

1. **Smoke:** web khởi động, trang chủ hiển thị đầy đủ.
2. **Functional:** đăng ký/đăng nhập/đăng xuất, xem sân, đặt sân hợp lệ, xem và hủy lịch, admin xác nhận lịch.
3. **Validation/boundary:** bỏ trống ô, sai định dạng số điện thoại, mật khẩu quá ngắn hoặc không khớp, thời lượng/giờ đặt không hợp lệ hoặc đã qua, ngoài giờ mở cửa, trùng tên đăng nhập/số điện thoại khi đăng ký.
4. **Authorization:** khách chưa đăng nhập hoặc khách hàng không vào được trang quản trị; admin không được đặt sân; khách hàng chỉ thấy và hủy được lịch của mình, không tự xác nhận lịch.
5. **Tự động hóa giao diện:** các ca lặp lại nhiều được viết bằng Selenium (Page Object), chạy bằng `mvn test`, mỗi test chụp ảnh màn hình làm bằng chứng.

## Điều kiện bắt đầu và kết thúc

- **Bắt đầu:** JDK/Maven/SQL Server sẵn sàng, DB đã migrate, web chạy được ở `http://localhost:8080/`.
- **Kết thúc:** ghi kết quả từng test case trong `TEST_CASES.md`, lưu ảnh chụp màn hình và log lỗi; chỉ đánh dấu Đạt khi đã chạy thật.
- Trạng thái từng test case (Đạt / Chưa chạy) được cập nhật trong `TEST_CASES.md`.
