package automatesttasks.drivers;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates local or Selenium Grid {@link WebDriver} instances from {@code browser.properties},
 * with headless execution enabled by default.
 */
public final class BrowserFactory {
    private static final String CONFIGURATION_FILE = "browser.properties";
    private static final String TARGET_BROWSER_PROPERTY = "TargetBrowser";
    private static final String EXECUTION_MODE_PROPERTY = "ExecutionMode";
    private static final String GRID_URL_PROPERTY = "GridUrl";
    private static final String HEADLESS_PROPERTY = "Headless";
    private static final String LOCAL_MODE = "local";
    private static final String GRID_MODE = "grid";
    private static final String DEFAULT_GRID_URL = "http://localhost:4444";

    private static volatile BrowserSettings cachedSettings;

    private BrowserFactory() {
    }

    public static WebDriver createDriver() {
        return createDriver(getSettings());
    }

    public static WebDriver createDriver(boolean headless) {
        return createDriver(getSettings().withHeadless(headless));
    }

    public static WebDriver createDriver(String browserName) {
        return createDriver(browserName, getSettings());
    }

    public static WebDriver createDriver(String browserName, boolean headless) {
        return createDriver(browserName, getSettings().withHeadless(headless));
    }

    private static WebDriver createDriver(BrowserSettings settings) {
        return createDriver(settings.targetBrowser(), settings);
    }

    private static WebDriver createDriver(String browserName, BrowserSettings settings) {
        if (browserName == null || browserName.isBlank()) {
            throw new IllegalArgumentException("Browser name must not be blank");
        }
        String normalizedBrowser = browserName.trim().toLowerCase(Locale.ROOT);
        return switch (normalizedBrowser) {
            case "chrome" -> createDriver(
                    settings,
                    configureChromiumHeadless(new ChromeOptions(), settings.headless()),
                    ChromeDriver::new);
            case "firefox" -> createDriver(
                    settings,
                    configureFirefoxHeadless(new FirefoxOptions(), settings.headless()),
                    FirefoxDriver::new);
            case "edge" -> createDriver(
                    settings,
                    configureChromiumHeadless(new EdgeOptions(), settings.headless()),
                    EdgeDriver::new);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
        };
    }

    private static <O extends Capabilities> WebDriver createDriver(
            BrowserSettings settings, O options, Function<O, WebDriver> localDriverFactory) {
        if (GRID_MODE.equals(settings.executionMode())) {
            RemoteWebDriver remoteDriver = new RemoteWebDriver(toGridUrl(settings.gridUrl()), options);
            remoteDriver.setFileDetector(new LocalFileDetector());
            return remoteDriver;
        }
        return localDriverFactory.apply(options);
    }

    static Capabilities createOptions(String browserName, boolean headless) {
        String normalizedBrowser = browserName.trim().toLowerCase(Locale.ROOT);
        return switch (normalizedBrowser) {
            case "chrome" -> configureChromiumHeadless(new ChromeOptions(), headless);
            case "firefox" -> configureFirefoxHeadless(new FirefoxOptions(), headless);
            case "edge" -> configureChromiumHeadless(new EdgeOptions(), headless);
            default -> throw new IllegalArgumentException("Unsupported browser: " + browserName);
        };
    }

    private static <O extends ChromiumOptions<O>> O configureChromiumHeadless(O options, boolean headless) {
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return options;
    }

    private static FirefoxOptions configureFirefoxHeadless(FirefoxOptions options, boolean headless) {
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    static String getConfiguredBrowser() {
        return getSettings().targetBrowser();
    }

    private static BrowserSettings getSettings() {
        BrowserSettings settings = cachedSettings;
        if (settings == null) {
            synchronized (BrowserFactory.class) {
                settings = cachedSettings;
                if (settings == null) {
                    settings = loadConfiguration();
                    cachedSettings = settings;
                }
            }
        }
        return settings;
    }

    static BrowserSettings loadConfiguration() {
        Properties properties = new Properties();
        try (InputStream propertiesStream = BrowserFactory.class.getClassLoader()
                .getResourceAsStream(CONFIGURATION_FILE)) {
            if (propertiesStream == null) {
                throw new IllegalStateException("Browser configuration file not found: " + CONFIGURATION_FILE);
            }
            properties.load(propertiesStream);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load browser configuration file: " + CONFIGURATION_FILE,
                    exception);
        }

        return parseConfiguration(properties);
    }

    static BrowserSettings parseConfiguration(Properties properties) {
        String targetBrowser = properties.getProperty(TARGET_BROWSER_PROPERTY);
        if (targetBrowser == null || targetBrowser.isBlank()) {
            throw new IllegalStateException("Missing required property: " + TARGET_BROWSER_PROPERTY);
        }

        String executionMode = properties.getProperty(EXECUTION_MODE_PROPERTY, LOCAL_MODE)
                .trim().toLowerCase(Locale.ROOT);
        if (!LOCAL_MODE.equals(executionMode) && !GRID_MODE.equals(executionMode)) {
            throw new IllegalStateException("Unsupported execution mode: " + executionMode);
        }

        URI gridUri = null;
        if (GRID_MODE.equals(executionMode)) {
            String gridUrl = properties.getProperty(GRID_URL_PROPERTY, DEFAULT_GRID_URL);
            if (gridUrl == null || gridUrl.isBlank()) {
                throw new IllegalStateException("Missing required property: " + GRID_URL_PROPERTY);
            }
            gridUri = parseGridUri(gridUrl.trim());
        }

        String headlessValue = properties.getProperty(HEADLESS_PROPERTY, "true").trim();
        if (!"true".equalsIgnoreCase(headlessValue) && !"false".equalsIgnoreCase(headlessValue)) {
            throw new IllegalStateException("Unsupported headless value: " + headlessValue);
        }

        return new BrowserSettings(
                targetBrowser.trim(),
                executionMode,
                gridUri,
                Boolean.parseBoolean(headlessValue));
    }

    private static URI parseGridUri(String gridUrl) {
        URI gridUri;
        try {
            gridUri = URI.create(gridUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Invalid Grid URL: " + gridUrl, exception);
        }

        String scheme = gridUri.getScheme();
        if (!gridUri.isAbsolute() || scheme == null
                || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))
                || gridUri.getHost() == null || gridUri.getUserInfo() != null
                || gridUri.getQuery() != null || gridUri.getFragment() != null) {
            throw new IllegalStateException("Invalid Grid URL: " + gridUrl);
        }
        return gridUri;
    }

    private static URL toGridUrl(URI gridUri) {
        try {
            return gridUri.toURL();
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Invalid Grid URL: " + gridUri, exception);
        }
    }

    record BrowserSettings(String targetBrowser, String executionMode, URI gridUrl, boolean headless) {
        BrowserSettings withHeadless(boolean overrideHeadless) {
            return new BrowserSettings(targetBrowser, executionMode, gridUrl, overrideHeadless);
        }
    }
}
