package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC08_05_FilterEventsByTimeRangeTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_05: Lọc sự kiện theo Khoảng thời gian và kiểm tra trạng thái không khớp bộ lọc")
    public void testFilterEventsByTimeRange() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();

        // Lần 1: Lọc nhanh theo 'Tháng này'
        explorePage.filterByQuickTime("this_month");
        explicitWait().until(ExpectedConditions.urlContains("time=this_month"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("time=this_month"),
                "URL phải chứa tham số time=this_month");

        // Lần 2: Chọn khoảng ngày tùy chọn không có sự kiện (2020-01-01 đến 2020-01-02)
        explorePage.enterDateRange("2020-01-01", "2020-01-02");
        explorePage.clickApplyFilter();

        explicitWait().until(ExpectedConditions.urlContains("time=custom"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("fromDate=2020-01-01"),
                "URL phải chứa fromDate=2020-01-01");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("toDate=2020-01-02"),
                "URL phải chứa toDate=2020-01-02");
        Assert.assertEquals(explorePage.getTotalResultsCount(), 0,
                "Không được có sự kiện nào trong khoảng ngày 2020-01-01 đến 2020-01-02");
        Assert.assertTrue(explorePage.isEmptyStateDisplayed(),
                "Phải hiển thị trạng thái trống 'Không tìm thấy sự kiện nào'");
    }
}

