package com.eventhub.automation.tests.uc20_staff_management;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.EventStaffSectionPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC20_03_AssignCustomerPromotesRoleToStaffTest extends EventStaffTestSupport {

    @Test(description = "TC_UC20_03: Phân công tài khoản Khách hàng làm Staff tự động chuyển vai trò sang STAFF")
    public void testAssignCustomerPromotesRoleToStaff() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int eventId = seedEventForStaffManagement(organizerEmail, "Sự kiện Nâng Quyền Customer UC20", "APPROVED");
        String customerEmail = createTemporaryCustomerAccount();
        Assert.assertEquals(queryUserRole(customerEmail), "CUSTOMER",
                "Tài khoản ban đầu phải có vai trò CUSTOMER");

        loginAsOrganizer();

        EventStaffSectionPage staffSection = new EventStaffSectionPage(getDriver()).openForEvent(eventId);
        staffSection.assignStaffAndWaitSuccess(customerEmail);

        Assert.assertTrue(staffSection.hasStaffWithEmail(customerEmail),
                "Tài khoản Customer phải xuất hiện trong danh sách Staff của sự kiện");
        Assert.assertEquals(staffSection.getStatusTextForEmail(customerEmail), "Đang hoạt động");
        Assert.assertEquals(queryEventStaffStatus(eventId, customerEmail), "ACTIVE",
                "Bảng event_staffs phải ghi nhận phân công ACTIVE");
        Assert.assertEquals(queryUserRole(customerEmail), "STAFF",
                "Vai trò của tài khoản trong bảng users phải được tự động chuyển từ CUSTOMER sang STAFF");
    }
}

