package com.eventhub.automation.tests.staff_checkin;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.StaffEventTicketsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class StaffCheckinValidTicketSuccessTest extends StaffCheckinTestSupport {

    @Test(description = "Soát vé thành công với vé hợp lệ, chuyển trạng thái sang Đã sử dụng và cập nhật trên giao diện")
    public void testStaffCheckinValidTicketSuccess() {
        AssignedTicket ticket = findAssignedValidTicket(ConfigurationManager.getStaffEmail());

        loginAsStaff();
        StaffEventTicketsPage ticketsPage = new StaffEventTicketsPage(getDriver())
                .openByEventId(ticket.eventId())
                .waitUntilLoaded();

        // Thực hiện soát vé với mã vé hợp lệ
        CheckInApiResult result = performCheckIn(ticket.eventId(), ticket.ticketCode());
        Assert.assertEquals(result.httpStatus(), 200,
                "Soát vé hợp lệ phải trả về thành công (HTTP 200), thực tế: " + result.body());
        Assert.assertTrue(result.body().contains("Soát vé thành công"),
                "Phản hồi phải thông báo 'Soát vé thành công', thực tế: " + result.body());

        // Kiểm tra CSDL đã chuyển trạng thái vé sang USED
        Assert.assertEquals(getTicketStatus(ticket.ticketId()), "USED",
                "Trạng thái vé trong CSDL phải chuyển sang USED sau khi soát vé");

        // Tải lại trang quản lý vé sự kiện của Staff và lọc mục Đã check-in để kiểm tra hiển thị
        ticketsPage.openByEventId(ticket.eventId()).waitUntilLoaded();
        ticketsPage.filterByCheckedIn();
        ticketsPage.searchTicket(ticket.ticketCode());
        Assert.assertTrue(ticketsPage.getTicketListCount() >= 1,
                "Vé vừa check-in phải hiển thị trong danh sách 'Đã check-in' của sự kiện");
    }
}

