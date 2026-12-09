package automatesttasks.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for the W3Schools HTML tables page.
 */
public class W3SchoolsHtmlTablePage extends BasePage<W3SchoolsHtmlTablePage> {
    private static final By ERNST_HANDEL_COUNTRY = By.xpath(
            "//table[@id='customers']//tr[td[normalize-space()='Ernst Handel']]/td[3]");

    public W3SchoolsHtmlTablePage(WebDriver driver, String pageUrl) {
        super(driver, pageUrl);
    }

    public String getCountryForErnstHandel() {
        return waitForNonBlankVisibleText(ERNST_HANDEL_COUNTRY);
    }
}
