package automatesttasks.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Fluent Page Object for the-internet checkboxes demo page.
 */
public class CheckboxesPage extends BasePage<CheckboxesPage> {
    private static final By CHECKBOXES = By.cssSelector("#checkboxes input[type='checkbox']");

    public CheckboxesPage(WebDriver driver, String checkboxesUrl) {
        super(driver, checkboxesUrl);
    }

    public CheckboxesPage checkFirstCheckbox() {
        WebElement firstCheckbox = getCheckboxes().getFirst();
        if (!firstCheckbox.isSelected()) {
            firstCheckbox.click();
        }
        return this;
    }

    public boolean areBothCheckboxesChecked() {
        List<WebElement> checkboxes = getCheckboxes();
        return checkboxes.get(0).isSelected() && checkboxes.get(1).isSelected();
    }

    private List<WebElement> getCheckboxes() {
        return waitForElementCount(CHECKBOXES, 2);
    }
}
