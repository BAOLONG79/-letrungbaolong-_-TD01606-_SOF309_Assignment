package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumSupport;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterSeleniumTest extends SeleniumSupport {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công với username/email động")
    void register_validAccount_redirectsToLoginWithSuccessMsg() {
        long suffix = System.currentTimeMillis() % 1_000_000;
        String username = "user_" + suffix;
        String email = "user_" + suffix + "@petspa.vn";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass1234", "Pass1234");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login?registered=true"));

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp")
    void register_mismatchedConfirmPassword_displaysError() {
        long suffix = System.currentTimeMillis() % 1_000_000;
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("bad_" + suffix, "bad_" + suffix + "@petspa.vn", "Pass1234", "Khac1234");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("không khớp"));
    }
}
