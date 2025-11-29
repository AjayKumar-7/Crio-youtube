package demo;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;

import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import java.util.List;
import java.util.Arrays;
import java.time.Duration;
import java.util.logging.Level;
import java.lang.NullPointerException;
import javax.swing.text.Utilities;
import org.openqa.selenium.JavascriptExecutor;
import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;


public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
   
        @Test(enabled = true)
        public void testCase01() throws InterruptedException {
        System.out.println("Start: Test Case 01");
        driver.get("https://www.youtube.com/");
      //  By hamburgerLocator = By.xpath("//yt-icon[@id='guide-icon']");
      //  Wrappers.findElementAndClick(driver, hamburgerLocator);
        By aboutLocator = By.xpath("//a[contains(text(),'About')]");
        Wrappers.findElementAndClick(driver, aboutLocator);

        By youtubeContentLocator = By.xpath("//section[contains(@class,'ytabout__content')]");
        String content = Wrappers.findElementAndPrint(driver, youtubeContentLocator);
        System.out.println(content);

        driver.navigate().back();

    }



// @Test(enabled = true)
// public void testCase02() throws InterruptedException {
//     System.out.println("Start: Test Case 02");

//     Wrappers.findElementAndClick(driver, By.xpath("//yt-formatted-string[text()='Movies']"));
//     Thread.sleep(5000);

//     By rightArrow = By.xpath("//span[contains(text(),'Top selling')]/ancestor::div[@id='dismissible']//div[@id='right-arrow']//button");
//     Wrappers.clickTillUnclickable(driver, rightArrow);

//     Thread.sleep(3000);

//     // Get details of the last visible movie
//     List<String> movieDetails = Wrappers.getMovieDetails(driver,By.xpath("//span[contains(text(),'Top selling')]/ancestor::div[@id='dismissible']//ytd-grid-movie-renderer[not(@hidden)][last()]"));

//     String movieCategory = movieDetails.get(0);
//     String movieBadge = movieDetails.get(1);

//     System.out.println("Category: " + movieCategory);
//     System.out.println("Badge: " + movieBadge);

//     //Assert.assertNotNull(driver, "WebDriver is not initialized!");


//     SoftAssert sa = new SoftAssert();

    

//     sa.assertTrue(
//         movieCategory.equalsIgnoreCase("Comedy") ||
//         movieCategory.equalsIgnoreCase("Animation") ||
//         movieCategory.equalsIgnoreCase("Drama") ||
//         movieCategory.equalsIgnoreCase("Indian cinema"),
//         "Unexpected category: " + movieCategory
//     );

//     sa.assertTrue(
//         movieBadge.equalsIgnoreCase("A") ||
//         movieBadge.equalsIgnoreCase("U/A 13+") ||
//         movieBadge.equalsIgnoreCase("U/A"),
//         "Unexpected badge: " + movieBadge
//     );

//     sa.assertAll();
// }

@Test
        public void testCase02() {
                SoftAssert softAssert = new SoftAssert();

                try {
                        driver.get("https://www.youtube.com/");

                        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search_query")));

                        try {
                                WebElement moviesTab = driver.findElement(By.xpath(
                                                "//*[@id=\"endpoint\"]/tp-yt-paper-item[contains(., 'Movies')]"));
                                moviesTab.click();
                        } catch (NoSuchElementException e) {
                                softAssert.fail("Movies/Films tab not found");
                        }

                        WebElement topSellingSection = wait.until(
                                        ExpectedConditions.visibilityOfElementLocated(
                                                        By.xpath("//*[@id='title-container' and contains(., 'Top selling')]")));

                        try {
                                List<WebElement> arrows = topSellingSection.findElements(By.xpath(
                                                "//*[@id=\"right-arrow\"]/ytd-button-renderer/yt-button-shape/button/yt-touch-feedback-shape/div/div[2]"));

                                while (!arrows.isEmpty() && arrows.get(0).isDisplayed() && arrows.get(0).isEnabled()) {
                                        arrows.get(0).click();
                                        Thread.sleep(1000);
                                        arrows = topSellingSection.findElements(By.xpath(
                                                        "//*[@id=\"right-arrow\"]/ytd-button-renderer/yt-button-shape/button/yt-touch-feedback-shape/div/div[2]"));
                                }

                                List<WebElement> movies = topSellingSection.findElements(By.xpath(
                                                ".//ytd-grid-movie-renderer | .//ytd-movie-renderer"));

                                if (!movies.isEmpty()) {
                                        WebElement lastMovie = movies.get(movies.size() - 1);

                                        WebElement rating = lastMovie
                                                        .findElement(By.xpath(".//span[contains(@class,'rating')]"));
                                        softAssert.assertEquals(rating.getText().trim(), "A",
                                                        "Movie rating is not 'A'");

                                        WebElement category = lastMovie
                                                        .findElement(By.xpath(".//span[contains(@class,'category')]"));
                                        String catText = category.getText().trim();
                                        softAssert.assertTrue(
                                                        catText.equals("Comedy") || catText.equals("Animation")
                                                                        || catText.equals("Drama"),
                                                        "Movie category is invalid: " + catText);
                                } else {
                                        softAssert.fail("No movies found in Top Selling section after scrolling");
                                }
                        } catch (Exception e) {
                                softAssert.fail("Failed to validate last movie in Top Selling section: "
                                                + e.getMessage());
                        }

                } catch (Exception e) {
                        softAssert.fail("Test Case 02 failed due to exception: " + e.getMessage());
                }
        }

@Test(enabled = true )
public void testCase03() throws InterruptedException {
    System.out.println("Start: TestCase03");
    Wrappers.findElementAndClick(driver, By.xpath("//yt-formatted-string[text()='Music']"));
    Thread.sleep(5000);
    By lastMusicLocator = By.xpath("//div[@class='style-scope ytd-rich-section-renderer'][1]//ytd-rich-item-renderer[not(@hidden)][last()]");
    int songCount = Wrappers.getMusicDetails(driver, lastMusicLocator);
    SoftAssert sa = new SoftAssert();
    sa.assertTrue(songCount <= 50, " Song count is greater than 50: " + songCount);
    sa.assertAll();
}


@Test(enabled = true)
public void testCase04() throws InterruptedException {
    System.out.println("Start: Test Case 04");

    Wrappers.findElementAndClick(driver, By.xpath("//yt-formatted-string[text()='Show more']"));

    Wrappers.findElementAndClick(driver, By.xpath("//yt-formatted-string[text()='News']"));
    Thread.sleep(5000);

    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    WebElement contentSection = wait.until(ExpectedConditions.visibilityOfElementLocated(
        By.xpath("//div[@id='rich-shelf-header-container' and contains(.,'Latest news posts')]")));
    Thread.sleep(5000);

    long totalLikes = 0;

    List<WebElement> newsPosts = contentSection.findElements(By.xpath(".//div[contains(@id,'dismissible')]"));

    // Step 4: Loop through first 3 news posts
    for (int i = 0; i < Math.min(3, newsPosts.size()); i++) {
        WebElement post = newsPosts.get(i);
        System.out.println("\n--- News Post #" + (i + 1) + " ---");

        // Print header text
        String header = post.findElement(By.xpath(".//div[@id='header']")).getText();
        System.out.println("Header: " + header);

        // Print body text
        String body = post.findElement(By.xpath(".//div[@id='body']")).getText();
        System.out.println("Body: " + body);

        // Try to get likes count
        try {
            String likesText = post.findElement(By.xpath(".//span[@id='vote-count-middle']")).getText().trim();
            if (!likesText.isEmpty()) {
                totalLikes += Wrappers.convertToNumericValue(likesText);
            } else {
                System.out.println("No likes shown for this post.");
            }
        } catch (Exception e) {
            System.out.println("No likes found for post #" + (i + 1));
        }

        Thread.sleep(4000);
    }

    System.out.println("\nTotal Likes (Top 3 News Posts): " + totalLikes);
    System.out.println("End of Test Case 04");
}

// @Test(enabled = true)
// public void testCase05() throws Exception {

//     System.out.println("Start: Test Case 05");

//     List<String> items = Wrappers.getSearchItems("data.xlsx");

//     SoftAssert sa = new SoftAssert();

//     for (String item : items) {
//         System.out.println("Searching for: " + item);

//         WebElement searchBox = driver.findElement(By.xpath("//input[@id='search']"));
//         searchBox.clear();
//         searchBox.sendKeys(item);

//         driver.findElement(By.id("search-icon-legacy")).click();
//         Thread.sleep(3000);

//         long totalViews = 0;
//         JavascriptExecutor js = (JavascriptExecutor) driver;

//         while (totalViews < 100_000_000) {

//             List<WebElement> viewsElements = driver.findElements(
//                 By.xpath("//ytd-video-renderer//span[contains(text(),'views')]")
//             );

//             for (WebElement v : viewsElements) {
//                 String viewsText = v.getText().replace("views", "").trim();
//                 try {
//                     long views = Wrappers.convertToNumericValue(viewsText);
//                     totalViews += views;
//                 } catch (Exception e) {
//                     System.out.println("Skipping invalid format: " + viewsText);
//                 }
//                 if (totalViews >= 100_000_000) break;
//             }

//             if (totalViews < 100_000_000) {
//                 js.executeScript("window.scrollBy(0,1000)");
//                 Thread.sleep(2000);
//             }
//         }

//         System.out.println("Total views for " + item + ": " + totalViews);

//         sa.assertTrue(totalViews >= 100_000_000,
//                 "Total views did not reach 10 Cr for item: " + item + " (Got: " + totalViews + ")");
//     }

//     sa.assertAll();
// }

// @Test(enabled = true)
// public void testCase05() throws Exception {
//     System.out.println("Start: Test Case 05");

//     // Step 1: Read search items from Excel (classpath-safe)
//     List<String> items = Wrappers.getSearchItems("data.xlsx");

//     SoftAssert sa = new SoftAssert();

//     for (String item : items) {
//         System.out.println("Searching for: " + item);

//         WebElement searchBox = driver.findElement(By.xpath("//input[@id='search']"));
//         searchBox.clear();
//         searchBox.sendKeys(item);
//         driver.findElement(By.id("search-icon-legacy")).click();
//         Thread.sleep(3000);

//         long totalViews = 0;
//         JavascriptExecutor js = (JavascriptExecutor) driver;

//         while (totalViews < 100_000_000) {
//             List<WebElement> viewsElements = driver.findElements(
//                 By.xpath("//ytd-video-renderer//span[contains(text(),'views')]")
//             );

//             for (WebElement v : viewsElements) {
//                 String viewsText = v.getText().replace("views", "").trim();
//                 try {
//                     long views = Wrappers.convertToNumericValue(viewsText);
//                     totalViews += views;
//                 } catch (Exception e) {
//                     System.out.println("Skipping invalid view format: " + viewsText);
//                 }
//                 if (totalViews >= 100_000_000) break;
//             }

//             if (totalViews < 100_000_000) {
//                 js.executeScript("window.scrollBy(0,1000)");
//                 Thread.sleep(2000);
//             }
//         }

//         System.out.println("Total views for " + item + ": " + totalViews);

//         sa.assertTrue(totalViews >= 100_000_000,
//             "Total views did not reach 10 Cr for item: " + item + " (Got: " + totalViews + ")");
//     }

//     sa.assertAll();
// }

        @BeforeTest
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);

                driver.manage().window().maximize();
        }

        @AfterTest
        public void endTest() {
                driver.close();
                driver.quit();

        }
        
    }