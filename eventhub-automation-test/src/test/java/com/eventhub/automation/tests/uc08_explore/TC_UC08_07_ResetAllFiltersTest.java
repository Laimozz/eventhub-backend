package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.pages.ExplorePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC08_07_ResetAllFiltersTest extends ExploreTestSupport {

    @Test(description = "TC_UC08_07: Đặt lại toàn bộ bộ lọc bằng nút 'Xóa bộ lọc'")
    public void testResetAllFilters() {
        ExplorePage explorePage = new ExplorePage(getDriver()).open();
        int initialTotal = explorePage.getTotalResultsCount();
        Assert.assertTrue(initialTotal > 0, "Hệ thống phải có sự kiện công khai để kiểm thử");

        // Áp dụng đồng thời Thể loại + Thành phố
        explorePage.selectCategory("Công nghệ");
        explorePage.selectCityOption("Hà Nội");
        explorePage.clickApplyFilter();

        explicitWait().until(d -> d.getCurrentUrl().contains("categoryId=") && d.getCurrentUrl().contains("city="));
        Assert.assertTrue(explorePage.waitForChip("Công nghệ"), "Phải hiển thị chip 'Công nghệ'");
        Assert.assertTrue(explorePage.waitForChip("Hà Nội"), "Phải hiển thị chip 'Hà Nội'");

        // Nhấn 'Xóa bộ lọc' -> xóa sạch tiêu chí và khôi phục tổng số sự kiện ban đầu
        explorePage.clickResetFilter();
        explicitWait().until(d -> !d.getCurrentUrl().contains("categoryId=") && !d.getCurrentUrl().contains("city="));

        Assert.assertFalse(explorePage.isChipDisplayed("Công nghệ"), "Chip 'Công nghệ' phải biến mất");
        Assert.assertFalse(explorePage.isChipDisplayed("Hà Nội"), "Chip 'Hà Nội' phải biến mất");
        explicitWait().until(d -> explorePage.getTotalResultsCount() == initialTotal);
        Assert.assertEquals(explorePage.getTotalResultsCount(), initialTotal,
                "Tổng số sự kiện sau khi xóa bộ lọc phải quay về đúng ban đầu");
    }
}
