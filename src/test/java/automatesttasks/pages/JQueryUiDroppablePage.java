package automatesttasks.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * Fluent Page Object for the jQuery UI droppable demo page.
 */
public class JQueryUiDroppablePage extends BasePage<JQueryUiDroppablePage> {
    private static final String DEFAULT_TARGET_TEXT = "Drop here";
    private static final By DRAGGABLE = By.id("draggable");
    private static final By DROPPABLE = By.id("droppable");

    public JQueryUiDroppablePage(WebDriver driver, String pageUrl) {
        super(driver, pageUrl);
    }

    public JQueryUiDroppablePage dragItemToTarget() {
        WebElement draggable = waitForVisible(DRAGGABLE);
        WebElement droppable = waitForVisible(DROPPABLE);
        new Actions(driver).dragAndDrop(draggable, droppable).perform();
        return this;
    }

    public String getDropTargetText() {
        return waitForVisibleText(DROPPABLE, text -> !text.isEmpty() && !DEFAULT_TARGET_TEXT.equals(text));
    }
}
