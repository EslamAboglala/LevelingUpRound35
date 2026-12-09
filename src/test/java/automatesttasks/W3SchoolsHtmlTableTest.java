package automatesttasks;

import automatesttasks.base.BaseTest;
import automatesttasks.config.TestConfig;
import automatesttasks.pages.W3SchoolsHtmlTablePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Browser tests verifying HTML table lookup via {@link W3SchoolsHtmlTablePage}.
 */
public class W3SchoolsHtmlTableTest extends BaseTest {
    @Test
    public void shouldShowAustriaAsCountryForErnstHandel() {
        String country = new W3SchoolsHtmlTablePage(getDriver(), TestConfig.get("w3SchoolsHtmlTableUrl"))
                .open()
                .getCountryForErnstHandel();

        Assert.assertEquals(country, "Austria",
                "Ernst Handel should have Austria as its country");
    }
}
