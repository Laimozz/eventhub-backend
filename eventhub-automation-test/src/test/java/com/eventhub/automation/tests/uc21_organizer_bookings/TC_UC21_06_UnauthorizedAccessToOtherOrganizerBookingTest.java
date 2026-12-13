package com.eventhub.automation.tests.uc21_organizer_bookings;

import com.eventhub.automation.config.ConfigurationManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC21_06_UnauthorizedAccessToOtherOrganizerBookingTest extends OrganizerBookingsTestSupport {

    @Test(description = "TC_UC21_06: Từ chối truy cập khi Ban tổ chức yêu cầu xem chi tiết booking không thuộc sự kiện của mình")
    public void testUnauthorizedAccessToOtherOrganizerBooking() {
        String currentOrganizer = ConfigurationManager.getOrganizerEmail();
        int otherOrganizerBookingId = findBookingIdOfAnotherOrganizer(currentOrganizer);

        loginAsOrganizer();

        // Gửi yêu cầu xem chi tiết booking của Organizer khác bằng phiên đăng nhập hiện tại
        int httpStatus = fetchOrganizerBookingDetailStatus(otherOrganizerBookingId);

        Assert.assertTrue(httpStatus == 403 || httpStatus == 404,
                "Hệ thống phải từ chối truy cập (403 Forbidden hoặc 404 Not Found) khi xem booking không thuộc sự kiện của Ban tổ chức, thực tế HTTP: "
                        + httpStatus);
    }
}

