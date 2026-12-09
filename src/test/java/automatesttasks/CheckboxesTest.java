package automatesttasks;

import automatesttasks.base.BaseTest;
import automatesttasks.config.TestConfig;
import automatesttasks.pages.CheckboxesPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Browser tests verifying checkbox interactions via {@link CheckboxesPage}.
 */
public class CheckboxesTest extends BaseTest {
    @Test
    public void shouldCheckBothCheckboxesAfterSelectingTheFirstCheckbox() {
        boolean bothChecked = new CheckboxesPage(getDriver(), TestConfig.get("checkboxesUrl"))
                .open()
                .checkFirstCheckbox()
                .areBothCheckboxesChecked();

        Assert.assertTrue(bothChecked, "Both checkboxes should be checked");
    }
}
