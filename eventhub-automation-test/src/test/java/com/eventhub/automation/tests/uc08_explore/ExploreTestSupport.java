package com.eventhub.automation.tests.uc08_explore;

import com.eventhub.automation.BaseTest;
import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Các bước dùng chung cho kịch bản UC08 - Tìm kiếm và lọc sự kiện. */
public abstract class ExploreTestSupport extends BaseTest {

    protected WebDriverWait explicitWait() {
        WebDriverWait w = new WebDriverWait(getDriver(), Duration.ofSeconds(ConfigurationManager.getExplicitWait()));
        w.ignoring(StaleElementReferenceException.class);
        return w;
    }
}

