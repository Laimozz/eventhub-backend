package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_05_ManualMessageSendTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_05: Nhập câu hỏi thủ công, nhận phản hồi từ trợ lý AI và làm sạch ô nhập")
    public void testManualMessageSend() {
        String email = ConfigurationManager.getCustomerEmail();
        int conversationsBefore = AiChatTestData.countConversations(email, "CUSTOMER");

        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        String question = "Hướng dẫn tôi cách xem lại vé điện tử sau khi đặt vé thành công?";
        chatbot.enterQuestion(question);
        Assert.assertTrue(chatbot.isSendButtonEnabled(),
                "Nút gửi phải được kích hoạt sau khi nhập câu hỏi hợp lệ");

        chatbot.clickSend();
        chatbot.waitForUserMessage();

        Assert.assertTrue(chatbot.getLastUserMessageText().contains(question),
                "Tin nhắn người dùng phải hiển thị đúng nội dung đã nhập");
        Assert.assertEquals(chatbot.getQuestionInputText(), "",
                "Ô nhập câu hỏi phải được làm sạch sau khi gửi");

        chatbot.waitForAssistantMessage();
        Assert.assertTrue(chatbot.isAssistantMessageDisplayed(),
                "Trợ lý AI phải phản hồi câu hỏi thủ công");
        Assert.assertFalse(chatbot.getLastAssistantMessageText().isEmpty(),
                "Câu trả lời của trợ lý AI phải có nội dung");
        Assert.assertEquals(AiChatTestData.countConversations(email, "CUSTOMER"), conversationsBefore + 1,
                "Hội thoại thủ công phải được lưu vào CSDL");
    }
}
