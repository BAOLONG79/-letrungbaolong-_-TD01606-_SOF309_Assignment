package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumSupport;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PackageSeleniumTest extends SeleniumSupport {

    private PackagesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));
        return new PackagesPage(driver);
    }

    private String generateDynamicCode() {
        return "PK-" + (System.currentTimeMillis() % 1_000_000);
    }

    @Test
    @DisplayName("TC_SE_05: Tạo mới gói Spa với mã động trên giao diện")
    void createPackage_dynamicCode_displaysInTable() {
        PackagesPage packagesPage = loginAsAdmin();
        String code = generateDynamicCode();

        packagesPage.fillAndSavePackage(code, "Chải Lông Thư Giãn", "350000", "12", "Chó & Mèo");

        assertTrue(packagesPage.getSuccessMessage().contains("Thêm gói chăm sóc mới thành công"));
        assertTrue(packagesPage.hasPackageCode(code));
    }

    @Test
    @DisplayName("TC_SE_06: Tìm kiếm gói Spa theo từ khóa")
    void searchPackage_byKeyword_filtersTableRows() {
        PackagesPage packagesPage = loginAsAdmin();

        packagesPage.search("Bùn Khoáng");

        assertTrue(packagesPage.hasPackageCode("PK-003"));
        assertEquals(1, packagesPage.getRowCount());
    }

    @Test
    @DisplayName("TC_SE_07: Sửa gói Spa bằng nút Sửa và Lưu gói (Bắt Bug #3)")
    void editPackage_clickEditAndSave_shouldUpdateExistingPackage() {
        PackagesPage packagesPage = loginAsAdmin();
        String code = generateDynamicCode();
        packagesPage.fillAndSavePackage(code, "Gói Ban Đầu", "300000", "10", "Chó Nhỏ");
        assertTrue(packagesPage.hasPackageCode(code));

        packagesPage.clickEditByCode(code);
        packagesPage.updateNameAndSave("Gói Đã Cập Nhật");

        // Theo BR-PKG-07: bấm Sửa rồi Lưu gói phải cập nhật đúng bản ghi đó (hiển thị #success-msg)
        assertTrue(packagesPage.isSuccessMessageVisible(),
                "Kỳ vọng cập nhật gói thành công nhưng gặp lỗi (Bug #3: input hidden name='packageId' thay vì 'id')");
        assertTrue(packagesPage.getSuccessMessage().contains("Cập nhật gói chăm sóc thành công"));
    }

    @Test
    @DisplayName("TC_SE_08: Xóa gói Spa vừa tạo và Đăng xuất")
    void deletePackageAndLogout_removesRowAndRedirectsToLogin() {
        PackagesPage packagesPage = loginAsAdmin();
        String code = generateDynamicCode();
        packagesPage.fillAndSavePackage(code, "Gói Tạm Để Xóa", "220000", "5", "Mèo");
        assertTrue(packagesPage.hasPackageCode(code));

        packagesPage.clickDeleteByCode(code);

        assertTrue(packagesPage.getSuccessMessage().contains("Đã xóa gói chăm sóc thành công"));
        assertFalse(packagesPage.hasPackageCode(code));

        packagesPage.logout();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
