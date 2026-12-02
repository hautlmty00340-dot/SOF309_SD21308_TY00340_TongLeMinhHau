# Test Cases — AU Badminton (Tuần 1)

**Trạng thái ban đầu:** Chưa chạy. Chỉ cập nhật trạng thái sau khi thực thi và lưu bằng chứng.

Tài liệu được chia thành 5 nhóm theo chức năng thay vì một bảng duy nhất, để mỗi bảng đủ hẹp đọc được
trên GitHub (kể cả màn hình nhỏ) và không bị nhầm lẫn giữa các nhóm khi tra cứu. Mỗi nhóm gồm:
- **Bảng đặc tả test case** (`ID | Tính năng | Tiền điều kiện | Dữ liệu/thao tác | Kết quả mong đợi | Trạng thái`).
- **Bảng ghi nhận khi chạy** ngay bên dưới (chỉ liệt kê những ID đã thực thi ít nhất một lần).

Mục lục:
1. [Môi trường & khởi động (W1-ENV)](#1-môi-trường--khởi-động-w1-env)
2. [Quản lý sân (W1-COURT)](#2-quản-lý-sân-w1-court)
3. [Xác thực tài khoản (W1-AUTH)](#3-xác-thực-tài-khoản-w1-auth)
4. [Đặt sân (W1-BOOK)](#4-đặt-sân-w1-book)
5. [Quản trị (W1-ADMIN)](#5-quản-trị-w1-admin)
6. [Kiểm thử tự động giao diện bằng Selenium](#6-kiểm-thử-tự-động-giao-diện-bằng-selenium)

## Giải thích nhanh (đọc trước nếu chưa quen thuật ngữ)

Phần dưới đây dùng khá nhiều mã HTTP và từ kỹ thuật. Tóm tắt dễ hiểu:

- **Mã HTTP** là con số server trả về để nói "kết quả thế nào", kèm theo dữ liệu (nếu có).
  - **200 OK** — thành công (xem/đọc/sửa dữ liệu bình thường).
  - **201 Created** — thành công và **vừa tạo mới** một thứ gì đó (tài khoản mới, booking mới).
  - **400 Bad Request** — **người dùng nhập sai/thiếu** (ví dụ bỏ trống ô bắt buộc, sai định dạng).
  - **401 Unauthorized** — **chưa đăng nhập**, hệ thống không biết đây là ai.
  - **403 Forbidden** — **đã đăng nhập nhưng không đủ quyền** làm việc đó (ví dụ user thường đòi làm việc của admin).
  - **404 Not Found** — không tìm thấy thứ được yêu cầu (sân không tồn tại, đơn không tồn tại).
  - **409 Conflict** — dữ liệu bị **trùng/xung đột** (đăng ký trùng username, đặt sân trùng giờ).
  - Mẹo nhớ: 401 là "tôi không biết anh là ai", 403 là "tôi biết anh là ai nhưng anh không được phép".
- **Tiền điều kiện** = những gì phải chuẩn bị sẵn trước khi chạy ca test đó (ví dụ: đã đăng nhập, đã có một sân trong DB).
- **Fixture** = dữ liệu mẫu tạo tạm riêng cho một ca test (ví dụ một booking giả), xong việc thì xóa đi, không ảnh hưởng dữ liệu demo thật.
- **Session / cookie** = "phiên đăng nhập" — sau khi đăng nhập, trình duyệt giữ một mã để các lần gọi API sau biết bạn là ai mà không cần đăng nhập lại.
- **`auto_approve`** = cấu hình bật/tắt việc booking mới được admin duyệt tự động hay phải chờ duyệt thủ công.
- **Trạng thái "Đạt" / "Chưa chạy"** ở cột cuối mỗi bảng: "Đạt" nghĩa là đã chạy thật và đúng kỳ vọng; "Chưa chạy" nghĩa là mới chỉ viết ra, chưa ai thực thi để xác nhận — **không được coi "Chưa chạy" là đã pass**.

## Quy tắc và dữ liệu dùng chung

Áp dụng cho tất cả 5 nhóm bên dưới:

- Chạy trên SQL Server `AuDB` đã migrate bằng `docs/database/migration_booking_detail.sql`; ứng dụng đọc cấu hình từ `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- API tạo tài khoản: `POST /api/auth/register`; đăng nhập: `POST /api/auth/login`; xem phiên: `GET /api/auth/me`; đăng xuất: `POST /api/auth/logout`.
- Đăng ký yêu cầu `fullname` 2–100 ký tự, không chứa `<`/`>`; `username` khớp `[A-Za-z0-9_]{3,30}`; `password` 8–72 ký tự; `phone` khớp `\+?[0-9]{9,15}`. Username hoặc phone trùng trả HTTP 409.
- Đăng nhập thành công tạo HTTP session. Các request cần giữ nguyên cookie/session để kiểm tra xác thực.
- Tạo booking chỉ cho user đã đăng nhập (không phải admin); ngày/giờ bắt đầu phải ở tương lai theo `Asia/Ho_Chi_Minh`; thời lượng 30–720 phút; phương thức thanh toán thuộc `BANK_TRANSFER`, `VNPAY`, `MOMO`, `CASH`; giờ đặt nằm trong cấu hình mở cửa (mặc định 06:00–23:00). Sân không tồn tại trả 404. Booking `PENDING`/`CONFIRMED` có thời gian giao nhau trên cùng sân/ngày trả 409; `CANCELLED` không chặn.
- Khi `auto_approve=false` (mặc định), booking mới là `PENDING`; nếu `auto_approve=true`, là `CONFIRMED`. Số tiền bằng giá sân/giờ nhân thời lượng và được làm tròn 2 chữ số thập phân.
- `GET /api/bookings` với user chỉ trả booking theo số điện thoại trong session; tham số `phone` từ client không thay đổi bộ lọc. Nếu chưa đăng nhập, interceptor hiện trả HTTP 401 cho cả `GET /api/bookings` và `POST /api/bookings`; user thường có session nhưng gọi API quản trị sẽ bị từ chối HTTP 403.
- Trong mọi ca dùng dữ liệu mới hoặc booking fixture riêng, ghi lại ngày/giờ, ID và người dùng thực tế. Không phụ thuộc cố định vào dữ liệu demo có ngày dựa trên `GETDATE()`.
- Ở các ví dụ có `<suffix>`, thay placeholder bằng chuỗi số duy nhất (ví dụ `4821`); không gửi nguyên dấu ngoặc nhọn. Khi tạo phone, bảo đảm tổng số chữ số là 9–15.

---

## 1. Môi trường & khởi động (W1-ENV)

**Công dụng:** xác nhận ứng dụng khởi động được, trang chủ tải đúng tài nguyên, và endpoint `/api/health`
báo đúng trạng thái kết nối database — cả khi DB hoạt động lẫn khi DB lỗi. Đây là nhóm nền tảng: cần Đạt
trước khi test các nhóm khác, vì mọi API đều phụ thuộc ứng dụng chạy được và DB kết nối được.

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-ENV-01 | Khởi động | JDK 17, Maven 3.8+, SQL Server đang chạy; migration đã tạo `AuDB`; biến kết nối đúng | Chạy `mvn spring-boot:run` từ thư mục gốc | Spring Boot khởi động không lỗi và lắng nghe `127.0.0.1:8080` | Chưa chạy |
| W1-ENV-02 | Trang chủ và tài nguyên | Ứng dụng đang chạy | Mở `http://localhost:8080/`; kiểm tra trang và request HTML/CSS/JS/ảnh trong DevTools Network | Trang AU Badminton hiển thị; tài nguyên giao diện được tải thành công | Đạt khi kiểm tra lại |
| W1-ENV-03 | Health API khi DB hoạt động | Ứng dụng và `AuDB` hoạt động | Gửi `GET /api/health` | HTTP 200; body `success=true`, `status="OK"`, có `database` và `timestamp` | Đạt |
| W1-ENV-04 | Health API khi DB lỗi | Ứng dụng đang chạy nhưng cố ý cấu hình DB sai hoặc DB không khả dụng | Gửi `GET /api/health` | HTTP 200; body `success=false`, `status="ERROR"`, có thông báo không kết nối được DB. Không coi chỉ HTTP 200 là health thành công | Chưa chạy |

### Ghi nhận khi chạy — W1-ENV

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| W1-ENV-02 | 24/11/2026 | Người dùng | Trang chủ hiển thị trắng, không có nội dung | Kết quả lần chạy đầu do người dùng báo trong chat |
| W1-ENV-02 | 24/11/2026 | Codex | Đạt khi kiểm tra lại: trang chủ hiển thị đầy đủ; HTML, CSS, JavaScript và ảnh trả HTTP 200 | Kiểm tra trên Edge và GET tài nguyên local; lần kiểm tra lại khác kết quả lần đầu |
| W1-ENV-03 | 24/11/2026 | Codex | Đạt: HTTP 200, `success=true`, `status=OK`, `AuDB connected (Java JDBC)` và timestamp | GET `/api/health` trên ứng dụng local |

---

## 2. Quản lý sân (W1-COURT)

**Công dụng:** kiểm tra API đọc dữ liệu sân — danh sách sân (`GET /api/courts`) và chi tiết một sân
(`GET /api/courts/{id}`) — gồm cả trường hợp sân không tồn tại. Đây là dữ liệu nền mà nhóm Đặt Sân
(W1-BOOK) phụ thuộc vào, nên nên chạy và Đạt trước nhóm 4.

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-COURT-01 | Danh sách sân | Có ít nhất một sân trong DB | Gọi `GET /api/courts`; đối chiếu tên, loại sân, giá và `live_status` | HTTP 200; dữ liệu sân đầy đủ. `live_status="OCCUPIED"` chỉ khi có booking `CONFIRMED` bao phủ thời điểm hiện tại; booking `PENDING` không làm sân thành `OCCUPIED` | Đạt |
| W1-COURT-02 | Chi tiết sân hợp lệ | Có sân ID `C` trong DB; biết booking của sân `C` trong ngày kiểm tra | Gọi `GET /api/courts/C` | HTTP 200; trả đúng sân; `bookingsToday` chỉ gồm lịch `PENDING`/`CONFIRMED` của sân `C` trong ngày theo SQL Server | Đạt |
| W1-COURT-03 | Chi tiết sân không tồn tại | Xác nhận ID `C` không có trong DB trước khi chạy | Gọi `GET /api/courts/C` | HTTP 404; body `success=false`, thông báo `Không tìm thấy sân` | Đạt |

### Ghi nhận khi chạy — W1-COURT

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| W1-COURT-01 | 24/11/2026 | Codex | Đạt: HTTP 200, sáu sân trả đủ tên/loại/giá/trạng thái; cả sáu hiện `AVAILABLE` | GET `/api/courts` trên ứng dụng local |
| W1-COURT-02 | 24/11/2026 | Codex | Đạt: HTTP 200; sân ID 1 trả đúng thông tin và `bookingsToday=[]` | GET `/api/courts/1` trên ứng dụng local |
| W1-COURT-03 | 24/11/2026 | Codex | Đạt: HTTP 404, `success=false`, thông báo `Không tìm thấy sân` | GET `/api/courts/999999` trên ứng dụng local |

---

## 3. Xác thực tài khoản (W1-AUTH)

**Công dụng:** kiểm tra luồng đăng ký/đăng nhập/đăng xuất và validate dữ liệu ở biên (độ dài `fullname`,
`username`, `password`, định dạng `phone`), cùng việc chặn trùng `username`/`phone`. Tài khoản tạo ra ở
nhóm này (ví dụ `W1-AUTH-01`) thường được dùng làm tiền điều kiện cho nhóm Đặt Sân (W1-BOOK).

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-AUTH-01 | Đăng ký hợp lệ | Username và phone chưa tồn tại; dùng suffix duy nhất cho lần chạy | Gửi form/API với `fullname="Test User"`, username `test_<suffix>`, password `TestPass123`, phone `+84912345678<suffix>` (đảm bảo tổng 9–15 chữ số) | HTTP 201; thông báo thành công; tài khoản được tạo với role `user` | Đạt |
| W1-AUTH-02 | Đăng ký thiếu trường | Đang ở trang đăng ký | Bỏ trống lần lượt từng trường bắt buộc `fullname`, `username`, `password`, `phone`; mỗi lần chỉ thay một trường | HTTP 400 cho từng request; giao diện/API báo validation; không tạo tài khoản | Đạt |
| W1-AUTH-03 | Biên fullname | Username/phone mới ở mỗi lần đăng ký | Thử riêng fullname 1, 2, 100, 101 ký tự và fullname chứa `<` hoặc `>`; các trường còn lại hợp lệ | Fullname 1/101 ký tự hoặc chứa `<`/`>` → HTTP 400; fullname 2/100 ký tự → HTTP 201 | Đạt |
| W1-AUTH-04 | Biên username và password | Username/phone mới ở mỗi lần đăng ký | Thử username sai ký tự và độ dài 2/3/30/31; thử password độ dài 7/8/72/73; mỗi request chỉ có một giá trị cần kiểm tra | Username 3–30 ký tự chữ/số/`_` và password 8–72 ký tự → HTTP 201; ngoài giới hạn hoặc sai mẫu → HTTP 400 | Đạt |
| W1-AUTH-05 | Định dạng phone | Username mới ở mỗi lần đăng ký | Thử phone 8/9/15/16 chữ số, có ký tự chữ, hoặc dấu `+` không ở đầu; mỗi request có các trường khác hợp lệ | `+` tùy chọn ở đầu và 9–15 chữ số → HTTP 201; các trường hợp còn lại → HTTP 400 | Đạt |
| W1-AUTH-06 | Trùng username | Đã có tài khoản username `U`; phone lần thử là phone mới | Đăng ký lại với username `U` và phone khác | HTTP 409; thông báo tài khoản đã được sử dụng; không tạo bản ghi mới | Đạt |
| W1-AUTH-07 | Trùng phone | Đã có tài khoản phone `P`; username lần thử là username mới | Đăng ký với phone `P` và username khác | HTTP 409; thông báo tài khoản/phone đã được sử dụng; không tạo bản ghi mới | Đạt |
| W1-AUTH-08 | Đăng nhập hợp lệ và giữ session | Có tài khoản user hợp lệ, ví dụ tài khoản vừa tạo ở `W1-AUTH-01` | Đăng nhập đúng username/password; giữ cookie; gọi `GET /api/auth/me` bằng cùng cookie | Login HTTP 200, body có user; `/me` HTTP 200 và trả đúng user/role; nếu kiểm tra UI thì user được chuyển tới trang phù hợp | Đạt |
| W1-AUTH-09 | Đăng nhập sai | Có một username hợp lệ | Chạy riêng: username đúng/password sai; username không tồn tại/password bất kỳ | Mỗi lần HTTP 401, thông báo `Sai tài khoản hoặc mật khẩu`; không tạo phiên xác thực | Đạt |
| W1-AUTH-10 | Đăng xuất | Đã đăng nhập và có cookie session | Gọi `POST /api/auth/logout`, sau đó gọi `GET /api/auth/me` với cùng cookie jar | Logout HTTP 200; `/me` HTTP 401, thông báo `Phiên đăng nhập đã hết hạn` | Đạt |

### Ghi nhận khi chạy — W1-AUTH

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| W1-AUTH-02 | 24/11/2026 | Codex | Đạt: thiếu lần lượt fullname, username, password và phone đều trả HTTP 400 | API register; các payload bị từ chối trước khi ghi DB |
| W1-AUTH-03 | 24/11/2026 | Codex | Chạy một phần: fullname 1/101 ký tự và chứa `<` bị từ chối HTTP 400 | Chưa chạy biên hợp lệ 2/100 ký tự và dấu `>` riêng |
| W1-AUTH-04 | 24/11/2026 | Codex | Chạy một phần: username 2 ký tự/sai ký tự, password 7/73 ký tự đều trả HTTP 400 | Chưa chạy biên hợp lệ 3/30 ký tự và password 8/72 ký tự |
| W1-AUTH-05 | 24/11/2026 | Codex | Chạy một phần: phone 8/16 chữ số, có chữ hoặc dấu `+` ở giữa đều trả HTTP 400 | Chưa chạy phone hợp lệ 9/15 chữ số |
| W1-AUTH-06 | 24/11/2026 | Codex | Đạt: đăng ký username đã tồn tại trả HTTP 409 | API register với username `admin` và phone mới; không tạo tài khoản |
| W1-AUTH-07 | 24/11/2026 | Codex | Đạt: đăng ký phone đã tồn tại trả HTTP 409 | API register với phone `0901234567` và username mới; không tạo tài khoản |
| W1-AUTH-09 | 24/11/2026 | Codex | Chạy một phần: username `admin` với mật khẩu sai trả HTTP 401 và thông báo đúng | Chưa chạy trường hợp username không tồn tại |
| W1-AUTH-01 | 24/11/2026 | Codex | Đạt: hai tài khoản fixture đăng ký thành công HTTP 201; role user; sau kiểm tra đã xóa tài khoản | Tài khoản test tạm dùng cho các ca session/booking; endpoint xóa trả HTTP 200 và ẩn danh lịch sử |
| W1-AUTH-03 | 24/11/2026 | Codex | Đạt khi kiểm tra đủ biên: fullname 2/100 ký tự trả HTTP 201; 1/101 ký tự và chứa `<`/`>` trả HTTP 400 | Tạo và xóa riêng các tài khoản cho trường hợp hợp lệ |
| W1-AUTH-04 | 24/11/2026 | Codex | Đạt khi kiểm tra đủ biên: username 3/30 và password 8/72 ký tự trả HTTP 201; username 2/31/sai mẫu, password 7/73 trả HTTP 400 | Mỗi ca dùng dữ liệu mới; tài khoản hợp lệ đã xóa sau kiểm tra |
| W1-AUTH-05 | 24/11/2026 | Codex | Đạt khi kiểm tra đủ biên: phone 9/15 chữ số trả HTTP 201; phone 8/16 chữ số, chữ hoặc dấu `+` sai vị trí trả HTTP 400 | Account được tạo ở các biên hợp lệ đã xóa sau kiểm tra |
| W1-AUTH-08 | 24/11/2026 | Codex | Đạt: đăng nhập user trả HTTP 200; giữ cookie gọi `/api/auth/me` trả HTTP 200 đúng user | Chạy với tài khoản fixture; tài khoản đã xóa sau kiểm tra |
| W1-AUTH-09 | 24/11/2026 | Codex | Đạt: sai mật khẩu của `admin` và username không tồn tại đều trả HTTP 401 | Không tạo phiên xác thực |
| W1-AUTH-10 | 24/11/2026 | Codex | Đạt: logout HTTP 200; gọi `/api/auth/me` bằng cookie cũ trả HTTP 401 | Chạy với tài khoản fixture đã xóa sau kiểm tra |

---

## 4. Đặt sân (W1-BOOK)

**Công dụng:** kiểm tra toàn bộ luồng tạo và quản lý booking — dữ liệu hợp lệ/thiếu/sai, thời lượng ở biên
(30–720 phút), trùng lịch, ngoài giờ mở cửa, quyền hạn (admin không được đặt sân, khách chưa đăng nhập bị
chặn), và việc mỗi user chỉ xem được booking của chính mình. Phụ thuộc dữ liệu từ nhóm W1-COURT (sân) và
W1-AUTH (tài khoản đăng nhập).

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-BOOK-01 | Đặt sân hợp lệ | Đã đăng nhập user; sân tồn tại và slot trống; giờ nằm trong giờ mở cửa; biết `auto_approve` | Gửi `POST /api/bookings` với `court_id` hợp lệ, ngày D+7, giờ tương lai 60 phút, payment `BANK_TRANSFER` | HTTP 201; có `booking_id`, `court_amount`; booking được lưu. Trạng thái là `PENDING` nếu `auto_approve=false`, hoặc `CONFIRMED` nếu true; amount khớp giá sân và thời lượng | Đạt |
| W1-BOOK-02 | Đặt sân thiếu/sai trường | Đã đăng nhập user; sân và thời gian khác hợp lệ | Gửi riêng từng request thiếu/sai `court_id`, `date`, `start_time`, `end_time`, hoặc `payment_method` | HTTP 400; thông báo lỗi phù hợp; không tạo booking | Đạt |
| W1-BOOK-03 | Thời lượng không hợp lệ | Đã đăng nhập user; sân tồn tại; thời điểm trong tương lai và trong giờ mở cửa | Thử riêng: end bằng start; end trước start; thời lượng 29 phút; 721 phút | Mỗi request HTTP 400; không tạo booking | Đạt |
| W1-BOOK-04 | Thời lượng biên hợp lệ | Đã đăng nhập user; sân có slot trống; thời gian trong tương lai và giờ mở cửa | Thử đặt riêng 30 phút và 720 phút | HTTP 201 cho mỗi thời lượng; booking được lưu với amount tính đúng | Đạt |
| W1-BOOK-05 | Đặt sân trong quá khứ | Đã đăng nhập user; sân tồn tại; các trường khác hợp lệ | Chọn ngày/giờ bắt đầu đã qua theo `Asia/Ho_Chi_Minh` | HTTP 400; thông báo yêu cầu chọn giờ tương lai; không tạo booking | Đạt |
| W1-BOOK-06 | Ngoài giờ mở cửa | Đã đăng nhập user; biết giờ mở/đóng trong cấu hình | Chạy riêng: bắt đầu trước giờ mở cửa; kết thúc sau giờ đóng cửa | HTTP 400; thông báo khung giờ hoạt động; không tạo booking | Đạt |
| W1-BOOK-07 | Sân không tồn tại khi đặt | Đã đăng nhập user; ID sân không có trong DB; các trường còn lại hợp lệ | Gửi `POST /api/bookings` với ID đó | HTTP 404; thông báo sân không tồn tại; không tạo booking | Đạt |
| W1-BOOK-08 | Trùng lịch đang hiệu lực | Đã đăng nhập user; có fixture booking `PENDING` hoặc `CONFIRMED` trong tương lai | Gửi booking cùng sân/ngày với thời gian giao nhau với fixture | HTTP 409; thông báo slot đã có lịch; không tạo booking thứ hai | Đạt |
| W1-BOOK-09 | Ranh giới slot và booking đã hủy | Đã đăng nhập user; có fixture booking trong tương lai | Thử slot bắt đầu đúng lúc booking trước kết thúc; thử slot giao với booking `CANCELLED` | Cả hai request không bị lỗi trùng lịch (các điều kiện khác hợp lệ); booking mới được tạo | Đạt |
| W1-BOOK-10 | Admin không được đặt sân | Đã đăng nhập admin; payload đặt sân hợp lệ | Gửi `POST /api/bookings` với sân/slot/payment hợp lệ | HTTP 403; thông báo admin không thể đặt sân; không tạo booking | Chưa chạy |
| W1-BOOK-11 | Khách chưa đăng nhập tạo booking | Không có session đăng nhập; payload còn lại hợp lệ | Gửi `POST /api/bookings` | HTTP 401; yêu cầu đăng nhập; không tạo booking | Đạt |
| W1-BOOK-12 | Lịch sử chỉ hiện booking của user hiện tại | Có hai user A/B với số điện thoại khác nhau và booking riêng | Đăng nhập A; gọi `GET /api/bookings`, sau đó thử `GET /api/bookings?phone=<phone-B>` | Cả hai response HTTP 200 nhưng chỉ chứa booking của A; tham số phone client không cho phép đọc lịch B | Đạt |
| W1-BOOK-13 | Xem booking của user khác | Có booking thuộc user B; đăng nhập user A | Gọi `GET /api/bookings/{id-B}` | HTTP 403; không trả thông tin booking của B | Đạt |
| W1-BOOK-14 | Khách chưa đăng nhập xem danh sách | Không có session | Gọi `GET /api/bookings` | HTTP 401; body báo `Vui lòng đăng nhập`; không trả dữ liệu booking | Đạt |

### Ghi nhận khi chạy — W1-BOOK

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| W1-BOOK-11 | 24/11/2026 | Codex | Đạt: tạo booking khi chưa đăng nhập trả HTTP 401 | POST `/api/bookings` với payload hợp lệ, không có session |
| W1-BOOK-14 | 24/11/2026 | Codex | Đạt theo hành vi thực tế: GET danh sách khi chưa đăng nhập trả HTTP 401 | Interceptor yêu cầu đăng nhập trước controller; đã sửa kết quả mong đợi ở ca này |
| W1-BOOK-01 | 24/11/2026 | Codex | Đạt: đặt sân bằng user và slot trống trả HTTP 201, có mã booking và số tiền; booking được hủy sau kiểm tra | API local; fixture tài khoản và lịch đã được dọn |
| W1-BOOK-02 | 24/11/2026 | Codex | Đạt: thiếu lần lượt court/date/start/end/payment method hoặc payment method sai đều trả HTTP 400 | Payload gửi bằng user đã đăng nhập; không tạo booking từ request lỗi |
| W1-BOOK-03 | 24/11/2026 | Codex | Đạt: end bằng start, end trước start, 29 phút và 721 phút đều trả HTTP 400 | Các ca dùng ngày tương lai và giờ nằm trong khung hoạt động |
| W1-BOOK-04 | 24/11/2026 | Codex | Đạt: thời lượng 30 phút và 720 phút đều trả HTTP 201 | Booking fixture đã hủy trước khi xóa tài khoản |
| W1-BOOK-05 | 24/11/2026 | Codex | Đạt: ngày đặt trong quá khứ trả HTTP 400 | Payload còn lại hợp lệ; không tạo booking |
| W1-BOOK-06 | 24/11/2026 | Codex | Đạt: bắt đầu trước giờ mở cửa và kết thúc sau giờ đóng cửa đều trả HTTP 400 | Chạy riêng từng payload |
| W1-BOOK-07 | 24/11/2026 | Codex | Đạt: đặt với ID sân không tồn tại trả HTTP 404 | Không tạo booking |
| W1-BOOK-08 | 24/11/2026 | Codex | Đạt: slot giao với booking còn hiệu lực trả HTTP 409; không tạo lịch trùng | Fixture đặt sân tạm đã hủy sau kiểm tra |
| W1-BOOK-09 | 24/11/2026 | Codex | Đạt: slot bắt đầu đúng lúc lịch trước kết thúc và slot giao với booking đã hủy đều tạo được (HTTP 201) | Booking fixture được hủy và tài khoản test đã xóa |
| W1-BOOK-12 | 24/11/2026 | Codex | Đạt: danh sách của A có booking A; thêm `phone` của B vẫn không trả booking B | Hai tài khoản có booking riêng; đã hủy lịch và xóa cả hai tài khoản |
| W1-BOOK-13 | 24/11/2026 | Codex | Đạt: user A đọc booking B nhận HTTP 403 | Không lộ dữ liệu booking B |

---

## 5. Quản trị (W1-ADMIN)

**Công dụng:** kiểm tra quyền của vai trò `admin` — chặn user thường/khách khỏi các API quản lý sân, CRUD
sân, xác nhận/hủy booking đúng quyền hạn (chỉ admin được `CONFIRMED`, user chỉ được tự hủy đơn của mình),
và các ràng buộc chuyển trạng thái không hợp lệ (đơn đã `CANCELLED`, đơn đã bắt đầu).

| ID | Tính năng | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Trạng thái |
|---|---|---|---|---|---|
| W1-ADMIN-01 | User/khách bị chặn khỏi API quản lý sân | Chạy riêng không đăng nhập và đăng nhập user thường; ghi lại dữ liệu sân trước test | Với mỗi trạng thái đăng nhập, gọi riêng POST thêm sân, PUT sửa sân, PATCH IoT và DELETE sân | Khách chưa đăng nhập → HTTP 401; user thường → HTTP 403; dữ liệu sân và trạng thái IoT không đổi | Đạt |
| W1-ADMIN-02 | Admin quản lý sân | Đã đăng nhập admin; có sân fixture không ảnh hưởng dữ liệu demo | Tạo sân mới, sửa sân, đổi trạng thái IoT, rồi xóa sân fixture (mỗi thao tác xác minh riêng) | API trả thành công tương ứng; dữ liệu thay đổi đúng; xóa fixture không có booking thành công | Chưa chạy |
| W1-ADMIN-03 | Admin xác nhận booking | Đã đăng nhập admin; có booking fixture `PENDING` | PATCH `/api/bookings/{id}/status` với `status=CONFIRMED`; đọc lại booking | PATCH HTTP 200; booking chuyển thành `CONFIRMED` trong API/DB | Chưa chạy |
| W1-ADMIN-04 | User không tự xác nhận booking của mình | Đã đăng nhập user là chủ booking fixture `PENDING` | PATCH `/api/bookings/{id}/status` với `status=CONFIRMED`; đọc lại booking | HTTP 403; thông báo chỉ admin được xác nhận; trạng thái vẫn `PENDING` | Đạt |
| W1-ADMIN-05 | User không sửa booking người khác | Đã đăng nhập user A; booking fixture `PENDING` thuộc user B | PATCH booking B sang `CANCELLED` | HTTP 403; trạng thái booking B không đổi | Đạt |
| W1-ADMIN-06 | User hủy booking của mình | Đã đăng nhập user là chủ booking fixture trong tương lai, trạng thái `PENDING` hoặc `CONFIRMED` | PATCH trạng thái booking sang `CANCELLED`; đọc lại booking | HTTP 200; trạng thái chuyển thành `CANCELLED` | Đạt |
| W1-ADMIN-07 | Chuyển trạng thái không hợp lệ/đơn đã hủy | Đã đăng nhập admin; có booking fixture `CANCELLED` | Thử đổi đơn đã hủy sang `CONFIRMED`; thử status không hỗ trợ như `PENDING` | Đổi từ `CANCELLED` trả HTTP 409; status không hỗ trợ trả HTTP 400; trạng thái không đổi | Chưa chạy |
| W1-ADMIN-08 | User hủy booking đã bắt đầu | Đã đăng nhập user là chủ booking đã bắt đầu | PATCH trạng thái sang `CANCELLED` | HTTP 409; thông báo không thể hủy lịch đã bắt đầu; trạng thái không đổi | Chưa chạy |

### Ghi nhận khi chạy — W1-ADMIN

| Test ID | Ngày chạy | Người chạy | Kết quả thực tế | Bằng chứng / ghi chú |
|---|---|---|---|---|
| W1-ADMIN-01 | 24/11/2026 | Codex | Chạy một phần: khách chưa đăng nhập gọi POST/PUT/PATCH IoT/DELETE sân đều trả HTTP 401 | Chưa thử user thường có session; các request bị chặn trước khi cập nhật dữ liệu |
| W1-ADMIN-01 | 24/11/2026 | Codex | Đạt: guest bị chặn bằng HTTP 401; user thường bị chặn bằng HTTP 403 trên POST/PUT/PATCH IoT/DELETE; danh sách sân trước/sau giống nhau | Kiểm tra GET danh sách sân trước và sau các request; user fixture đã xóa |
| W1-ADMIN-04 | 24/11/2026 | Codex | Đạt: chủ booking tự PATCH sang `CONFIRMED` nhận HTTP 403 | Booking vẫn chưa được xác nhận; fixture đã hủy và xóa |
| W1-ADMIN-05 | 24/11/2026 | Codex | Đạt: user A PATCH booking B sang `CANCELLED` nhận HTTP 403 | Đọc booking B không được phép (HTTP 403); booking của B không đổi do request bị từ chối |
| W1-ADMIN-06 | 24/11/2026 | Codex | Đạt: chủ booking PATCH lịch của mình sang `CANCELLED` nhận HTTP 200 | Trạng thái kiểm tra là `CANCELLED`; dữ liệu fixture đã được dọn |

---

## 6. Kiểm thử tự động giao diện bằng Selenium

**Công dụng:** chạy lại các test case ở trên **qua giao diện web thật** (Chrome điều khiển bằng Selenium WebDriver)
thay vì gọi API bằng tay. Code nằm ở `src/test/java/com/aubadminton/ui/`:
- `pages/`: Page Object cho từng trang (`LoginPage`, `SignupPage`, `CourtsPage`, `CourtDetailPage`, `BookingHistoryPage`).
- `BaseSeleniumTest`: mở/đóng Chrome, bỏ qua test nếu ứng dụng chưa chạy, tạo và dọn tài khoản test `sel_...`.
- `ScreenshotExtension`: chụp màn hình cuối mỗi test vào `target/selenium-screenshots/` làm bằng chứng.

Cách chạy: khởi động ứng dụng, rồi chạy `mvn test` (thêm `"-Dselenium.headless=false"` để xem trình duyệt). Xem README.

| Test ID | Lớp test → phương thức | Kiểm tra trên giao diện |
|---|---|---|
| W1-ENV-02 | `HomePageSeleniumTest` → `homePageOpensAndShowsMainHeading`, `homePageLoadsCourtCountAndLinksToCourts` | Tiêu đề trang chủ; CSS, Bootstrap và `site-ui.js` được tải; số sân hoạt động lấy từ API; nút "Xem Danh Sách Sân" mở `courts.html` |
| W1-COURT-01 | `CourtsSeleniumTest` → `courtListMatchesApi` | Số thẻ sân và tên sân khớp `/api/courts`; mỗi sân có giá theo giờ và nút "Đặt Sân Ngay" |
| W1-COURT-02 | `CourtsSeleniumTest` → `clickingCourtOpensMatchingDetailPage` | Bấm "Đặt Sân Ngay" mở đúng trang chi tiết; tên và giá sân khớp |
| W1-AUTH-01 | `SignupSeleniumTest` → `validSignupRedirectsToLogin` | Đăng ký hợp lệ hiện "Đăng ký thành công", chuyển tới `login.html`; tài khoản mới đăng nhập được |
| W1-AUTH-02 | `SignupSeleniumTest` → `emptyFormShowsFieldErrors`; `LoginSeleniumTest` → `emptyLoginShowsFieldErrors` | Bỏ trống form đăng ký/đăng nhập hiện lỗi dưới từng ô và không rời trang |
| W1-AUTH-04 | `SignupSeleniumTest` → `shortPasswordAndMismatchAreRejected` | Mật khẩu 7 ký tự báo "ít nhất 8 ký tự"; xác nhận mật khẩu không khớp bị báo lỗi |
| W1-AUTH-05 | `SignupSeleniumTest` → `invalidVietnamesePhoneIsRejected` | SĐT Việt Nam sai định dạng bị báo "không hợp lệ" |
| W1-AUTH-06 | `SignupSeleniumTest` → `duplicateUsernameShowsConflictMessage` | Đăng ký trùng username hiện "đã được sử dụng" |
| W1-AUTH-08 | `LoginSeleniumTest` → `validLoginKeepsSession` | Đăng nhập đúng chuyển về `index.html`; `/api/auth/me` trả đúng user; avatar hiện chữ cái đầu tên |
| W1-AUTH-09 | `LoginSeleniumTest` → `wrongPasswordShowsError`, `unknownUsernameShowsError` | Sai mật khẩu / username không tồn tại hiện "Sai tài khoản hoặc mật khẩu"; không tạo phiên |
| W1-AUTH-10 | `LoginSeleniumTest` → `logoutFromAccountMenuEndsSession` | Bấm Đăng xuất trong menu tài khoản; sau đó `/api/auth/me` báo chưa đăng nhập |
| W1-BOOK-01 | `BookingSeleniumTest` → `userBooksCourtAndSeesItInHistory` | User chọn ngày, khung 19:00–20:30, Ví MoMo; tổng tiền = giá × 1,5 giờ; nhận mã `#BK-…`; lịch xuất hiện trong Lịch Sử |
| W1-BOOK-08 | `BookingSeleniumTest` → `bookingSameSlotTwiceShowsConflict` | Đặt lại đúng khung giờ đã đặt hiện cảnh báo "đã có lịch"; không tạo booking thứ hai |
| W1-BOOK-11 | `BookingSeleniumTest` → `guestCannotSubmitBooking` | Khách chưa đăng nhập bấm Xác Nhận Đặt Sân bị yêu cầu đăng nhập và chuyển tới `login.html?next=...` |
| W1-BOOK-12 | `BookingSeleniumTest` → `historyShowsOnlyCurrentUsersBookings` | User B không thấy lịch của user A trong trang Lịch Sử |
| W1-BOOK-14 | `BookingSeleniumTest` → `guestHistoryRedirectsToLogin` | Khách mở Lịch Đặt Sân bị yêu cầu đăng nhập; `/api/bookings` trả 401 |
| W1-ADMIN-01 | `AdminAccessSeleniumTest` → `guestIsRedirectedFromAdminPages`, `regularUserIsRedirectedFromAdminPages` | Khách và user thường mở trang `admin/*.html` đều bị chuyển tới đăng nhập |
| W1-ADMIN-06 | `BookingSeleniumTest` → `userCancelsOwnBookingFromHistory` | User bấm hủy lịch của mình, xác nhận, thấy "Đã hủy lịch thành công" và trạng thái ĐÃ HỦY |

Chưa tự động hóa bằng Selenium (cần tài khoản admin hoặc dữ liệu đặc biệt): W1-ENV-01/03/04, W1-AUTH-03/07,
W1-BOOK-02 đến 07, W1-BOOK-09/10/13, W1-ADMIN-02/03/04/05/07/08. Các ca này vẫn kiểm tra theo API như các bảng ở trên.

### Ghi nhận khi chạy — Selenium

| Ngày chạy | Người chạy | Môi trường | Kết quả | Bằng chứng / ghi chú |
|---|---|---|---|---|
| 02/12/2026 | Claude (Selenium tự động) | Chrome headless, Selenium 4.20, ứng dụng local `127.0.0.1:8080`, DB `AuDB` | Đạt: 26/26 test, 0 lỗi | `mvn test`; báo cáo ở `target/surefire-reports/`, ảnh ở `target/selenium-screenshots/`; tài khoản `sel_...` đã được hủy lịch và xóa sau khi chạy |
