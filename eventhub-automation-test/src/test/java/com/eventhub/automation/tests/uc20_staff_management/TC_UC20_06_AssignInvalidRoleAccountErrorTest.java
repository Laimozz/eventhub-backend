package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_06_AssignInvalidRoleAccountErrorTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_06: Từ chối phân công khi email không thuộc tài khoản Khách hàng hoặc Staff (ví dụ Admin / Organizer)")
    public void testAssignInvalidRoleAccountError() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String adminEmail = ConfigurationManager.getAdminEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Sai Vai Trò Staff UC20", "APPROVED");

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);

        // 1. Thử phân công tài khoản ADMIN
        staffSection.openAddStaffModal();
        staffSection.enterStaffEmail(adminEmail);
        staffSection.clickConfirmAssign();

        String adminError = staffSection.waitForModalError();
        Assert.assertFalse(adminError.isEmpty(),
                "Phải hiển thị thông báo lỗi khi phân công tài khoản Admin");

        // 2. Thử phân công tài khoản ORGANIZER
        staffSection.enterStaffEmail(organizerEmail);
        staffSection.clickConfirmAssign();

        String organizerError = staffSection.waitForModalError();
        Assert.assertFalse(organizerError.isEmpty(),
                "Phải hiển thị thông báo lỗi khi phân công tài khoản Organizer");
        Assert.assertEquals(countStaffsOfEvent(eventId), 0,
                "Không được thêm tài khoản Admin/Organizer vào bảng event_staffs");
    }
}

