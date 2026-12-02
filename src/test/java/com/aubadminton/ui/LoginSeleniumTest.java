package com.aubadminton.ui;

import java.util.Map;

import com.aubadminton.ui.pages.LoginPage;
import com.aubadminton.ui.pages.Ui;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-AUTH — Đăng nhập / đăng xuất qua giao diện")
class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("W1-AUTH-08: Đăng nhập đúng chuyển về trang chủ và giữ phiên đăng nhập")
    void validLoginKeepsSession() {
        String username = createUserFixture("Login Tester");
        api("POST", "/api/auth/logout", Map.of());

        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);

        assertTrue(urlContains("index.html"), "User thường phải được chuyển về index.html");
        JsonNode me = api("GET", "/api/auth/me", null).json();
        assertEquals(username, me.path("user").path("username").asText(), "/api/auth/me phải trả đúng user");
        assertEquals("user", me.path("user").path("role").asText());
        wait.until(d -> d.findElement(By.cssSelector(".au-navbar .au-avatar")).getText().equals("L"));
    }

    @Test
    @DisplayName("W1-AUTH-09: Sai mật khẩu báo 'Sai tài khoản hoặc mật khẩu' và không tạo phiên")
    void wrongPasswordShowsError() {
        String username = createUserFixture("Login Tester");
        api("POST", "/api/auth/logout", Map.of());

        LoginPage page = new LoginPage(driver, BASE_URL).open();
        page.login(username, "MatKhauSai999");

        assertTrue(page.waitForGlobalError().contains("Sai tài khoản hoặc mật khẩu"));
        assertTrue(urlContains("login.html"));
        assertEquals(401, api("GET", "/api/auth/me", null).status(), "Không được tạo phiên đăng nhập");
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
    @DisplayName("W1-AUTH-10: Đăng xuất từ menu tài khoản kết thúc phiên đăng nhập")
    void logoutFromAccountMenuEndsSession() {
        String username = createUserFixture("Logout Tester");
        api("POST", "/api/auth/logout", Map.of());
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);

        By avatar = By.cssSelector(".au-navbar .au-avatar");
        wait.until(d -> d.findElement(avatar).getAttribute("aria-haspopup") != null);
        Ui.click(driver, driver.findElement(avatar));
        By logoutButton = By.cssSelector(".account-popover .account-danger");
        wait.until(d -> d.findElement(logoutButton).isDisplayed());
        Ui.click(driver, driver.findElement(logoutButton));

        wait.until(d -> d.getCurrentUrl().endsWith("/index.html"));
        JsonNode me = api("GET", "/api/auth/me", null).json();
        assertTrue(!me.path("success").asBoolean(), "Sau khi đăng xuất /api/auth/me phải báo chưa đăng nhập");
    }
}
