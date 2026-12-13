package com.eventhub.automation.tests.uc26_refunds;

import com.eventhub.automation.pages.AdminRefundDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC26_03_AlreadyRefundedTransactionRejectedTest extends RefundTestSupport {

    @Test(description = "TC_UC26_03: Giao dịch đã được hoàn tiền, hệ thống không cho hoàn lại và từ chối xử lý khi gửi yêu cầu hoàn trùng")
    public void testAlreadyRefundedTransactionRejected() {
        RefundableTarget target = prepareCanceledEventWithRefundablePayment();

        loginAsAdmin();
        AdminRefundDetailPage detailPage = new AdminRefundDetailPage(getDriver()).open(target.eventId());

        // Hoàn tiền lần đầu để giao dịch chuyển sang trạng thái COMPLETED
        detailPage.openTransactionDetail(target.paymentId());
        detailPage.clickRefundAndConfirm();
        detailPage.closeDialog();
        Assert.assertEquals(getRefundStatusByPaymentId(target.paymentId()), "COMPLETED",
                "Giao dịch phải ở trạng thái COMPLETED sau lần hoàn đầu tiên");

        // Mở lại chi tiết giao dịch đã hoàn tiền: nút "Hoàn tiền" phải không còn hiển thị
        detailPage.openTransactionDetail(target.paymentId());
        Assert.assertFalse(detailPage.isRefundActionButtonDisplayed(),
                "Giao dịch đã hoàn tiền (COMPLETED) không được hiển thị nút 'Hoàn tiền'");
        detailPage.closeDialog();

        // Gửi yêu cầu hoàn tiền trùng qua API: hệ thống phải từ chối xử lý (400/409)
        int httpStatus = postCompleteRefundStatus(target.paymentId());
        Assert.assertTrue(httpStatus == 400 || httpStatus == 409,
                "Hệ thống phải từ chối xử lý giao dịch đã hoàn tiền (HTTP 400 hoặc 409), thực tế: " + httpStatus);
    }
}

