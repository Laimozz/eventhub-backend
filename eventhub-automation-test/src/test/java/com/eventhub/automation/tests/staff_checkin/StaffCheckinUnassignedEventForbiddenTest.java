package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class StaffCheckinUnassignedEventForbiddenTest extends StaffCheckinTestSupport {

    @Test(description = "Chặn nhân viên chưa được phân công vào sự kiện thực hiện soát vé hoặc xem danh sách vé")
    public void testStaffCheckinUnassignedEventForbidden() {
        int unassignedEventId = findUnassignedEventId(ConfigurationManager.getStaffEmail());

        loginAsStaff();

        // 1. Mở trực tiếp trang sự kiện chưa được phân công -> giao diện báo lỗi từ chối truy cập
        StaffEventTicketsPage page = new StaffEventTicketsPage(getDriver()).openByEventId(unassignedEventId);
        String alertText = page.waitForErrorAlert();
        Assert.assertFalse(alertText.isBlank(),
                "Phải hiển thị thông báo lỗi khi nhân viên mở sự kiện không được phân công");

        // 2. Thử gửi yêu cầu soát vé cho sự kiện đó -> bị chặn với HTTP 403
        CheckInApiResult result = performCheckIn(unassignedEventId, "EH_ANY_TICKET");
        Assert.assertEquals(result.httpStatus(), 403,
                "Nhân viên chưa được phân công phải bị chặn (HTTP 403), thực tế: " + result.body());
        Assert.assertTrue(result.body().contains("chưa được phân công"),
                "Thông báo lỗi phải cho biết chưa được phân công, thực tế: " + result.body());
    }
}

