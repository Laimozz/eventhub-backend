package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_05_AssignNonExistentEmailErrorTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_05: Từ chối phân công khi nhập email chưa tồn tại trong hệ thống")
    public void testAssignNonExistentEmailError() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Email Không Tồn Tại UC20", "APPROVED");
        String fakeEmail = "khongtontai_uc20_" + System.currentTimeMillis() + "@eventhub.test";

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        staffSection.openAddStaffModal();
        staffSection.enterStaffEmail(fakeEmail);
        staffSection.clickConfirmAssign();

        String errorMsg = staffSection.waitForModalError();
        Assert.assertTrue(staffSection.isModalOpen(), "Modal phải giữ mở để Ban tổ chức sửa lại email");
        Assert.assertFalse(errorMsg.isEmpty(), "Phải hiển thị thông báo lỗi khi email không tồn tại trong hệ thống");
        Assert.assertEquals(countStaffsOfEvent(eventId), 0,
                "Không được thêm bản ghi nào vào event_staffs khi email không tồn tại");
    }
}

