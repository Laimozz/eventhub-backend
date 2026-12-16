package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ExplorePage extends BasePage {
    private final By searchInput = By.cssSelector("input[placeholder*='Tìm kiếm']");
    private final By loadingIndicator = By.xpath("//div[contains(text(), 'Đang tải danh sách sự kiện')]");
    private final By resultsCountSpan = By.xpath("//h1[contains(text(), 'Kết quả tìm kiếm')]/following-sibling::p//span");
    private final By eventCards = By.cssSelector("div[class*='grid'] > article, article[class*='card'], article[class*='eventCard'], div[class*='grid'] > a");
    private final By emptyState = By.xpath("//h3[contains(text(), 'Không tìm thấy sự kiện nào')]");
    private final By applyFilterButton = By.xpath("//button[contains(., 'Áp dụng bộ lọc')]");
    private final By resetFilterButton = By.xpath("//button[contains(., 'Xóa bộ lọc')]");

    // Bộ lọc nhanh thời gian
    private final By timeAllRadio = By.xpath("//div[contains(@class,'timeGrid')]//label[contains(., 'Tất cả')]");
    private final By timeTodayRadio = By.xpath("//div[contains(@class,'timeGrid')]//label[contains(., 'Hôm nay')]");
    private final By timeThisWeekRadio = By.xpath("//div[contains(@class,'timeGrid')]//label[contains(., 'Tuần này')]");
    private final By timeThisMonthRadio = By.xpath("//div[contains(@class,'timeGrid')]//label[contains(., 'Tháng này')]");
    private final By fromDateInput = By.xpath("//label[normalize-space()='Từ ngày']/following-sibling::input[@type='date']");
    private final By toDateInput = By.xpath("//label[normalize-space()='Đến ngày']/following-sibling::input[@type='date']");

    // Bộ lọc thành phố & sắp xếp
    private final By citySelect = By.cssSelector("aside select");
    private final By sortSelect = By.cssSelector("div[class*='sortWrapper'] select");

    public ExplorePage(WebDriver driver) {
        super(driver);
    }

    public ExplorePage open() {
        open(ConfigurationManager.getBaseUrl() + "/customer/explore");
        return waitUntilLoaded();
    }

    public ExplorePage openWithFilter(String queryString) {
        open(ConfigurationManager.getBaseUrl() + "/customer/explore?" + queryString);
        return waitUntilLoaded();
    }

    public ExplorePage waitUntilLoaded() {
        waitForVisibility(resultsCountSpan);
        waitForInvisibility(loadingIndicator);
        return this;
    }

    public void search(String keyword) {
        WebElement input = waitForVisibility(searchInput);
        highlightElement(input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        input.clear();
        if (keyword != null && !keyword.isEmpty()) {
            input.sendKeys(keyword);
        }
        delay();
        input.sendKeys(Keys.ENTER);
        delay();
    }

    public int getTotalResultsCount() {
        String raw = getText(resultsCountSpan).replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0 : Integer.parseInt(raw);
    }

    public int getEventCardCount() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            return driver.findElements(eventCards).size();
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
    }

    public int getEventCardsCount() {
        return getEventCardCount();
    }

    public List<String> getEventTitles() {
        List<String> titles = new ArrayList<>();
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);
            for (WebElement card : driver.findElements(eventCards)) {
                List<WebElement> headings = card.findElements(By.cssSelector("h2, h3"));
                if (!headings.isEmpty()) {
                    titles.add(headings.get(0).getText().trim());
                } else {
                    titles.add(card.getText().trim());
                }
            }
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigurationManager.getImplicitWait()));
        }
        return titles;
    }

    public void selectCategory(String categoryName) {
        By categoryLabel = By.xpath("//div[contains(@class,'categoryList')]//label[.//span[normalize-space()='" + categoryName + "']]");
        click(categoryLabel);
    }

    public void selectCityOption(String city) {
        WebElement selectElem = waitForVisibility(citySelect);
        highlightElement(selectElem);
        new Select(selectElem).selectByVisibleText(city);
        delay();
    }

    public void selectCity(String city) {
        selectCityOption(city);
        clickApplyFilter();
    }

    public void selectQuickTimeOption(String time) {
        if ("today".equalsIgnoreCase(time)) {
            click(timeTodayRadio);
        } else if ("this_week".equalsIgnoreCase(time)) {
            click(timeThisWeekRadio);
        } else if ("this_month".equalsIgnoreCase(time)) {
            click(timeThisMonthRadio);
        } else {
            click(timeAllRadio);
        }
    }

    public void filterByQuickTime(String time) {
        selectQuickTimeOption(time);
        clickApplyFilter();
    }

    public void enterDateRange(String fromIso, String toIso) {
        setDateInput(fromDateInput, fromIso);
        setDateInput(toDateInput, toIso);
    }

    private void setDateInput(By locator, String isoDate) {
        WebElement elem = waitForVisibility(locator);
        highlightElement(elem);
        ((JavascriptExecutor) driver).executeScript(
                "var el = arguments[0];" +
                "var val = arguments[1];" +
                "var lastVal = el.value;" +
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                "setter.call(el, val);" +
                "if (el._valueTracker) { el._valueTracker.setValue(lastVal); }" +
                "el.dispatchEvent(new Event('input', { bubbles: true }));" +
                "el.dispatchEvent(new Event('change', { bubbles: true }));",
                elem, isoDate);
        delay();
    }

    public void selectSort(String value) {
        WebElement selectElem = waitForVisibility(sortSelect);
        highlightElement(selectElem);
        new Select(selectElem).selectByValue(value);
        delay();
        waitUntilLoaded();
    }

    public boolean isChipDisplayed(String text) {
        By chipLocator = By.xpath("//div[contains(@class,'activeFilters')]//div[contains(@class,'chip') and contains(., '" + text + "')]");
        return isDisplayed(chipLocator);
    }

    public boolean waitForChip(String text) {
        By chipLocator = By.xpath("//div[contains(@class,'activeFilters')]//div[contains(@class,'chip') and contains(., '" + text + "')]");
        waitForVisibility(chipLocator);
        return true;
    }

    public void clickRemoveChip(String ariaLabel) {
        By btnLocator = By.cssSelector("button[aria-label='" + ariaLabel + "']");
        click(btnLocator);
        waitUntilLoaded();
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(emptyState);
    }

    public boolean waitForEmptyState() {
        waitForVisibility(emptyState);
        return true;
    }

    public void clickFirstEventCard() {
        waitForVisibility(eventCards);
        WebElement firstCard = driver.findElements(eventCards).get(0);
        highlightElement(firstCard);
        delay();
        try {
            WebElement link = firstCard.findElement(By.tagName("a"));
            link.click();
        } catch (Exception e) {
            firstCard.click();
        }
        delay();
    }

    public void clickApplyFilter() {
        click(applyFilterButton);
        waitUntilLoaded();
    }

    public void clickResetFilter() {
        click(resetFilterButton);
        waitUntilLoaded();
    }
}
