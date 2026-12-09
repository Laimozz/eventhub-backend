package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC08_08_SortEventsTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_08: Sắp xếp danh sách sự kiện theo 'Mới nhất' và 'Cũ nhất'")
    public void testSortEvents() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();
        int totalBefore = explorePage.getTotalResultsCount();
        Assert.assertTrue(totalBefore >= 2, "Cần ít nhất 2 sự kiện công khai để kiểm thử sắp xếp");

        // Chuyển sang sắp xếp 'Cũ nhất'
        explorePage.selectSort("oldest");
        explicitWait().until(ExpectedConditions.urlContains("sort=oldest"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("sort=oldest"),
                "URL phải chứa sort=oldest khi chọn Cũ nhất");
        Assert.assertEquals(explorePage.getTotalResultsCount(), totalBefore,
                "Đổi cách sắp xếp không được làm thay đổi tổng số sự kiện");

        // Chuyển lại 'Mới nhất'
        explorePage.selectSort("newest");
        explicitWait().until(d -> !d.getCurrentUrl().contains("sort=oldest"));
        Assert.assertFalse(getDriver().getCurrentUrl().contains("sort=oldest"),
                "URL không còn sort=oldest khi quay về Mới nhất");
        Assert.assertEquals(explorePage.getTotalResultsCount(), totalBefore,
                "Tổng số sự kiện phải giữ nguyên khi quay về Mới nhất");
    }
}

