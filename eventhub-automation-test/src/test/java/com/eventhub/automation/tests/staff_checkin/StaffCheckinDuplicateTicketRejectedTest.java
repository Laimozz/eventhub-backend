package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class StaffCheckinDuplicateTicketRejectedTest extends StaffCheckinTestSupport {

    @Test(description = "Từ chối soát vé khi vé đã được check-in trước đó (chống dùng lại vé)")
    public void testStaffCheckinDuplicateTicketRejected() {
        AssignedTicket ticket = findAssignedValidTicket(ConfigurationManager.getStaffEmail());

        loginAsStaff();
        new StaffEventTicketsPage(getDriver()).openByEventId(ticket.eventId()).waitUntilLoaded();

        // Lần 1: Soát vé hợp lệ thành công
        CheckInApiResult first = performCheckIn(ticket.eventId(), ticket.ticketCode());
        Assert.assertEquals(first.httpStatus(), 200, "Lần soát vé đầu tiên phải thành công");

        // Lần 2: Quét lại chính vé đó -> hệ thống phải từ chối
        CheckInApiResult second = performCheckIn(ticket.eventId(), ticket.ticketCode());
        Assert.assertEquals(second.httpStatus(), 400,
                "Quét lại vé đã check-in phải bị từ chối (HTTP 400), thực tế: " + second.body());
        Assert.assertTrue(second.body().contains("đã được soát vào cổng"),
                "Thông báo lỗi phải cho biết vé đã được soát vào cổng trước đó, thực tế: " + second.body());
    }
}

