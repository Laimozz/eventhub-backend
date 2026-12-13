package com.eventhub.automation.tests.uc13_tickets;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.pages.MyTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC13_03_FilterTicketsByStatusTabsTest extends BaseTest {

    @Test(description = "TC_UC13_03: Lọc danh sách vé điện tử theo trạng thái (Tất cả vé / Vé chưa sử dụng / Đã check-in)")
    public void testFilterTicketsByStatusTabs() {
        new LoginPage(getDriver()).open().login(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());

        MyTicketsPage ticketsPage = new MyTicketsPage(getDriver()).open();
        Assert.assertTrue(ticketsPage.isTabSelected("Tất cả vé"), "Mặc định chọn tab 'Tất cả vé'");

        // 1. Lọc "Vé chưa sử dụng" (VALID)
        ticketsPage.filterValidTickets();
        Assert.assertTrue(ticketsPage.isTabSelected("Vé chưa sử dụng"), "Tab 'Vé chưa sử dụng' phải được chọn");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("status=VALID"),
                "URL phải cập nhật tham số status=VALID");
        for (String cardText : ticketsPage.getAllTicketCardTexts()) {
            Assert.assertFalse(cardText.contains("ĐÃ CHECK-IN"),
                    "Tab 'Vé chưa sử dụng' không được chứa vé đã check-in");
        }

        // 2. Lọc "Đã check-in" (USED)
        ticketsPage.filterUsedTickets();
        Assert.assertTrue(ticketsPage.isTabSelected("Đã check-in"), "Tab 'Đã check-in' phải được chọn");
        Assert.assertTrue(getDriver().getCurrentUrl().contains("status=USED"),
                "URL phải cập nhật tham số status=USED");
        for (String cardText : ticketsPage.getAllTicketCardTexts()) {
            Assert.assertTrue(cardText.contains("ĐÃ CHECK-IN"),
                    "Mọi vé trong tab 'Đã check-in' phải có nhãn 'ĐÃ CHECK-IN'");
        }

        // 3. Quay lại "Tất cả vé"
        ticketsPage.filterAllTickets();
        Assert.assertTrue(ticketsPage.isTabSelected("Tất cả vé"), "Phải quay lại tab 'Tất cả vé'");
        Assert.assertFalse(getDriver().getCurrentUrl().contains("status="),
                "URL không còn tham số status khi chọn 'Tất cả vé'");
    }
}

