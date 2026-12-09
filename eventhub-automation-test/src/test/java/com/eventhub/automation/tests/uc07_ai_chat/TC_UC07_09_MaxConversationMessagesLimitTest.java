package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_09_MaxConversationMessagesLimitTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_09: Chặn gửi thêm tin nhắn khi hội thoại đã đạt giới hạn 100 tin nhắn (50 lượt trao đổi)")
    public void testMaxConversationMessagesLimit() {
        String email = ConfigurationManager.getCustomerEmail();
        String title = "Hội thoại đạt giới hạn 100 tin";
        int conversationId = AiChatTestData.seedConversation(email, "CUSTOMER", title, 100);

        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        // 1. Mở hội thoại đã có đúng 100 tin nhắn
        chatbot.openHistory();
        chatbot.selectHistoryItemByTitle(title);
        chatbot.waitForUserMessage();
        Assert.assertEquals(chatbot.getUserMessageCount() + chatbot.getAssistantMessageCount(), 100,
                "Hội thoại phải hiển thị đủ 100 tin nhắn");

        // 2. Thử gửi thêm tin nhắn thứ 101
        String extraQuestion = "Cho tôi hỏi thêm về sự kiện âm nhạc cuối tuần?";
        chatbot.enterQuestion(extraQuestion);
        chatbot.clickSend();

        // 3. Backend trả về lỗi giới hạn 50 lượt trao đổi, không lưu thêm tin nhắn
        String errorText = chatbot.waitForErrorBanner();
        Assert.assertTrue(errorText.contains("50 lượt trao đổi") || errorText.contains("hội thoại mới"),
                "Phải hiển thị thông báo hội thoại đã đạt giới hạn 50 lượt trao đổi, thực tế: " + errorText);
        Assert.assertEquals(chatbot.getQuestionInputText(), extraQuestion,
                "Câu hỏi chưa gửi được phải được giữ lại trong ô nhập");
        Assert.assertEquals(AiChatTestData.countMessages(conversationId), 100,
                "Không được lưu thêm tin nhắn vào hội thoại đã đầy 100 tin");
    }
}

