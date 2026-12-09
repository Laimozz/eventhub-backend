package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC08_03_FilterEventsByCategoryTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_03: Lọc sự kiện theo Danh mục (Thể loại)")
    public void testFilterEventsByCategory() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();
        explorePage.selectCategory("Âm nhạc");
        explorePage.clickApplyFilter();

        explicitWait().until(ExpectedConditions.urlContains("categoryId="));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("categoryId="),
                "URL phải chứa tham số categoryId sau khi áp dụng bộ lọc");
        Assert.assertTrue(explorePage.waitForChip("Âm nhạc"),
                "Phải hiển thị chip bộ lọc 'Âm nhạc'");
        Assert.assertTrue(explorePage.getTotalResultsCount() > 0,
                "Danh mục 'Âm nhạc' phải có ít nhất 1 sự kiện công khai");
        Assert.assertTrue(explorePage.getEventCardCount() > 0,
                "Phải hiển thị ít nhất 1 thẻ sự kiện");
    }
}

