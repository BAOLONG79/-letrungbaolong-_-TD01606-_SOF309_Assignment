package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class SpaBillServiceTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        spaBillService = new SpaBillService();
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, ''",
            "-10000, 1, ''",
            "200000, 0, ''",
            "200000, 21, ''",
            "200000, 1, GIAM50"
    })
    @DisplayName("TC_JU_11: Tính hóa đơn ném IllegalArgumentException khi đầu vào hoặc mã thành viên không hợp lệ")
    void calculateBill_invalidInputs_throwsIllegalArgumentException(
            double basePrice, int petsCount, String memberCode) {
        assertThrows(
                IllegalArgumentException.class,
                () -> spaBillService.calculateBill(basePrice, petsCount, memberCode)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "200000, 1, '', 200000",
            "200000, 2, '', 360000",
            "200000, 4, '   ', 720000",
            "200000, 5, '', 850000",
            "200000, 20, '', 3400000",
            "400000, 2, ' paw15 ', 612000",
            "500000, 6, PAW15, 2250000",
            "200000, 1, VIPPET25, 150000",
            "600000, 6, VIPPET25, 2460000"
    })
    @DisplayName("TC_JU_12: Tính giảm giá nhóm và mã PAW15 / VIPPET25 hợp lệ (gồm trần tối đa)")
    void calculateBill_validDiscountsAndCaps_returnsExpectedTotal(
            double basePrice, int petsCount, String memberCode, double expectedTotal) {
        assertEquals(expectedTotal, spaBillService.calculateBill(basePrice, petsCount, memberCode));
    }

    @Test
    @DisplayName("TC_JU_13: Mã PAW15 không được giảm khi subtotal >= 600.000 nhưng afterGroup < 600.000 (Bắt Bug #1)")
    void calculateBill_paw15AfterGroupBelow600k_shouldNotApplyMemberDiscount() {
        // basePrice = 300_000, petsCount = 2 -> subtotal = 600_000, afterGroup = 540_000 (< 600_000)
        // Theo BR-SPA-03: không đủ điều kiện afterGroup >= 600_000 nên phải trả về 540_000
        double total = spaBillService.calculateBill(300_000, 2, "PAW15");
        assertEquals(540_000, total);
    }
}
