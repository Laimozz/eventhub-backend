package com.eventhub.automation.tests.uc07_ai_chat;

import com.eventhub.automation.config.ConfigurationManager;
import com.eventhub.automation.pages.AiChatbotComponent;
import com.eventhub.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC07_10_AiServiceErrorAndRetryTest extends AiChatTestSupport {

    @Test(description = "TC_UC07_10: Xử lý khi dịch vụ AI gặp sự cố (hiển thị thông báo lỗi, giữ lại câu hỏi và nút 'Đóng và thử lại')")
    public void testAiServiceErrorAndRetry() {
        // Phần 1: Lỗi khi gửi câu hỏi (/api/ai/chat trả 503) -> hiển thị thông báo lỗi và giữ lại câu hỏi
        AiChatbotComponent chatbot = loginAsCustomerAndOpenChatbot();
        String serviceErrorMsg = "Trợ lý AI tạm thời quá tải. Vui lòng thử lại sau.";
        chatbot.mockApiError("/api/ai/chat", 503, serviceErrorMsg);

        String question = "Có sự kiện nào diễn ra vào cuối tuần không?";
        chatbot.enterQuestion(question);
        chatbot.clickSend();

        String errorBanner = chatbot.waitForErrorBanner();
        Assert.assertTrue(errorBanner.contains(serviceErrorMsg),
                "Phải hiển thị thông báo lỗi từ dịch vụ AI, thực tế: " + errorBanner);
        Assert.assertEquals(chatbot.getQuestionInputText(), question,
                "Khi gửi lỗi, câu hỏi phải được giữ lại trong ô nhập để người dùng thử lại");
        Assert.assertFalse(chatbot.isAssistantMessageDisplayed(),
                "Không được hiển thị phản hồi trợ lý khi API trả lỗi");

        // Phần 2: Lỗi ngay khi mở cửa sổ chat (/api/ai/status trả 503) -> hiển thị nút 'Đóng và thử lại'
        chatbot.closeChatbot();
        getDriver().navigate().refresh();
        AiChatbotComponent freshChatbot = new AiChatbotComponent(getDriver());
        freshChatbot.waitForLauncher();
        Assert.assertTrue(freshChatbot.isLauncherDisplayed(), "Nút launcher phải hiển thị sau khi tải lại trang");
        freshChatbot.mockApiError("/api/ai/status", 503, "Không thể kết nối tới dịch vụ AI.");

        freshChatbot.openChatbot();
        String initError = freshChatbot.waitForErrorBanner();
        Assert.assertTrue(initError.contains("Không thể kết nối tới dịch vụ AI."),
                "Phải hiển thị thông báo lỗi khởi tạo AI, thực tế: " + initError);
        Assert.assertTrue(freshChatbot.isCloseAndRetryButtonDisplayed(),
                "Phải hiển thị nút 'Đóng và thử lại' khi không tải được trạng thái trợ lý AI");

        freshChatbot.clickCloseAndRetry();
        Assert.assertFalse(freshChatbot.isPanelDisplayed(),
                "Nhấn 'Đóng và thử lại' phải đóng cửa sổ Chatbot AI");
    }
}

