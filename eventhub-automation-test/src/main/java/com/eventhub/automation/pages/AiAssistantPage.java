package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho trang Trợ lý dữ liệu AI của Ban tổ chức (/organizer/ai-assistant - AiAssistantPage.tsx).
 */
public class AiAssistantPage extends BasePage {

    private final By pageTitle = By.xpath("//h1[contains(., 'Trợ lý dữ liệu AI')]");
    private final By sidebar = By.cssSelector("aside[aria-label='Lịch sử trò chuyện']");
    private final By newConversationBtn = By.xpath("//aside[@aria-label='Lịch sử trò chuyện']//button[contains(., 'Cuộc trò chuyện mới')]");
    private final By quotaBanner = By.cssSelector("aside[aria-label='Lịch sử trò chuyện'] p[class*='quota']");
    private final By conversationItems = By.cssSelector("aside[aria-label='Lịch sử trò chuyện'] nav button[class*='item']");

    private final By chatSection = By.cssSelector("section[aria-label='Khung trò chuyện']");
    private final By questionInput = By.cssSelector("textarea[aria-label='Câu hỏi cho trợ lý AI']");
    private final By sendButton = By.cssSelector("button[aria-label='Gửi câu hỏi']");

    private final By typingIndicator = By.cssSelector("span[aria-label='Trợ lý đang trả lời']");
    private final By messageRows = By.cssSelector("section[aria-label='Khung trò chuyện'] div[class*='row']");
    private final By assistantBubbles = By.cssSelector("section[aria-label='Khung trò chuyện'] div[class*='row']:not([class*='userRow']) div[class*='bubble']");
    private final By failedBubbles = By.cssSelector("section[aria-label='Khung trò chuyện'] div[class*='failedBubble']");
    private final By answerLabels = By.cssSelector("section[aria-label='Khung trò chuyện'] span[class*='label']");
    private final By sqlResultTables = By.cssSelector("section[aria-label='Khung trò chuyện'] div[class*='wrapper'] table");
    private final By sqlToggleButtons = By.cssSelector("section[aria-label='Khung trò chuyện'] button[class*='sqlToggle']");
    private final By sqlPreBlocks = By.cssSelector("section[aria-label='Khung trò chuyện'] pre[class*='sql']");
    private final By pageErrorAlert = By.cssSelector("section[aria-label='Khung trò chuyện'] p[role='alert']");

    public AiAssistantPage(WebDriver driver) {
        super(driver);
    }

    public AiAssistantPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/ai-assistant");
        return waitUntilLoaded();
    }

    public AiAssistantPage waitUntilLoaded() {
        waitForVisibility(pageTitle);
        waitForVisibility(sidebar);
        waitForVisibility(chatSection);
        waitForVisibility(questionInput);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(pageTitle) && isDisplayed(sidebar) && isDisplayed(chatSection) && isDisplayed(questionInput);
    }

    public boolean isNewConversationButtonDisplayed() {
        return isDisplayed(newConversationBtn);
    }

    public boolean isQuotaBannerDisplayed() {
        return !findElementsInstant(quotaBanner).isEmpty() && findElementsInstant(quotaBanner).get(0).isDisplayed();
    }

    public String getQuotaBannerText() {
        return waitForVisibility(quotaBanner).getText().trim();
    }

    public boolean waitForQuotaBanner(Duration timeout) {
        return Boolean.TRUE.equals(waitInstant(timeout, d -> !d.findElements(quotaBanner).isEmpty()));
    }

    public int getConversationCount() {
        return findElementsInstant(conversationItems).size();
    }

    public int getMessageRowCount() {
        return findElementsInstant(messageRows).size();
    }

    public void typeQuestion(String text) {
        WebElement el = waitForVisibility(questionInput);
        highlightElement(el);
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    public void pressEnterInInput() {
        WebElement el = waitForVisibility(questionInput);
        el.sendKeys(Keys.ENTER);
    }

    public boolean isSendButtonEnabled() {
        return waitForVisibility(sendButton).isEnabled();
    }

    public void sendQuestion(String question) {
        int beforeAssistantCount = findElementsInstant(assistantBubbles).size();
        typeQuestion(question);
        click(sendButton);
        waitInstant(Duration.ofSeconds(90), d -> d.findElements(typingIndicator).isEmpty()
                && d.findElements(assistantBubbles).size() > beforeAssistantCount);
    }

    public String getLastAssistantMessageText() {
        List<WebElement> bubbles = findElementsInstant(assistantBubbles);
        if (bubbles.isEmpty()) {
            return "";
        }
        return bubbles.get(bubbles.size() - 1).getText().trim();
    }

    public boolean hasFailedAssistantBubble() {
        return !findElementsInstant(failedBubbles).isEmpty();
    }

    public String getLastAnswerLabel() {
        List<WebElement> labels = findElementsInstant(answerLabels);
        if (labels.isEmpty()) {
            return "";
        }
        return labels.get(labels.size() - 1).getText().trim();
    }

    public boolean hasSqlResultTable() {
        return !findElementsInstant(sqlResultTables).isEmpty();
    }

    public boolean hasSqlToggleButton() {
        return !findElementsInstant(sqlToggleButtons).isEmpty();
    }

    public String revealAndGetLastSql() {
        List<WebElement> toggles = findElementsInstant(sqlToggleButtons);
        if (toggles.isEmpty()) {
            return "";
        }
        WebElement lastToggle = toggles.get(toggles.size() - 1);
        highlightElement(lastToggle);
        if ("false".equals(lastToggle.getAttribute("aria-expanded"))) {
            lastToggle.click();
        }
        waitInstant(Duration.ofSeconds(5), d -> !d.findElements(sqlPreBlocks).isEmpty());
        List<WebElement> pres = findElementsInstant(sqlPreBlocks);
        return pres.isEmpty() ? "" : pres.get(pres.size() - 1).getText().trim();
    }

    public boolean hasPageErrorAlert() {
        return !findElementsInstant(pageErrorAlert).isEmpty();
    }
}

