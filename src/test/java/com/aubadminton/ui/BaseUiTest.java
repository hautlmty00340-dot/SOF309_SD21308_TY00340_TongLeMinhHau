package com.aubadminton.ui;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

/**
 * Lop co so cho moi UI test: mo mot ChromeDriver dung chung cho ca class (de
 * cac @Test phu thuoc nhau qua dependsOnMethods giu nguyen session dang nhap),
 * va dong driver sau khi class chay xong. Khi bien moi truong CI ton tai (vd
 * tren GitHub Actions) thi bat che do headless, nguoc lai chay Chrome co giao
 * dien tren may local.
 */
public abstract class BaseUiTest {

    protected static final String BASE_URL = System.getProperty("au.baseUrl", "http://127.0.0.1:8080");

    private static final ThreadLocal<WebDriver> CURRENT_DRIVER = new ThreadLocal<>();

    protected WebDriver driver;

    @BeforeClass(alwaysRun = true)
    public void startDriver() {
        ChromeOptions options = new ChromeOptions();
        // Cua so Chrome mac dinh qua nho khien dai chip noi ".floating-courts" (position:fixed o day
        // trang login/signup) de len cac nut submit va gay ElementClickInterceptedException (phat hien
        // that khi chay mvn test -Pui-smoke tren may that). Luon dat kich thuoc lon o ca hai che do.
        options.addArguments("--window-size=1366,900");
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);
        if (System.getenv("CI") != null) {
            // In headless Chrome, maximize() can reset the requested 1366x900
            // viewport to the runner's smaller virtual desktop and cover form buttons.
            driver.manage().window().setSize(new Dimension(1366, 900));
        } else {
            driver.manage().window().maximize();
        }
        CURRENT_DRIVER.set(driver);
    }

    @AfterClass(alwaysRun = true)
    public void stopDriver() {
        if (driver != null) {
            driver.quit();
        }
        CURRENT_DRIVER.remove();
    }

    /** Dung boi TestListener de lay driver dang chay cua test vua fail va chup anh. */
    public static WebDriver currentDriver() {
        return CURRENT_DRIVER.get();
    }
}
