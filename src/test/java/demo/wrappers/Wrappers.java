package demo.wrappers;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.NoSuchElementException;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;


public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    public static void goToUrlAndWait(WebDriver driver, String url) {
        driver.get(url);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                webDriver -> ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete")
        );
    }


    public static void clickTillUnclickable(WebDriver driver, By locator) {
        try {
            WebElement element = driver.findElement(locator);
            while (element.isDisplayed()) {
                element.click();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static void findElementAndClick(WebDriver driver, By locator) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        wait.until(ExpectedConditions.visibilityOf(element));
        element.click();
    }


public static String findElementAndPrint(WebDriver driver, By locator) {
    try {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        List<WebElement> elements = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));

        if (!elements.isEmpty()) {
            String text = elements.get(0).getText();
            System.out.println("Element text: " + text);
            return text;
        } else {
            System.out.println("No elements found for locator: " + locator);
            return "";
        }

    } catch (Exception e) {
        System.err.println("Error while finding or printing element: " + locator);
        e.printStackTrace();
        return "";
    }
}




    public static List<String> getMovieDetails(WebDriver driver, By movieTileLocator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement movieTile = wait.until(ExpectedConditions.visibilityOfElementLocated(movieTileLocator));

        String category = getTextSafe(
                movieTile,
                ".//div[contains(@class,'metadata-line')]/span[1]"
        );

        // YouTube age badges often appear inside this location
        String badge = getTextSafe(
                movieTile,
                ".//div[contains(@class,'metadata-line')]/span[contains(.,'+') or contains(.,'U') or contains(.,'A')]"
        );

        // fallback: badge sometimes inside chip/badge container
        if (badge.equals("Unknown")) {
            badge = getTextSafe(
                    movieTile,
                    ".//ytd-badge-supported-renderer//span"
            );
        }
        return Arrays.asList(category, badge);
    }

    private static String getTextSafe(WebElement parent, String xpath) {
        try {
            WebElement el = parent.findElement(By.xpath(xpath));
            String text = el.getText().trim();

            if (text == null || text.isEmpty()) return "Unknown";
            return text;

        } catch (NoSuchElementException e) {
            return "Unknown";
        }
    }


public static int getMusicDetails(WebDriver driver, By locator) {
    try {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement lastMusicElement = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        WebElement playlistNameElement = lastMusicElement.findElement(By.xpath(".//h3"));
        String playlistName = playlistNameElement.getText().trim();
        System.out.println(" Playlist Name: " + playlistName);
        WebElement songCountElement = lastMusicElement.findElement(By.xpath(".//div[@class='yt-badge-shape_text']"));
        String songCountText = songCountElement.getText().trim();
        System.out.println("Raw Song Count Text: " + songCountText);
        int songCount = 0;
        try {
            songCount = Integer.parseInt(songCountText.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            System.out.println(" Could not parse song count: " + songCountText);
        }
        System.out.println(" Number of Tracks: " + songCount);
        return songCount;
    } catch (Exception e) {
        System.err.println(" Failed to get music details for locator: " + locator);
        e.printStackTrace();
        return 0;
    }
}

    public static long convertToNumericValue(String value) {
        value = value.trim().toUpperCase();
        char lastChar = value.charAt(value.length() - 1);
        int multiplier = 1;

        switch (lastChar) {
            case 'K':
                multiplier = 1000;
                break;
            case 'M':
                multiplier = 1000000;
                break;
            case 'B':
                multiplier = 1000000000;
                break;
            default:
                if (Character.isDigit(lastChar)) {
                    return Long.parseLong(value);
                }
                throw new IllegalArgumentException("Invalid format: " + value);
        }

        String numericPart = value.substring(0, value.length() - 1);
        double number = Double.parseDouble(numericPart);
        return (long) (number * multiplier);
    }

public static List<String> getSearchItems(String filePath) throws IOException {
    List<String> items = new ArrayList<>();
    FileInputStream fis = new FileInputStream(new File(filePath));
    
    Workbook wb = new XSSFWorkbook(fis);
    Sheet sheet = wb.getSheetAt(0);

    for (Row row : sheet) {
        Cell cell = row.getCell(0); // assuming first column has items
        if (cell != null) {
            items.add(cell.getStringCellValue().trim());
        }
    }
    wb.close();
    return items;
}


}