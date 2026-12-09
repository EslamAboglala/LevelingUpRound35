package automatesttasks.config;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Unit tests for {@link TestConfig} JSON variable loading.
 */
public class TestConfigTest {
    @Test
    public void shouldLoadConfiguredVariablesFromJson() {
        Assert.assertEquals(TestConfig.get("duckDuckGoUrl"), "https://duckduckgo.com/");
        Assert.assertEquals(TestConfig.get("firefoxBrowser"), "firefox");
    }

    @Test(expectedExceptions = IllegalStateException.class)
    public void shouldRejectMissingVariableKey() {
        TestConfig.get("nonExistentKey");
    }
}
