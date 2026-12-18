# Danh sách Test Case — Pet Spa Mini (SOF309)

> Tài liệu đối chiếu chuẩn: [BUSINESS_RULES.md](./BUSINESS_RULES.md)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Kết quả thực thi thực tế | Ghi chú |
| :--- | :---: | :---: | :--- | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 13 TC (47 lượt chạy với `@ParameterizedTest`) | 46 Pass, **1 Fail (`TC_JU_13`)** | Phát hiện Bug #1 tại `SpaBillService.calculateBill` |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 9 TC (4 `smoke`, 5 `regression`) | Smoke: **4/4 Pass**; Full: 8 Pass, **1 Fail (`TC_NG_09`)** | Phát hiện Bug #2 tại `PackageServlet.doPost` |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 8 TC (Register 2, Login 2, Packages 4) | 7 Pass, **1 Fail (`TC_SE_07`)** | Phát hiện Bug #3 tại `packages.jsp` (`name="packageId"`), kèm ExtentReport & Screenshot |
| **Tổng cộng** | **≥ 28** | **30 TC** | **27/30 TC Pass, 3 TC Fail (đúng 3 Bug)** | Tổng lượt thực thi Maven: 64 runs (61 Pass, 3 Fail) |

---

## 2. JUnit 5 Test Cases (`AuthService`, `PackageService`, `SpaBillService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | `AuthService.login` thành công với tài khoản active | `username=" admin "`, `password="Admin123"` | Trả về `User` hợp lệ có `username="admin"`, `role="ADMIN"` | Trả về `User` hợp lệ (`username="admin"`, `role="ADMIN"`, `active=true`) | **Pass** |
| TC_JU_02 | `AuthService.login` thất bại khi sai thông tin hoặc rỗng/`null` | `null`, `""`, `"   "`, sai mật khẩu, user không tồn tại | Trả về `null` | Trả về `null` ở tất cả các trường hợp | **Pass** |
| TC_JU_03 | `AuthService.login` tài khoản bị khóa | `username="locked"`, `password="Locked123"` | Ném `IllegalStateException` chứa `"Tài khoản đã bị khóa"` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | **Pass** |
| TC_JU_04 | `AuthService.isValidPassword` kiểm tra biên và quy tắc | `"Abc123"` (6 ký tự), 32 ký tự, `"Ab123"` (5 ký tự), 33 ký tự, `"Abc 123"`, `"abcdef"`, `"123456"`, `null` | 6 & 32 ký tự đủ chữ+số không khoảng trắng trả về `true`; các case còn lại trả về `false` | Khớp 100% ở tất cả các giá trị biên và phân vùng | **Pass** |
| TC_JU_05 | `AuthService.register` thành công với dữ liệu hợp lệ | `username=" new_user01 "`, `email=" new01@petspa.vn "`, `password="Pass1234"`, `confirmPassword="Pass1234"` | Trả về `User` mới đã trim, `role="USER"`, `active=true`, lưu vào `DataStore` | Tạo thành công `User` mới với `role="USER"`, `active=true` | **Pass** |
| TC_JU_06 | `AuthService.register` thất bại khi sai định dạng / trùng / xác nhận mật khẩu lệch | Username `"ab"` (<3 ký tự), trùng `"admin"`, email sai định dạng, email trùng `"staff@petspa.vn"`, mật khẩu yếu, `confirmPassword` khác `password` | Ném `IllegalArgumentException` | Cả 6 trường hợp đều ném `IllegalArgumentException` | **Pass** |
| TC_JU_07 | `PackageService.create` thành công tại các giá trị biên hợp lệ | `code=" pk-900 "`, `name="AB"`, `basePrice=1` hoặc `20_000_000`, `dailySlots=0` hoặc `100`, `petType="Chó"` | Tạo thành công, `code` chuẩn hóa thành `"PK-900"`, lưu vào `DataStore` | Lưu thành công, `code` được chuẩn hóa in hoa và trim đúng | **Pass** |
| TC_JU_08 | `PackageService.create` thất bại khi vi phạm biên hoặc trùng mã | `code="pk-001"` (trùng), `code="A@1"`, `name="A"`, `basePrice=0` / `20_000_001`, `dailySlots=-1` / `101`, `petType="X"` | Ném `IllegalArgumentException` | Cả 8 trường hợp biên/trùng mã đều ném `IllegalArgumentException` | **Pass** |
| TC_JU_09 | `PackageService.update` & `delete` hợp lệ và khi ID không tồn tại | Update ID `1` giữ nguyên mã `"PK-001"`; update/delete ID `9999` | Update ID `1` thành công; ID `9999` ném `IllegalArgumentException` | Update ID `1` thành công; ID `9999` ném đúng `IllegalArgumentException` | **Pass** |
| TC_JU_10 | `PackageService.search` với từ khóa rỗng, `null` và không phân biệt hoa/thường | `keyword=null`, `""`, `"pk-003"`, `"Bùn Khoáng"`, `"mèo anh"` | `null`/rỗng trả về đủ 5 gói mẫu; có từ khóa lọc đúng theo `code`/`name`/`petType` | Trả về đủ 5 gói khi rỗng và lọc chính xác `PK-003` theo từ khóa | **Pass** |
| TC_JU_11 | `SpaBillService.calculateBill` với đầu vào không hợp lệ | `basePrice=0`, `-10000`, `petsCount=0`, `petsCount=21`, `memberCode="GIAM50"` | Ném `IllegalArgumentException` | Cả 5 trường hợp đều ném `IllegalArgumentException` | **Pass** |
| TC_JU_12 | `SpaBillService.calculateBill` giảm giá nhóm & mã `PAW15` / `VIPPET25` hợp lệ (gồm trần tối đa) | Không mã (`1,2,4,5,20` bé); `PAW15` (`400k,2` bé -> `612k`; `500k,6` bé chạm trần `300k` -> `2.250k`); `VIPPET25` (`200k,1` bé -> `150k`; `600k,6` bé chạm trần `600k` -> `2.460k`) | Trả về đúng tổng tiền sau giảm giá nhóm, thành viên và mức trần | Khớp chính xác cả 9 bộ dữ liệu | **Pass** |
| TC_JU_13 | `SpaBillService.calculateBill` mã `PAW15` khi `subtotal >= 600_000` nhưng `afterGroup < 600_000` *(Bắt Bug #1)* | `basePrice=300_000`, `petsCount=2`, `memberCode="PAW15"` (`subtotal=600_000`, `afterGroup=540_000`) | Theo `BR-SPA-03` không đủ điều kiện `afterGroup >= 600_000` nên trả về `540_000` | Trả về `459_000.0` (do code kiểm tra `subtotal >= 600_000` thay vì `afterGroup >= 600_000`) | **Fail (Bug #1)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `PackageServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null`, param `registered == null` | Forward tới `/WEB-INF/views/login.jsp` | Forward đúng tới `/WEB-INF/views/login.jsp` | **Pass** |
| TC_NG_02 | `smoke` | `LoginServlet.doPost` đăng nhập thành công | `AuthService.login` trả về `User` hợp lệ | Tạo `HttpSession`, lưu `currentUser`, redirect `/packages` | Lưu `currentUser` vào session và redirect `/packages` | **Pass** |
| TC_NG_03 | `regression` | `LoginServlet.doPost` sai mật khẩu hoặc tài khoản bị khóa | `AuthService.login` trả về `null` hoặc ném `IllegalStateException` | Set attribute `error`, forward về `/WEB-INF/views/login.jsp` | Set `error` và forward về `login.jsp` | **Pass** |
| TC_NG_04 | `smoke` | `LogoutServlet.doGet` hủy session | `session != null` | Gọi `session.invalidate()` và redirect `/login` | Gọi `invalidate()` và redirect `/login` | **Pass** |
| TC_NG_05 | `regression` | `RegisterServlet.doPost` đăng ký hợp lệ | `AuthService.register` thành công | Redirect `/login?registered=true` | Gọi `sendRedirect("/login?registered=true")` | **Pass** |
| TC_NG_06 | `regression` | `RegisterServlet.doPost` dữ liệu không hợp lệ | `AuthService.register` ném `IllegalArgumentException` | Set attribute `error`, forward về `/WEB-INF/views/register.jsp` | Set `error` và forward về `register.jsp` | **Pass** |
| TC_NG_07 | `smoke` | `PackageServlet.doGet` khi chưa đăng nhập | `session == null` | Redirect `/login`, không gọi `packageService`, không forward `packages.jsp` | Redirect `/login` và `verifyNoInteractions(packageService)` đạt | **Pass** |
| TC_NG_08 | `regression` | `PackageServlet.doGet` đã đăng nhập với từ khóa tìm kiếm | `session` có `currentUser`, `keyword="Mèo"` | Gọi `packageService.search("Mèo")`, set `packages` & `keyword`, forward `/WEB-INF/views/packages.jsp` | Tìm kiếm đúng và forward `packages.jsp` | **Pass** |
| TC_NG_09 | `regression` | `PackageServlet.doPost` khi chưa đăng nhập *(Bắt Bug #2)* | `session == null`, gửi POST `action="delete"`, `id="1"` | Theo `BR-PKG-01` phải redirect `/login` và không gọi `packageService` | Không gọi `sendRedirect("/login")`, vẫn gọi `packageService.delete(1)` do thiếu kiểm tra `isAuthenticated(req)` | **Fail (Bug #2)** |

---

## 4. Selenium POM Test Cases (`register.jsp`, `login.jsp`, `packages.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công | Mở `/register` -> nhập `username`, `email` động theo timestamp, `password="Pass1234"`, `confirmPassword="Pass1234"` -> bấm `#btn-register` | Chuyển hướng `/login?registered=true`, hiển thị `#success-msg` | Chuyển đúng `/login?registered=true`, `#success-msg` hiển thị thông báo thành công (đã chụp screenshot) | **Pass** |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` -> nhập thông tin hợp lệ nhưng `confirmPassword="Khac1234"` -> bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` thông báo không khớp | Ở lại `/register`, `#error-msg` hiển thị lỗi không khớp (đã chụp screenshot) | **Pass** |
| TC_SE_03 | Đăng nhập thành công trên trình duyệt | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` | Chuyển hướng `/packages`, `#welcome-user` chứa `admin` | Chuyển `/packages`, `#welcome-user` hiển thị `"Xin chào, admin"` (đã chụp screenshot) | **Pass** |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Ở lại `/login`, `#error-msg` chứa `"Tài khoản đã bị khóa"` | `#error-msg` hiển thị `"Tài khoản đã bị khóa"` (đã chụp screenshot) | **Pass** |
| TC_SE_05 | Tạo mới gói Spa với mã động | Đăng nhập -> nhập mã động `PK-<6 số>`, tên, giá `350000`, suất `12`, loại `Chó & Mèo` -> bấm `#btn-save` | Hiển thị `#success-msg` và bảng `#package-table` chứa mã gói vừa tạo | Hiển thị `#success-msg` và dòng mới trong `#package-table` (đã chụp screenshot) | **Pass** |
| TC_SE_06 | Tìm kiếm gói Spa theo từ khóa | Đăng nhập -> nhập `"Bùn Khoáng"` vào `#search-input` -> bấm `#btn-search` | Bảng `#package-table` hiển thị dòng `PK-003` và lọc bỏ các gói không khớp | Bảng hiển thị đúng 1 dòng `PK-003` (đã chụp screenshot) | **Pass** |
| TC_SE_07 | Sửa gói Spa bằng nút Sửa *(Bắt Bug #3)* | Đăng nhập -> tạo gói động -> bấm `#btn-edit-{id}` -> đổi tên gói (giữ nguyên mã) -> bấm `#btn-save` | Theo `BR-PKG-07` phải cập nhật thành công và hiển thị `#success-msg` | Hiển thị `#error-msg` trùng mã gói do `packages.jsp` dùng `name="packageId"` thay vì `name="id"` khiến servlet gọi `create()` thay vì `update()` (đã chụp screenshot FAIL) | **Fail (Bug #3)** |
| TC_SE_08 | Xóa gói Spa vừa tạo và Đăng xuất | Đăng nhập -> tạo gói động -> bấm `#btn-delete-{id}` -> bấm `#btn-logout` | Hiển thị `#success-msg` đã xóa, dòng bị xóa khỏi `#package-table`, logout chuyển về `/login` | Xóa thành công và logout chuyển về `/login` (đã chụp screenshot) | **Pass** |
