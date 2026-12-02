package com.aubadminton.ui;

import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.LoginPage;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.Alert;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lớp cha cho mọi test Selenium của AU Badminton.
 *
 * <ul>
 *   <li>Bỏ qua (skip) cả lớp test nếu ứng dụng chưa chạy ở {@code au.baseUrl}, để {@code mvn test} trên CI
 *       không có app/DB vẫn không bị đỏ.</li>
 *   <li>Mở Chrome (mặc định headless; chạy {@code -Dselenium.headless=false} để xem trình duyệt).</li>
 *   <li>Tạo/dọn tài khoản test: tài khoản do test tạo được hủy booking và xóa sau mỗi test.</li>
 * </ul>
 */
@ExtendWith(ScreenshotExtension.class)
public abstract class BaseSeleniumTest {
    protected static final String BASE_URL =
            System.getProperty("au.baseUrl", "http://127.0.0.1:8080").replaceAll("/+$", "");
    protected static final String TEST_PASSWORD = "TestPass123";
    protected static final ObjectMapper JSON = new ObjectMapper();

    /**
     * Ẩn cảnh báo "Unable to find CDP implementation matching ..." của Selenium khi Chrome mới hơn
     * Selenium. Các test này không dùng DevTools (CDP) nên cảnh báo đó vô hại. Giữ tham chiếu static
     * để logger không bị dọn rác làm mất cấu hình.
     */
    private static final java.util.logging.Logger SELENIUM_LOG = java.util.logging.Logger.getLogger("org.openqa.selenium");

    static {
        SELENIUM_LOG.setLevel(java.util.logging.Level.SEVERE);
    }

    protected WebDriver driver;
    protected WebDriverWait wait;
    private final List<String[]> createdAccounts = new ArrayList<>();

    @BeforeAll
    static void requireRunningApp() {
        String reason;
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(BASE_URL + "/api/health").toURL().openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            int status = conn.getResponseCode();
            String body = status == 200
                    ? new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8) : "";
            reason = status == 200 && body.contains("\"success\":true") ? null : "HTTP " + status + " " + body;
        } catch (Exception e) {
            reason = e.toString();
        }
        if (reason != null) {
            System.err.println("[Selenium] BỎ QUA test UI vì ứng dụng/DB chưa sẵn sàng tại " + BASE_URL + ": " + reason);
        }
        Assumptions.assumeTrue(reason == null, "Bỏ qua test UI: ứng dụng/DB chưa chạy tại " + BASE_URL);
    }

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1365,900", "--lang=vi-VN");
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (Boolean.parseBoolean(System.getProperty("selenium.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(20));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void cleanUpAndCloseBrowser() {
        if (driver == null) return;
        try {
            dismissAnyAlert();
            for (String[] account : createdAccounts) {
                deleteAccount(account[0], account[1]);
            }
        } finally {
            driver.quit();
        }
    }

    // ---------------------------------------------------------------- điều hướng

    protected void open(String path) {
        driver.get(BASE_URL + (path.startsWith("/") ? path : "/" + path));
    }

    protected boolean urlContains(String fragment) {
        return driver.getCurrentUrl().contains(fragment);
    }

    protected String waitForAlertText() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    private void dismissAnyAlert() {
        try {
            driver.switchTo().alert().accept();
        } catch (Exception ignored) {
            // không có alert đang mở
        }
    }

    // ---------------------------------------------------------------- dữ liệu test

    protected static String uniqueSuffix() {
        return Long.toString(System.currentTimeMillis() % 100_000_000L, 36)
                + ThreadLocalRandom.current().nextInt(100, 1000);
    }

    /** Số điện thoại di động VN 9 chữ số (không có số 0 đầu), ví dụ 912345678. */
    protected static String randomVnMobileWithoutZero() {
        return "9" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
    }

    /** Ghi nhận một tài khoản do test tạo để dọn sau khi test kết thúc. */
    protected void trackAccount(String username, String password) {
        createdAccounts.add(new String[] {username, password});
    }

    /** Tài khoản khách hàng do test tạo; phone dạng 0xxxxxxxxx. */
    protected record TestAccount(String username, String phone) {
    }

    /** Tạo nhanh một tài khoản khách hàng (fixture, không phải thao tác cần kiểm tra). */
    protected TestAccount createAccountFixture(String fullname) {
        String username = "sel_" + uniqueSuffix();
        String phone = "0" + randomVnMobileWithoutZero();
        ApiResponse res = api("POST", "/api/auth/register", Map.of(
                "fullname", fullname, "username", username, "password", TEST_PASSWORD, "phone", phone));
        if (res.status() != 201) {
            throw new IllegalStateException("Không tạo được tài khoản fixture: " + res);
        }
        trackAccount(username, TEST_PASSWORD);
        return new TestAccount(username, phone);
    }

    /** Tạo nhanh một tài khoản khách hàng, trả về tên đăng nhập. */
    protected String createUserFixture(String fullname) {
        return createAccountFixture(fullname).username();
    }

    // ---------------------------------------------------------------- thao tác dùng chung cho đặt sân

    protected static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");

    /** Ngày xa trong tương lai, chọn ngẫu nhiên để không trùng lịch của lần chạy khác. */
    protected static LocalDate futureDate() {
        return LocalDate.now(VN).plusDays(ThreadLocalRandom.current().nextInt(120, 400));
    }

    /** Đọc sân đầu tiên trên trang Danh Sách Sân. */
    protected CourtsPage.CourtInfo firstCourt() {
        return new CourtsPage(driver, BASE_URL).open().courtAt(0);
    }

    /** Tạo tài khoản khách hàng mới và đăng nhập qua trang Đăng nhập; trả về tên đăng nhập. */
    protected String loginAsNewUser(String fullname) {
        String username = createUserFixture(fullname);
        new LoginPage(driver, BASE_URL).open().loginSuccessfully(username, TEST_PASSWORD);
        return username;
    }

    /** Đặt sân theo khung giờ gợi ý (ví dụ "19:00") và trả về mã #BK-… trong hộp thoại thành công. */
    protected String book(long courtId, LocalDate date, String slot) {
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).open(courtId).waitForCustomer();
        detail.setDate(date).chooseSlot(slot).submit();
        return detail.waitForSuccessCode();
    }

    // ---------------------------------------------------------------- tài khoản admin

    /**
     * Mật khẩu admin không ghi trong code: truyền khi chạy bằng
     * {@code mvn test "-Dau.adminPassword=..."} (tên đăng nhập mặc định {@code admin}, đổi bằng {@code -Dau.adminUser}).
     * Không truyền thì các test cần admin được bỏ qua.
     */
    protected static final String ADMIN_USER = System.getProperty("au.adminUser", "admin");
    protected static final String ADMIN_PASSWORD = System.getProperty("au.adminPassword", "");

    protected static void requireAdminCredentials() {
        Assumptions.assumeFalse(ADMIN_PASSWORD.isBlank(),
                "Bỏ qua test cần admin: chạy kèm -Dau.adminPassword=<mật khẩu admin>");
    }

    /** Hủy các booking còn hiệu lực rồi xóa tài khoản (API yêu cầu không còn lịch chưa kết thúc). */
    private void deleteAccount(String username, String password) {
        try {
            api("POST", "/api/auth/logout", Map.of());
            if (api("POST", "/api/auth/login", Map.of("username", username, "password", password)).status() != 200) {
                return; // tài khoản không tồn tại (ví dụ đăng ký thất bại) — không có gì để dọn
            }
            JsonNode bookings = api("GET", "/api/bookings", null).json().path("data");
            for (JsonNode b : bookings) {
                String status = b.path("status").asText();
                if ("PENDING".equals(status) || "CONFIRMED".equals(status)) {
                    api("PATCH", "/api/bookings/" + b.path("booking_id").asLong() + "/status",
                            Map.of("status", "CANCELLED"));
                }
            }
            ApiResponse deleted = api("DELETE", "/api/auth/account",
                    Map.of("confirmation", "XOA TAI KHOAN", "currentPassword", password));
            if (deleted.status() != 200) {
                System.err.println("[Selenium] Không xóa được tài khoản test " + username + ": " + deleted);
            }
        } catch (Exception e) {
            System.err.println("[Selenium] Lỗi khi dọn tài khoản test " + username + ": " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- gọi API bằng chính phiên của trình duyệt

    public record ApiResponse(int status, String body) {
        public JsonNode json() {
            try {
                return JSON.readTree(body);
            } catch (Exception e) {
                throw new IllegalStateException("Body không phải JSON: " + body, e);
            }
        }
    }

    /**
     * Gọi API từ bên trong trình duyệt (dùng chung cookie/session với giao diện đang test).
     * Dùng cho chuẩn bị dữ liệu và dọn dẹp, không dùng thay cho thao tác giao diện cần kiểm tra.
     */
    protected ApiResponse api(String method, String path, Object body) {
        if (!driver.getCurrentUrl().startsWith(BASE_URL)) {
            open("/api/health");
        }
        try {
            String jsonBody = body == null ? null : JSON.writeValueAsString(body);
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) ((JavascriptExecutor) driver).executeAsyncScript(
                    "const [m, p, b, done] = arguments;"
                            + "fetch(p, {method: m, headers: {'Content-Type': 'application/json'}, body: b, cache: 'no-store'})"
                            + ".then(async r => done({status: r.status, body: await r.text()}))"
                            + ".catch(e => done({status: -1, body: String(e)}));",
                    method, path, jsonBody);
            return new ApiResponse(((Number) result.get("status")).intValue(), String.valueOf(result.get("body")));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    // dùng bởi ScreenshotExtension
    WebDriver driver() {
        return driver;
    }
}
