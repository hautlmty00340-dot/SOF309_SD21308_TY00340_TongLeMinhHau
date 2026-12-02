package com.aubadminton.ui.pages;

import java.time.Duration;
import java.time.LocalDate;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object cho court-detail.html (chi tiết sân + form đặt sân). */
public class CourtDetailPage {
    private static final By COURT_NAME = By.id("txtCourtName");
    private static final By PRICE = By.id("txtPricePerHour");
    private static final By CUSTOMER_NAME = By.id("customerName");
    private static final By CUSTOMER_PHONE = By.id("customerPhone");
    private static final By DATE = By.id("bookDate");
    private static final By START = By.id("startTime");
    private static final By END = By.id("endTime");
    private static final By TOTAL = By.id("totalAmount");
    private static final By SUBMIT = By.cssSelector("#bookingForm button[type='submit']");
    private static final By SUCCESS_TITLE = By.xpath("//h3[contains(., 'Đặt Sân Thành Công')]");
    private static final By BOOKING_CODE = By.xpath("//div[starts-with(normalize-space(.), '#BK-')]");

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public CourtDetailPage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CourtDetailPage open(long courtId) {
        driver.get(baseUrl + "/court-detail.html?id=" + courtId);
        return waitLoaded();
    }

    /** Mở trang mà không chờ tên sân (dùng cho mã sân không tồn tại — tên sân sẽ không bao giờ tải xong). */
    public CourtDetailPage openWithoutWaiting(long courtId) {
        driver.get(baseUrl + "/court-detail.html?id=" + courtId);
        return this;
    }

    /**
     * Nhập giờ bắt đầu/kết thúc tùy ý (ví dụ "19:00", "19:29"). input type=time phụ thuộc định dạng giờ
     * của máy nên đặt giá trị bằng JavaScript, rồi phát sự kiện change như khi người dùng chọn giờ.
     */
    public CourtDetailPage setTimes(String start, String end) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].value = arguments[1];", driver.findElement(START), start);
        js.executeScript("arguments[0].value = arguments[1];"
                + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", driver.findElement(END), end);
        return this;
    }

    /** Chờ tên sân được tải từ API (thay cho chữ "Đang tải tên sân..."). */
    public CourtDetailPage waitLoaded() {
        wait.until(d -> {
            String name = d.findElement(COURT_NAME).getText();
            return !name.isBlank() && !name.startsWith("Đang tải");
        });
        return this;
    }

    /** Chờ ô Người đặt được điền từ phiên đăng nhập. */
    public CourtDetailPage waitForCustomer() {
        wait.until(d -> !d.findElement(CUSTOMER_NAME).getAttribute("value").isBlank());
        return this;
    }

    public String courtName() {
        return driver.findElement(COURT_NAME).getText();
    }

    public String pricePerHour() {
        return driver.findElement(PRICE).getText();
    }

    public String customerName() {
        return driver.findElement(CUSTOMER_NAME).getAttribute("value");
    }

    public String customerPhone() {
        return driver.findElement(CUSTOMER_PHONE).getAttribute("value");
    }

    /** input type=date phụ thuộc định dạng ngày của trình duyệt nên đặt giá trị ISO bằng JavaScript. */
    public CourtDetailPage setDate(LocalDate date) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                driver.findElement(DATE), date.toString());
        return this;
    }

    /** Bấm nút khung giờ gợi ý, ví dụ "19:00" (19:00–20:30). */
    public CourtDetailPage chooseSlot(String startLabel) {
        Ui.click(driver, driver.findElement(
                By.xpath("//div[contains(@class,'time-slot') and normalize-space(.)='" + startLabel + "']")));
        return this;
    }

    /** Chọn phương thức thanh toán theo nhãn hiển thị: "Quét QR", "VNPay", "Ví MoMo". */
    public CourtDetailPage choosePayment(String label) {
        Ui.click(driver, driver.findElement(
                By.xpath("//div[contains(@class,'pay-option') and contains(., '" + label + "')]")));
        return this;
    }

    /** Thông báo kiểm tra bắt buộc của trình duyệt cho ô Giờ Bắt Đầu (rỗng nếu ô hợp lệ). */
    public String startTimeValidationMessage() {
        return (String) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", driver.findElement(START));
    }

    public String startTime() {
        return driver.findElement(START).getAttribute("value");
    }

    public String endTime() {
        return driver.findElement(END).getAttribute("value");
    }

    public String paymentMethod() {
        return driver.findElement(By.id("paymentInput")).getAttribute("value");
    }

    public String totalAmount() {
        return driver.findElement(TOTAL).getText();
    }

    public void submit() {
        Ui.click(driver, driver.findElement(SUBMIT));
    }

    /** Chờ hộp thoại đặt sân thành công và trả về mã đặt sân dạng #BK-00123. */
    public String waitForSuccessCode() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_TITLE));
        return driver.findElement(BOOKING_CODE).getText().trim();
    }
}
