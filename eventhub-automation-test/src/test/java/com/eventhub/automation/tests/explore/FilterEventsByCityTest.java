package com.eventhub.automation.tests.explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FilterEventsByCityTest extends ExploreTestSupport {

    @Test(description = "TC_Lọc sự kiện theo Thành phố")
    public void testFilterEventsByCity() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();
        explorePage.selectCity("Hà Nội");

        explicitWait().until(ExpectedConditions.urlContains("city="));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("city="),
                "URL phải chứa tham số city sau khi áp dụng bộ lọc thành phố");
        Assert.assertTrue(explorePage.waitForChip("Hà Nội"),
                "Phải hiển thị chip bộ lọc 'Hà Nội'");
        Assert.assertTrue(explorePage.getTotalResultsCount() > 0,
                "Phải có ít nhất 1 sự kiện tại Hà Nội");
        Assert.assertTrue(explorePage.getEventCardCount() > 0,
                "Phải hiển thị ít nhất 1 thẻ sự kiện");
    }
}