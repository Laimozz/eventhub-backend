package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC23_05_WithdrawAmountZeroOrNegativeTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_05: Tạo yêu cầu rút tiền thất bại khi số tiền nhập nhỏ hơn hoặc bằng 0")
    public void testWithdrawAmountZeroOrNegative() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int countBefore = countWithdrawalRequests(organizerEmail);

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        page.openCreateWithdrawalModal();

        // Trường hợp 1: Nhập số tiền = 0
        page.fillWithdrawalForm("0", "Vietcombank", "0071001234567");
        page.clickProceedToConfirm();
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Không được chuyển sang bước xác nhận khi số tiền = 0");
        Assert.assertTrue(!page.isAmountInputValid() || page.isModalErrorDisplayed(),
                "Phải chặn submit bằng validation HTML5 hoặc hiển thị lỗi khi số tiền = 0");

        // Trường hợp 2: Nhập số tiền âm (-100000)
        page.enterAmount("-100000");
        page.clickProceedToConfirm();
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Không được chuyển sang bước xác nhận khi số tiền âm");
        Assert.assertTrue(!page.isAmountInputValid() || page.isModalErrorDisplayed(),
                "Phải chặn submit bằng validation HTML5 hoặc hiển thị lỗi khi số tiền âm");

        Assert.assertEquals(countWithdrawalRequests(organizerEmail), countBefore,
                "CSDL không được tạo yêu cầu rút tiền khi số tiền <= 0");
    }
}

