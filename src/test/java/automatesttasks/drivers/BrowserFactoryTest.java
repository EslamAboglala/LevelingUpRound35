package automatesttasks.drivers;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import org.openqa.selenium.Capabilities;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Unit tests for {@link BrowserFactory} configuration parsing and browser option creation.
 */
public class BrowserFactoryTest {
    @Test
    public void shouldLoadSupportedTargetBrowserFromProperties() {
        String targetBrowser = BrowserFactory.getConfiguredBrowser().toLowerCase(Locale.ROOT);
        Assert.assertTrue(Set.of("chrome", "firefox").contains(targetBrowser),
                "TargetBrowser should be set to Chrome or Firefox");
    }

    @Test
    public void shouldEnableHeadlessInConfiguredProperties() {
        Assert.assertTrue(BrowserFactory.loadConfiguration().headless(),
                "Headless execution should be enabled by default in browser.properties");
    }

    @Test
    public void shouldDefaultToLocalExecutionModeAndHeadless() {
        BrowserFactory.BrowserSettings settings = BrowserFactory.parseConfiguration(withChromeBrowser());

        Assert.assertEquals(settings.executionMode(), "local");
        Assert.assertNull(settings.gridUrl());
        Assert.assertTrue(settings.headless());
    }

    @Test
    public void shouldAllowDisablingHeadlessViaProperties() {
        Properties properties = withChromeBrowser();
        properties.setProperty("Headless", "false");

        BrowserFactory.BrowserSettings settings = BrowserFactory.parseConfiguration(properties);

        Assert.assertFalse(settings.headless());
    }

    @Test
    public void shouldConfigureChromeHeadlessArgument() {
        Capabilities capabilities = BrowserFactory.createOptions("chrome", true);
        @SuppressWarnings("unchecked")
        Map<String, Object> chromeOptions = (Map<String, Object>) capabilities.getCapability("goog:chromeOptions");
        @SuppressWarnings("unchecked")
        List<String> args = (List<String>) chromeOptions.get("args");

        Assert.assertTrue(args.contains("--headless=new"));
    }

    @Test
    public void shouldConfigureFirefoxHeadlessArgument() {
        Capabilities capabilities = BrowserFactory.createOptions("firefox", true);
        @SuppressWarnings("unchecked")
        Map<String, Object> firefoxOptions = (Map<String, Object>) capabilities.getCapability("moz:firefoxOptions");
        @SuppressWarnings("unchecked")
        List<String> args = (List<String>) firefoxOptions.get("args");

        Assert.assertTrue(args.contains("-headless"));
    }

    @Test
    public void shouldUseDefaultGridUrlWhenNotConfigured() {
        Properties properties = withChromeBrowser();
        properties.setProperty("ExecutionMode", "grid");

        BrowserFactory.BrowserSettings settings = BrowserFactory.parseConfiguration(properties);

        Assert.assertEquals(settings.gridUrl().toString(), "http://localhost:4444");
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectMissingGridUrl() {
        Properties properties = withChromeBrowser();
        properties.setProperty("ExecutionMode", "grid");
        properties.setProperty("GridUrl", " ");

        BrowserFactory.parseConfiguration(properties);
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectInvalidGridUrl() {
        Properties properties = withChromeBrowser();
        properties.setProperty("ExecutionMode", "grid");
        properties.setProperty("GridUrl", "file:///tmp/selenium-grid");

        BrowserFactory.parseConfiguration(properties);
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectUnsupportedExecutionMode() {
        Properties properties = withChromeBrowser();
        properties.setProperty("ExecutionMode", "cloud");

        BrowserFactory.parseConfiguration(properties);
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectUnsupportedHeadlessValue() {
        Properties properties = withChromeBrowser();
        properties.setProperty("Headless", "maybe");

        BrowserFactory.parseConfiguration(properties);
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectMissingTargetBrowser() {
        BrowserFactory.parseConfiguration(new Properties());
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectUnsupportedBrowser() {
        BrowserFactory.createDriver("unsupported");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectBlankBrowserName() {
        BrowserFactory.createDriver(" ");
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void shouldRejectNullBrowserName() {
        BrowserFactory.createDriver(null);
    }

    @Test
    public void shouldOverrideHeadlessFlagOnBrowserSettings() {
        BrowserFactory.BrowserSettings settings = BrowserFactory.parseConfiguration(withChromeBrowser());
        Assert.assertTrue(settings.headless());
        Assert.assertFalse(settings.withHeadless(false).headless());
    }

    private Properties withChromeBrowser() {
        Properties properties = new Properties();
        properties.setProperty("TargetBrowser", "chrome");
        return properties;
    }
}
