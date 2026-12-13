# Nhật ký AI — Thiết kế kiểm thử Tuần 1 (AU Badminton)

## Mục tiêu
Cập nhật đặc tả và bộ kiểm thử ban đầu theo ứng dụng AU Badminton được tích hợp trong repo.

## Prompt sử dụng
> Bạn là QA Lead. Dựa trên `docs/SPECIFICATIONS.md` của website AU Badminton, hãy lập test plan và test cases cho Tuần 1, ưu tiên khởi chạy local, đăng ký/đăng nhập, tra cứu sân, đặt sân, kiểm tra validation và quyền quản trị. Đánh dấu mọi ca là “Chưa chạy” cho tới khi được thực thi.

## Kết quả hỗ trợ
AI hỗ trợ cấu trúc hóa phạm vi, điều kiện môi trường, luồng chính và ca kiểm thử trong `docs/TEST_PLAN.md` và `docs/TEST_CASES.md`. Nội dung được đối chiếu với giao diện, controller và API hiện có; ca kiểm thử chưa được chạy trong lần cập nhật này.

## Ghi chú
Database dùng SQL Server `AuDB`. Chạy `docs/database/migration_booking_detail.sql` trong SSMS trước khi khởi động ứng dụng. Không ghi thông tin đăng nhập cá nhân hoặc mật khẩu database vào tài liệu này.

## Bản AI sinh ra (nguyên gốc) vs bản đã chỉnh sửa

Bản AI sinh ra lần đầu từ prompt trên được giữ nguyên trong lịch sử Git ở commit `d5f1f25` (`feat: replace ShopPulse with AU Badminton for week one`). Toàn văn bản gốc của `docs/TEST_CASES.md` tại thời điểm đó:

```
# Test Cases — AU Badminton (Tuần 1)

**Trạng thái ban đầu:** Chưa chạy. Chỉ cập nhật trạng thái sau khi thực thi và lưu bằng chứng.

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-ENV-01 | Khởi động | JDK 17, Maven, SQL Server đã sẵn sàng; AuDB đã migrate | Chạy `mvn spring-boot:run` | Spring Boot khởi động không lỗi và lắng nghe cổng 8080 | Chưa chạy |
| W1-ENV-02 | Trang chủ | Ứng dụng chạy | Mở `http://localhost:8080/` | Trang chủ AU Badminton hiển thị, tài nguyên CSS/JS/ảnh tải được | Chưa chạy |
| W1-ENV-03 | Health API | Ứng dụng và DB chạy | Gửi `GET /api/health` | Trả phản hồi trạng thái ứng dụng/DB thành công | Chưa chạy |
| W1-COURT-01 | Danh sách sân | Có dữ liệu sân | Mở trang danh sách hoặc `GET /api/courts` | Hiển thị các sân cùng loại sân, giá và trạng thái phù hợp | Chưa chạy |
| W1-COURT-02 | Chi tiết sân | Có sân với ID hợp lệ | Mở chi tiết sân | Hiển thị đúng thông tin sân và luồng chọn lịch | Chưa chạy |
| W1-AUTH-01 | Đăng ký hợp lệ | Số điện thoại chưa đăng ký | Điền form đăng ký hợp lệ | Tạo tài khoản, hiển thị thông báo thành công | Chưa chạy |
| W1-AUTH-02 | Đăng ký thiếu dữ liệu | Đang ở trang đăng ký | Bỏ trống trường bắt buộc và gửi | Hiển thị lỗi validation; không tạo tài khoản | Chưa chạy |
| W1-AUTH-03 | Đăng nhập hợp lệ | Tài khoản tồn tại | Nhập thông tin hợp lệ | Tạo session và chuyển tới trang phù hợp | Chưa chạy |
| W1-AUTH-04 | Đăng nhập sai | Tài khoản tồn tại | Nhập sai mật khẩu | Từ chối đăng nhập và hiển thị thông báo lỗi | Chưa chạy |
| W1-AUTH-05 | Đăng xuất | Đang đăng nhập | Chọn đăng xuất, sau đó gọi `/api/auth/me` | Session bị huỷ; endpoint trả về trạng thái chưa đăng nhập | Chưa chạy |
| W1-BOOK-01 | Đặt sân hợp lệ | Sân còn trống ở thời gian chọn | Chọn ngày/giờ hợp lệ, nhập thông tin liên hệ, gửi đặt | Booking được lưu và người dùng nhận xác nhận | Chưa chạy |
| W1-BOOK-02 | Thời gian không hợp lệ | Đang ở form đặt sân | Chọn giờ kết thúc trước hoặc bằng giờ bắt đầu | Request bị từ chối; không tạo booking | Chưa chạy |
| W1-BOOK-03 | Trùng lịch | Cùng sân/ngày/giờ đã có booking hiệu lực | Gửi booking trùng slot | Hệ thống từ chối và không tạo booking thứ hai | Chưa chạy |
| W1-BOOK-04 | Lịch sử đặt sân | Người dùng đã có booking | Mở trang lịch sử | Hiển thị booking thuộc người dùng hiện tại | Chưa chạy |
| W1-ADMIN-01 | Quyền quản trị | Chưa đăng nhập hoặc đăng nhập user thường | Gọi API quản trị thêm/sửa/xoá sân | Yêu cầu bị từ chối; dữ liệu không đổi | Chưa chạy |
| W1-ADMIN-02 | Cập nhật trạng thái booking | Đăng nhập admin, có booking | Đổi trạng thái booking | Trạng thái được cập nhật và phản ánh ở danh sách | Chưa chạy |

## Ghi nhận khi chạy

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| — | — | — | Chưa chạy | — |
```

`docs/TEST_PLAN.md` ở cùng commit có cùng cấu trúc nhưng phần "Phạm vi"/"Chiến lược" ngắn hơn và không có vai trò (`user`/`admin`) hay số liệu chạy thật (xem `git show d5f1f25:docs/TEST_PLAN.md`).

### Những gì đã chỉnh sửa và lý do (đối chiếu `git diff d5f1f25 -- docs/TEST_PLAN.md docs/TEST_CASES.md`)

- **16 ca gốc → 33 ca hiện tại.** Bản AI chỉ sinh các ca "happy path" cơ bản (3 ENV, 2 COURT, 5 AUTH, 4 BOOK, 2 ADMIN). Sau khi đọc kỹ `SettingsController`, `BookingsController`, `AuthController` thật, sinh viên bổ sung các ca biên/âm tính mà AI chưa nghĩ tới:
  - `W1-AUTH-06`, `W1-AUTH-07`: trùng tên đăng nhập / trùng số điện thoại khi đăng ký (ràng buộc unique thật có trong DB, AI bản gốc không biết).
  - `W1-BOOK-05`: đặt ngày đã qua. `W1-BOOK-06`: ngoài giờ mở cửa (06:00–23:00, đọc từ `app_settings`). `W1-BOOK-08`/`W1-BOOK-09`: trùng lịch và lịch đã hủy có thể đặt lại. `W1-BOOK-10`: admin không được tự đặt sân. `W1-BOOK-11`–`W1-BOOK-13`: khách chưa đăng nhập, user chỉ thấy lịch của chính mình.
  - `W1-ADMIN-03`–`W1-ADMIN-06`: admin xác nhận lịch, khách không tự xác nhận được, khách tự hủy, lịch đã hủy không xác nhận lại được — những luồng phân quyền `user` vs `admin` mà prompt ban đầu chỉ nói chung chung "quyền quản trị".
- **Trạng thái "Chưa chạy" → "Đã chạy xong".** Bản AI đặt toàn bộ ở trạng thái mặc định chưa thực thi; sinh viên tự chạy thủ công + tự động rồi cập nhật kết quả thật, đúng yêu cầu Y3 ("hoàn thiện Test Case của Y2").
- **`TEST_PLAN.md`:** bổ sung số liệu chạy thật (`mvn test` 81/81 JUnit, `mvn test -Ptestng` 8/8...), ghi rõ kết quả Selenium cũ (39 ca, 03/12) không còn khớp code UI hiện tại nên không dùng — AI bản gốc không thể biết việc này vì nó phát sinh sau, qua các lần chạy thật.
- **Không đổi:** cấu trúc bảng, bộ ID theo nhóm (`W1-ENV/COURT/AUTH/BOOK/ADMIN`), và nguyên tắc chỉ đánh dấu đạt khi đã chạy thật — đây là phần AI đề xuất đúng ngay từ đầu nên giữ nguyên.

Xem đầy đủ bằng `git diff d5f1f25 -- docs/TEST_PLAN.md docs/TEST_CASES.md`.
