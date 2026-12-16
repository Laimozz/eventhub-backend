package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class StaffCheckinInvalidOrWrongEventTicketRejectedTest extends StaffCheckinTestSupport {

    @Test(description = "Từ chối soát vé khi mã vé không tồn tại hoặc thuộc sự kiện khác")
    public void testStaffCheckinInvalidOrWrongEventTicketRejected() {
        AssignedTicket ticket = findAssignedValidTicket(ConfigurationManager.getStaffEmail());
        String otherEventTicketCode = findTicketCodeOfAnotherEvent(ticket.eventId());

        loginAsStaff();
        new StaffEventTicketsPage(getDriver()).openByEventId(ticket.eventId()).waitUntilLoaded();

        // 1. Mã vé giả / không tồn tại
        CheckInApiResult fakeResult = performCheckIn(ticket.eventId(), "EH_KHONG_TON_TAI_99999");
        Assert.assertEquals(fakeResult.httpStatus(), 404,
                "Mã vé không tồn tại phải trả về 404, thực tế: " + fakeResult.body());
        Assert.assertTrue(fakeResult.body().contains("Không tìm thấy vé hợp lệ"),
                "Phải báo không tìm thấy vé hợp lệ, thực tế: " + fakeResult.body());

        // 2. Mã vé thật nhưng thuộc sự kiện khác
        if (otherEventTicketCode != null) {
            CheckInApiResult wrongEventResult = performCheckIn(ticket.eventId(), otherEventTicketCode);
            Assert.assertEquals(wrongEventResult.httpStatus(), 404,
                    "Vé của sự kiện khác phải bị từ chối (404), thực tế: " + wrongEventResult.body());
            Assert.assertTrue(wrongEventResult.body().contains("không thuộc sự kiện này"),
                    "Phải báo vé không thuộc sự kiện này, thực tế: " + wrongEventResult.body());
        }
    }
}

