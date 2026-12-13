package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import com.eventhub.automation.pages.StaffDispatchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_01_ViewStaffDispatchAndEventStaffListTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_01: Ban tổ chức truy cập 'Nhân viên soát vé', mở sự kiện và xem danh sách Staff đã phân công")
    public void testViewStaffDispatchAndEventStaffList() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Danh Sách Staff UC20", "APPROVED");

        loginAsOrganizer();

        // Bước 1: Mở trang "Nhân viên soát vé" (/organizer/staff-dispatch)
        StaffDispatchPage dispatchPage = new StaffDispatchPage(getDriver()).open();
        Assert.assertTrue(dispatchPage.isLoaded(), "Trang Phân công & Điều phối nhân viên soát vé phải hiển thị");

        // Bước 2: Mở tab quản lý Staff của sự kiện và phân công 1 Staff để kiểm tra đầy đủ cột + nút thao tác
        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        Assert.assertTrue(staffSection.isLoaded(), "Tab Quản trị Đội ngũ Soát vé phải hiển thị");
        Assert.assertTrue(staffSection.isAddStaffButtonDisplayed(), "Phải có nút '+ Phân công nhân viên mới'");

        staffSection.assignStaffAndWaitSuccess(staffEmail);

        Assert.assertTrue(staffSection.hasStaffWithEmail(staffEmail), "Bảng Staff phải hiển thị email nhân viên vừa phân công");
        Assert.assertEquals(staffSection.getStatusTextForEmail(staffEmail), "Đang hoạt động",
                "Nhân viên mới phân công phải có trạng thái 'Đang hoạt động'");
        Assert.assertTrue(staffSection.hasLockOrUnlockButtonForEmail(staffEmail),
                "Dòng nhân viên phải có nút Khóa / Mở khóa");
        Assert.assertTrue(staffSection.hasDeleteButtonForEmail(staffEmail),
                "Dòng nhân viên phải có nút Xóa (gỡ khỏi sự kiện)");
    }
}

