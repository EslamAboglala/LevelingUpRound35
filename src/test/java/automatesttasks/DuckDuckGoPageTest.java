package automatesttasks;

import automatesttasks.base.BaseTest;
import automatesttasks.base.Headed;
import automatesttasks.base.TargetBrowser;
import automatesttasks.config.TestConfig;
import automatesttasks.pages.DuckDuckGoPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Browser tests verifying DuckDuckGo page elements and search results via {@link DuckDuckGoPage}.
 */
public class DuckDuckGoPageTest extends BaseTest {
    private DuckDuckGoPage openDuckDuckGo() {
        return new DuckDuckGoPage(getDriver(), TestConfig.get("duckDuckGoUrl")).open();
    }

    @Test(expectedExceptions = AssertionError.class)
    public void shouldAssertGooglePageTitle() {
        Assert.assertEquals(openDuckDuckGo().getTitle(), "Google");
    }

    @Test
    public void shouldDisplayDuckDuckGoLogo() {
        Assert.assertTrue(openDuckDuckGo().isDuckDuckGoLogoDisplayed(),
                "DuckDuckGo logo should be displayed");
    }

    @Headed
    @Test
    public void shouldShowSeleniumWebDriverDocumentationAsFirstSearchResult() {
        String firstResultLinkUrl = openDuckDuckGo()
                .searchFor("Selenium WebDriver")
                .getResultLinkUrl(1);
        Assert.assertEquals(firstResultLinkUrl,
                "https://www.selenium.dev/documentation/webdriver/",
                "The first search result should link to Selenium WebDriver documentation");
    }

    @Headed
    @Test(expectedExceptions = AssertionError.class)
    public void shouldShowLinkedInAsSecondCucumberIoSearchResult() {
        String secondResultLinkUrl = openDuckDuckGo()
                .searchFor("Cucumber IO")
                .getResultLinkUrl(2);
        Assert.assertTrue(secondResultLinkUrl.contains("https://www.linkedin.com"),
                "The second Cucumber IO search result should link to LinkedIn, but was " + secondResultLinkUrl);
    }

    @TargetBrowser("firefoxBrowser")
    @Test(expectedExceptions = AssertionError.class)
    public void shouldShowTestNgTutorialAsFourthSearchResult() {
        String fourthResultTitleText = openDuckDuckGo()
                .searchFor("TestNG")
                .getResultTitleText(4);
        Assert.assertEquals(fourthResultTitleText, "TestNG Tutorial",
                "The fourth search result should be TestNG Tutorial");
    }
}
