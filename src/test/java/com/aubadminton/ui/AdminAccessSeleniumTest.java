package com.aubadminton.ui;

import java.util.Map;

import com.aubadminton.ui.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-ADMIN — Chặn truy cập trang quản trị")
class AdminAccessSeleniumTest extends BaseSeleniumTest {

    @ParameterizedTest(name = "Khách mở {0}")
    @ValueSource(strings = {"dashboard", "courts", "bookings", "settings"})
    @DisplayName("W1-ADMIN-01: Khách chưa đăng nhập mở trang admin bị chuyển tới đăng nhập")
    void guestIsRedirectedFromAdminPages(String page) {
        open("/admin/" + page + ".html");
        wait.until(d -> d.getCurrentUrl().contains("/login.html?next=%2Fadmin%2F" + page + ".html"));
    }

    @ParameterizedTest(name = "User thường mở {0}")
    @ValueSource(strings = {"dashboard", "bookings"})
    @DisplayName("W1-ADMIN-01: User thường mở trang admin bị chuyển tới đăng nhập")
    void regularUserIsRedirectedFromAdminPages(String page) {
        String username = createUserFixture("Regular User");
        api("POST", "/api/auth/logout", Map.of());
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);

        open("/admin/" + page + ".html");
        wait.until(d -> d.getCurrentUrl().contains("/login.html?next=%2Fadmin%2F" + page + ".html"));
        assertTrue(urlContains("login.html"));
    }
}
