package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.pages.CustomerHeaderComponent;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_01_OpenCloseAiChatbotTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_01: Khách chưa đăng nhập không thấy Chatbot; người dùng đăng nhập mở và đóng cửa sổ Chatbot AI")
    public void testOpenCloseAiChatbot() {
        // 1. Khi chưa đăng nhập (Guest): nút launcher Chatbot AI không hiển thị
        new CustomerHeaderComponent(getDriver()).openHome();
        AiChatbotComponent chatbot = new AiChatbotComponent(getDriver());
        Assert.assertFalse(chatbot.isLauncherDisplayed(),
                "Người dùng chưa đăng nhập không được thấy nút 'Hỏi EventHub AI'");

        // 2. Sau khi đăng nhập: nút launcher hiển thị và mở được cửa sổ chat
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.login(ConfigurationManager.getCustomerEmail(), ConfigurationManager.getCustomerPassword());
        Assert.assertTrue(chatbot.isLauncherDisplayed(),
                "Nút launcher 'Hỏi EventHub AI' phải hiển thị khi đã đăng nhập");

        chatbot.openChatbot();
        chatbot.waitUntilReady();
        Assert.assertTrue(chatbot.isPanelDisplayed(), "Cửa sổ Chatbot AI phải hiển thị sau khi click launcher");
        Assert.assertTrue(chatbot.getPanelTitle().contains("EventHub"), "Tiêu đề cửa sổ phải chứa 'EventHub AI'");

        // 3. Đóng bằng nút 'X'
        chatbot.closeChatbot();
        Assert.assertFalse(chatbot.isPanelDisplayed(), "Cửa sổ Chatbot AI phải đóng lại sau khi click nút 'X'");

        // 4. Mở lại và đóng bằng phím Escape
        chatbot.openChatbot();
        Assert.assertTrue(chatbot.isPanelDisplayed(), "Cửa sổ Chatbot AI phải mở lại thành công");
        chatbot.closeByEscape();
        Assert.assertFalse(chatbot.isPanelDisplayed(), "Cửa sổ Chatbot AI phải đóng lại sau khi nhấn phím Escape");
    }
}
