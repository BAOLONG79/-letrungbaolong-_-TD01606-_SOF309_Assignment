package com.demo.testng;

import com.demo.model.PetPackage;
import com.demo.model.User;
import com.demo.service.PackageService;
import com.demo.servlet.PackageServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.*;

public class PackageServletTestNG {

    private PackageService packageService;
    private PackageServlet packageServlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        packageService = mock(PackageService.class);
        packageServlet = new PackageServlet(packageService);
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke"}, description = "TC_NG_07: PackageServlet.doGet chưa đăng nhập phải redirect /login")
    public void doGet_whenNotAuthenticated_redirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        packageServlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verifyNoInteractions(packageService);
        verify(req, never()).getRequestDispatcher(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_08: PackageServlet.doGet đã đăng nhập có keyword gọi search và forward packages.jsp")
    public void doGet_whenAuthenticatedWithKeyword_searchesAndForwards() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true));
        when(req.getParameter("keyword")).thenReturn("Mèo");
        List<PetPackage> expected = Collections.singletonList(
                new PetPackage(3, "PK-003", "Spa Thư Giãn Bùn Khoáng", 600000, 8, "Mèo Anh")
        );
        when(packageService.search("Mèo")).thenReturn(expected);
        when(req.getRequestDispatcher("/WEB-INF/views/packages.jsp")).thenReturn(dispatcher);

        packageServlet.doGet(req, resp);

        verify(packageService).search("Mèo");
        verify(req).setAttribute("packages", expected);
        verify(req).setAttribute("keyword", "Mèo");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_NG_09: PackageServlet.doPost chưa đăng nhập phải redirect /login và không được xóa/tạo dữ liệu (Bắt Bug #2)")
    public void doPost_whenNotAuthenticated_shouldRedirectToLoginWithoutModifyingData() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");
        when(req.getRequestDispatcher("/WEB-INF/views/packages.jsp")).thenReturn(dispatcher);

        packageServlet.doPost(req, resp);

        // Theo BR-PKG-01: chưa đăng nhập phải chuyển hướng về /login và tuyệt đối không thêm/sửa/xóa dữ liệu
        verify(resp).sendRedirect("/login");
        verifyNoInteractions(packageService);
    }
}
