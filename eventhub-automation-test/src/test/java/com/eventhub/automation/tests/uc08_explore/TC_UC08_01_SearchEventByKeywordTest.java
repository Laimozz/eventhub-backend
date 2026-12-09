package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class TC_UC08_01_SearchEventByKeywordTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_01: Tìm kiếm sự kiện theo từ khóa hợp lệ từ trang chủ và mở chi tiết sự kiện")
    public void testSearchEventByKeyword() {
        // Bước 1-2: Truy cập trang chủ /customer, nhập từ khóa 'Đêm nhạc' vào ô tìm kiếm và nhấn Enter
        new CustomerHeaderComponent(getDriver()).openHome();
        ExplorePage explorePage = new ExplorePage(getDriver());
        explorePage.search("Đêm nhạc");

        // Bước 3: Chuyển tới /customer/explore?search=... và hiển thị kết quả khớp từ khóa
        explicitWait().until(ExpectedConditions.urlContains("/customer/explore"));
        explicitWait().until(ExpectedConditions.urlContains("search="));
        explorePage.waitUntilLoaded();

        Assert.assertTrue(explorePage.isChipDisplayed("Từ khóa: Đêm nhạc"),
                "Phải hiển thị chip 'Từ khóa: Đêm nhạc'");
        Assert.assertTrue(explorePage.getTotalResultsCount() > 0,
                "Phải tìm thấy ít nhất 1 sự kiện khớp từ khóa 'Đêm nhạc'");
        List<String> titles = explorePage.getEventTitles();
        Assert.assertFalse(titles.isEmpty(), "Danh sách thẻ sự kiện không được rỗng");

        // Bước 4: Nhấn vào sự kiện đầu tiên -> mở trang chi tiết /customer/events/{id}
        explorePage.clickFirstEventCard();
        explicitWait().until(ExpectedConditions.urlContains("/customer/events/"));
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/events/"),
                "Nhấn vào sự kiện phải chuyển tới trang chi tiết sự kiện");
    }
}

