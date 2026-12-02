package com.aubadminton.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.aubadminton.ui.pages.BookingHistoryPage;
import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.LoginPage;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-BOOK — Đặt sân qua giao diện")
class BookingSeleniumTest extends BaseSeleniumTest {
    private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    /** Ngày xa trong tương lai, chọn ngẫu nhiên để không trùng lịch của lần chạy khác. */
    private static LocalDate futureDate() {
        return LocalDate.now(VN).plusDays(ThreadLocalRandom.current().nextInt(120, 400));
    }

    private JsonNode firstCourt() {
        return api("GET", "/api/courts", null).json().path("data").get(0);
    }

    private void loginAsNewUser(String fullname) {
        String username = createUserFixture(fullname);
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);
    }

    private static String digits(String text) {
        return text.replaceAll("\\D", "");
    }

    @Test
    @DisplayName("W1-BOOK-01: User đặt sân hợp lệ, thấy mã đặt sân và lịch xuất hiện trong Lịch Sử")
    void userBooksCourtAndSeesItInHistory() {
        JsonNode court = firstCourt();
        loginAsNewUser("Booking Tester");

        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(court.path("court_id").asLong())
                .waitForCustomer();
        assertEquals("Booking Tester", detail.customerName(), "Ô Người Đặt phải lấy tên từ phiên đăng nhập");
        assertTrue(detail.customerPhone().matches("0\\d{9}"), "Ô SĐT phải lấy số điện thoại của tài khoản");

        detail.setDate(futureDate()).chooseSlot("19:00").choosePayment("Ví MoMo");
        assertEquals("19:00", detail.startTime());
        assertEquals("20:30", detail.endTime());
        assertEquals("MOMO", detail.paymentMethod());
        BigDecimal expectedTotal = new BigDecimal(court.path("price_per_hour").asText()).multiply(new BigDecimal("1.5"));
        assertEquals(digits(expectedTotal.stripTrailingZeros().toPlainString()), digits(detail.totalAmount()),
                "Tổng hóa đơn = giá/giờ × 1,5 giờ");

        detail.submit();
        String code = detail.waitForSuccessCode();
        assertTrue(code.matches("#BK-\\d{5,}"), "Mã đặt sân không đúng định dạng: " + code);

        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        WebElement card = history.cardWithCode(code);
        assertNotNull(card, "Lịch sử phải có lịch " + code);
        assertTrue(card.getText().contains(court.path("name").asText()));
        assertTrue(card.getText().contains("19:00 – 20:30"));
        assertEquals("1", history.stat("statTotal"), "User mới chỉ có đúng 1 lịch đặt");
    }

    @Test
    @DisplayName("W1-BOOK-08: Đặt lại đúng khung giờ đã có lịch bị báo trùng lịch")
    void bookingSameSlotTwiceShowsConflict() {
        JsonNode court = firstCourt();
        LocalDate date = futureDate();
        loginAsNewUser("Conflict Tester");

        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(court.path("court_id").asLong())
                .waitForCustomer();
        detail.setDate(date).chooseSlot("17:30").submit();
        detail.waitForSuccessCode();

        detail.open(court.path("court_id").asLong()).waitForCustomer();
        detail.setDate(date).chooseSlot("17:30").submit();

        String alert = waitForAlertText();
        assertTrue(alert.contains("đã có lịch"), "Phải báo trùng lịch, thực tế: " + alert);
        assertEquals(1, api("GET", "/api/bookings", null).json().path("data").size(),
                "Không được tạo booking thứ hai");
    }

    @Test
    @DisplayName("W1-ADMIN-06: User tự hủy lịch của mình trong trang Lịch Sử")
    void userCancelsOwnBookingFromHistory() {
        JsonNode court = firstCourt();
        loginAsNewUser("Cancel Tester");
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(court.path("court_id").asLong())
                .waitForCustomer();
        detail.setDate(futureDate()).chooseSlot("09:00").submit();
        String code = detail.waitForSuccessCode();

        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        history.clickCancel(history.cardWithCode(code));
        assertTrue(waitForAlertText().contains("hủy lịch"), "Phải hỏi xác nhận hủy");   // confirm()
        assertTrue(waitForAlertText().contains("Đã hủy lịch thành công"));             // alert()

        // Danh sách được vẽ lại sau khi hủy nên phần tử cũ có thể bị "stale" — bỏ qua và thử lại.
        wait.ignoring(StaleElementReferenceException.class).until(d -> {
            WebElement card = history.cardWithCode(code);
            return card != null && card.getText().contains("ĐÃ HỦY");
        });
        assertEquals("1", history.stat("statCancelled"));
    }

    @Test
    @DisplayName("W1-BOOK-11: Khách chưa đăng nhập bấm Xác Nhận Đặt Sân bị chuyển tới trang đăng nhập")
    void guestCannotSubmitBooking() {
        long courtId = firstCourt().path("court_id").asLong();
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(courtId);
        detail.setDate(futureDate()).chooseSlot("19:00").submit();

        assertTrue(waitForAlertText().contains("đăng nhập lại"), "Phải yêu cầu đăng nhập");
        wait.until(d -> d.getCurrentUrl().contains("login.html?next="));
        assertTrue(urlContains("court-detail.html"), "Tham số next phải trỏ về trang chi tiết sân");
    }

    @Test
    @DisplayName("W1-BOOK-14: Khách chưa đăng nhập mở Lịch Đặt Sân bị yêu cầu đăng nhập")
    void guestHistoryRedirectsToLogin() {
        open("/booking-history.html");

        assertTrue(waitForAlertText().contains("Vui lòng đăng nhập"));
        wait.until(d -> d.getCurrentUrl().contains("login.html?next=%2Fbooking-history.html"));
        assertEquals(401, api("GET", "/api/bookings", null).status());
    }

    @Test
    @DisplayName("W1-BOOK-12: Sau khi đăng nhập lại, Lịch Sử chỉ hiện lịch của user hiện tại")
    void historyShowsOnlyCurrentUsersBookings() {
        JsonNode court = firstCourt();
        loginAsNewUser("User A");
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(court.path("court_id").asLong())
                .waitForCustomer();
        detail.setDate(futureDate()).chooseSlot("06:00").submit();
        String codeOfA = detail.waitForSuccessCode();

        api("POST", "/api/auth/logout", Map.of());
        loginAsNewUser("User B");
        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();

        assertEquals("0", history.stat("statTotal"), "User B mới không có lịch nào");
        assertTrue(history.cardWithCode(codeOfA) == null, "User B không được thấy lịch của user A");
    }
}
