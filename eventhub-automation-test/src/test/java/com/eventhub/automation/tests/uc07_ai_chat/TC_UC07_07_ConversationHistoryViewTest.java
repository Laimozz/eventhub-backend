package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_07_ConversationHistoryViewTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_07: Xem lịch sử hội thoại, mở lại hội thoại cũ và xóa hội thoại khỏi lịch sử")
    public void testConversationHistoryView() {
        String email = ConfigurationManager.getCustomerEmail();
        String title = "Hội thoại kiểm thử lịch sử UC07";
        int conversationId = AiChatTestData.seedConversation(email, "CUSTOMER", title, 4);

        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        // 1. Mở danh sách Lịch sử hội thoại
        chatbot.openHistory();
        Assert.assertTrue(chatbot.isHistoryDisplayed(), "Giao diện lịch sử hội thoại phải được hiển thị");
        Assert.assertTrue(chatbot.getHistoryItemsCount() >= 1, "Danh sách lịch sử phải chứa hội thoại đã lưu");

        // 2. Chọn mở lại hội thoại cũ -> hiển thị đầy đủ 2 câu hỏi + 2 câu trả lời
        chatbot.selectHistoryItemByTitle(title);
        chatbot.waitForUserMessage();
        Assert.assertFalse(chatbot.isHistoryDisplayed(), "Sau khi chọn hội thoại phải chuyển về khung chat");
        Assert.assertEquals(chatbot.getUserMessageCount(), 2, "Phải tải đủ 2 tin nhắn người dùng từ lịch sử");
        Assert.assertEquals(chatbot.getAssistantMessageCount(), 2, "Phải tải đủ 2 tin nhắn trợ lý từ lịch sử");

        // 3. Mở lại lịch sử và xóa hội thoại -> biến mất khỏi UI và CSDL
        chatbot.openHistory();
        chatbot.deleteHistoryItemByTitle(title);
        Assert.assertFalse(AiChatTestData.conversationExists(conversationId),
                "Hội thoại đã xóa phải bị xóa khỏi bảng ai_conversations trong CSDL");

        // 4. Quay lại giao diện trò chuyện -> trở về màn hình chào mừng
        chatbot.clickBackToChat();
        Assert.assertFalse(chatbot.isHistoryDisplayed(), "Giao diện lịch sử phải đóng khi quay lại khung chat");
        Assert.assertTrue(chatbot.isWelcomeDisplayed(),
                "Khi hội thoại đang mở bị xóa, khung chat phải quay về màn hình chào mừng");
    }
}
