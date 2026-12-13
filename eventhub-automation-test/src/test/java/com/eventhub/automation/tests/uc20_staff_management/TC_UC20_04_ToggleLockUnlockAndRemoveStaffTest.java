package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_04_ToggleLockUnlockAndRemoveStaffTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_04: Khóa, mở khóa quyền soát vé và xóa nhân viên khỏi sự kiện")
    public void testToggleLockUnlockAndRemoveStaff() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Khóa Mở Xóa Staff UC20", "APPROVED");

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        staffSection.assignStaffAndWaitSuccess(staffEmail);

        // 1. Khóa quyền soát vé
        staffSection.clickLockForEmail(staffEmail);
        Assert.assertEquals(staffSection.getStatusTextForEmail(staffEmail), "Đã khóa",
                "Sau khi khóa, trạng thái trên UI phải chuyển thành 'Đã khóa'");
        Assert.assertEquals(queryEventStaffStatus(eventId, staffEmail), "LOCKED",
                "Bảng event_staffs phải cập nhật status = 'LOCKED'");

        // 2. Mở khóa quyền soát vé
        staffSection.clickUnlockForEmail(staffEmail);
        Assert.assertEquals(staffSection.getStatusTextForEmail(staffEmail), "Đang hoạt động",
                "Sau khi mở khóa, trạng thái trên UI phải quay lại 'Đang hoạt động'");
        Assert.assertEquals(queryEventStaffStatus(eventId, staffEmail), "ACTIVE",
                "Bảng event_staffs phải cập nhật status = 'ACTIVE'");

        // 3. Xóa (gỡ) nhân viên khỏi sự kiện
        staffSection.clickDeleteAndConfirmForEmail(staffEmail);
        Assert.assertFalse(staffSection.hasStaffWithEmail(staffEmail),
                "Nhân viên sau khi xóa không được hiển thị trong danh sách");
        Assert.assertNull(queryEventStaffStatus(eventId, staffEmail),
                "Bản ghi phân công phải bị xóa khỏi bảng event_staffs");
    }
}

