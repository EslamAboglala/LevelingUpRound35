package automatesttasks;

import automatesttasks.base.BaseTest;
import automatesttasks.config.TestConfig;
import automatesttasks.pages.JQueryUiDroppablePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Browser tests verifying drag-and-drop interactions via {@link JQueryUiDroppablePage}.
 */
public class JQueryUiDroppableTest extends BaseTest {
    @Test
    public void shouldChangeDropTargetTextAfterDraggingItem() {
        String dropTargetText = new JQueryUiDroppablePage(getDriver(), TestConfig.get("jQueryUiDroppableUrl"))
                .open()
                .dragItemToTarget()
                .getDropTargetText();

        Assert.assertEquals(dropTargetText, "Dropped!",
                "The drop target should display the successful drop text");
    }
}
