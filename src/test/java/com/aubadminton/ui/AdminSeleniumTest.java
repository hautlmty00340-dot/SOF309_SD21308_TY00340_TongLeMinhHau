package com.aubadminton.ui;

import com.aubadminton.ui.pages.AdminBookingsPage;
import com.aubadminton.ui.pages.AdminCourtsPage;
import com.aubadminton.ui.pages.BookingHistoryPage;
import com.aubadminton.ui.pages.LoginPage;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Các ca cần tài khoản admin. Chạy bằng:
 * {@code mvn test "-Dtest=AdminSeleniumTest" "-Dau.adminPassword=<mật khẩu admin>"}.
 * Không truyền mật khẩu thì cả lớp được bỏ qua.
 */
@DisplayName("W1-ADMIN — Thao tác của admin")
class AdminSeleniumTest extends BaseSeleniumTest {

    @BeforeAll
    static void needAdmin() {
        requireAdminCredentials(); // bỏ qua cả lớp ngay, không mở Chrome
    }

    private void loginAsAdmin() {
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(ADMIN_USER, ADMIN_PASSWORD);
        assertTrue(urlContains("/admin/dashboard.html"), "Admin phải được chuyển vào trang quản trị");
    }

    private void loginAs(String username) {
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);
    }

    @Test
    @DisplayName("W1-BOOK-10: Admin mở trang chi tiết sân bị cảnh báo và chuyển về trang quản trị")
    void adminCannotBook() {
        loginAsAdmin();
        long courtId = firstCourt().id();
        open("/court-detail.html?id=" + courtId);

        assertTrue(waitForAlertText().contains("tài khoản Admin"), "Phải cảnh báo dùng tài khoản khách hàng để đặt sân");
        wait.until(d -> d.getCurrentUrl().contains("/admin/dashboard.html"));
    }

    @Test
    @DisplayName("W1-ADMIN-02: Admin thêm, sửa (giá, đèn IoT) và xóa sân")
    void adminManagesCourt() {
        loginAsAdmin();
        String name = "Sân Selenium " + uniqueSuffix();
        AdminCourtsPage page = new AdminCourtsPage(driver, BASE_URL).open();
        try {
            page.clickAdd();
            page.fillForm(name, "Standard", 120_000, "0");
            page.save();
            page.waitForNotice("Đã thêm sân mới");
            wait.until(d -> page.rowOf(name) != null);
            assertTrue(page.rowOf(name).getText().contains("120.000đ/giờ"));

            page.clickEdit(name);
            page.fillForm(name, "Standard", 130_000, "1");
            page.save();
            page.waitForNotice("Đã cập nhật sân");
            wait.until(d -> page.rowOf(name).getText().contains("130.000đ/giờ"));
            page.clickEdit(name);
            assertEquals("1", page.iotValueInForm(), "Chế độ đèn phải được lưu là Bật thủ công");
            page.closeDialog();

            page.clickDelete(name);
            assertTrue(waitForAlertText().contains("Xóa sân"), "Phải hỏi xác nhận trước khi xóa");
            page.waitForNotice("Đã xóa sân");
            wait.until(d -> page.rowOf(name) == null);
        } finally {
            removeCourtIfLeft(name);
        }
    }

    /** Dọn sân test nếu test dừng giữa chừng (không phải bước cần kiểm tra). */
    private void removeCourtIfLeft(String name) {
        try {
            for (JsonNode court : api("GET", "/api/courts", null).json().path("data")) {
                if (name.equals(court.path("name").asText())) {
                    api("DELETE", "/api/courts/" + court.path("court_id").asLong(), null);
                }
            }
        } catch (Exception e) {
            System.err.println("[Selenium] Không dọn được sân test " + name + ": " + e.getMessage());
        }
    }

    @Test
    @DisplayName("W1-ADMIN-03: Admin duyệt lịch chờ duyệt, khách thấy XÁC NHẬN trong Lịch Đặt Sân")
    void adminApprovesPendingBooking() {
        String customer = loginAsNewUser("Approve Tester");
        String code = book(firstCourt().id(), futureDate(), "15:30");

        loginAsAdmin();
        AdminBookingsPage bookings = new AdminBookingsPage(driver, BASE_URL).open();
        assertNotNull(bookings.rowOf(code), "Admin phải thấy lịch " + code);
        Assumptions.assumeTrue("Chờ Duyệt".equals(bookings.statusOf(code)),
                "Bỏ qua: hệ thống đang bật tự động duyệt nên lịch mới không ở trạng thái Chờ Duyệt");

        bookings.clickApprove(code);
        // Bảng được vẽ lại sau khi duyệt nên hàng cũ có thể bị "stale" — bỏ qua và thử lại.
        wait.ignoring(StaleElementReferenceException.class).until(d -> "Xác Nhận".equals(bookings.statusOf(code)));
        assertFalse(bookings.hasButton(code, "btn-confirm"), "Lịch đã duyệt không còn nút Duyệt");

        loginAs(customer);
        WebElement card = new BookingHistoryPage(driver, BASE_URL).open().cardWithCode(code);
        assertTrue(card.getText().contains("XÁC NHẬN"), "Khách phải thấy lịch đã được xác nhận");
    }

    @Test
    @DisplayName("W1-ADMIN-07: Lịch khách đã hủy không có nút Duyệt/Hủy trong trang quản trị")
    void cancelledBookingCannotBeApproved() {
        loginAsNewUser("Cancelled Tester");
        String code = book(firstCourt().id(), futureDate(), "07:30");
        BookingHistoryPage history = new BookingHistoryPage(driver, BASE_URL).open();
        history.clickCancel(history.cardWithCode(code));
        waitForAlertText(); // xác nhận hủy
        waitForAlertText(); // "Đã hủy lịch thành công"

        loginAsAdmin();
        AdminBookingsPage bookings = new AdminBookingsPage(driver, BASE_URL).open();
        assertEquals("Đã Hủy", bookings.statusOf(code));
        assertFalse(bookings.hasButton(code, "btn-confirm"), "Lịch đã hủy không được có nút Duyệt");
        assertFalse(bookings.hasButton(code, "btn-cancel"), "Lịch đã hủy không còn nút Hủy");
    }
}
