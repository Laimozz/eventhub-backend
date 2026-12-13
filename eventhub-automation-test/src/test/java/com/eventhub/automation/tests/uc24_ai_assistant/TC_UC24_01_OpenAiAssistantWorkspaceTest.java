package com.eventhub.automation.tests.uc24_ai_assistant;

import com.eventhub.automation.pages.AiAssistantPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC_UC24_01_OpenAiAssistantWorkspaceTest extends AiAssistantTestSupport {

    @Test(description = "TC_UC24_01: Ban tổ chức mở Trợ lý dữ liệu AI, hiển thị danh sách hội thoại, khung chat và ô nhập câu hỏi")
    public void testOpenAiAssistantWorkspace() {
        loginAsOrganizer();

        AiAssistantPage page = new AiAssistantPage(getDriver()).open();
        Assert.assertTrue(page.isLoaded(),
                "Trang Trợ lý dữ liệu AI phải hiển thị đầy đủ tiêu đề, thanh lịch sử hội thoại, khung chat và ô nhập câu hỏi");
        Assert.assertTrue(page.isNewConversationButtonDisplayed(),
                "Thanh bên phải hiển thị nút 'Cuộc trò chuyện mới'");
        Assert.assertTrue(page.waitForQuotaBanner(Duration.ofSeconds(10)),
                "Thanh bên phải hiển thị thông tin hạn mức token tháng này từ AI service");
        Assert.assertFalse(page.hasPageErrorAlert(),
                "Không được có thông báo lỗi kết nối AI service khi mở trang");
    }
}

