package automatesttasks.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Fluent Page Object for DuckDuckGo home and search results interactions.
 */
public class DuckDuckGoPage extends BasePage<DuckDuckGoPage> {
    private static final Duration RESULT_WAIT_TIMEOUT = Duration.ofSeconds(15);
    private static final By DUCKDUCKGO_LOGO = By.cssSelector("svg[aria-label='DuckDuckGo']");
    private static final By SEARCH_INPUT = By.name("q");
    private static final By RESULT_TITLE_LINKS = By.cssSelector("a[data-testid='result-title-a']");

    public DuckDuckGoPage(WebDriver driver, String duckDuckGoUrl) {
        super(driver, duckDuckGoUrl, RESULT_WAIT_TIMEOUT);
    }

    public boolean isDuckDuckGoLogoDisplayed() {
        return isDisplayed(DUCKDUCKGO_LOGO);
    }

    public DuckDuckGoPage searchFor(String searchQuery) {
        type(SEARCH_INPUT, searchQuery, Keys.ENTER);
        return this;
    }

    public String getResultLinkUrl(int resultNumber) {
        return getResultTitleLink(resultNumber).getAttribute("href");
    }

    public String getResultTitleText(int resultNumber) {
        return getResultTitleLink(resultNumber).getText();
    }

    private WebElement getResultTitleLink(int resultNumber) {
        if (resultNumber < 1) {
            throw new IllegalArgumentException("Result number must be positive");
        }
        return waitForMoreThanElements(RESULT_TITLE_LINKS, resultNumber - 1).get(resultNumber - 1);
    }
}
