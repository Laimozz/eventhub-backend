package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_02_RoleWelcomePromptsTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_02: Hiển thị không gian vai trò, lời chào và 4 câu hỏi gợi ý nhanh (Quick Prompts) theo vai trò")
    public void testRoleWelcomePrompts() {
        // 1. Vai trò Khách hàng (Customer)
        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();
        Assert.assertTrue(chatbot.getScopeLabel().contains("Khách hàng"),
                "Huy hiệu vai trò của Customer phải hiển thị 'Khách hàng'");
        Assert.assertTrue(chatbot.isWelcomeDisplayed(), "Màn hình chào mừng phải hiển thị khi chưa có tin nhắn");
        Assert.assertTrue(chatbot.getWelcomeTitle().contains("Trải nghiệm tiếp theo"),
                "Tiêu đề chào mừng của Customer phải đúng nội dung");
        Assert.assertEquals(chatbot.getPromptButtonsCount(), 4,
                "Customer phải có đủ 4 thẻ câu hỏi gợi ý nhanh");

        // 2. Đăng xuất Customer rồi đăng nhập Nhà tổ chức (Organizer)
        chatbot.closeChatbot();
        com.eventhub.automation.pages.CustomerHeaderComponent header =
                new com.eventhub.automation.pages.CustomerHeaderComponent(getDriver());
        header.clickLogoutMenuItem();
        header.confirmLogout();
        chatbot = loginAndOpenChatbot(
                ConfigurationManager.getOrganizerEmail(),
                ConfigurationManager.getOrganizerPassword());
        Assert.assertTrue(chatbot.getScopeLabel().contains("Nhà tổ chức"),
                "Huy hiệu vai trò của Organizer phải hiển thị 'Nhà tổ chức'");
        Assert.assertTrue(chatbot.getWelcomeTitle().contains("Cùng tạo nên"),
                "Tiêu đề chào mừng của Organizer phải đúng nội dung");
        Assert.assertEquals(chatbot.getPromptButtonsCount(), 4,
                "Organizer phải có đủ 4 thẻ câu hỏi gợi ý nhanh");
    }
}
