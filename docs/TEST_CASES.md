# Test Cases — AU Badminton (Tuần 1)

Tất cả test case dưới đây được kiểm tra **trên giao diện web** (trình duyệt), không gọi API trực tiếp.
Những ca có ghi lớp test được chạy tự động bằng Selenium (xem [mục 6](#6-kiểm-thử-tự-động-bằng-selenium)).

**Trạng thái:** "Đạt" nghĩa là đã chạy thật và đúng kỳ vọng; "Chưa chạy" nghĩa là mới viết ra, chưa thực thi —
**không được coi "Chưa chạy" là đã pass**.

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

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-ENV-01 | Khởi động web | SQL Server đang chạy, `AuDB` đã tạo | Chạy `START_AU_BADMINTON.bat`, mở `http://localhost:8080/` | Trang chủ AU Badminton mở được, không báo lỗi | Đạt |
| W1-ENV-02 | Trang chủ hiển thị đầy đủ | Web đang chạy | Mở trang chủ | Có tiêu đề "Đặt Sân Cầu Lông"; giao diện có màu sắc, bố cục đầy đủ (file CSS và JavaScript tải được) | Đạt |
| W1-ENV-03 | Số sân và nút xem sân | Web đang chạy, có sân trong hệ thống | Mở trang chủ, xem "… sân hoạt động", bấm "Xem Danh Sách Sân" | Hiện số sân bằng số sân trong trang Danh Sách Sân; bấm nút chuyển tới trang Danh Sách Sân | Đạt |

---

## 2. Xem sân (W1-COURT)

**Công dụng:** kiểm tra trang Danh Sách Sân và trang chi tiết một sân — dữ liệu nền cho nhóm Đặt Sân.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-COURT-01 | Danh sách sân | Có ít nhất một sân | Mở trang Danh Sách Sân | Mỗi sân hiện tên, loại (VIP/Standard), giá "/ giờ" và nút "Đặt Sân Ngay"; không có sân trùng tên | Đạt |
| W1-COURT-02 | Chi tiết sân | Có ít nhất một sân | Bấm "Đặt Sân Ngay" ở một sân | Mở trang chi tiết đúng sân đó: tên sân và giá/giờ khớp với thẻ đã bấm | Đạt |

---

## 3. Tài khoản (W1-AUTH)

**Công dụng:** kiểm tra đăng ký, đăng nhập, đăng xuất và các thông báo lỗi khi nhập sai.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-AUTH-01 | Đăng ký hợp lệ | Tên đăng nhập và SĐT chưa dùng | Trang Đăng ký: nhập họ tên, tên đăng nhập mới, SĐT hợp lệ, mật khẩu `TestPass123` hai lần, bấm Đăng Ký | Hiện "Đăng ký thành công", tự chuyển sang trang Đăng nhập; đăng nhập bằng tài khoản mới được | Đạt |
| W1-AUTH-02 | Bỏ trống form | Đang ở trang Đăng ký / Đăng nhập | Không nhập gì, bấm Đăng Ký (hoặc Đăng Nhập) | Báo lỗi đỏ dưới từng ô bắt buộc; vẫn ở trang cũ | Đạt |
| W1-AUTH-03 | Họ tên không hợp lệ | Tên đăng nhập/SĐT mới | Đăng ký với họ tên 1 ký tự, hoặc có dấu `<`/`>` | Hiện thông báo "Thông tin không hợp lệ"; không tạo tài khoản | Đạt |
| W1-AUTH-04 | Mật khẩu không hợp lệ | Đang ở trang Đăng ký | Nhập mật khẩu 7 ký tự và ô xác nhận khác mật khẩu | Báo "Mật khẩu cần ít nhất 8 ký tự" và "Mật khẩu không khớp"; không gửi đăng ký | Đạt |
| W1-AUTH-05 | SĐT sai định dạng | Đang ở trang Đăng ký | Nhập SĐT `12345` | Báo "SĐT Việt Nam không hợp lệ"; không gửi đăng ký | Đạt |
| W1-AUTH-06 | Trùng tên đăng nhập | Đã có tài khoản tên `U` | Đăng ký lại với tên `U`, SĐT mới | Hiện "Tên đăng nhập hoặc số điện thoại đã được sử dụng"; vẫn ở trang Đăng ký | Đạt |
| W1-AUTH-07 | Trùng số điện thoại | Đã có tài khoản SĐT `P` | Đăng ký tên mới với SĐT `P` | Hiện thông báo đã được sử dụng; không tạo tài khoản | Đạt |
| W1-AUTH-08 | Đăng nhập đúng | Có tài khoản khách hàng | Trang Đăng nhập: nhập đúng tên và mật khẩu, bấm Đăng Nhập | Chuyển về trang chủ; avatar hiện chữ cái đầu của họ tên; menu tài khoản hiện tên đăng nhập | Đạt |
| W1-AUTH-09 | Đăng nhập sai | Có một tài khoản | Lần 1: đúng tên, sai mật khẩu. Lần 2: tên không tồn tại | Mỗi lần hiện "Sai tài khoản hoặc mật khẩu"; vẫn ở trang Đăng nhập, chưa đăng nhập | Đạt |
| W1-AUTH-10 | Đăng xuất | Đã đăng nhập | Bấm avatar → Đăng xuất | Về trang chủ ở trạng thái khách; mở Lịch Đặt Sân bị yêu cầu đăng nhập | Đạt |

---

## 4. Đặt sân (W1-BOOK)

**Công dụng:** kiểm tra luồng đặt sân trên trang chi tiết sân và trang Lịch Đặt Sân. Phụ thuộc W1-COURT và W1-AUTH.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-BOOK-01 | Đặt sân hợp lệ | Đã đăng nhập khách hàng | Mở chi tiết sân, chọn ngày tương lai, khung 19:00 (19:00–20:30), chọn Ví MoMo, bấm Xác Nhận Đặt Sân | Ô Người đặt/SĐT tự điền; tổng tiền = giá/giờ × 1,5; hiện "Đặt Sân Thành Công!" với mã `#BK-…`; lịch xuất hiện trong Lịch Đặt Sân | Đạt |
| W1-BOOK-02 | Thiếu giờ chơi | Đã đăng nhập khách hàng | Không chọn giờ, bấm Xác Nhận Đặt Sân | Trình duyệt chặn gửi và nhắc điền ô Giờ Bắt Đầu (ô bắt buộc); không tạo lịch | Đạt |
| W1-BOOK-03 | Thời lượng không hợp lệ | Đã đăng nhập khách hàng | Thử riêng: giờ kết thúc trước giờ bắt đầu; thời lượng 29 phút | Kết thúc trước bắt đầu: cảnh báo "Giờ kết thúc phải lớn hơn giờ bắt đầu!" và "Ngày hoặc khung giờ không hợp lệ"; 29 phút: cảnh báo thời lượng từ 30 phút; không tạo lịch | Đạt |
| W1-BOOK-04 | Thời lượng biên hợp lệ | Đã đăng nhập khách hàng | Đặt riêng 30 phút và 12 giờ (08:00–20:00) | Cả hai đặt thành công, tổng tiền đúng | Đạt |
| W1-BOOK-05 | Đặt ngày đã qua | Đã đăng nhập khách hàng | Chọn ngày hôm qua, bấm đặt | Cảnh báo phải chọn khung giờ trong tương lai; không tạo lịch | Đạt |
| W1-BOOK-06 | Ngoài giờ mở cửa | Đã đăng nhập khách hàng | Chọn 05:00–06:00 hoặc 22:30–23:30 | Cảnh báo "Sân hoạt động từ 06:00 đến 23:00"; không tạo lịch | Đạt |
| W1-BOOK-07 | Sân không tồn tại | Đã đăng nhập khách hàng | Mở `court-detail.html?id=999999`, chọn giờ hợp lệ, bấm đặt | Cảnh báo "Sân không tồn tại"; không tạo lịch | Đạt |
| W1-BOOK-08 | Trùng lịch | Đã đặt sân X khung 17:30 ngày D | Đặt lại sân X, ngày D, khung 17:30 | Cảnh báo "Sân đã có lịch trong khung giờ này"; Lịch Đặt Sân chỉ có 1 lịch | Đạt |
| W1-BOOK-09 | Nối tiếp và lịch đã hủy | Đã có lịch 17:30–19:00; một lịch khác đã hủy | Đặt 19:00–20:30 cùng sân/ngày; đặt lại đúng khung của lịch đã hủy | Cả hai đặt thành công | Đạt |
| W1-BOOK-10 | Admin không đặt sân | Đăng nhập bằng tài khoản admin | Mở trang chi tiết sân | Cảnh báo phải dùng tài khoản khách hàng và chuyển về trang quản trị | Đạt |
| W1-BOOK-11 | Khách chưa đăng nhập đặt sân | Chưa đăng nhập | Mở chi tiết sân, chọn giờ, bấm Xác Nhận Đặt Sân | Cảnh báo yêu cầu đăng nhập; chuyển tới trang Đăng nhập | Đạt |
| W1-BOOK-12 | Chỉ thấy lịch của mình | User A đã có lịch; user B mới | Đăng nhập B, mở Lịch Đặt Sân | B có 0 lịch, không thấy lịch của A | Đạt |
| W1-BOOK-13 | Khách mở Lịch Đặt Sân | Chưa đăng nhập | Mở trang Lịch Đặt Sân | Cảnh báo "Vui lòng đăng nhập để xem lịch sử đặt sân!"; chuyển tới trang Đăng nhập | Đạt |

---

## 5. Quản trị (W1-ADMIN)

**Công dụng:** kiểm tra phân quyền trang quản trị và thao tác hủy/xác nhận lịch đặt.

| ID | Tính năng | Tiền điều kiện | Thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-ADMIN-01 | Chặn khách và user khỏi trang quản trị | Lần 1 chưa đăng nhập; lần 2 đăng nhập khách hàng | Mở `admin/dashboard.html`, `admin/courts.html`, `admin/bookings.html`, `admin/settings.html` | Đều bị chuyển tới trang Đăng nhập; không thấy nội dung quản trị | Đạt |
| W1-ADMIN-02 | Admin quản lý sân | Đăng nhập admin | Trang Quản lý sân: thêm sân test, sửa giá, đổi đèn IoT, xóa sân test | Mỗi thao tác hiện thông báo thành công; danh sách sân cập nhật đúng | Đạt |
| W1-ADMIN-03 | Admin xác nhận lịch | Đăng nhập admin; có lịch đang chờ duyệt | Trang Quản lý đặt sân: bấm xác nhận lịch | Lịch chuyển sang "Đã xác nhận"; khách thấy "XÁC NHẬN" trong Lịch Đặt Sân | Đạt |
| W1-ADMIN-04 | Khách không tự xác nhận | Khách có lịch chờ duyệt | Mở Lịch Đặt Sân | Lịch chỉ có nút Hủy, không có nút xác nhận | Đạt |
| W1-ADMIN-05 | Khách tự hủy lịch | Khách có lịch trong tương lai | Lịch Đặt Sân: bấm nút hủy, đồng ý | Hiện "Đã hủy lịch thành công"; lịch chuyển "ĐÃ HỦY"; ô Đã Hủy tăng 1 | Đạt |
| W1-ADMIN-06 | Lịch đã hủy không xác nhận lại được | Đăng nhập admin; có lịch đã hủy | Trang Quản lý đặt sân: xem lịch đã hủy | Trạng thái "Đã Hủy"; không có nút Duyệt hay Hủy cho lịch đó | Đạt |

Các ca cần admin (W1-BOOK-10, W1-ADMIN-02, 03, 06) nằm trong `AdminSeleniumTest` và chỉ chạy khi truyền
mật khẩu admin: `mvn test "-Dtest=AdminSeleniumTest" "-Dau.adminPassword=<mật khẩu admin>"`. Mật khẩu không được ghi trong code.

---

## 6. Kiểm thử tự động bằng Selenium

Code nằm ở `src/test/java/com/aubadminton/ui/`:
- `pages/`: Page Object cho từng trang (`LoginPage`, `SignupPage`, `CourtsPage`, `CourtDetailPage`, `BookingHistoryPage`,
  `AdminCourtsPage`, `AdminBookingsPage`).
- `BaseSeleniumTest`: mở/đóng Chrome, bỏ qua test nếu web chưa chạy, tạo và dọn tài khoản test `sel_...`.
- `ScreenshotExtension`: chụp màn hình cuối mỗi test vào `target/selenium-screenshots/` làm bằng chứng.

Cách chạy: bật web, rồi chạy `mvn test` (thêm `"-Dselenium.headless=false"` để xem Chrome tự thao tác). Xem README.

| Test ID | Lớp test → phương thức |
|---|---|
| W1-ENV-02 | `HomePageSeleniumTest` → `homePageOpensAndShowsMainHeading` |
| W1-ENV-03 | `HomePageSeleniumTest` → `homePageLoadsCourtCountAndLinksToCourts` |
| W1-COURT-01 | `CourtsSeleniumTest` → `courtListShowsNamePriceAndButton` |
| W1-COURT-02 | `CourtsSeleniumTest` → `clickingCourtOpensMatchingDetailPage` |
| W1-AUTH-01 | `SignupSeleniumTest` → `validSignupRedirectsToLogin` |
| W1-AUTH-02 | `SignupSeleniumTest` → `emptyFormShowsFieldErrors`; `LoginSeleniumTest` → `emptyLoginShowsFieldErrors` |
| W1-AUTH-03 | `SignupSeleniumTest` → `invalidFullnameIsRejected` (3 lần: `A`, `<b>Tester</b>`, `Tester > Admin`) |
| W1-AUTH-04 | `SignupSeleniumTest` → `shortPasswordAndMismatchAreRejected` |
| W1-AUTH-05 | `SignupSeleniumTest` → `invalidVietnamesePhoneIsRejected` |
| W1-AUTH-06 | `SignupSeleniumTest` → `duplicateUsernameShowsConflictMessage` |
| W1-AUTH-07 | `SignupSeleniumTest` → `duplicatePhoneShowsConflictMessage` |
| W1-AUTH-08 | `LoginSeleniumTest` → `validLoginShowsAccount` |
| W1-AUTH-09 | `LoginSeleniumTest` → `wrongPasswordShowsError`, `unknownUsernameShowsError` |
| W1-AUTH-10 | `LoginSeleniumTest` → `logoutFromAccountMenuEndsSession` |
| W1-BOOK-01 | `BookingSeleniumTest` → `userBooksCourtAndSeesItInHistory` |
| W1-BOOK-02 | `BookingValidationSeleniumTest` → `missingTimeIsRejected` |
| W1-BOOK-03 | `BookingValidationSeleniumTest` → `endBeforeStartIsRejected`, `durationOf29MinutesIsRejected` |
| W1-BOOK-04 | `BookingValidationSeleniumTest` → `boundaryDurationsCanBeBooked` |
| W1-BOOK-05 | `BookingValidationSeleniumTest` → `pastDateIsRejected` |
| W1-BOOK-06 | `BookingValidationSeleniumTest` → `outsideOpeningHoursIsRejected` |
| W1-BOOK-07 | `BookingValidationSeleniumTest` → `unknownCourtIsRejected` |
| W1-BOOK-08 | `BookingSeleniumTest` → `bookingSameSlotTwiceShowsConflict` |
| W1-BOOK-09 | `BookingValidationSeleniumTest` → `adjacentSlotCanBeBooked`, `cancelledSlotCanBeBookedAgain` |
| W1-BOOK-10 | `AdminSeleniumTest` → `adminCannotBook` (cần mật khẩu admin) |
| W1-BOOK-11 | `BookingSeleniumTest` → `guestCannotSubmitBooking` |
| W1-BOOK-12 | `BookingSeleniumTest` → `historyShowsOnlyCurrentUsersBookings` |
| W1-BOOK-13 | `BookingSeleniumTest` → `guestHistoryRedirectsToLogin` |
| W1-ADMIN-01 | `AdminAccessSeleniumTest` → `guestIsRedirectedFromAdminPages`, `regularUserIsRedirectedFromAdminPages` |
| W1-ADMIN-02 | `AdminSeleniumTest` → `adminManagesCourt` (cần mật khẩu admin) |
| W1-ADMIN-03 | `AdminSeleniumTest` → `adminApprovesPendingBooking` (cần mật khẩu admin) |
| W1-ADMIN-04, W1-ADMIN-05 | `BookingSeleniumTest` → `userCancelsOwnBookingFromHistory` |
| W1-ADMIN-06 | `AdminSeleniumTest` → `cancelledBookingCannotBeApproved` (cần mật khẩu admin) |

### Ghi nhận khi chạy

Chỉ ghi **Đạt** khi đã chạy và quan sát kết quả thực tế. Mỗi lần chạy được ghi riêng; lần bị ngắt không tính vào số test đạt hoặc không đạt.

| Ngày chạy | Lệnh / nhóm chạy | Môi trường | Kết quả | Bằng chứng / ghi chú |
|---|---|---|---|---|
| 02/12/2026 | `mvn test` (Selenium) | Chrome ẩn và có giao diện, Selenium 4.20, web local `127.0.0.1:8080` | Đạt: 26/26 test | Ảnh kiểm thử tại `target/selenium-screenshots/`; tài khoản `sel_...` và lịch test đã được dọn sau khi chạy. |
| 03/12/2026 | Chạy Selenium ở cả chế độ Chrome ẩn và có giao diện | Web local `127.0.0.1:8080` | Đạt: 26/26 test ở mỗi chế độ | Chạy lại sau khi chuyển test case sang thao tác trên giao diện; bổ sung W1-ENV-03 và W1-ADMIN-04. |
| 03/12/2026 | Chạy theo nhóm: Signup + BookingValidation; Admin; các nhóm còn lại | Chrome ẩn, web local `127.0.0.1:8080`; mật khẩu admin truyền qua `-Dau.adminPassword` | Đạt: 43/43 test (18 + 4 + 21) | Bổ sung các ca trước đây chưa chạy. W1-BOOK-02 được cập nhật theo hành vi ô giờ bắt buộc của trình duyệt. Mật khẩu không ghi vào tài liệu. |
| 03/12/2026 | Lần chạy gộp toàn bộ test | Web local `127.0.0.1:8080` | Bị gián đoạn; không tính là pass hoặc fail | Web dừng giữa lượt chạy, gây `ERR_CONNECTION_REFUSED`. Kết quả 43/43 ở dòng trên là lần chạy lại theo nhóm sau đó. |
