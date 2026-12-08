package com.aubadminton.ui.tests;

import com.aubadminton.ui.BaseUiTest;
import com.aubadminton.ui.pages.CourtDetailPage;
import com.aubadminton.ui.pages.CourtsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Read-only browser checks for the public court list and court detail page. */
public class CourtBrowsingTest extends BaseUiTest {

    @Test(groups = "smoke", description = "Court list displays at least one available court")
    public void courtListDisplaysCourts() {
        CourtsPage courts = new CourtsPage(driver).open(BASE_URL);

        Assert.assertTrue(courts.countCourtCards() > 0, "The court list should contain at least one court card");
    }

    @Test(groups = "smoke", description = "Selecting a court opens its booking detail page")
    public void selectingCourtOpensDetailPage() {
        new CourtsPage(driver).open(BASE_URL).openFirstCourtDetail();
        new CourtDetailPage(driver).waitUntilLoaded();

        Assert.assertTrue(driver.getCurrentUrl().contains("court-detail.html"),
                "Selecting a court should open court-detail.html");
    }
}
