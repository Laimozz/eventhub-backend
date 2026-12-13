package com.eventhub.automation.tests.uc24_ai_assistant;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiAssistantPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class TC_UC24_02_AskAnalyticsQuestionAndSaveHistoryTest extends AiAssistantTestSupport {

    private static final String ANALYTICS_QUESTION = "Sự kiện nào của tôi bán được nhiều vé nhất?";

    @Test(description = "TC_UC24_02: Ban tổ chức gửi câu hỏi phân tích dữ liệu, nhận câu trả lời kèm bảng kết quả SELECT và lưu lịch sử hội thoại")
    public void testAskAnalyticsQuestionAndSaveHistory() {
        String organizerEmail = ConfigurationManager.getOrganizerEmail();
        int conversationsBefore = countOrganizerAiConversations(organizerEmail);

        loginAsOrganizer();
        AiAssistantPage page = new AiAssistantPage(getDriver()).open();

        page.sendQuestion(ANALYTICS_QUESTION);

        Assert.assertFalse(page.hasFailedAssistantBubble(),
                "AI service không được trả về lỗi kết nối hoặc lỗi thực thi");
        String reply = page.getLastAssistantMessageText();
        Assert.assertFalse(reply.isBlank(), "Trợ lý AI phải hiển thị nội dung câu trả lời");
        Assert.assertTrue(page.hasSqlResultTable() || page.hasSqlToggleButton(),
                "Câu trả lời phân tích phải đi kèm bảng kết quả hoặc câu truy vấn SQL");

        if (page.hasSqlToggleButton()) {
            String sql = page.revealAndGetLastSql().trim().toUpperCase(Locale.ROOT);
            Assert.assertTrue(sql.startsWith("SELECT") || sql.startsWith("WITH"),
                    "Câu lệnh sinh ra phải là truy vấn chỉ đọc SELECT/WITH, thực tế: " + sql);
        }

        int conversationsAfter = countOrganizerAiConversations(organizerEmail);
        Assert.assertEquals(conversationsAfter, conversationsBefore + 1,
                "Hội thoại mới phải được lưu vào bảng ai_conversations trong CSDL");
    }
}

