package automatesttasks.pages;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base class for fluent Page Objects backed by explicit {@link WebDriverWait} helpers.
 *
 * @param <T> concrete page subtype returned by fluent actions
 */
public abstract class BasePage<T extends BasePage<T>> {
    protected static final Duration DEFAULT_WAIT_TIMEOUT = Duration.ofSeconds(10);

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    private final String pageUrl;

    protected BasePage(WebDriver driver, String pageUrl) {
        this(driver, pageUrl, DEFAULT_WAIT_TIMEOUT);
    }

    protected BasePage(WebDriver driver, String pageUrl, Duration waitTimeout) {
        this.driver = Objects.requireNonNull(driver, "driver must not be null");
        if (pageUrl == null || pageUrl.isBlank()) {
            throw new IllegalArgumentException("Page URL must not be blank");
        }
        this.pageUrl = pageUrl;
        this.wait = new WebDriverWait(this.driver, Objects.requireNonNull(waitTimeout, "waitTimeout must not be null"));
    }

    @SuppressWarnings("unchecked")
    protected final T self() {
        return (T) this;
    }

    public T open() {
        driver.get(pageUrl);
        return self();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected List<WebElement> waitForElementCount(By locator, int expectedCount) {
        return wait.until(ExpectedConditions.numberOfElementsToBe(locator, expectedCount));
    }

    protected List<WebElement> waitForMoreThanElements(By locator, int minimumExclusive) {
        return wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(locator, minimumExclusive));
    }

    protected void click(By locator) {
        waitForClickable(locator).click();
    }

    protected void type(By locator, CharSequence... keys) {
        waitForClickable(locator).sendKeys(keys);
    }

    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected String waitForNonBlankVisibleText(By locator) {
        return waitForVisibleText(locator, text -> !text.isBlank());
    }

    protected String waitForVisibleText(By locator, Predicate<String> condition) {
        return wait.until(webDriver -> {
            try {
                WebElement element = webDriver.findElement(locator);
                if (!element.isDisplayed()) {
                    return null;
                }
                String text = element.getText().trim();
                return condition.test(text) ? text : null;
            } catch (StaleElementReferenceException exception) {
                return null;
            }
        });
    }
}
