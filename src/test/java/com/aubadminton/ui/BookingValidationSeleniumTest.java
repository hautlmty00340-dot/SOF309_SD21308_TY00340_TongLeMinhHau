package com.aubadminton.ui;

import java.time.LocalDate;

import com.aubadminton.ui.pages.BookingHistoryPage;
import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-BOOK — Kiểm tra dữ liệu khi đặt sân")
class BookingValidationSeleniumTest extends BaseSeleniumTest {

    /** Đăng nhập user mới và mở trang chi tiết của sân đầu tiên, sẵn sàng đặt. */
    private CourtDetailPage openFirstCourtAsNewUser(String fullname) {
        loginAsNewUser(fullname);
        long courtId = firstCourt().id();
        return new CourtDetailPage(driver, BASE_URL).open(courtId).waitForCustomer();
    }

    private void assertNoBookings() {
        assertEquals("0", new BookingHistoryPage(driver, BASE_URL).open().stat("statTotal"),
                "Không được tạo lịch đặt nào");
    }

    @Test
    @DisplayName("W1-BOOK-02: Không chọn giờ chơi bị trình duyệt chặn (ô bắt buộc), không tạo lịch")
    void missingTimeIsRejected() {
        CourtDetailPage detail = openFirstCourtAsNewUser("Missing Time");
        detail.setDate(futureDate()).submit();

        // Ô giờ có thuộc tính required nên trình duyệt chặn gửi form và hiện nhắc nhở ngay tại ô đó.
        assertFalse(detail.startTimeValidationMessage().isBlank(), "Trình duyệt phải báo ô Giờ Bắt Đầu bắt buộc");
        assertTrue(urlContains("court-detail.html"), "Vẫn ở trang chi tiết sân");
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-03: Giờ kết thúc trước giờ bắt đầu bị cảnh báo, không tạo lịch")
    void endBeforeStartIsRejected() {
        CourtDetailPage detail = openFirstCourtAsNewUser("End Before Start");
        detail.setDate(futureDate()).setTimes("20:00", "19:00");
        assertTrue(waitForAlertText().contains("Giờ kết thúc phải lớn hơn giờ bắt đầu"),
                "Phải cảnh báo ngay khi chọn giờ kết thúc trước giờ bắt đầu");

        detail.submit();
        assertTrue(waitForAlertText().contains("Ngày hoặc khung giờ không hợp lệ"));
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-03: Thời lượng 29 phút bị cảnh báo phải từ 30 phút, không tạo lịch")
    void durationOf29MinutesIsRejected() {
        CourtDetailPage detail = openFirstCourtAsNewUser("Short Duration");
        detail.setDate(futureDate()).setTimes("19:00", "19:29").submit();

        String alert = waitForAlertText();
        assertTrue(alert.contains("30 phút"), "Phải báo thời lượng tối thiểu 30 phút, thực tế: " + alert);
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-04: Đặt được thời lượng biên 30 phút và 12 giờ, tổng tiền đúng")
    void boundaryDurationsCanBeBooked() {
        loginAsNewUser("Boundary Tester");
        CourtsPage.CourtInfo court = firstCourt();
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL);

        detail.open(court.id()).waitForCustomer().setDate(futureDate()).setTimes("19:00", "19:30");
        assertEquals(String.valueOf(court.pricePerHour() / 2), detail.totalAmount().replaceAll("\\D", ""),
                "30 phút = nửa giá/giờ");
        detail.submit();
        detail.waitForSuccessCode();

        detail.open(court.id()).waitForCustomer().setDate(futureDate().plusDays(1)).setTimes("08:00", "20:00");
        assertEquals(String.valueOf(court.pricePerHour() * 12), detail.totalAmount().replaceAll("\\D", ""),
                "12 giờ = 12 × giá/giờ");
        detail.submit();
        detail.waitForSuccessCode();

        assertEquals("2", new BookingHistoryPage(driver, BASE_URL).open().stat("statTotal"));
    }

    @Test
    @DisplayName("W1-BOOK-05: Chọn ngày đã qua bị cảnh báo phải chọn giờ trong tương lai")
    void pastDateIsRejected() {
        CourtDetailPage detail = openFirstCourtAsNewUser("Past Date");
        detail.setDate(LocalDate.now(VN).minusDays(1)).chooseSlot("19:00").submit();

        String alert = waitForAlertText();
        assertTrue(alert.contains("tương lai"), "Phải yêu cầu chọn giờ trong tương lai, thực tế: " + alert);
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-06: Giờ ngoài khung mở cửa bị cảnh báo giờ hoạt động")
    void outsideOpeningHoursIsRejected() {
        CourtDetailPage detail = openFirstCourtAsNewUser("Opening Hours");
        detail.setDate(futureDate()).setTimes("05:00", "06:00").submit();
        assertTrue(waitForAlertText().contains("Sân hoạt động từ"), "Bắt đầu trước giờ mở cửa phải bị chặn");

        detail.setTimes("22:30", "23:30").submit();
        assertTrue(waitForAlertText().contains("Sân hoạt động từ"), "Kết thúc sau giờ đóng cửa phải bị chặn");
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-07: Đặt sân không tồn tại bị cảnh báo 'Sân không tồn tại'")
    void unknownCourtIsRejected() {
        loginAsNewUser("Unknown Court");
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).openWithoutWaiting(999_999).waitForCustomer();
        detail.setDate(futureDate()).chooseSlot("19:00").submit();

        assertTrue(waitForAlertText().contains("Sân không tồn tại"));
        assertNoBookings();
    }

    @Test
    @DisplayName("W1-BOOK-09: Đặt được khung giờ nối tiếp ngay sau lịch trước")
    void adjacentSlotCanBeBooked() {
        loginAsNewUser("Adjacent Slot");
        long courtId = firstCourt().id();
        LocalDate date = futureDate();

        String first = book(courtId, date, "17:30");  // 17:30–19:00
        String second = book(courtId, date, "19:00"); // 19:00–20:30
        assertNotEquals(first, second);
        assertEquals("2", new BookingHistoryPage(driver, BASE_URL).open().stat("statTotal"));
    }

    @Test
    @DisplayName("W1-BOOK-09: Khung giờ của lịch đã hủy đặt lại được")
    void cancelledSlotCanBeBookedAgain() {
        loginAsNewUser("Rebook Cancelled");
        long courtId = firstCourt().id();
        LocalDate date = futureDate();
        String cancelled = book(courtId, date, "09:00");

        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        history.clickCancel(history.cardWithCode(cancelled));
        waitForAlertText(); // xác nhận hủy
        waitForAlertText(); // "Đã hủy lịch thành công"
        wait.ignoring(StaleElementReferenceException.class).until(d -> {
            WebElement card = history.cardWithCode(cancelled);
            return card != null && card.getText().contains("ĐÃ HỦY");
        });

        String rebooked = book(courtId, date, "09:00");
        assertNotEquals(cancelled, rebooked, "Phải tạo được lịch mới cho khung giờ đã hủy");
    }
}
