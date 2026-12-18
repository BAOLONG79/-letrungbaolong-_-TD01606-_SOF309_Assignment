package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PackagesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");

    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By basePriceInput = By.id("basePrice");
    private final By dailySlotsInput = By.id("dailySlots");
    private final By petTypeInput = By.id("petType");
    private final By saveButton = By.id("btn-save");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By tableRows = By.cssSelector("#package-table tbody tr");

    public PackagesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void fillAndSavePackage(String code, String name, String basePrice, String dailySlots, String petType) {
        WebElement codeEl = wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput));
        codeEl.clear();
        codeEl.sendKeys(code);

        WebElement nameEl = driver.findElement(nameInput);
        nameEl.clear();
        nameEl.sendKeys(name);

        WebElement priceEl = driver.findElement(basePriceInput);
        priceEl.clear();
        priceEl.sendKeys(basePrice);

        WebElement slotsEl = driver.findElement(dailySlotsInput);
        slotsEl.clear();
        slotsEl.sendKeys(dailySlots);

        WebElement typeEl = driver.findElement(petTypeInput);
        typeEl.clear();
        typeEl.sendKeys(petType);

        WebElement btn = driver.findElement(saveButton);
        btn.click();
        wait.until(ExpectedConditions.stalenessOf(btn));
    }

    public void clickEditByCode(String code) {
        WebElement row = findRowByCode(code);
        String id = row.findElements(By.tagName("td")).get(0).getText().trim();
        driver.findElement(By.id("btn-edit-" + id)).click();
    }

    public void updateNameAndSave(String newName) {
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        nameEl.clear();
        nameEl.sendKeys(newName);
        WebElement btn = driver.findElement(saveButton);
        btn.click();
        wait.until(ExpectedConditions.stalenessOf(btn));
    }

    public void clickDeleteByCode(String code) {
        WebElement row = findRowByCode(code);
        String id = row.findElements(By.tagName("td")).get(0).getText().trim();
        WebElement btn = driver.findElement(By.id("btn-delete-" + id));
        btn.click();
        wait.until(ExpectedConditions.stalenessOf(btn));
    }

    public void search(String keyword) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(keyword);
        driver.findElement(searchButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("package-table")));
    }

    public boolean hasPackageCode(String code) {
        List<WebElement> rows = driver.findElements(By.cssSelector("tr[data-package-code='" + code + "']"));
        return !rows.isEmpty();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean isSuccessMessageVisible() {
        return !driver.findElements(successMsg).isEmpty() && driver.findElement(successMsg).isDisplayed();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }

    private WebElement findRowByCode(String code) {
        By rowSelector = By.cssSelector("tr[data-package-code='" + code + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowSelector));
    }
}
