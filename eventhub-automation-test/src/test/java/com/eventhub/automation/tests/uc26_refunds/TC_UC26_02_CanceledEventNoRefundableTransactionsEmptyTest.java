package com.eventhub.automation.tests.uc26_refunds;

import com.eventhub.automation.pages.AdminRefundDetailPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC26_02_CanceledEventNoRefundableTransactionsEmptyTest extends RefundTestSupport {

    @Test(description = "TC_UC26_02: Sự kiện đã hủy không còn giao dịch nào cần hoàn tiền, hệ thống hiển thị danh sách trống")
    public void testCanceledEventNoRefundableTransactionsEmpty() {
        int emptyCanceledEventId = findCanceledEventWithoutRefundablePayments();

        loginAsAdmin();
        AdminRefundDetailPage detailPage = new AdminRefundDetailPage(getDriver()).open(emptyCanceledEventId);

        Assert.assertTrue(detailPage.isLoaded(), "Trang chi tiết hoàn tiền của sự kiện phải tải thành công");
        Assert.assertEquals(detailPage.getTransactionRowCount(), 0,
                "Sự kiện không có giao dịch cần hoàn tiền phải hiển thị 0 dòng");
        Assert.assertTrue(detailPage.isEmptyTransactionsDisplayed(),
                "Phải hiển thị thông báo danh sách hoàn tiền trống");
        Assert.assertTrue(detailPage.getEmptyTransactionsText().contains("Chưa có hồ sơ hoàn tiền"),
                "Nội dung trạng thái trống phải nêu 'Chưa có hồ sơ hoàn tiền', thực tế: " + detailPage.getEmptyTransactionsText());
    }
}

