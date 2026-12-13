package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_07_AssignStaffToPendingOrCanceledEventRejectedTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_07: Từ chối phân công Staff khi sự kiện chưa được duyệt (PENDING_APPROVAL) hoặc đã bị hủy (CANCELED)")
    public void testAssignStaffToPendingOrCanceledEventRejected() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        int pendingEventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Chờ Duyệt UC20", "PENDING_APPROVAL");
        int canceledEventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Đã Hủy UC20", "CANCELED");

        loginAsOrganizer();

        // 1. Sự kiện chưa được duyệt (PENDING_APPROVAL)
        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(pendingEventId);
        staffSection.openAddStaffModal();
        staffSection.enterStaffEmail(staffEmail);
        staffSection.clickConfirmAssign();
        String pendingError = staffSection.waitForModalError();
        Assert.assertFalse(pendingError.isEmpty(),
                "Phải hiển thị thông báo từ chối phân công cho sự kiện chưa được duyệt");
        Assert.assertEquals(countStaffsOfEvent(pendingEventId), 0,
                "Không được lưu phân công cho sự kiện PENDING_APPROVAL");

        // 2. Sự kiện đã bị hủy (CANCELED)
        staffSection.openForEvent(canceledEventId);
        staffSection.openAddStaffModal();
        staffSection.enterStaffEmail(staffEmail);
        staffSection.clickConfirmAssign();
        String canceledError = staffSection.waitForModalError();
        Assert.assertFalse(canceledError.isEmpty(),
                "Phải hiển thị thông báo từ chối phân công cho sự kiện đã hủy");
        Assert.assertEquals(countStaffsOfEvent(canceledEventId), 0,
                "Không được lưu phân công cho sự kiện CANCELED");
    }
}

