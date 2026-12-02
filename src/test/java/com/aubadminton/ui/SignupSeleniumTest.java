package com.aubadminton.ui;

import com.aubadminton.ui.pages.LoginPage;
import com.aubadminton.ui.pages.SignupPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-AUTH — Đăng ký tài khoản qua giao diện")
class SignupSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("W1-AUTH-01: Đăng ký hợp lệ hiện thông báo thành công, chuyển sang đăng nhập và đăng nhập được")
    void validSignupRedirectsToLogin() {
        String username = "sel_" + uniqueSuffix();
        trackAccount(username, TEST_PASSWORD);

        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.fill("Selenium Tester", username, randomVnMobileWithoutZero(), TEST_PASSWORD, TEST_PASSWORD)
                .recordMessages().submit();

        wait.withTimeout(java.time.Duration.ofSeconds(20)).until(d -> d.getCurrentUrl().contains("login.html"));
        assertTrue(page.recordedMessage().contains("Đăng ký thành công"), "Phải hiện thông báo đăng ký thành công");

        new LoginPage(driver, BASE_URL).loginSuccessfully(username, TEST_PASSWORD);
        assertTrue(urlContains("index.html"), "Tài khoản vừa đăng ký phải đăng nhập được");
    }

    @Test
    @DisplayName("W1-AUTH-02: Bỏ trống form hiện lỗi ở từng trường và không gửi đăng ký")
    void emptyFormShowsFieldErrors() {
        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.submit();

        for (String field : new String[] {"fullname", "username", "phone", "password"}) {
            assertTrue(page.fieldErrorShown(field), "Phải báo lỗi cho trường " + field);
        }
        assertTrue(urlContains("signup.html"), "Không được rời trang đăng ký");
    }

    @Test
    @DisplayName("W1-AUTH-04: Mật khẩu 7 ký tự và xác nhận không khớp bị chặn ở giao diện")
    void shortPasswordAndMismatchAreRejected() {
        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.fill("Selenium Tester", "sel_" + uniqueSuffix(), randomVnMobileWithoutZero(), "Abc1234", "Khac1234")
                .submit();

        assertTrue(page.fieldErrorShown("password"), "Mật khẩu 7 ký tự phải bị báo lỗi");
        assertTrue(page.fieldErrorText("password").contains("ít nhất 8 ký tự"));
        assertTrue(page.fieldErrorShown("confirmPassword"), "Xác nhận mật khẩu không khớp phải bị báo lỗi");
        assertTrue(urlContains("signup.html"));
    }

    @Test
    @DisplayName("W1-AUTH-05: Số điện thoại Việt Nam sai định dạng bị chặn ở giao diện")
    void invalidVietnamesePhoneIsRejected() {
        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.fill("Selenium Tester", "sel_" + uniqueSuffix(), "12345", TEST_PASSWORD, TEST_PASSWORD).submit();

        assertTrue(page.fieldErrorShown("phone"), "SĐT sai phải bị báo lỗi");
        assertTrue(page.fieldErrorText("phone").contains("không hợp lệ"));
        assertTrue(urlContains("signup.html"));
    }

    /** Đăng nhập bằng tài khoản vừa bị từ chối phải thất bại (chứng tỏ không tạo tài khoản). */
    private void assertAccountNotCreated(String username) {
        LoginPage login = new LoginPage(driver, BASE_URL).open();
        login.login(username, TEST_PASSWORD);
        assertTrue(login.waitForGlobalError().contains("Sai tài khoản hoặc mật khẩu"),
                "Tài khoản " + username + " không được phép được tạo");
    }

    @ParameterizedTest(name = "Họ tên \"{0}\"")
    @ValueSource(strings = {"A", "<b>Tester</b>", "Tester > Admin"})
    @DisplayName("W1-AUTH-03: Họ tên 1 ký tự hoặc có dấu < > bị từ chối, không tạo tài khoản")
    void invalidFullnameIsRejected(String fullname) {
        String username = "sel_" + uniqueSuffix();
        trackAccount(username, TEST_PASSWORD); // phòng khi bị tạo nhầm thì vẫn được dọn

        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.fill(fullname, username, randomVnMobileWithoutZero(), TEST_PASSWORD, TEST_PASSWORD).submit();

        assertTrue(page.waitForGlobalMessage().contains("Thông tin không hợp lệ"),
                "Phải báo thông tin không hợp lệ cho họ tên: " + fullname);
        assertTrue(urlContains("signup.html"));
        assertAccountNotCreated(username);
    }

    @Test
    @DisplayName("W1-AUTH-07: Đăng ký trùng số điện thoại hiện thông báo đã được sử dụng, không tạo tài khoản")
    void duplicatePhoneShowsConflictMessage() {
        TestAccount existing = createAccountFixture("Fixture Phone");
        String username = "sel_" + uniqueSuffix();
        trackAccount(username, TEST_PASSWORD);

        SignupPage page = new SignupPage(driver, BASE_URL).open();
        // Ô SĐT nhận phần số sau +84 (bỏ số 0 đầu), web tự thêm lại số 0 khi gửi.
        page.fill("Selenium Tester", username, existing.phone().substring(1), TEST_PASSWORD, TEST_PASSWORD).submit();

        assertTrue(page.waitForGlobalMessage().contains("đã được sử dụng"), "Phải báo SĐT đã được sử dụng");
        assertTrue(urlContains("signup.html"));
        assertAccountNotCreated(username);
    }

    @Test
    @DisplayName("W1-AUTH-06: Đăng ký trùng username hiện thông báo đã được sử dụng")
    void duplicateUsernameShowsConflictMessage() {
        String username = createUserFixture("Fixture Duplicate");

        SignupPage page = new SignupPage(driver, BASE_URL).open();
        page.fill("Selenium Tester", username, randomVnMobileWithoutZero(), TEST_PASSWORD, TEST_PASSWORD).submit();

        assertTrue(page.waitForGlobalMessage().contains("đã được sử dụng"), "Phải báo username đã được sử dụng");
        assertTrue(urlContains("signup.html"));
    }
}
