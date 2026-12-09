package automatesttasks.pages;

import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fluent Page Object for the-internet file upload page.
 */
public class FileUploadPage extends BasePage<FileUploadPage> {
    private static final By FILE_INPUT = By.id("file-upload");
    private static final By UPLOAD_BUTTON = By.id("file-submit");
    private static final By UPLOAD_SUCCESS_MESSAGE = By.cssSelector("#content .example h3");
    private static final By UPLOADED_FILE_NAME = By.id("uploaded-files");

    public FileUploadPage(WebDriver driver, String fileUploadUrl) {
        super(driver, fileUploadUrl);
    }

    public FileUploadPage uploadFile(Path filePath) {
        if (filePath == null || !Files.isRegularFile(filePath)) {
            throw new IllegalArgumentException("Upload file must exist: " + filePath);
        }

        waitForPresence(FILE_INPUT).sendKeys(filePath.toAbsolutePath().normalize().toString());
        click(UPLOAD_BUTTON);
        return this;
    }

    public String getUploadSuccessMessage() {
        return waitForNonBlankVisibleText(UPLOAD_SUCCESS_MESSAGE);
    }

    public String getUploadedFileName() {
        return waitForNonBlankVisibleText(UPLOADED_FILE_NAME);
    }
}
