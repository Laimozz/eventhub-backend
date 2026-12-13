package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_08_SearchStaffInEventListTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_08: Tìm kiếm nhân viên theo email/tên trong danh sách Staff của sự kiện")
    public void testSearchStaffInEventList() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        String staffEmail = ConfigurationManager.getStaffEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Tìm Kiếm Staff UC20", "APPROVED");

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        staffSection.assignStaffAndWaitSuccess(staffEmail);

        // 1. Tìm đúng email -> hiển thị nhân viên tương ứng
        staffSection.searchStaff(staffEmail);
        Assert.assertEquals(staffSection.getStaffRowCount(), 1, "Tìm kiếm đúng email phải hiển thị 1 nhân viên");
        Assert.assertTrue(staffSection.hasStaffWithEmail(staffEmail));

        // 2. Tìm từ khóa không tồn tại -> hiển thị thông báo không tìm thấy
        staffSection.searchStaff("KhongTonTai_UC20_XYZ");
        Assert.assertEquals(staffSection.getStaffRowCount(), 0, "Từ khóa không khớp phải trả về 0 dòng");
        Assert.assertTrue(staffSection.getEmptyTableMessage().contains("Không tìm thấy nhân viên phù hợp"),
                "Phải hiển thị thông báo không tìm thấy nhân viên phù hợp");
    }
}

