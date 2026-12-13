package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class TC_UC23_04_WithdrawAmountExceedsAvailableBalanceTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_04: Tạo yêu cầu rút tiền thất bại khi số tiền nhập lớn hơn số dư khả dụng")
    public void testWithdrawAmountExceedsAvailableBalance() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        WalletSnapshot before = getWalletSnapshot(organizerEmail);
        int countBefore = countWithdrawalRequests(organizerEmail);

        // Chọn số tiền bội số 10.000 và lớn hơn số dư khả dụng để đi qua HTML5 step/min và chạm kiểm tra nghiệp vụ
        BigDecimal exceedAmount = before.availableBalance()
                .divide(new BigDecimal("10000"), 0, RoundingMode.CEILING)
                .multiply(new BigDecimal("10000"))
                .add(new BigDecimal("1000000"));

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        page.openCreateWithdrawalModal();

        page.fillWithdrawalForm(exceedAmount.toPlainString(), "Vietcombank", "0071001234567");
        page.clickProceedToConfirm();

        Assert.assertTrue(page.waitForModalError(),
                "Phải hiển thị thông báo lỗi khi số tiền vượt quá số dư khả dụng");
        String errorText = page.getModalErrorText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(errorText.contains("vượt quá số dư khả dụng"),
                "Thông báo lỗi phải nêu rõ vượt quá số dư khả dụng, thực tế: " + errorText);
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Modal không được chuyển sang bước xác nhận khi số tiền vượt số dư");

        Assert.assertEquals(countWithdrawalRequests(organizerEmail), countBefore,
                "CSDL không được tạo yêu cầu rút tiền mới");
    }
}

