package com.demo.junit;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PackageServiceTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    @ParameterizedTest
    @CsvSource({
            "' pk-900 ', AB, 1, 0, Chó",
            "PK-901-MAX-1234, Gói Chăm Sóc Biên Tối Đa, 20000000, 100, Mèo Lông Dài"
    })
    @DisplayName("TC_JU_07: Tạo gói mới thành công tại các giá trị biên hợp lệ")
    void create_validBoundaryInputs_returnsCreatedPackage(
            String code, String name, double basePrice, int dailySlots, String petType) {
        PetPackage created = packageService.create(code, name, basePrice, dailySlots, petType);
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(code.trim().toUpperCase(), created.getCode());
        assertEquals(name.trim(), created.getName());
        assertEquals(basePrice, created.getBasePrice());
        assertEquals(dailySlots, created.getDailySlots());
    }

    @ParameterizedTest
    @CsvSource({
            "pk-001, Tên hợp lệ, 100000, 5, Chó",
            "A@1, Tên hợp lệ, 100000, 5, Chó",
            "PK-910, A, 100000, 5, Chó",
            "PK-911, Tên hợp lệ, 0, 5, Chó",
            "PK-912, Tên hợp lệ, 20000001, 5, Chó",
            "PK-913, Tên hợp lệ, 100000, -1, Chó",
            "PK-914, Tên hợp lệ, 100000, 101, Chó",
            "PK-915, Tên hợp lệ, 100000, 5, X"
    })
    @DisplayName("TC_JU_08: Tạo gói thất bại khi vi phạm giá trị biên hoặc trùng mã")
    void create_invalidOrDuplicateInputs_throwsIllegalArgumentException(
            String code, String name, double basePrice, int dailySlots, String petType) {
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.create(code, name, basePrice, dailySlots, petType)
        );
    }

    @Test
    @DisplayName("TC_JU_09: Update giữ nguyên mã chính nó thành công; update/delete ID không tồn tại ném ngoại lệ")
    void updateAndDelete_validAndNonExistentId() {
        PetPackage updated = packageService.update(1, "pk-001", "Tắm Sấy Cao Cấp", 280000, 20, "Chó Nhỏ");
        assertEquals(1, updated.getId());
        assertEquals("PK-001", updated.getCode());
        assertEquals("Tắm Sấy Cao Cấp", updated.getName());

        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.update(9999, "PK-999", "Không tồn tại", 100000, 5, "Chó")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.delete(9999)
        );
    }

    @Test
    @DisplayName("TC_JU_10: Tìm kiếm với null/rỗng trả về toàn bộ và tìm theo từ khóa không phân biệt hoa/thường")
    void search_blankAndKeyword_returnsMatchingPackages() {
        assertEquals(5, packageService.search(null).size());
        assertEquals(5, packageService.search("   ").size());

        List<PetPackage> byCode = packageService.search("pk-003");
        assertEquals(1, byCode.size());
        assertEquals("PK-003", byCode.get(0).getCode());

        List<PetPackage> byName = packageService.search("Bùn Khoáng");
        assertEquals(1, byName.size());
        assertEquals("PK-003", byName.get(0).getCode());

        List<PetPackage> byPetType = packageService.search("mèo anh");
        assertEquals(1, byPetType.size());
        assertEquals("PK-003", byPetType.get(0).getCode());
    }
}
