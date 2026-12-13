package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC23_06_WithdrawMissingBankAccountInfoTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_06: Tạo yêu cầu rút tiền thất bại khi Ban tổ chức nhập thiếu thông tin tài khoản ngân hàng")
    public void testWithdrawMissingBankAccountInfo() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int countBefore = countWithdrawalRequests(organizerEmail);

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        page.openCreateWithdrawalModal();

        // Trường hợp 1: Để trống hoàn toàn số tài khoản ngân hàng
        page.fillWithdrawalForm("100000", "Vietcombank", "");
        page.clickProceedToConfirm();
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Không được chuyển sang bước xác nhận khi để trống số tài khoản");
        Assert.assertFalse(page.isAccountNumberInputValid(),
                "Trường số tài khoản phải bị HTML5 required đánh dấu không hợp lệ khi để trống");

        // Trường hợp 2: Nhập toàn khoảng trắng ở số tài khoản (vượt qua HTML5 required, chạm validation nghiệp vụ)
        page.enterAccountNumber("     ");
        page.clickProceedToConfirm();
        Assert.assertTrue(page.waitForModalError(),
                "Phải hiển thị lỗi khi số tài khoản chỉ chứa khoảng trắng");
        Assert.assertTrue(page.getModalErrorText().toLowerCase(Locale.ROOT).contains("số tài khoản"),
                "Thông báo lỗi phải yêu cầu nhập số tài khoản ngân hàng, thực tế: " + page.getModalErrorText());
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Modal không được chuyển sang bước xác nhận khi thiếu số tài khoản");

        Assert.assertEquals(countWithdrawalRequests(organizerEmail), countBefore,
                "CSDL không được tạo yêu cầu rút tiền khi thiếu thông tin ngân hàng");
    }
}

