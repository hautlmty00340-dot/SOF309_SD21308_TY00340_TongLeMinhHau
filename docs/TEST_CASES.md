# Test Cases — AU Badminton (Tuần 1)

Tất cả test case dưới đây dành cho người dùng chạy thủ công trên giao diện web, không gọi API trực tiếp. Selenium được để riêng ở mục 6.

Trong bảng ghi nhận, chỉ đổi sang "Đạt" khi người dùng đã chạy và kết quả đúng kỳ vọng; "Chưa chạy" chưa được coi là pass.

Mục lục:
1. [Môi trường & trang chủ (W1-ENV)](#1-môi-trường--trang-chủ-w1-env)
2. [Xem sân (W1-COURT)](#2-xem-sân-w1-court)
3. [Tài khoản (W1-AUTH)](#3-tài-khoản-w1-auth)
4. [Đặt sân (W1-BOOK)](#4-đặt-sân-w1-book)
5. [Quản trị (W1-ADMIN)](#5-quản-trị-w1-admin)
6. [Kiểm thử tự động bằng Selenium](#6-kiểm-thử-tự-động-bằng-selenium)

## Quy tắc và dữ liệu dùng chung

- Ứng dụng chạy tại `http://localhost:8080/` (khởi động bằng `START_AU_BADMINTON.bat` hoặc `mvn spring-boot:run`),
  database `AuDB` đã tạo bằng `docs/database/migration_booking_detail.sql`. Trình duyệt: Chrome bản mới.
- Đăng ký: họ tên 2–100 ký tự, không chứa `<`/`>`; tên đăng nhập 3–30 ký tự gồm chữ, số, `_`; mật khẩu 8–72 ký tự;
  số điện thoại Việt Nam 9 chữ số sau +84, bắt đầu bằng 3/5/7/8/9. Tên đăng nhập hoặc SĐT trùng bị từ chối.
- Đặt sân: chỉ tài khoản khách hàng đã đăng nhập; ngày giờ ở tương lai; thời lượng 30 phút – 12 giờ;
  trong giờ mở cửa (mặc định 06:00–23:00); không trùng lịch đang chờ duyệt/đã xác nhận của cùng sân.
- Mỗi lần chạy dùng tài khoản và ngày đặt mới (ví dụ tên đăng nhập `test_<số>`); xong thì hủy lịch và xóa tài khoản test
  trong trang Quản lý tài khoản. Không phụ thuộc dữ liệu demo.

---

## 1. Môi trường & trang chủ (W1-ENV)

**Công dụng:** xác nhận web mở được và trang chủ hiển thị đầy đủ. Cần Đạt trước khi test các nhóm khác.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi |
|---|---|---|---|---|
| W1-ENV-01 | Khởi động web | SQL Server đang chạy, `AuDB` đã tạo | Chạy `START_AU_BADMINTON.bat`, mở `http://localhost:8080/` | Trang chủ AU Badminton mở được, không báo lỗi |
| W1-ENV-02 | Trang chủ hiển thị đầy đủ | Web đang chạy | Mở trang chủ | Có tiêu đề "Đặt Sân Cầu Lông"; giao diện có màu sắc, bố cục đầy đủ (file CSS và JavaScript tải được) |
| W1-ENV-03 | Số sân và nút xem sân | Web đang chạy, có sân trong hệ thống | Mở trang chủ, xem "… sân hoạt động", bấm "Xem Danh Sách Sân" | Hiện số sân bằng số sân trong trang Danh Sách Sân; bấm nút chuyển tới trang Danh Sách Sân |




### Ghi nhận chạy của người dùng

Điền kết quả thực tế và cập nhật trạng thái sau khi chạy từng ca.

| Test ID | Người thực hiện | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| W1-ENV-01 | Hậu | trang chủ mở được, không báo lỗi | Đã chạy xong |
| W1-ENV-02 | Hậu | trang chủ có tiêu đề và giao diện được định dạng đầy đủ; CSS và JavaScript tải được | Đã chạy xong |
| W1-ENV-03 | Hậu | số sân trên trang chủ bằng số sân trong danh sách, và nút mở đúng trang danh sách | Đã chạy xong |

---

## 2. Xem sân (W1-COURT)

**Công dụng:** kiểm tra trang Danh Sách Sân và trang chi tiết một sân — dữ liệu nền cho nhóm Đặt Sân.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi |
|---|---|---|---|---|
| W1-COURT-01 | Danh sách sân | Có ít nhất một sân | Mở trang Danh Sách Sân | Mỗi sân hiện tên, loại (VIP/Standard), giá "/ giờ" và nút "Đặt Sân Ngay"; không có sân trùng tên |
| W1-COURT-02 | Chi tiết sân | Có ít nhất một sân | Bấm "Đặt Sân Ngay" ở một sân | Mở trang chi tiết đúng sân đó: tên sân và giá/giờ khớp với thẻ đã bấm |




### Ghi nhận chạy của người dùng

Điền kết quả thực tế và cập nhật trạng thái sau khi chạy từng ca.

| Test ID | Người thực hiện | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| W1-COURT-01 | Hậu | mỗi sân hiển thị đủ các thông tin và nút nêu trên, tên sân không trùng nhau | Đã chạy xong |
| W1-COURT-02 | Hậu | cmở trang chi tiết của đúng sân đã chọn, với tên sân và giá/giờ khớp với thẻ | Đã chạy xong |

---

## 3. Tài khoản (W1-AUTH)

**Công dụng:** kiểm tra đăng ký, đăng nhập, đăng xuất và các thông báo lỗi khi nhập sai.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi |
|---|---|---|---|---|
| W1-AUTH-01 | Đăng ký hợp lệ | Tên đăng nhập và SĐT chưa dùng | Trang Đăng ký: nhập họ tên, tên đăng nhập mới, SĐT hợp lệ, mật khẩu `TestPass123` hai lần, bấm Đăng Ký | Hiện "Đăng ký thành công", tự chuyển sang trang Đăng nhập; đăng nhập bằng tài khoản mới được |
| W1-AUTH-02 | Bỏ trống form | Đang ở trang Đăng ký / Đăng nhập | Không nhập gì, bấm Đăng Ký (hoặc Đăng Nhập) | Báo lỗi đỏ dưới từng ô bắt buộc; vẫn ở trang cũ |
| W1-AUTH-03 | Họ tên không hợp lệ | Tên đăng nhập/SĐT mới | Đăng ký với họ tên 1 ký tự, hoặc có dấu `<`/`>` | Hiện thông báo "Thông tin không hợp lệ"; không tạo tài khoản |
| W1-AUTH-04 | Mật khẩu không hợp lệ | Đang ở trang Đăng ký | Nhập mật khẩu 7 ký tự và ô xác nhận khác mật khẩu | Báo "Mật khẩu cần ít nhất 8 ký tự" và "Mật khẩu không khớp"; không gửi đăng ký |
| W1-AUTH-05 | SĐT sai định dạng | Đang ở trang Đăng ký | Nhập SĐT `12345` | Báo "SĐT Việt Nam không hợp lệ"; không gửi đăng ký |
| W1-AUTH-06 | Trùng tên đăng nhập | Đã có tài khoản tên `U` | Đăng ký lại với tên `U`, SĐT mới | Hiện "Tên đăng nhập hoặc số điện thoại đã được sử dụng"; vẫn ở trang Đăng ký |
| W1-AUTH-07 | Trùng số điện thoại | Đã có tài khoản SĐT `P` | Đăng ký tên mới với SĐT `P` | Hiện thông báo đã được sử dụng; không tạo tài khoản |
| W1-AUTH-08 | Đăng nhập đúng | Có tài khoản khách hàng | Trang Đăng nhập: nhập đúng tên và mật khẩu, bấm Đăng Nhập | Chuyển về trang chủ; avatar hiện chữ cái đầu của họ tên; menu tài khoản hiện tên đăng nhập |
| W1-AUTH-09 | Đăng nhập sai | Có một tài khoản | Lần 1: đúng tên, sai mật khẩu. Lần 2: tên không tồn tại | Mỗi lần hiện "Sai tài khoản hoặc mật khẩu"; vẫn ở trang Đăng nhập, chưa đăng nhập |
| W1-AUTH-10 | Đăng xuất | Đã đăng nhập | Bấm avatar → Đăng xuất | Về trang chủ ở trạng thái khách; mở Lịch Đặt Sân bị yêu cầu đăng nhập |




### Ghi nhận chạy của người dùng

Điền kết quả thực tế và cập nhật trạng thái sau khi chạy từng ca.

| Test ID | Người thực hiện | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| W1-AUTH-01 | Hậu | hiện “Đăng ký thành công”, tự chuyển đến trang Đăng nhập, rồi đăng nhập được bằng tài khoản mới | Đã chạy xong |
| W1-AUTH-02 | Hậu | có thông báo lỗi màu đỏ dưới từng ô bắt buộc và biểu mẫu không chuyển sang trang khác | Đã chạy xong |
| W1-AUTH-03 | Hậu | hiện thông báo “Thông tin không hợp lệ” và không tạo tài khoản. | Đã chạy xong |
| W1-AUTH-04 | Hậu | có cả hai thông báo “Mật khẩu cần ít nhất 8 ký tự” và “Mật khẩu không khớp”; không tạo tài khoản | Đã chạy xong |
| W1-AUTH-05 | Hậu | hiện “SĐT Việt Nam không hợp lệ” và không tạo tài khoản | Đã chạy xong |
| W1-AUTH-06 | Hậu | hiện thông báo “Tên đăng nhập hoặc số điện thoại đã được sử dụng” và vẫn ở trang Đăng ký; đăng ký mới không thành công | Đã chạy xong |
| W1-AUTH-07 | Hậu | trang báo số điện thoại đã được sử dụng và không tạo tài khoản mới. | Đã chạy xong |
| W1-AUTH-08 | Hậu | được chuyển về trang chủ; avatar hiển thị chữ cái đầu của họ tên và menu tài khoản hiển thị tên đăng nhập | Đã chạy xong |
| W1-AUTH-09 | Hậu | hiện “Sai tài khoản hoặc mật khẩu”, vẫn ở trang Đăng nhập và chưa đăng nhập vào tài khoản | Đã chạy xong |
| W1-AUTH-10 | Hậu | sau khi đăng xuất, trang chủ ở trạng thái khách; mở Lịch Đặt Sân sẽ yêu cầu đăng nhập | Đã chạy xong |

---

## 4. Đặt sân (W1-BOOK)

**Công dụng:** kiểm tra luồng đặt sân trên trang chi tiết sân và trang Lịch Đặt Sân. Phụ thuộc W1-COURT và W1-AUTH.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi |
|---|---|---|---|---|
| W1-BOOK-01 | Đặt sân hợp lệ | Đã đăng nhập khách hàng | Mở chi tiết sân, chọn ngày tương lai, khung 19:00 (19:00–20:30), chọn Ví MoMo, bấm Xác Nhận Đặt Sân | Ô Người đặt/SĐT tự điền; tổng tiền = giá/giờ × 1,5; hiện "Đặt Sân Thành Công!" với mã `#BK-…`; lịch xuất hiện trong Lịch Đặt Sân |
| W1-BOOK-02 | Thiếu giờ chơi | Đã đăng nhập khách hàng | Không chọn giờ, bấm Xác Nhận Đặt Sân | Trình duyệt chặn gửi và nhắc điền ô Giờ Bắt Đầu (ô bắt buộc); không tạo lịch |
| W1-BOOK-03 | Thời lượng không hợp lệ | Đã đăng nhập khách hàng | Thử riêng: giờ kết thúc trước giờ bắt đầu; thời lượng 29 phút | Kết thúc trước bắt đầu: cảnh báo "Giờ kết thúc phải lớn hơn giờ bắt đầu!" và "Ngày hoặc khung giờ không hợp lệ"; 29 phút: cảnh báo thời lượng từ 30 phút; không tạo lịch |
| W1-BOOK-04 | Thời lượng biên hợp lệ | Đã đăng nhập khách hàng | Đặt riêng 30 phút và 12 giờ (08:00–20:00) | Cả hai đặt thành công, tổng tiền đúng |
| W1-BOOK-05 | Đặt ngày đã qua | Đã đăng nhập khách hàng | Chọn ngày hôm qua, bấm đặt | Cảnh báo phải chọn khung giờ trong tương lai; không tạo lịch |
| W1-BOOK-06 | Ngoài giờ mở cửa | Đã đăng nhập khách hàng | Chọn 05:00–06:00 hoặc 22:30–23:30 | Cảnh báo "Sân hoạt động từ 06:00 đến 23:00"; không tạo lịch |
| W1-BOOK-07 | Sân không tồn tại | Đã đăng nhập khách hàng | Mở `court-detail.html?id=999999`, chọn giờ hợp lệ, bấm đặt | Cảnh báo "Sân không tồn tại"; không tạo lịch |
| W1-BOOK-08 | Trùng lịch | Đã đặt sân X khung 17:30 ngày D | Đặt lại sân X, ngày D, khung 17:30 | Cảnh báo "Sân đã có lịch trong khung giờ này"; Lịch Đặt Sân chỉ có 1 lịch |
| W1-BOOK-09 | Nối tiếp và lịch đã hủy | Đã có lịch 17:30–19:00; một lịch khác đã hủy | Đặt 19:00–20:30 cùng sân/ngày; đặt lại đúng khung của lịch đã hủy | Cả hai đặt thành công |
| W1-BOOK-10 | Admin không đặt sân | Đăng nhập bằng tài khoản admin | Mở trang chi tiết sân | Cảnh báo phải dùng tài khoản khách hàng và chuyển về trang quản trị |
| W1-BOOK-11 | Khách chưa đăng nhập đặt sân | Chưa đăng nhập | Mở chi tiết sân, chọn giờ, bấm Xác Nhận Đặt Sân | Cảnh báo yêu cầu đăng nhập; chuyển tới trang Đăng nhập |
| W1-BOOK-12 | Chỉ thấy lịch của mình | User A đã có lịch; user B mới | Đăng nhập B, mở Lịch Đặt Sân | B có 0 lịch, không thấy lịch của A |
| W1-BOOK-13 | Khách mở Lịch Đặt Sân | Chưa đăng nhập | Mở trang Lịch Đặt Sân | Cảnh báo "Vui lòng đăng nhập để xem lịch sử đặt sân!"; chuyển tới trang Đăng nhập |




### Ghi nhận chạy của người dùng

Điền kết quả thực tế và cập nhật trạng thái sau khi chạy từng ca.

| Test ID | Người thực hiện | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| W1-BOOK-01 | Hậu | thông tin người đặt và số điện thoại tự điền; tổng tiền bằng giá/giờ × 1,5; hiện “Đặt Sân Thành Công!” kèm mã #BK-00112; lịch mới xuất hiện trong Lịch Đặt Sân. | Đã chạy xong |
| W1-BOOK-02 | Hậu | trình duyệt chặn gửi biểu mẫu và nhắc điền ô Giờ Bắt Đầu; không tạo lịch đặt sân | Đã chạy xong |
| W1-BOOK-03 | Hậu | hiện cảnh báo thời lượng phải từ 30 phút trở lên; không tạo lịch | Đã chạy xong |
| W1-BOOK-04 | Hậu | Cả hai lượt đặt đều thành công | Đã chạy xong |
| W1-BOOK-05 | Hậu | Ứng dụng cảnh báo phải chọn khung giờ trong tương lai và không tạo lịch đặt sân | Đã chạy xong |
| W1-BOOK-06 | Hậu | Hiện cảnh báo “Sân hoạt động từ 06:00 đến 23:00” và không tạo lịch đặt sân | Đã chạy xong |
| W1-BOOK-07 | Hậu | Hiện cảnh báo “Sân không tồn tại” và không tạo lịch đặt sân | Đã chạy xong |
| W1-BOOK-08 | Hậu | Lượt thứ hai bị từ chối với cảnh báo “Sân đã có lịch trong khung giờ này” | Đã chạy xong |
| W1-BOOK-09 | Hậu | Cả hai lượt đặt đều thành công: khung nối tiếp được chấp nhận và khung đã hủy có thể đặt lại | Đã chạy xong |
| W1-BOOK-10 | Hậu | Ứng dụng cảnh báo phải dùng tài khoản khách hàng để đặt sân và chuyển bạn về trang quản trị | Đã chạy xong |
| W1-BOOK-11 | Hậu | Ứng dụng báo cần đăng nhập rồi chuyển đến trang Đăng Nhập | Đã chạy xong |
| W1-BOOK-12 | Hậu | Lịch của B trống, hiển thị 0 lịch; B không nhìn thấy lịch của A | Đã chạy xong |
| W1-BOOK-13 | Hậu | Ứng dụng báo “Vui lòng đăng nhập để xem lịch sử đặt sân!” rồi chuyển bạn đến trang Đăng Nhập | Đã chạy xong |

---

## 5. Quản trị (W1-ADMIN)

**Công dụng:** kiểm tra phân quyền trang quản trị và thao tác hủy/xác nhận lịch đặt.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi |
|---|---|---|---|---|
| W1-ADMIN-01 | Chặn khách và user khỏi trang quản trị | Lần 1 chưa đăng nhập; lần 2 đăng nhập khách hàng | Mở `admin/dashboard.html`, `admin/courts.html`, `admin/bookings.html`, `admin/settings.html` | Đều bị chuyển tới trang Đăng nhập; không thấy nội dung quản trị |
| W1-ADMIN-02 | Admin quản lý sân | Đăng nhập admin | Trang Quản lý sân: thêm sân test, sửa giá, đổi đèn IoT, xóa sân test | Mỗi thao tác hiện thông báo thành công; danh sách sân cập nhật đúng |
| W1-ADMIN-03 | Admin xác nhận lịch | Đăng nhập admin; có lịch đang chờ duyệt | Trang Quản lý đặt sân: bấm xác nhận lịch | Lịch chuyển sang "Đã xác nhận"; khách thấy "XÁC NHẬN" trong Lịch Đặt Sân |
| W1-ADMIN-04 | Khách không tự xác nhận | Khách có lịch chờ duyệt | Mở Lịch Đặt Sân | Lịch chỉ có nút Hủy, không có nút xác nhận |
| W1-ADMIN-05 | Khách tự hủy lịch | Khách có lịch trong tương lai | Lịch Đặt Sân: bấm nút hủy, đồng ý | Hiện "Đã hủy lịch thành công"; lịch chuyển "ĐÃ HỦY"; ô Đã Hủy tăng 1 |
| W1-ADMIN-06 | Lịch đã hủy không xác nhận lại được | Đăng nhập admin; có lịch đã hủy | Trang Quản lý đặt sân: xem lịch đã hủy | Trạng thái "Đã Hủy"; không có nút Duyệt hay Hủy cho lịch đó |

### Ghi nhận chạy của người dùng

Điền kết quả thực tế và cập nhật trạng thái sau khi chạy từng ca.

| Test ID | Người thực hiện | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| W1-ADMIN-01 | Hậu | Mỗi đường dẫn đều chuyển đến trang Đăng Nhập; không thấy nội dung quản trị | Đã chạy xong |
| W1-ADMIN-02 | Hậu | Thêm, sửa giá, đổi trạng thái đèn và xóa đều báo thành công; danh sách sân phản ánh đúng từng thay đổi | Đã chạy xong |
| W1-ADMIN-03 | Hậu | Lịch chuyển sang trạng thái Đã xác nhận ở trang quản trị; khách hàng thấy trạng thái XÁC NHẬN trong Lịch Đặt Sân. | Đã chạy xong |
| W1-ADMIN-04 | Hậu | Lịch có nút Hủy, nhưng không có nút Xác nhận. | Đã chạy xong |
| W1-ADMIN-05 | Hậu | Hiện thông báo “Đã hủy lịch thành công”; lịch chuyển sang trạng thái ĐÃ HỦY và số trong ô Đã Hủy tăng thêm 1 | Đã chạy xong |
| W1-ADMIN-06 | Hậu | Lịch vẫn ở trạng thái Đã Hủy và không có nút Duyệt/Xác nhận hoặc Hủy cho lịch đó. | Đã chạy xong |

---

## 6. Kiểm thử tự động bằng Selenium

Selenium là phần kiểm thử tự động riêng, không dùng làm biên bản chạy thủ công ở các mục 1–5.

- Code: `src/test/java/com/aubadminton/ui/`
- Lệnh `mvn test` mặc định chỉ chạy JUnit Controller Test; cấu hình Maven loại Selenium/TestNG khỏi lần chạy này.
- Để chạy smoke UI, bật ứng dụng tại `http://localhost:8080/` cùng SQL Server và Chrome, sau đó chạy `mvn test -Pui-smoke -Dgroups=smoke`.
- Để chạy cả smoke và regression, chạy `mvn test -Pui-smoke`.
- TestListener lưu ảnh khi test UI thất bại trong thư mục `screenshots/` ở gốc repository.

Kết quả người dùng tự chạy được ghi trong bảng **Ghi nhận chạy của người dùng** ngay dưới từng nhóm test case.

---

## 7. Ma trận kiểm thử tự động theo framework

Các ca dưới đây kiểm thử logic REST controller bằng mock hoặc thao tác giao diện; chúng không gọi SQL Server thật trong suite JUnit/TestNG controller.

### TestNG controller — 8 ca

Chạy bằng `mvn test -Ptestng`; nhóm smoke chạy bằng `mvn test -Ptestng -Dgroups=smoke`. Lần xác minh 08/12/2026: 8/8 toàn bộ, 4/4 smoke.

| ID | Ca kiểm thử | Nhóm | Kết quả lần chạy 08/12/2026 |
|---|---|---|---|
| TNG-01 | Health báo DB sẵn sàng | smoke | Đạt |
| TNG-02 | Health báo lỗi khi DB lỗi | regression | Đạt |
| TNG-03 | Từ chối username đăng ký ngắn hơn giới hạn | regression | Đạt |
| TNG-04 | Từ chối đăng nhập thiếu username | smoke | Đạt |
| TNG-05 | Từ chối cập nhật hồ sơ khi chưa đăng nhập | smoke | Đạt |
| TNG-06 | Danh sách sân công khai trả thành công | smoke | Đạt |
| TNG-07 | Sân không tồn tại trả 404 | regression | Đạt |
| TNG-08 | Từ chối xem lịch khi session không có số điện thoại | regression | Đạt |

### Selenium UI — 8 ca trong mã nguồn

Suite dùng TestNG làm test runner và Selenium WebDriver để thao tác trình duyệt. Chạy bằng `mvn test -Pui-smoke -Dgroups=smoke`; cần ứng dụng đang chạy, SQL Server với dữ liệu kiểm thử riêng và Chrome. Lần xác minh 08/12/2026 chưa chạy UI suite.

| ID | Ca kiểm thử | Nhóm |
|---|---|---|
| SEL-01 | Đăng ký và đăng nhập thành công | smoke |
| SEL-02 | Đăng nhập sai mật khẩu | smoke |
| SEL-03 | Đăng nhập bằng username không tồn tại | smoke |
| SEL-04 | Tạo tài khoản dùng cho luồng đặt sân | regression |
| SEL-05 | Đăng nhập tài khoản đặt sân | regression |
| SEL-06 | Đặt sân và xác nhận modal thành công | smoke, regression |
| SEL-07 | Danh sách sân hiển thị ít nhất một sân | smoke |
| SEL-08 | Chọn sân mở trang chi tiết | smoke |

`CrudTest` tạo tài khoản và booking mới trong DB; dùng DB test riêng và dọn dữ liệu sau mỗi lần chạy.
