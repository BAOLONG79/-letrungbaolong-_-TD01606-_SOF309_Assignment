package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private AuthService authService;
    private RegisterServlet registerServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        registerServlet = new RegisterServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: RegisterServlet.doPost hợp lệ redirect /login?registered=true")
    public void doPost_whenValidInput_redirectsToLoginWithRegisteredParam() throws Exception {
        when(req.getParameter("username")).thenReturn("new_staff");
        when(req.getParameter("email")).thenReturn("new_staff@petspa.vn");
        when(req.getParameter("password")).thenReturn("Pass1234");
        when(req.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(authService.register("new_staff", "new_staff@petspa.vn", "Pass1234", "Pass1234"))
                .thenReturn(new User(4, "new_staff", "new_staff@petspa.vn", "Pass1234", "USER", true));

        registerServlet.doPost(req, resp);

        verify(authService).register("new_staff", "new_staff@petspa.vn", "Pass1234", "Pass1234");
        verify(resp).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"}, description = "TC_NG_06: RegisterServlet.doPost dữ liệu lỗi gán error và forward register.jsp")
    public void doPost_whenInvalidInput_setsErrorAndForwardsToRegisterJsp() throws Exception {
        when(req.getParameter("username")).thenReturn("ab");
        when(req.getParameter("email")).thenReturn("bad-email");
        when(req.getParameter("password")).thenReturn("123");
        when(req.getParameter("confirmPassword")).thenReturn("456");
        when(authService.register("ab", "bad-email", "123", "456"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập phải từ 3–20 ký tự"));
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        registerServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tên đăng nhập phải từ 3–20 ký tự");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
