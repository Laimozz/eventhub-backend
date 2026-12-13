package com.eventhub.automation.tests.uc24_ai_assistant;

import com.eventhub.automation.pages.AiAssistantPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TC_UC24_03_SubmitEmptyQuestionBlockedTest extends AiAssistantTestSupport {

    @Test(description = "TC_UC24_03: Ban tổ chức gửi câu hỏi trống hoặc toàn khoảng trắng, hệ thống không gửi câu hỏi")
    public void testSubmitEmptyQuestionBlocked() {
        loginAsOrganizer();
        AiAssistantPage page = new AiAssistantPage(getDriver()).open();
        int initialMessages = page.getMessageRowCount();

        // Trường hợp 1: Ô nhập trống hoàn toàn
        page.typeQuestion("");
        Assert.assertFalse(page.isSendButtonEnabled(),
                "Nút Gửi câu hỏi phải bị vô hiệu hóa khi ô nhập trống");
        page.pressEnterInInput();
        Assert.assertEquals(page.getMessageRowCount(), initialMessages,
                "Nhấn Enter khi ô nhập trống không được gửi câu hỏi");

        // Trường hợp 2: Ô nhập chỉ chứa khoảng trắng
        page.typeQuestion("     ");
        Assert.assertFalse(page.isSendButtonEnabled(),
                "Nút Gửi câu hỏi phải bị vô hiệu hóa khi câu hỏi chỉ chứa khoảng trắng");
        page.pressEnterInInput();
        Assert.assertEquals(page.getMessageRowCount(), initialMessages,
                "Nhấn Enter khi câu hỏi chỉ chứa khoảng trắng không được gửi câu hỏi");
    }
}

