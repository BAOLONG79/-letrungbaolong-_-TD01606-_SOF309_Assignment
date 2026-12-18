# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn AI (Y6)

## Phần 1: Test Plan Ngắn gọn (Y2)
- **Mục tiêu kiểm thử:** Đảm bảo các chức năng Xác thực, Quản lý Gói Chăm sóc Thú cưng và Tính hóa đơn Spa của hệ thống **Pet Spa Mini** hoạt động đúng với đặc tả chuẩn [BUSINESS_RULES.md](./BUSINESS_RULES.md), đồng thời phát hiện chính xác các sai lệch (bug) trong mã nguồn DEV.
- **Phạm vi kiểm thử:**
  - **Unit Test (JUnit 5):** `AuthService`, `PackageService`, `SpaBillService` (tập trung phân vùng tương đương, giá trị biên và các ngoại lệ).
  - **Servlet / Integration Test (TestNG + Mockito):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`, kèm phân nhóm `smoke` và `regression`.
  - **E2E UI Test (Selenium WebDriver + POM):** Các màn hình `register.jsp`, `login.jsp`, `packages.jsp` trên Embedded Tomcat 10.1.
- **Môi trường & Công cụ:** Java 17+ (chạy kiểm thử thực tế trên JDK 21), Maven 3.9.16, Embedded Tomcat 10.1.34, JUnit 5.11.4, TestNG 7.10.2, Mockito 5.14.2, Selenium 4.27.0 (Chrome / `--headless=new`), ExtentReports 5.1.2.
- **Chiến lược dữ liệu test:**
  - Unit Test gọi `DataStore.getInstance().reset()` trong `@BeforeEach` để cô lập trạng thái giữa các test.
  - Servlet Test dùng Mockito mock toàn bộ `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` và tầng Service.
  - Selenium UI Test dùng dữ liệu động gắn hậu tố timestamp (`user_<6 số>`, `PK-<6 số>`) để chạy lặp lại nhiều lần không bị lỗi trùng dữ liệu trên RAM của `AppServer`.
- **Tiêu chí Pass/Fail:**
  - Đạt tối thiểu 28 Test Case (thực tế: 30 Test Case).
  - Bộ `smoke` TestNG phải Pass 100%.
  - Mọi sai khác giữa code DEV và `BUSINESS_RULES.md` phải được Test Case ghi nhận **Fail** trung thực và lưu bằng chứng (Surefire/TestNG Report, Extent Report, Screenshot).

---

## Phần 2: Minh chứng 5 Giai đoạn Sử dụng AI (Y6)

### Giai đoạn 1: Phân tích `BUSINESS_RULES.md` & Thiết kế Test Case (Gen AI + RAG)
- **Prompt đã dùng:**
  > *"Đọc toàn bộ đặc tả `BUSINESS_RULES.md` và mã nguồn trong `src/main/` làm ngữ cảnh chuẩn. Hãy thiết kế 30 Test Case bằng kỹ thuật phân vùng tương đương, giá trị biên và negative test, chia rõ 3 phần: JUnit 5 (`Service`: 13 TC), TestNG (`Servlet` có tag `smoke`: 9 TC), và Selenium POM (`register.jsp`, `login.jsp`, `packages.jsp`: 8 TC). Nếu phát hiện code lệch đặc tả, thiết kế test theo đặc tả để bắt bug."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI bóc tách được đầy đủ các quy tắc `BR-AUTH-01..04`, `BR-PKG-01..07`, `BR-SPA-01..04` và xuất bảng gồm 30 Test Case (`TC_JU_01..13`, `TC_NG_01..09`, `TC_SE_01..08`).
  - Sinh viên rà soát và chuẩn hóa lại dữ liệu kiểm thử để các case Selenium tạo tài khoản/gói dùng mã động `PK-<6 số>` tuân thủ regex `^[A-Z0-9-]{3,15}$`, tránh xung đột khi chạy liên tiếp.

### Giai đoạn 2: Sinh code JUnit 5 (Service & Biên)
- **Prompt đã dùng:**
  > *"Dựa trên bảng JUnit 5 trong `testcase.md`, sinh 3 class test `AuthServiceTest`, `PackageServiceTest`, `SpaBillServiceTest` trong `src/test/java/com/demo/junit/`. Sử dụng `@BeforeEach` gọi `DataStore.getInstance().reset()` và `@ParameterizedTest` cho các giá trị biên."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI sinh đầy đủ 3 class với 13 phương thức test (47 lượt chạy thực tế khi mở rộng `@ParameterizedTest`).
  - Sinh viên kiểm tra lại các trường hợp biên của `SpaBillService` (`petsCount` = 1, 2, 4, 5, 20; trần giảm giá `300_000` cho `PAW15` và `600_000` cho `VIPPET25`), đồng thời giữ case `basePrice = 300_000, petsCount = 2` để bắt đúng ranh giới `subtotal >= 600_000` nhưng `afterGroup = 540_000 < 600_000`.

### Giai đoạn 3: Sinh code TestNG + Mockito (Servlet & `smoke`)
- **Prompt đã dùng:**
  > *"Viết bộ TestNG trong `src/test/java/com/demo/testng/` cho `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet` dùng Mockito mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`. Gắn group `smoke` cho các luồng chính và cấu hình chạy được `mvn test -Ptestng -Dgroups=smoke`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tạo 4 class `*ServletTestNG.java` với 9 phương thức test (4 `smoke`, 5 `regression`), đặt tên khớp cả `testng.xml` và pattern `**/testng/**/*Test*.java` của profile `testng-groups` trong `pom.xml`.
  - Sinh viên thêm `@BeforeMethod(alwaysRun = true)` để khi chạy riêng `-Dgroups=smoke` không bị bỏ qua bước khởi tạo mock.

### Giai đoạn 4: Sinh code Selenium POM + Screenshot / ExtentReport
- **Prompt đã dùng:**
  > *"Xây dựng Page Object Model (`LoginPage`, `RegisterPage`, `PackagesPage`) và các test E2E trong `src/test/java/com/demo/selenium/` bám theo các ID trong các file JSP. Tích hợp `ExtentReports`, tự động chụp screenshot vào `screenshots/` và hỗ trợ chạy Chrome `--headless=new` trên CI."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI tạo 3 Page Object và 3 class test (`RegisterSeleniumTest`, `LoginSeleniumTest`, `PackageSeleniumTest`) kèm `SeleniumSupport` tự kiểm tra và khởi chạy `AppServer` nếu cổng 8080 chưa mở.
  - Sinh viên điều chỉnh `PackagesPage` chờ `ExpectedConditions.stalenessOf(btn)` sau mỗi lần submit form POST và dùng `AfterTestExecutionCallback` để chụp ảnh màn hình **trước khi** `@AfterEach` đóng trình duyệt, tránh race condition và đảm bảo ảnh chụp trạng thái Fail ở `TC_SE_07` ghi nhận đúng thông báo lỗi trên UI.

### Giai đoạn 5: Đối soát Bug thực tế & Hoàn thiện CI/CD
- **Prompt đã dùng:**
  > *"Tạo file `.github/workflows/ci.yml` chạy tuần tự JUnit 5, TestNG (`smoke` và full), khởi chạy nền `AppServer` và chạy Selenium ở chế độ `--headless=new`, sau đó upload toàn bộ Surefire/TestNG/Extent Report và screenshots lên GitHub Actions Artifacts."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - AI cấu hình workflow trên `ubuntu-latest` với JDK 17, Chrome setup, kiểm tra health endpoint `/login` trước khi chạy Selenium, và dùng `if: always()` để luôn upload artifacts (`target/surefire-reports/`, `reports/`, `screenshots/`).
  - Với các bộ test chứa test case phát hiện bug đã cài sẵn (`junit`, `testng` full, `selenium`), cấu hình `continue-on-error: true` để CI vẫn tiếp tục chạy hết các giai đoạn và xuất đầy đủ báo cáo, trong khi bước `TestNG Smoke Tests` giữ kiểm tra nghiêm ngặt (4/4 Pass).
- **Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`):**
  1. **Bug #1 (`SpaBillService.java` dòng 48 — vi phạm `BR-SPA-03`):** Hàm `calculateBill` kiểm tra điều kiện áp dụng mã `PAW15` dựa trên `subtotal >= 600_000` thay vì `afterGroup >= 600_000`. Khi `basePrice = 300_000, petsCount = 2` (`subtotal = 600_000`, `afterGroup = 540_000`), code vẫn giảm thêm 15% còn `459_000` thay vì `540_000` (`TC_JU_13` **Fail**).
  2. **Bug #2 (`PackageServlet.java` dòng 46–47 — vi phạm `BR-PKG-01`):** Phương thức `doPost()` không kiểm tra `isAuthenticated(req)`. Khi gửi request `POST` chưa đăng nhập (`session == null`), servlet vẫn thực thi thêm/sửa/xóa dữ liệu thay vì chuyển hướng về `/login` (`TC_NG_09` **Fail**).
  3. **Bug #3 (`packages.jsp` dòng 53 — vi phạm `BR-PKG-07`):** Thẻ `<input type="hidden" id="package-id" name="packageId" value=""/>` đặt sai tên tham số là `packageId` trong khi `PackageServlet.doPost()` đọc `req.getParameter("id")`. Khi bấm **Sửa** rồi **Lưu gói**, `id` bị `null` nên hệ thống chạy nhầm vào luồng tạo mới và báo lỗi trùng mã gói (`TC_SE_07` **Fail**).

---

## Phần 3: Tổng hợp Báo cáo Bảo vệ (Yêu cầu 6)

| Báo cáo / Trình bày | JUnit 5 | TestNG | Selenium POM |
| :--- | :--- | :--- | :--- |
| **Testcase (`testcase.md`)** | 13 TC (`TC_JU_01` – `TC_JU_13`, 47 lượt chạy) | 9 TC (`TC_NG_01` – `TC_NG_09`, gồm 4 `smoke`) | 8 TC (`TC_SE_01` – `TC_SE_08`: Register 2, Login 2, Packages 4) |
| **Các class đã code** | `AuthServiceTest.java`, `PackageServiceTest.java`, `SpaBillServiceTest.java` | `LoginServletTestNG.java`, `RegisterServletTestNG.java`, `LogoutServletTestNG.java`, `PackageServletTestNG.java`, `testng.xml` | `LoginPage.java`, `RegisterPage.java`, `PackagesPage.java`, `SeleniumSupport.java`, `ExtentReportManager.java`, `RegisterSeleniumTest.java`, `LoginSeleniumTest.java`, `PackageSeleniumTest.java` |
| **Kết quả & Report** | 46 Pass / 1 Fail (bắt Bug #1). Report: `target/surefire-reports/` | Smoke: 4/4 Pass. Full: 8 Pass / 1 Fail (bắt Bug #2). Report: `target/surefire-reports/emailable-report.html`, `index.html` | 7 Pass / 1 Fail (bắt Bug #3). Report: `reports/selenium-extent-report.html`, `target/surefire-reports/`, `screenshots/*.png` |
