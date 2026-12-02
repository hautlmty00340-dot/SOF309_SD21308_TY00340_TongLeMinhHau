package com.aubadminton.ui;

import java.util.List;

import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.Ui;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-COURT — Danh sách và chi tiết sân")
class CourtsSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("W1-COURT-01: Trang Danh Sách Sân hiển thị đúng số sân, tên và giá như API")
    void courtListMatchesApi() {
        JsonNode apiCourts = api("GET", "/api/courts", null).json().path("data");
        CourtsPage page = new CourtsPage(driver, BASE_URL).open();

        List<WebElement> cards = page.cards();
        assertEquals(apiCourts.size(), cards.size(), "Số thẻ sân phải bằng số sân trả về từ /api/courts");

        List<String> names = page.courtNames();
        for (JsonNode court : apiCourts) {
            assertTrue(names.contains(court.path("name").asText()), "Thiếu sân " + court.path("name").asText());
        }
        for (WebElement card : cards) {
            assertTrue(page.priceOf(card).contains("/ giờ"), "Mỗi sân phải hiển thị giá theo giờ");
            assertTrue(page.bookButtonOf(card).isDisplayed(), "Mỗi sân phải có nút Đặt Sân Ngay");
        }
    }

    @Test
    @DisplayName("W1-COURT-02: Bấm Đặt Sân Ngay mở đúng trang chi tiết của sân đó")
    void clickingCourtOpensMatchingDetailPage() {
        CourtsPage page = new CourtsPage(driver, BASE_URL).open();
        WebElement first = page.cards().get(0);
        String expectedName = page.courtNames().get(0);
        String href = page.bookButtonOf(first).getAttribute("href");

        Ui.click(driver, page.bookButtonOf(first));
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).waitLoaded();

        assertEquals(href, driver.getCurrentUrl(), "Phải chuyển tới link của nút Đặt Sân Ngay");
        assertEquals(expectedName, detail.courtName(), "Tên sân ở trang chi tiết phải khớp thẻ đã bấm");
        assertTrue(detail.pricePerHour().endsWith("đ") && !detail.pricePerHour().equals("0đ"),
                "Giá sân phải được tải từ API");
    }
}
