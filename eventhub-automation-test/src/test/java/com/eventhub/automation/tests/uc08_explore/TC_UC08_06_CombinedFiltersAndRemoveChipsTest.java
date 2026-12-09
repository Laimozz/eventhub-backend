package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.ExplorePage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC08_06_CombinedFiltersAndRemoveChipsTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_06: Kết hợp nhiều tiêu chí (Từ khóa, Thể loại, Thành phố) và xóa từng chip bộ lọc")
    public void testCombinedFiltersAndRemoveChips() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();

        // Bước 1-2: Kết hợp Từ khóa + Thể loại + Thành phố
        explorePage.search("Vietnam AI");
        explicitWait().until(ExpectedConditions.urlContains("search="));
        explorePage.waitForChip("Từ khóa: Vietnam AI");

        explorePage.selectCategory("Công nghệ");
        explorePage.selectCityOption("Hà Nội");
        explorePage.clickApplyFilter();

        // Bước 3: Kiểm tra đủ 3 chip đang chọn và kết quả khớp
        explicitWait().until(d -> d.getCurrentUrl().contains("categoryId=") && d.getCurrentUrl().contains("city="));
        Assert.assertTrue(explorePage.waitForChip("Từ khóa: Vietnam AI"), "Phải hiển thị chip từ khóa");
        Assert.assertTrue(explorePage.waitForChip("Công nghệ"), "Phải hiển thị chip thể loại");
        Assert.assertTrue(explorePage.waitForChip("Hà Nội"), "Phải hiển thị chip thành phố");
        Assert.assertTrue(explorePage.getTotalResultsCount() > 0,
                "Phải tìm thấy ít nhất 1 sự kiện khớp đồng thời 3 tiêu chí");

        // Bước 4: Xóa lần lượt từng chip bộ lọc
        explorePage.clickRemoveChip("Xóa bộ lọc thành phố");
        explicitWait().until(d -> !d.getCurrentUrl().contains("city="));
        Assert.assertFalse(explorePage.isChipDisplayed("Hà Nội"), "Chip thành phố phải biến mất sau khi xóa");

        explorePage.clickRemoveChip("Xóa bộ lọc thể loại");
        explicitWait().until(d -> !d.getCurrentUrl().contains("categoryId="));
        Assert.assertFalse(explorePage.isChipDisplayed("Công nghệ"), "Chip thể loại phải biến mất sau khi xóa");

        explorePage.clickRemoveChip("Xóa từ khóa");
        explicitWait().until(d -> !d.getCurrentUrl().contains("search="));
        Assert.assertFalse(explorePage.isChipDisplayed("Từ khóa: Vietnam AI"), "Chip từ khóa phải biến mất sau khi xóa");
    }
}
