package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.pages.AiChatbotComponent;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_03_EmptyMessageValidationTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_03: Chặn gửi tin nhắn khi ô nhập trống hoặc chỉ chứa khoảng trắng")
    public void testEmptyMessageValidation() {
        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        // 1. Ô nhập rỗng ban đầu -> nút gửi bị vô hiệu hóa
        Assert.assertFalse(chatbot.isSendButtonEnabled(),
                "Nút gửi câu hỏi phải bị vô hiệu hóa khi ô nhập trống");

        // 2. Nhập toàn khoảng trắng -> nút gửi vẫn bị vô hiệu hóa
        chatbot.enterQuestion("     ");
        Assert.assertFalse(chatbot.isSendButtonEnabled(),
                "Nút gửi câu hỏi phải bị vô hiệu hóa khi chỉ nhập khoảng trắng");

        // 3. Không phát sinh tin nhắn trong khung chat
        Assert.assertFalse(chatbot.isUserMessageDisplayed(),
                "Khung chat không được phát sinh tin nhắn khi dữ liệu rỗng");
    }
}
