package com.aubadminton.ui;

import java.util.HashSet;
import java.util.List;

import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import com.aubadminton.ui.pages.Ui;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("W1-COURT — Danh sách và chi tiết sân")
class CourtsSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("W1-COURT-01: Mỗi sân hiện tên, loại, giá theo giờ và nút Đặt Sân Ngay")
    void courtListShowsNamePriceAndButton() {
        CourtsPage page = new CourtsPage(driver, BASE_URL).open();

        List<WebElement> cards = page.cards();
        assertFalse(cards.isEmpty(), "Phải có ít nhất một sân");

        List<String> names = page.courtNames();
        assertEquals(names.size(), new HashSet<>(names).size(), "Không được có sân trùng tên: " + names);
        for (WebElement card : cards) {
            assertFalse(card.findElement(By.className("court-title")).getText().isBlank(), "Sân phải có tên");
            assertTrue(card.findElement(By.className("badge-au")).isDisplayed(), "Sân phải hiện loại VIP/Standard");
            assertTrue(page.priceOf(card).matches("[\\d.]+đ\\s*/ giờ"), "Giá sai dạng: " + page.priceOf(card));
            assertTrue(page.bookButtonOf(card).isDisplayed(), "Mỗi sân phải có nút Đặt Sân Ngay");
        }
    }

    @Test
    @DisplayName("W1-COURT-02: Bấm Đặt Sân Ngay mở đúng trang chi tiết của sân đó")
    void clickingCourtOpensMatchingDetailPage() {
        CourtsPage page = new CourtsPage(driver, BASE_URL).open();
        CourtsPage.CourtInfo court = page.courtAt(0);

        Ui.click(driver, page.bookButtonOf(page.cards().get(0)));
        CourtDetailPage detail = new CourtDetailPage(driver, BASE_URL).waitLoaded();

        assertTrue(urlContains("court-detail.html?id=" + court.id()), "Phải mở trang chi tiết của sân đã bấm");
        assertEquals(court.name(), detail.courtName(), "Tên sân ở trang chi tiết phải khớp thẻ đã bấm");
        assertEquals(String.valueOf(court.pricePerHour()), detail.pricePerHour().replaceAll("\\D", ""),
                "Giá/giờ ở trang chi tiết phải khớp thẻ đã bấm");
    }
}
