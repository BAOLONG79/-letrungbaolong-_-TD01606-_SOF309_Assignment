package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private AuthService authService;
    private LoginServlet loginServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = mock(AuthService.class);
        loginServlet = new LoginServlet(authService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"}, description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward tới login.jsp")
    public void doGet_whenNotLoggedIn_forwardsToLoginJsp() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("registered")).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        loginServlet.doGet(req, resp);

        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"smoke"}, description = "TC_NG_02: LoginServlet.doPost hợp lệ tạo session và redirect tới /packages")
    public void doPost_whenValidCredentials_createsSessionAndRedirects() throws Exception {
        HttpSession newSession = mock(HttpSession.class);
        User user = new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true);
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(user);
        when(req.getSession(true)).thenReturn(newSession);

        loginServlet.doPost(req, resp);

        verify(newSession).setAttribute("currentUser", user);
        verify(resp).sendRedirect("/packages");
    }

    @Test(groups = {"regression"}, description = "TC_NG_03: LoginServlet.doPost sai thông tin hoặc tài khoản bị khóa trả về login.jsp kèm error")
    public void doPost_whenInvalidOrLocked_setsErrorAndForwardsToLoginJsp() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Wrong123");
        when(authService.login("admin", "Wrong123")).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        loginServlet.doPost(req, resp);

        verify(req).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(req, resp);

        reset(req, resp, dispatcher);
        when(req.getContextPath()).thenReturn("");
        when(req.getParameter("username")).thenReturn("locked");
        when(req.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123")).thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        loginServlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(req, resp);
    }
}
