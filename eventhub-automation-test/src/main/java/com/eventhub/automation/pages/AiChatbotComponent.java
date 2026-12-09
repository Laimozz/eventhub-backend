package com.eventhub.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object cho widget Chatbot EventHub AI (AiChatbot.tsx).
 */
public class AiChatbotComponent extends BasePage {

    // Launcher Floating Button
    private final By launcherButton = By.cssSelector("button[class*='launcher'], button[aria-controls='eventhub-ai']");

    // Chatbot Dialog Panel
    private final By aiPanel = By.id("eventhub-ai");
    private final By panelTitle = By.id("eventhub-ai-title");
    private final By scopeLabel = By.cssSelector("div[class*='scope']");
    private final By statusSubtitle = By.cssSelector("#eventhub-ai header p");

    // Header Action Buttons
    private final By btnNewChat = By.cssSelector("button[aria-label='Hội thoại mới']");
    private final By btnHistory = By.cssSelector("button[aria-label='Lịch sử hội thoại']");
    private final By btnExpand = By.cssSelector("button[aria-label='Mở rộng'], button[aria-label='Thu nhỏ']");
    private final By btnClose = By.cssSelector("button[aria-label='Đóng trợ lý']");

    // Welcome Screen & Quick Prompts
    private final By welcomeBox = By.cssSelector("div[class*='welcome']");
    private final By welcomeTitle = By.cssSelector("div[class*='welcome'] h3");
    private final By promptButtons = By.cssSelector("div[class*='prompts'] button");

    // Messages Area
    private final By userMessages = By.cssSelector("article[class*='userMessage']");
    private final By assistantMessages = By.cssSelector("article[class*='assistantMessage']");
    private final By thinkingIndicator = By.cssSelector("div[class*='thinking']");

    // Error Banner
    private final By errorBanner = By.cssSelector("#eventhub-ai div[role='alert']");
    private final By btnCloseAndRetry = By.xpath("//section[@id='eventhub-ai']//div[@role='alert']//button[normalize-space()='Đóng và thử lại']");

    // Composer Input & Send Button
    private final By questionTextarea = By.id("eventhub-ai-question");
    private final By btnSend = By.cssSelector("button[aria-label='Gửi câu hỏi']");

    // History View
    private final By historyView = By.cssSelector("div[class*='history']");
    private final By btnBackToChat = By.cssSelector("button[aria-label='Quay lại trò chuyện']");
    private final By historyItems = By.cssSelector("div[class*='historyItem']");

    public AiChatbotComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isLauncherDisplayed() {
        return isDisplayed(launcherButton);
    }

    public void waitForLauncher() {
        waitForVisibility(launcherButton);
    }

    public void openChatbot() {
        if (!isPanelDisplayed()) {
            click(launcherButton);
            waitForVisibility(aiPanel);
        }
    }

    /** Chờ chatbot tải xong trạng thái sẵn sàng (textarea không còn disabled do đang tải metadata). */
    public void waitUntilReady() {
        new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(200))
                .until(d -> {
                    try {
                        WebElement el = d.findElement(questionTextarea);
                        return el.isDisplayed() && el.isEnabled();
                    } catch (Exception e) {
                        return false;
                    }
                });
    }

    public void closeChatbot() {
        if (isPanelDisplayed()) {
            click(btnClose);
            waitForInvisibility(aiPanel);
        }
    }

    public void closeByEscape() {
        if (isPanelDisplayed()) {
            WebElement panel = driver.findElement(aiPanel);
            panel.sendKeys(Keys.ESCAPE);
            waitForInvisibility(aiPanel);
        }
    }

    public boolean isPanelDisplayed() {
        return isDisplayed(aiPanel);
    }

    public String getPanelTitle() {
        return getText(panelTitle);
    }

    public String getStatusSubtitle() {
        return getText(statusSubtitle);
    }

    public String getScopeLabel() {
        return getText(scopeLabel);
    }

    public boolean isWelcomeDisplayed() {
        return isDisplayed(welcomeBox);
    }

    public String getWelcomeTitle() {
        return getText(welcomeTitle);
    }

    public int getPromptButtonsCount() {
        return driver.findElements(promptButtons).size();
    }

    public void clickPromptByIndex(int index) {
        List<WebElement> prompts = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(promptButtons));
        if (index >= 0 && index < prompts.size()) {
            WebElement prompt = prompts.get(index);
            highlightElement(prompt);
            try {
                prompt.click();
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", prompt);
            }
            delay();
        }
    }

    public void enterQuestion(String question) {
        type(questionTextarea, question);
    }

    public void clickSend() {
        click(btnSend);
    }

    public boolean isSendButtonEnabled() {
        try {
            WebElement btn = driver.findElement(btnSend);
            return btn.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public String getQuestionInputText() {
        try {
            WebElement textarea = driver.findElement(questionTextarea);
            String val = textarea.getAttribute("value");
            return val == null ? "" : val;
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isUserMessageDisplayed() {
        return isDisplayed(userMessages);
    }

    public int getUserMessageCount() {
        return driver.findElements(userMessages).size();
    }

    public int getAssistantMessageCount() {
        return driver.findElements(assistantMessages).size();
    }

    public WebElement waitForUserMessage() {
        return waitForVisibility(userMessages);
    }

    /** Chờ trợ lý AI phản hồi (OpenRouter timeout 45s nên chờ tối đa 60s). */
    public WebElement waitForAssistantMessage() {
        WebDriverWait aiWait = new WebDriverWait(driver, Duration.ofSeconds(60), Duration.ofMillis(300));
        return aiWait.until(ExpectedConditions.visibilityOfElementLocated(assistantMessages));
    }

    public boolean isAssistantMessageDisplayed() {
        return isDisplayed(assistantMessages);
    }

    public String getLastAssistantMessageText() {
        List<WebElement> list = driver.findElements(assistantMessages);
        if (list.isEmpty()) return "";
        WebElement last = list.get(list.size() - 1);
        highlightElement(last);
        return last.getText().trim();
    }

    public String getLastUserMessageText() {
        List<WebElement> list = driver.findElements(userMessages);
        if (list.isEmpty()) return "";
        return list.get(list.size() - 1).getText().trim();
    }

    public boolean isThinkingDisplayed() {
        return isDisplayed(thinkingIndicator);
    }

    public String waitForErrorBanner() {
        WebElement banner = new WebDriverWait(driver, Duration.ofSeconds(15), Duration.ofMillis(200))
                .until(ExpectedConditions.visibilityOfElementLocated(errorBanner));
        highlightElement(banner);
        return banner.getText().trim();
    }

    public boolean isCloseAndRetryButtonDisplayed() {
        return isDisplayed(btnCloseAndRetry);
    }

    public void clickCloseAndRetry() {
        click(btnCloseAndRetry);
        waitForInvisibility(aiPanel);
    }

    public void clickNewChat() {
        click(btnNewChat);
        waitForVisibility(welcomeBox);
    }

    public void openHistory() {
        click(btnHistory);
        waitForVisibility(historyView);
    }

    public boolean isHistoryDisplayed() {
        return isDisplayed(historyView);
    }

    public int getHistoryItemsCount() {
        return driver.findElements(historyItems).size();
    }

    public void selectHistoryItemByTitle(String title) {
        By itemButton = By.xpath("//div[contains(@class, 'historyItem')]//button[contains(., '" + title + "')]");
        click(itemButton);
        waitForInvisibility(historyView);
    }

    public void deleteHistoryItemByTitle(String title) {
        By itemRow = By.xpath(
                "//div[contains(@class, 'historyItem')][.//strong[contains(normalize-space(.), '" + title + "')]]");
        By deleteIcon = By.xpath(
                "//div[contains(@class, 'historyItem')][.//strong[contains(normalize-space(.), '" + title
                        + "')]]//button[contains(@aria-label, 'Xóa hội thoại')]");
        click(deleteIcon);
        By confirmDelete = By.xpath(
                "//div[contains(@class, 'historyItem')][.//strong[contains(normalize-space(.), '" + title
                        + "')]]//button[normalize-space()='Xóa']");
        click(confirmDelete);
        new WebDriverWait(driver, Duration.ofSeconds(10), Duration.ofMillis(200))
                .until(ExpectedConditions.invisibilityOfElementLocated(itemRow));
    }

    public void clickBackToChat() {
        click(btnBackToChat);
        waitForInvisibility(historyView);
    }

    public void toggleExpand() {
        click(btnExpand);
    }

    public boolean isExpanded() {
        try {
            WebElement panel = driver.findElement(aiPanel);
            String className = panel.getAttribute("class");
            return className != null && className.contains("expanded");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Giả lập lỗi HTTP từ API Chatbot AI (ví dụ 503 khi gọi /api/ai/chat hoặc /api/ai/status)
     * mà không cần tắt backend.
     */
    public void mockApiError(String urlFragment, int statusCode, String message) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("""
                var target = arguments[0];
                var code = arguments[1];
                var msg = arguments[2];
                if (!window.__origAiXhrOpen) {
                    window.__origAiXhrOpen = XMLHttpRequest.prototype.open;
                    window.__origAiXhrSend = XMLHttpRequest.prototype.send;
                }
                XMLHttpRequest.prototype.open = function(method, url) {
                    this.__aiMockUrl = url;
                    return window.__origAiXhrOpen.apply(this, arguments);
                };
                XMLHttpRequest.prototype.send = function() {
                    if (this.__aiMockUrl && this.__aiMockUrl.indexOf(target) !== -1) {
                        var xhr = this;
                        setTimeout(function() {
                            var body = JSON.stringify({ message: msg });
                            Object.defineProperty(xhr, 'readyState', { configurable: true, value: 4 });
                            Object.defineProperty(xhr, 'status', { configurable: true, value: code });
                            Object.defineProperty(xhr, 'statusText', { configurable: true, value: 'Error' });
                            Object.defineProperty(xhr, 'responseText', { configurable: true, value: body });
                            Object.defineProperty(xhr, 'response', { configurable: true, value: body });
                            xhr.getAllResponseHeaders = function() { return 'content-type: application/json\\r\\n'; };
                            xhr.dispatchEvent(new Event('readystatechange'));
                            xhr.dispatchEvent(new Event('load'));
                            xhr.dispatchEvent(new Event('loadend'));
                        }, 50);
                        return;
                    }
                    return window.__origAiXhrSend.apply(this, arguments);
                };
                """, urlFragment, statusCode, message);
    }
}
