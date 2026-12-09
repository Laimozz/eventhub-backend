package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.pages.LoginPage;
import com.eventhub.automation.utils.AiChatTestData;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Lớp nền cho bộ test UC07 - Trò chuyện cùng Chatbot AI.
 * Tự động ghi nhận mốc ai_conversations trước mỗi test và dọn sạch hội thoại phát sinh sau test.
 */
public abstract class AiChatTestSupport extends BaseTest {

    private int conversationBaselineId;

    @BeforeMethod(alwaysRun = true)
    public void captureAiConversationBaseline() {
        conversationBaselineId = AiChatTestData.getMaxConversationId();
    }

    @AfterMethod(alwaysRun = true)
    public void cleanupAiConversations() {
        if (ConfigurationManager.isDbRollbackEnabled() && conversationBaselineId >= 0) {
            AiChatTestData.deleteConversationsAfter(conversationBaselineId);
        }
    }

    protected AiChatbotComponent loginAndOpenChatbot(String email, String password) {
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(email, password);
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/login"),
                "Đăng nhập thất bại với tài khoản " + email);
        AiChatbotComponent chatbot = new AiChatbotComponent(getDriver());
        chatbot.openChatbot();
        chatbot.waitUntilReady();
        return chatbot;
    }

    protected AiChatbotComponent loginAsCustomerAndOpenChatbot() {
        return loginAndOpenChatbot(
                ConfigurationManager.getCustomerEmail(),
                ConfigurationManager.getCustomerPassword());
    }
}

