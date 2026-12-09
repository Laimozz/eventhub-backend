package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_08_NewConversationResetTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_08: Tạo hội thoại mới (Hội thoại mới) làm sạch khung chat nhưng vẫn giữ hội thoại cũ trong lịch sử")
    public void testNewConversationReset() {
        String email = ConfigurationManager.getOrganizerEmail();
        String title = "Hội thoại cũ trước khi tạo mới";
        int conversationId = AiChatTestData.seedConversation(email, "ORGANIZER", title, 2);

        AiChatbotComponent chatbot = loginAndOpenChatbot(email, ConfigurationManager.getOrganizerPassword());

        // 1. Mở hội thoại cũ từ lịch sử
        chatbot.openHistory();
        chatbot.selectHistoryItemByTitle(title);
        chatbot.waitForUserMessage();
        Assert.assertTrue(chatbot.isUserMessageDisplayed(), "Tin nhắn hội thoại cũ phải hiển thị trước khi tạo mới");
        Assert.assertTrue(chatbot.isAssistantMessageDisplayed(), "Phản hồi hội thoại cũ phải hiển thị trước khi tạo mới");

        // 2. Nhấp nút 'Hội thoại mới' (+)
        chatbot.clickNewChat();

        // 3. Khung chat trở về màn hình chào mừng, không còn tin nhắn cũ
        Assert.assertTrue(chatbot.isWelcomeDisplayed(),
                "Sau khi tạo hội thoại mới, khung chat phải trở về màn hình chào mừng");
        Assert.assertFalse(chatbot.isUserMessageDisplayed(),
                "Tin nhắn người dùng của hội thoại cũ không được hiển thị trong hội thoại mới");
        Assert.assertFalse(chatbot.isAssistantMessageDisplayed(),
                "Tin nhắn trợ lý của hội thoại cũ không được hiển thị trong hội thoại mới");

        // 4. Hội thoại cũ vẫn còn nguyên trong CSDL
        Assert.assertTrue(AiChatTestData.conversationExists(conversationId),
                "Tạo hội thoại mới không được xóa hội thoại cũ khỏi lịch sử");
    }
}
