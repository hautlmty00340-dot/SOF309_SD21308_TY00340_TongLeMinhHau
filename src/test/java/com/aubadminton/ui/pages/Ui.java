package com.aubadminton.ui.pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Tiện ích thao tác chung cho các Page Object. */
public final class Ui {
    private Ui() {
    }

    /**
     * Cuộn phần tử vào giữa màn hình rồi mới bấm: navbar dính trên cùng và các phần tử nổi
     * có thể che nút nằm sát mép màn hình, gây ElementClickInterceptedException.
     */
    public static void click(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'center', behavior: 'instant'});", element);
        element.click();
    }
}
