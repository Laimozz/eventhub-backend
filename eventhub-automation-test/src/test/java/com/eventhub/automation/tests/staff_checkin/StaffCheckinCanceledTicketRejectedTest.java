package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class StaffCheckinCanceledTicketRejectedTest extends StaffCheckinTestSupport {

    @Test(description = "Từ chối soát vé khi vé đã bị hủy")
    public void testStaffCheckinCanceledTicketRejected() {
        AssignedTicket ticket = findAssignedValidTicket(ConfigurationManager.getStaffEmail());
        setTicketStatus(ticket.ticketId(), "CANCELLED");

        loginAsStaff();
        new StaffEventTicketsPage(getDriver()).openByEventId(ticket.eventId()).waitUntilLoaded();

        CheckInApiResult result = performCheckIn(ticket.eventId(), ticket.ticketCode());
        Assert.assertEquals(result.httpStatus(), 400,
                "Vé đã bị hủy phải bị từ chối khi soát vé (HTTP 400), thực tế: " + result.body());
        Assert.assertTrue(result.body().contains("đã bị hủy"),
                "Thông báo lỗi phải cho biết vé đã bị hủy, thực tế: " + result.body());
        Assert.assertEquals(getTicketStatus(ticket.ticketId()), "CANCELLED",
                "Trạng thái vé đã hủy không được thay đổi");
    }
}

