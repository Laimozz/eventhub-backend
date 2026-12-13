package com.eventhub.automation.tests.uc23_withdrawal;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.OrganizerWalletPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;

public class TC_UC23_01_ViewWalletBalanceAndFilterHistoryTest extends WithdrawalTestSupport {

    @Test(description = "TC_UC23_01: Ban tổ chức xem thông tin ví (số dư khả dụng, tổng đã rút), lịch sử rút tiền và lọc theo trạng thái")
    public void testViewWalletBalanceAndFilterHistory() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        WalletSnapshot dbWallet = getWalletSnapshot(organizerEmail);
        int dbTotalRequests = countWithdrawalRequests(organizerEmail);
        int dbPendingRequests = countWithdrawalRequestsByStatus(organizerEmail, "PENDING");

        Assert.assertTrue(dbWallet.availableBalance().compareTo(BigDecimal.ZERO) > 0,
                "Seed Organizer phải có số dư khả dụng lớn hơn 0");

        loginAsOrganizer();
        OrganizerWalletPage page = new OrganizerWalletPage(getDriver()).open();
        Assert.assertTrue(page.isLoaded(), "Trang Doanh thu & Quản lý số dư phải tải thành công");
        Assert.assertEquals(page.getMetricCardCount(), 4,
                "Trang phải hiển thị đủ 4 thẻ chỉ số tài chính (Chờ xác nhận, Khả dụng, Đang chờ rút, Tổng đã rút)");

        String availableUi = page.getAvailableBalanceText();
        String totalWithdrawnUi = page.getTotalWithdrawnText();
        Assert.assertFalse(availableUi.isBlank() || availableUi.startsWith("0 "),
                "Số dư khả dụng trên UI phải lớn hơn 0, thực tế: " + availableUi);
        Assert.assertFalse(totalWithdrawnUi.isBlank(),
                "Tổng tiền đã rút phải hiển thị trên UI");

        Assert.assertEquals(page.getHistoryRowCount(), dbTotalRequests,
                "Số dòng lịch sử yêu cầu rút tiền trên UI phải khớp tổng số yêu cầu trong CSDL");

        // Lọc theo trạng thái "Chờ duyệt" (PENDING)
        page.filterHistoryByStatusLabel("Chờ duyệt");
        Assert.assertEquals(page.getHistoryRowCount(), dbPendingRequests,
                "Số dòng khi lọc tab 'Chờ duyệt' phải khớp số yêu cầu PENDING trong CSDL");

        // Quay lại tab "Tất cả"
        page.filterHistoryByStatusLabel("Tất cả");
        Assert.assertEquals(page.getHistoryRowCount(), dbTotalRequests,
                "Quay lại tab 'Tất cả' phải khôi phục đủ tổng số yêu cầu rút tiền");
    }
}

