package com.eventhub.automation.tests.explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SearchEventNoResultTest extends ExploreTestSupport {

    @Test(description = "Tìm kiếm với từ khóa không tồn tại hiển thị danh sách trống")
    public void testSearchEventNoResult() {
        String keyword = "SuKienKhongTonTaiXYZ999";

        ExplorePage explorePage = new ExplorePage(getDriver()).open();
        explorePage.search(keyword);

        explicitWait().until(ExpectedConditions.urlContains("search="));
        Assert.assertTrue(explorePage.waitForEmptyState(),
                "Phải hiển thị trạng thái rỗng 'Không tìm thấy sự kiện nào'");
        Assert.assertEquals(explorePage.getTotalResultsCount(), 0,
                "Tổng số sự kiện tìm thấy phải bằng 0");
        Assert.assertEquals(explorePage.getEventCardCount(), 0,
                "Không được hiển thị thẻ sự kiện nào");
    }
}

