package com.aubadminton.ui;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.ThreadLocalRandom;

import com.aubadminton.ui.pages.BookingHistoryPage;
import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-BOOK — Đặt sân qua giao diện")
class BookingSeleniumTest extends BaseSeleniumTest {
    private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    /** Ngày xa trong tương lai, chọn ngẫu nhiên để không trùng lịch của lần chạy khác. */
    private static LocalDate futureDate() {
        return LocalDate.now(VN).plusDays(ThreadLocalRandom.current().nextInt(120, 400));
    }

    /** Đọc sân đầu tiên trên trang Danh Sách Sân. */
    private CourtsPage.CourtInfo firstCourt() {
        return new CourtsPage(driver, BASE_URL).open().courtAt(0);
    }

    private void loginAsNewUser(String fullname) {
        String username = createUserFixture(fullname);
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);
    }

    /** Đặt sân trên trang chi tiết và trả về mã #BK-… hiện trong hộp thoại thành công. */
    private String book(long courtId, LocalDate date, String slot) {
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(courtId).waitForCustomer();
        detail.setDate(date).chooseSlot(slot).submit();
        return detail.waitForSuccessCode();
    }

    @Test
    @DisplayName("W1-BOOK-01: User đặt sân hợp lệ, thấy mã đặt sân và lịch xuất hiện trong Lịch Sử")
    void userBooksCourtAndSeesItInHistory() {
        loginAsNewUser("Booking Tester");
        CourtsPage.CourtInfo court = firstCourt();

        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(court.id()).waitForCustomer();
        assertEquals("Booking Tester", detail.customerName(), "Ô Người Đặt phải lấy tên từ tài khoản đăng nhập");
        assertTrue(detail.customerPhone().matches("0\\d{9}"), "Ô SĐT phải lấy số điện thoại của tài khoản");

        detail.setDate(futureDate()).chooseSlot("19:00").choosePayment("Ví MoMo");
        assertEquals("19:00", detail.startTime());
        assertEquals("20:30", detail.endTime());
        assertEquals("MOMO", detail.paymentMethod());
        assertEquals(String.valueOf(court.pricePerHour() * 3 / 2), detail.totalAmount().replaceAll("\\D", ""),
                "Tổng hóa đơn = giá/giờ × 1,5 giờ");

        detail.submit();
        String code = detail.waitForSuccessCode();
        assertTrue(code.matches("#BK-\\d{5,}"), "Mã đặt sân không đúng định dạng: " + code);

        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        WebElement card = history.cardWithCode(code);
        assertNotNull(card, "Lịch sử phải có lịch " + code);
        assertTrue(card.getText().contains(court.name()));
        assertTrue(card.getText().contains("19:00 – 20:30"));
        assertEquals("1", history.stat("statTotal"), "User mới chỉ có đúng 1 lịch đặt");
    }

    @Test
    @DisplayName("W1-BOOK-08: Đặt lại đúng khung giờ đã có lịch bị báo trùng lịch")
    void bookingSameSlotTwiceShowsConflict() {
        loginAsNewUser("Conflict Tester");
        long courtId = firstCourt().id();
        LocalDate date = futureDate();
        book(courtId, date, "17:30");

        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(courtId).waitForCustomer();
        detail.setDate(date).chooseSlot("17:30").submit();

        String alert = waitForAlertText();
        assertTrue(alert.contains("đã có lịch"), "Phải báo trùng lịch, thực tế: " + alert);
        assertEquals("1", new BookingHistoryPage(driver, BASE_URL).open().stat("statTotal"),
                "Không được tạo lịch thứ hai");
    }

    @Test
    @DisplayName("W1-ADMIN-04, W1-ADMIN-06: Lịch chỉ có nút Hủy; user tự hủy lịch của mình trong trang Lịch Sử")
    void userCancelsOwnBookingFromHistory() {
        loginAsNewUser("Cancel Tester");
        String code = book(firstCourt().id(), futureDate(), "09:00");

        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        WebElement card = history.cardWithCode(code);
        assertEquals(1, card.findElements(By.cssSelector("button")).size(),
                "Khách chỉ có nút Hủy, không có nút xác nhận lịch");

        history.clickCancel(card);
        assertTrue(waitForAlertText().contains("hủy lịch"), "Phải hỏi xác nhận hủy");   // confirm()
        assertTrue(waitForAlertText().contains("Đã hủy lịch thành công"));             // alert()

        // Danh sách được vẽ lại sau khi hủy nên phần tử cũ có thể bị "stale" — bỏ qua và thử lại.
        wait.ignoring(StaleElementReferenceException.class).until(d -> {
            WebElement updated = history.cardWithCode(code);
            return updated != null && updated.getText().contains("ĐÃ HỦY");
        });
        assertEquals("1", history.stat("statCancelled"));
    }

    @Test
    @DisplayName("W1-BOOK-11: Khách chưa đăng nhập bấm Xác Nhận Đặt Sân bị chuyển tới trang đăng nhập")
    void guestCannotSubmitBooking() {
        long courtId = firstCourt().id();
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(courtId);
        detail.setDate(futureDate()).chooseSlot("19:00").submit();

        assertTrue(waitForAlertText().contains("đăng nhập lại"), "Phải yêu cầu đăng nhập");
        wait.until(d -> d.getCurrentUrl().contains("login.html?next="));
        assertTrue(urlContains("court-detail.html"), "Sau khi đăng nhập phải quay lại trang chi tiết sân");
    }

    @Test
    @DisplayName("W1-BOOK-14: Khách chưa đăng nhập mở Lịch Đặt Sân bị yêu cầu đăng nhập")
    void guestHistoryRedirectsToLogin() {
        open("/booking-history.html");

        assertTrue(waitForAlertText().contains("Vui lòng đăng nhập"));
        wait.until(d -> d.getCurrentUrl().contains("login.html?next=%2Fbooking-history.html"));
    }

    @Test
    @DisplayName("W1-BOOK-12: Lịch Sử chỉ hiện lịch của user đang đăng nhập")
    void historyShowsOnlyCurrentUsersBookings() {
        loginAsNewUser("User A");
        String codeOfA = book(firstCourt().id(), futureDate(), "06:00");

        loginAsNewUser("User B");
        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();

        assertEquals("0", history.stat("statTotal"), "User B mới không có lịch nào");
        assertNull(history.cardWithCode(codeOfA), "User B không được thấy lịch của user A");
    }
}
