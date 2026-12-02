package com.aubadminton.ui;

import com.aubadminton.ui.pages.LoginPage;
import com.aubadminton.ui.pages.Ui;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-AUTH — Đăng nhập / đăng xuất qua giao diện")
class LoginSeleniumTest extends BaseSeleniumTest {
    private static final By AVATAR = By.cssSelector(".au-navbar .au-avatar");
    private static final By ACCOUNT_MENU = By.cssSelector(".account-popover");

    /** Mở menu tài khoản (bấm avatar) sau khi site-ui.js đã gắn menu. */
    private void openAccountMenu() {
        wait.until(d -> d.findElement(AVATAR).getAttribute("aria-haspopup") != null);
        Ui.click(driver, driver.findElement(AVATAR));
        wait.until(d -> d.findElement(ACCOUNT_MENU).isDisplayed());
    }

    /** Trên trang chủ, khách chưa đăng nhập có avatar 👤 và menu chào mừng. */
    private void assertGuestOnHomePage() {
        open("/index.html");
        openAccountMenu();
        assertTrue(driver.findElement(ACCOUNT_MENU).getText().contains("Chào mừng bạn"),
                "Khách chưa đăng nhập phải thấy menu 'Chào mừng bạn'");
    }

    @Test
    @DisplayName("W1-AUTH-08: Đăng nhập đúng chuyển về trang chủ, hiện avatar và tên đăng nhập trong menu")
    void validLoginShowsAccount() {
        String username = createUserFixture("Login Tester");

        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);

        assertTrue(urlContains("index.html"), "Khách hàng phải được chuyển về trang chủ");
        wait.until(d -> d.findElement(AVATAR).getText().equals("L"));
        openAccountMenu();
        String menu = driver.findElement(ACCOUNT_MENU).getText();
        assertTrue(menu.contains("Login Tester") && menu.contains(username), "Menu phải hiện họ tên và tên đăng nhập");
        assertTrue(menu.contains("Đăng xuất"), "Menu phải có nút Đăng xuất");
    }

    @Test
    @DisplayName("W1-AUTH-09: Sai mật khẩu báo 'Sai tài khoản hoặc mật khẩu' và không đăng nhập")
    void wrongPasswordShowsError() {
        String username = createUserFixture("Login Tester");

        LoginPage page = new LoginPage(driver, BASE_URL).open();
        page.login(username, "MatKhauSai999");

        assertTrue(page.waitForGlobalError().contains("Sai tài khoản hoặc mật khẩu"));
        assertTrue(urlContains("login.html"));
        assertGuestOnHomePage();
    }

    @Test
    @DisplayName("W1-AUTH-09: Username không tồn tại báo 'Sai tài khoản hoặc mật khẩu'")
    void unknownUsernameShowsError() {
        LoginPage page = new LoginPage(driver, BASE_URL).open();
        page.login("khongtontai_" + uniqueSuffix(), TEST_PASSWORD);

        assertTrue(page.waitForGlobalError().contains("Sai tài khoản hoặc mật khẩu"));
        assertTrue(urlContains("login.html"));
    }

    @Test
    @DisplayName("W1-AUTH-02: Bỏ trống username và mật khẩu hiện lỗi ở cả hai ô")
    void emptyLoginShowsFieldErrors() {
        LoginPage page = new LoginPage(driver, BASE_URL).open();
        page.login("", "");

        assertTrue(page.usernameErrorShown(), "Phải báo thiếu tên đăng nhập");
        assertTrue(page.passwordErrorShown(), "Phải báo thiếu mật khẩu");
        assertTrue(urlContains("login.html"));
    }

    @Test
    @DisplayName("W1-AUTH-10: Đăng xuất từ menu tài khoản đưa về trạng thái khách")
    void logoutFromAccountMenuEndsSession() {
        String username = createUserFixture("Logout Tester");
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);

        openAccountMenu();
        Ui.click(driver, driver.findElement(By.cssSelector(".account-popover .account-danger")));
        wait.until(d -> d.getCurrentUrl().endsWith("/index.html"));

        assertGuestOnHomePage();
        open("/booking-history.html");
        assertTrue(waitForAlertText().contains("Vui lòng đăng nhập"), "Sau đăng xuất phải bị yêu cầu đăng nhập lại");
    }
}
