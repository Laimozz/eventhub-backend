package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_01_OpenMyTicketsFromAccountMenuTest extends BaseTest {

    @Test(description = "TC_UC13_01: Mở 'Vé của tôi' từ menu Tài khoản và kiểm tra thông tin vé điện tử hiển thị")
    public void testOpenMyTicketsFromAccountMenu() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        // Bước 1: Mở menu Tài khoản và chọn "Vé của tôi"
        CustomerHeaderComponent header = new CustomerHeaderComponent(getDriver());
        header.openAccountMenu();
        Assert.assertTrue(header.isMyTicketsItemDisplayed(), "Menu Tài khoản phải hiển thị mục 'Vé của tôi'");
        header.clickMyTicketsMenuItem();

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).waitUntilLoaded();

        // Bước 2: Xác nhận URL, danh sách vé và đầy đủ thông tin trên thẻ vé
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/customer/ve-cua-toi"),
                "Phải điều hướng đến /customer/ve-cua-toi");
        Assert.assertTrue(ticketsPage.isTabSelected("Tất cả vé"), "Tab mặc định phải là 'Tất cả vé'");
        Assert.assertTrue(ticketsPage.getTicketCardsCount() > 0,
                "Khách hàng đã mua vé phải thấy ít nhất 1 thẻ vé điện tử");

        String firstCard = ticketsPage.getFirstTicketCardText();
        Assert.assertTrue(firstCard.contains("MÃ VÉ ĐIỆN TỬ"), "Thẻ vé phải hiển thị mã vé điện tử");
        Assert.assertTrue(firstCard.contains("LOẠI VÉ"), "Thẻ vé phải hiển thị loại vé (khu vực)");
        Assert.assertTrue(firstCard.contains("Chi tiết booking"), "Thẻ vé phải có nút liên kết 'Chi tiết booking'");
        Assert.assertTrue(
                firstCard.contains("SẴN SÀNG CHECK-IN")
                        || firstCard.contains("ĐÃ CHECK-IN")
                        || firstCard.contains("KHÔNG THỂ CHECK-IN"),
                "Thẻ vé phải hiển thị nhãn trạng thái rõ ràng");
    }
}

