package com.eventhub.automation.tests.uc17_create_event;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CreateEventPage;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC17_05_Step2NoCategoriesAvailableTest extends CreateEventTestSupport {

    @Test(description = "TC_UC17_05: Thông báo liên hệ Admin khi hệ thống chưa có danh mục sự kiện ở Bước 2")
    public void testStep2NoCategoriesAvailable() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());

        // Sau khi đăng nhập ở /organizer, gắn hook /api/categories trả rỗng rồi mở màn hình tạo sự kiện bằng điều hướng SPA
        CreateEventPage page = new CreateEventPage(getDriver());
        page.mockEmptyCategoriesApi();
        getDriver().findElement(org.openqa.selenium.By.cssSelector("a[href*='/organizer/events/new']")).click();
        page.enterName(""); // chờ input Bước 1 sẵn sàng

        completeStep1ToCategoryStep(page, "Sự kiện kiểm thử chưa có danh mục", "200");

        Assert.assertTrue(page.isNoCategoriesNoteDisplayed(),
                "Khi chưa có danh mục phải hiển thị thông báo liên hệ Admin");
        Assert.assertTrue(page.getNoCategoriesNoteText().contains("liên hệ Admin"),
                "Nội dung thông báo phải hướng dẫn liên hệ Admin thêm danh mục");

        // Không chọn được danh mục -> nhấn Tiếp tục Bước 3 phải bị chặn
        page.clickNextStep3();
        Assert.assertFalse(page.isAtTicketsStep(),
                "Không được chuyển sang Bước 3 khi chưa chọn danh mục sự kiện");
        Assert.assertTrue(page.isErrorBannerDisplayed(),
                "Phải hiển thị thông báo lỗi yêu cầu chọn danh mục");
    }
}
