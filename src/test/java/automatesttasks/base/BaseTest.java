package automatesttasks.base;

import automatesttasks.config.TestConfig;
import automatesttasks.drivers.BrowserFactory;
import java.lang.reflect.Method;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base test class providing thread-safe {@link WebDriver} setup and teardown per test method.
 */
public abstract class BaseTest {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setUpDriver(Method testMethod) {
        TargetBrowser browserOverride = testMethod.getAnnotation(TargetBrowser.class);
        boolean forceHeaded = testMethod.isAnnotationPresent(Headed.class);

        WebDriver driver;
        if (browserOverride == null) {
            driver = forceHeaded
                    ? BrowserFactory.createDriver(false)
                    : BrowserFactory.createDriver();
        } else {
            String browserName = TestConfig.getOptional(browserOverride.value())
                    .orElse(browserOverride.value());
            driver = forceHeaded
                    ? BrowserFactory.createDriver(browserName, false)
                    : BrowserFactory.createDriver(browserName);
        }
        DRIVER.set(driver);
    }

    protected WebDriver getDriver() {
        return DRIVER.get();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }
}
