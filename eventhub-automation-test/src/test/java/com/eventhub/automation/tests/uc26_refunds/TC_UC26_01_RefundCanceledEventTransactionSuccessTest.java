package com.eventhub.automation.tests.uc26_refunds;

import com.eventhub.automation.pages.AdminRefundDetailPage;
import com.eventhub.automation.pages.AdminRefundsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC26_01_RefundCanceledEventTransactionSuccessTest extends RefundTestSupport {

    @Test(description = "TC_UC26_01: Admin chọn Sự kiện đã hủy, xem danh sách giao dịch cần hoàn và xác nhận hoàn tiền thành công cho một giao dịch")
    public void testRefundCanceledEventTransactionSuccess() {
        RefundableTarget target = prepareCanceledEventWithRefundablePayment();
        int customerNotifBefore = countNotificationsForUser(target.customerId());

        loginAsAdmin();

        // Bước 1-3: Mở "Sự kiện đã hủy" và chọn xem chi tiết sự kiện
        AdminRefundsPage listPage = new AdminRefundsPage(getDriver()).open();
        Assert.assertTrue(listPage.isLoaded(), "Trang Sự kiện đã hủy phải tải thành công");
        Assert.assertTrue(listPage.getCanceledEventsCount() > 0, "Phải hiển thị danh sách sự kiện đã hủy");

        listPage.openRefundDetailForEvent(target.eventId());
        AdminRefundDetailPage detailPage = new AdminRefundDetailPage(getDriver()).waitUntilLoaded();
        Assert.assertTrue(detailPage.isLoaded(), "Trang chi tiết hoàn tiền của sự kiện phải tải thành công");
        Assert.assertTrue(detailPage.getTransactionRowCount() > 0,
                "Phải hiển thị danh sách giao dịch cần hoàn tiền của sự kiện");

        // Bước 5-6: Chọn hoàn tiền cho giao dịch và xác nhận
        detailPage.openTransactionDetail(target.paymentId());
        Assert.assertTrue(detailPage.isRefundActionButtonDisplayed(),
                "Giao dịch chờ hoàn tiền phải hiển thị nút 'Hoàn tiền'");
        detailPage.clickRefundAndConfirm();

        Assert.assertTrue(detailPage.getDialogNoticeText().contains("Hoàn tiền thành công"),
                "Hệ thống phải thông báo hoàn tiền thành công, thực tế: " + detailPage.getDialogNoticeText());
        detailPage.closeDialog();

        // Kiểm tra giao diện cập nhật trạng thái "Đã hoàn tiền" và đối chiếu CSDL
        String rowText = detailPage.getTransactionStatusText(target.paymentId());
        Assert.assertTrue(rowText.contains("Đã hoàn tiền"),
                "Trạng thái giao dịch trên bảng phải cập nhật thành 'Đã hoàn tiền', thực tế: " + rowText);
        Assert.assertEquals(getRefundStatusByPaymentId(target.paymentId()), "COMPLETED",
                "Bảng refunds phải ghi nhận trạng thái COMPLETED cho giao dịch #" + target.paymentId());
        Assert.assertTrue(countNotificationsForUser(target.customerId()) > customerNotifBefore,
                "Hệ thống phải gửi thông báo hoàn tiền cho Khách hàng");
    }
}

