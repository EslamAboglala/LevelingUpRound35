package automatesttasks;

import automatesttasks.base.BaseTest;
import automatesttasks.config.TestConfig;
import automatesttasks.pages.FileUploadPage;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Browser tests verifying image file uploads via {@link FileUploadPage}.
 */
public class FileUploadTest extends BaseTest {
    @Test
    public void shouldUploadImageSuccessfully() throws URISyntaxException {
        URL imageResource = getClass().getClassLoader().getResource(TestConfig.get("uploadImageResourcePath"));
        Assert.assertNotNull(imageResource, "Upload image test resource should be available");
        Path uploadImagePath = Path.of(imageResource.toURI());

        FileUploadPage fileUploadPage = new FileUploadPage(getDriver(), TestConfig.get("fileUploadUrl"))
                .open()
                .uploadFile(uploadImagePath);

        Assert.assertEquals(fileUploadPage.getUploadSuccessMessage(), "File Uploaded!",
                "The page should confirm that the file was uploaded");
        Assert.assertEquals(fileUploadPage.getUploadedFileName(), uploadImagePath.getFileName().toString(),
                "The uploaded filename should match the test image");
    }
}
