package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_02_AssignExistingStaffSuccessTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_02: Phân công thành công tài khoản Staff hiện có vào sự kiện đã duyệt")
    public void testAssignExistingStaffSuccess() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Phân Công Staff UC20", "APPROVED");

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        Assert.assertEquals(staffSection.getStaffRowCount(), 0, "Sự kiện mới tạo ban đầu chưa có Staff nào");

        staffSection.assignStaffAndWaitSuccess(staffEmail);

        Assert.assertTrue(staffSection.isNoticeDisplayed(), "Phải hiển thị thông báo phân công thành công");
        Assert.assertTrue(staffSection.hasStaffWithEmail(staffEmail),
                "Tài khoản Staff phải xuất hiện trong danh sách sau khi phân công");
        Assert.assertEquals(staffSection.getStatusTextForEmail(staffEmail), "Đang hoạt động");
        Assert.assertEquals(queryEventStaffStatus(eventId, staffEmail), "ACTIVE",
                "Bảng event_staffs phải lưu bản ghi phân công với status = 'ACTIVE'");
    }
}

