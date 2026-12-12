package com.aubadminton.ui.tests;

import com.aubadminton.ui.BaseUiTest;
import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.LoginPage;
import com.aubadminton.ui.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Luong dat san day du: dang ky -> dang nhap -> dat san -> xac nhan modal thanh cong.
 * Ba buoc rang buoc nhau bang dependsOnMethods vi chung dung chung mot session
 * dang nhap tren cung mot ChromeDriver (BaseUiTest mo driver theo tung class).
 *
 * Han che da biet: ngay/khung gio dat san (06:00-07:30, +20 ngay) khong hoan toan
 * chac chan tranh duoc trung lich neu chay nhieu lan lien tiep tren cung mot CSDL
 * demo chua duoc don dep giua cac lan chay; xem ghi chu trong docs/ai-logs/03_selenium_pom_ai.md.
 */
public class CrudTest extends BaseUiTest {

    private String bookingUsername;
    private final String bookingPassword = "UiBooking@2026";

    @Test(groups = "regression", description = "Dang ky tai khoan khach hang moi de dung cho luong dat san")
    public void testRegisterAccountForBooking() {
        long suffix = System.currentTimeMillis() % 1_000_000L + 1;
        bookingUsername = "ui_booking_" + suffix;
        String phoneDigits = "5" + String.format("%08d", suffix % 100_000_000L);

        new RegisterPage(driver)
                .open(BASE_URL)
                .register("UI Booking User", bookingUsername, phoneDigits, bookingPassword)
                .waitForRedirectToLogin();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("login.html"),
                "Dang ky thanh cong phai chuyen ve login.html");
    }

    @Test(groups = "regression", dependsOnMethods = "testRegisterAccountForBooking",
            description = "Dang nhap bang tai khoan vua tao")
    public void testLoginWithBookingAccount() {
        LoginPage loginPage = new LoginPage(driver).open(BASE_URL);
        loginPage.login(bookingUsername, bookingPassword);

        Assert.assertTrue(driver.getCurrentUrl().endsWith("index.html"),
                "Dang nhap phai chuyen ve index.html; loi UI: " + loginPage.globalErrorText());
    }

    @Test(groups = {"smoke", "regression"}, dependsOnMethods = "testLoginWithBookingAccount",
            description = "Dat san thanh cong va hien modal xac nhan")
    public void testCreateBookingSuccess() {
        new CourtsPage(driver).open(BASE_URL).openFirstCourtDetail();

        CourtDetailPage detail = new CourtDetailPage(driver).waitUntilLoaded();
        // Ngay dat san phu thuoc thoi diem chay (thay vi co dinh +20 ngay) de tranh trung lich
        // voi booking cua lan chay truoc tren cung CSDL demo chua don dep (xem ghi chu lop nay).
        long daysFromNow = 20 + (System.currentTimeMillis() / 1000) % 300;
        detail.bookDaysFromNow((int) daysFromNow);

        Assert.assertTrue(detail.isBookingSuccessShown(),
                "Phai hien modal 'Dat San Thanh Cong' sau khi gui booking hop le");
    }
}
