package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.pages.AiChatbotComponent;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_06_MaximizeMinimizeChatbotTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_06: Phóng to và thu nhỏ cửa sổ Chatbot AI (Mở rộng / Thu nhỏ)")
    public void testMaximizeMinimizeChatbot() {
        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();

        // 1. Ban đầu ở kích thước thường
        Assert.assertFalse(chatbot.isExpanded(), "Cửa sổ chat ban đầu không được ở trạng thái phóng to");

        // 2. Phóng to
        chatbot.toggleExpand();
        Assert.assertTrue(chatbot.isExpanded(), "Cửa sổ chat phải chuyển sang trạng thái phóng to");

        // 3. Thu nhỏ về kích thước mặc định
        chatbot.toggleExpand();
        Assert.assertFalse(chatbot.isExpanded(), "Cửa sổ chat phải trở lại kích thước mặc định");
    }
}
