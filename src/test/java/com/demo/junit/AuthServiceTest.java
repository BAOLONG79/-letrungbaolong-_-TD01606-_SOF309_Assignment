package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản active (có trim username)")
    void login_validActiveUser_returnsUser() {
        User user = authService.login(" admin ", "Admin123");
        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest
    @CsvSource({
            "admin, WrongPass1",
            "unknown_user, Admin123",
            "'   ', Admin123",
            "admin, ''"
    })
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai thông tin hoặc rỗng trả về null")
    void login_invalidCredentials_returnsNull(String username, String password) {
        assertNull(authService.login(username, password));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void login_lockedUser_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertTrue(ex.getMessage().contains("Tài khoản đã bị khóa"));
    }

    @ParameterizedTest
    @CsvSource({
            "Abc123, true",
            "A1234567890123456789012345678901, true",
            "Ab123, false",
            "A12345678901234567890123456789012, false",
            "'Abc 123', false",
            "abcdef, false",
            "123456, false"
    })
    @DisplayName("TC_JU_04: Kiểm tra giá trị biên và quy tắc mật khẩu")
    void isValidPassword_boundariesAndRules_returnsExpected(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
        assertFalse(authService.isValidPassword(null));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản thành công trả về User role USER và active=true")
    void register_validInput_savesAndReturnsUser() {
        User created = authService.register(" new_user01 ", " new01@petspa.vn ", "Pass1234", "Pass1234");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("new01@petspa.vn", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @CsvSource({
            "ab, valid@petspa.vn, Pass1234, Pass1234",
            "admin, newmail@petspa.vn, Pass1234, Pass1234",
            "valid_user, invalid-email, Pass1234, Pass1234",
            "valid_user, staff@petspa.vn, Pass1234, Pass1234",
            "valid_user, newmail@petspa.vn, weak, weak",
            "valid_user, newmail@petspa.vn, Pass1234, Diff1234"
    })
    @DisplayName("TC_JU_06: Đăng ký thất bại khi sai định dạng, trùng lặp hoặc xác nhận mật khẩu không khớp")
    void register_invalidInput_throwsIllegalArgumentException(
            String username, String email, String password, String confirmPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword)
        );
    }
}
