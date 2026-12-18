package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumSupport;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginSeleniumTest extends SeleniumSupport {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin")
    void login_validAdmin_redirectsToPackages() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));

        PackagesPage packagesPage = new PackagesPage(driver);
        assertTrue(packagesPage.getWelcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại với tài khoản bị khóa")
    void login_lockedAccount_displaysLockedError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
    }
}
