package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Locale;

public class TC_UC23_02_CreateWithdrawalRequestSuccessTest extends WithdrawalTestSupport {

    private static final BigDecimal WITHDRAW_AMOUNT = new BigDecimal("100000");
    private static final String BANK_NAME = "Vietcombank";
    private static final String ACCOUNT_NUMBER = "0071001234567";

    @Test(description = "TC_UC23_02: Tạo yêu cầu rút tiền thành công qua bước xem trước xác nhận, trừ số dư khả dụng và tạo trạng thái Chờ duyệt")
    public void testCreateWithdrawalRequestSuccess() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        WalletSnapshot before = getWalletSnapshot(organizerEmail);
        int countBefore = countWithdrawalRequests(organizerEmail);

        Assert.assertTrue(before.availableBalance().compareTo(WITHDRAW_AMOUNT) >= 0,
                "Số dư khả dụng seed phải >= " + WITHDRAW_AMOUNT + " để thực hiện rút tiền");

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();

        // Bước 3-5: Mở form, nhập số tiền, ngân hàng, số tài khoản và nhấn tiếp tục
        page.openCreateWithdrawalModal();
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Modal phải mở ở bước nhập thông tin 'Tạo yêu cầu rút tiền'");

        page.fillWithdrawalForm(WITHDRAW_AMOUNT.toPlainString(), BANK_NAME, ACCOUNT_NUMBER);
        page.clickProceedToConfirm();

        // Bước 6: Kiểm tra bước xem trước xác nhận
        page.waitForConfirmStep();
        String previewText = page.getModalText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(previewText.contains("xác nhận thông tin rút tiền"),
                "Phải chuyển sang bước 'Xác nhận thông tin rút tiền'");
        Assert.assertTrue(previewText.contains(BANK_NAME.toLowerCase(Locale.ROOT)),
                "Màn hình xem trước phải hiển thị đúng tên ngân hàng");
        Assert.assertTrue(previewText.contains(ACCOUNT_NUMBER),
                "Màn hình xem trước phải hiển thị đúng số tài khoản");
        Assert.assertTrue(previewText.contains("số dư khả dụng còn lại sau khi rút"),
                "Màn hình xem trước phải hiển thị số dư khả dụng còn lại sau khi rút");

        // Bước 7-8: Xác nhận gửi yêu cầu
        page.clickConfirmSubmit();
        page.waitUntilModalClosed();
        Assert.assertTrue(page.waitForSuccessToast(),
                "Hệ thống phải hiển thị thông báo tạo yêu cầu rút tiền thành công");
        Assert.assertTrue(page.getSuccessToastText().toLowerCase(Locale.ROOT).contains("thành công"),
                "Toast phải xác nhận tạo yêu cầu thành công, thực tế: " + page.getSuccessToastText());

        // Đối chiếu CSDL: tạo yêu cầu trạng thái PENDING, trừ số dư khả dụng, cộng số dư đang chờ rút
        int countAfter = countWithdrawalRequests(organizerEmail);
        WalletSnapshot after = getWalletSnapshot(organizerEmail);
        String latestStatus = getLatestWithdrawalStatus(organizerEmail);

        Assert.assertEquals(countAfter, countBefore + 1,
                "Số lượng yêu cầu rút tiền trong CSDL phải tăng thêm 1");
        Assert.assertEquals(latestStatus, "PENDING",
                "Yêu cầu rút tiền mới tạo phải có trạng thái 'PENDING' (Chờ duyệt)");
        Assert.assertEquals(after.availableBalance().compareTo(before.availableBalance().subtract(WITHDRAW_AMOUNT)), 0,
                "Số dư khả dụng phải bị trừ đúng " + WITHDRAW_AMOUNT);
        Assert.assertEquals(after.withdrawalPendingBalance().compareTo(before.withdrawalPendingBalance().add(WITHDRAW_AMOUNT)), 0,
                "Số dư đang chờ rút phải tăng đúng " + WITHDRAW_AMOUNT);
    }
}

