package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_04_QuickPromptSendTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_04: Gửi câu hỏi gợi ý nhanh (Quick Prompt), nhận phản hồi AI và lưu vào CSDL")
    public void testQuickPromptSend() {
        String email = ConfigurationManager.getCustomerEmail();
        int conversationsBefore = AiChatTestData.countConversations(email, "CUSTOMER");

        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        // Nhấp vào thẻ gợi ý đầu tiên "01 Khám phá sự kiện"
        chatbot.clickPromptByIndex(0);
        chatbot.waitForUserMessage();

        Assert.assertTrue(chatbot.isUserMessageDisplayed(),
                "Tin nhắn từ Quick Prompt phải xuất hiện trong khung chat");
        String userMessage = chatbot.getLastUserMessageText();
        Assert.assertTrue(userMessage.contains("sự kiện") || userMessage.contains("bán vé"),
                "Nội dung tin nhắn phải khớp câu hỏi gợi ý 'Khám phá sự kiện'");

        // Chờ trợ lý AI phản hồi hoàn tất
        chatbot.waitForAssistantMessage();
        Assert.assertTrue(chatbot.isAssistantMessageDisplayed(),
                "Trợ lý AI phải phản hồi câu hỏi của người dùng");
        Assert.assertFalse(chatbot.getLastAssistantMessageText().isEmpty(),
                "Nội dung câu trả lời của trợ lý AI không được rỗng");

        // Xác nhận hội thoại mới đã được lưu trong CSDL (đúng +1 hội thoại, không tạo trùng)
        Assert.assertEquals(AiChatTestData.countConversations(email, "CUSTOMER"), conversationsBefore + 1,
                "Gửi 1 câu hỏi gợi ý phải lưu chính xác thêm 1 cuộc hội thoại mới vào bảng ai_conversations");
    }
}
