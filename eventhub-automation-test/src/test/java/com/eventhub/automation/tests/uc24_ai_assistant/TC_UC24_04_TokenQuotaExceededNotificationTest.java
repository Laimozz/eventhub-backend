package com.eventhub.automation.tests.uc24_ai_assistant;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiAssistantPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Locale;

public class TC_UC24_04_TokenQuotaExceededNotificationTest extends AiAssistantTestSupport {

    @Test(description = "TC_UC24_04: Hết hạn mức token, hệ thống thông báo đã dùng hết lượt hỏi")
    public void testTokenQuotaExceededNotification() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        exhaustMonthlyTokenQuota(organizerEmail);

        loginAsOrganizer();
        AiAssistantPage page = new AiAssistantPage(getDriver()).open();

        Assert.assertTrue(page.waitForQuotaBanner(Duration.ofSeconds(10)),
                "Thanh bên phải hiển thị trạng thái hạn mức token");
        String quotaText = page.getQuotaBannerText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(quotaText.contains("hết token"),
                "Banner hạn mức phải báo đã hết token tháng này, thực tế: " + quotaText);

        // Thử gửi câu hỏi khi đã hết hạn mức token
        page.sendQuestion("Tổng doanh thu của tôi trong tháng này là bao nhiêu?");
        Assert.assertFalse(page.hasFailedAssistantBubble(),
                "AI service phải trả phản hồi quota_exceeded hợp lệ thay vì lỗi mạng");

        String label = page.getLastAnswerLabel().toLowerCase(Locale.ROOT);
        String reply = page.getLastAssistantMessageText().toLowerCase(Locale.ROOT);
        Assert.assertTrue(label.contains("hết token") || reply.contains("hết") || reply.contains("token") || reply.contains("hạn mức"),
                "Hệ thống phải thông báo đã dùng hết lượt hỏi/token. Label: '" + label + "', Nội dung: '" + reply + "'");
        Assert.assertFalse(page.hasSqlResultTable(),
                "Không được thực thi truy vấn SQL khi đã hết hạn mức token");
    }
}

