package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC23_07_CancelAtConfirmationStepNoRequestCreatedTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_07: Ban tổ chức hủy ở bước xem trước xác nhận, hệ thống không tạo yêu cầu rút tiền và giữ nguyên số dư")
    public void testCancelAtConfirmationStepNoRequestCreated() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        WalletSnapshot before = getWalletSnapshot(organizerEmail);
        int countBefore = countWithdrawalRequests(organizerEmail);

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        page.openCreateWithdrawalModal();

        // Nhập thông tin hợp lệ và đi tới bước xem trước xác nhận
        page.fillWithdrawalForm("200000", "Techcombank", "19031234567890");
        page.clickProceedToConfirm();
        page.waitForConfirmStep();
        Assert.assertTrue(page.getModalTitle().contains("Xác nhận thông tin rút tiền"),
                "Phải đang ở bước xem trước xác nhận");

        // Nhấn 'Quay lại sửa' rồi đóng modal mà không xác nhận gửi
        page.clickModalCancelOrBack();
        Assert.assertTrue(page.getModalTitle().contains("Tạo yêu cầu rút tiền"),
                "Nhấn 'Quay lại sửa' phải quay về bước nhập thông tin");
        page.clickModalCloseX();
        Assert.assertFalse(page.isModalOpen(), "Modal phải đóng lại hoàn toàn");

        // Đối chiếu CSDL: không tạo yêu cầu mới, số dư khả dụng và đang chờ rút giữ nguyên
        WalletSnapshot after = getWalletSnapshot(organizerEmail);
        Assert.assertEquals(countWithdrawalRequests(organizerEmail), countBefore,
                "Không được tạo yêu cầu rút tiền khi hủy ở bước xác nhận");
        Assert.assertEquals(after.availableBalance().compareTo(before.availableBalance()), 0,
                "Số dư khả dụng phải giữ nguyên không bị trừ");
        Assert.assertEquals(after.withdrawalPendingBalance().compareTo(before.withdrawalPendingBalance()), 0,
                "Số dư đang chờ rút phải giữ nguyên");
    }
}

