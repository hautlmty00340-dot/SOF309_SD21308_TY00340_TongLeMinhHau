package com.aubadminton.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit test cho AuthController, đối chiếu quy tắc nghiệp vụ mô tả trong docs/TEST_CASES.md
 * (W1-AUTH-01..06). Dùng Mockito để giả lập JdbcTemplate, không cần SQL Server thật.
 */
class AuthControllerTest {

    private JdbcTemplate db;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        db = mock(JdbcTemplate.class);
        controller = new AuthController(db);
        // Mặc định: chưa có username/phone trùng, mọi lệnh ghi đều thành công.
        when(db.queryForObject(anyString(), eq(Integer.class), any(), any())).thenReturn(0);
        when(db.update(anyString(), any(Object[].class))).thenReturn(1);
    }

    private Map<String, String> registerBody(String fullname, String username, String password, String phone) {
        Map<String, String> body = new HashMap<>();
        body.put("fullname", fullname);
        body.put("username", username);
        body.put("password", password);
        body.put("phone", phone);
        return body;
    }

    private Map<String, Object> userRow(String role) {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1);
        user.put("fullname", "Nguyen Van A");
        user.put("username", "nguyenvana");
        user.put("password", "CurrentPass123");
        user.put("role", role);
        user.put("phone", "0987654321");
        user.put("email", "a@example.com");
        user.put("address", "");
        user.put("avatar_style", "forest");
        user.put("avatar_image", "");
        return user;
    }

    private MockHttpServletRequest authenticatedRequest(String role) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user_id", 1);
        session.setAttribute("role", role);
        session.setAttribute("phone", "0987654321");
        session.setAttribute("fullname", "Nguyen Van A");
        request.setSession(session);
        return request;
    }

    @ParameterizedTest(name = "[{index}] fullname=''{0}'' username=''{1}'' password=''{2}'' phone=''{3}'' -> {4}")
    @DisplayName("W1-AUTH-02: Validation đăng ký với các bộ dữ liệu biên")
    @CsvSource({
            "A, validUser, Pass@1234, 0987654321, 400",          // fullname 1 ký tự: dưới biên dưới (2)
            "Valid Name, ab, Pass@1234, 0987654321, 400",        // username 2 ký tự: dưới biên dưới (3)
            "Valid Name, validUser, short1, 0987654321, 400",    // password 6 ký tự: dưới biên dưới (8)
            "Valid Name, validUser, Pass@1234, 123, 400",        // phone 3 số: dưới biên dưới (9)
            "Valid Name, abc, Pass@1234, 0987654321, 201",        // username đúng biên dưới 3 ký tự
            "Valid Name, aaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, Pass@1234, 0987654321, 201", // username đúng biên trên 30 ký tự
            "Valid Name, aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa, Pass@1234, 0987654321, 400", // username vượt biên trên
            "Valid Name, validUser, Pass1234, 0987654321, 201"    // password đúng biên dưới 8 ký tự
    })
    void testRegisterValidation(String fullname, String username, String password, String phone, int expectedStatus) {
        ResponseEntity<Map<String, Object>> response = controller.register(registerBody(fullname, username, password, phone));
        assertEquals(expectedStatus, response.getStatusCode().value());
        assertEquals(expectedStatus == 201, response.getBody().get("success"));
    }

    @Test
    @DisplayName("W1-AUTH-03: Đăng ký trùng username/số điện thoại -> 409 Conflict")
    void testRegisterDuplicateReturnsConflict() {
        when(db.queryForObject(anyString(), eq(Integer.class), any(), any())).thenReturn(1);
        ResponseEntity<Map<String, Object>> response = controller.register(
                registerBody("Valid Name", "validUser", "Pass@1234", "0987654321"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(Boolean.FALSE, response.getBody().get("success"));
        verify(db, never()).update(contains("INSERT INTO users"), any(Object[].class));
    }

    @Test
    @DisplayName("W1-AUTH-01: Đăng ký hợp lệ -> 201 và không bị từ chối trùng lặp")
    void testRegisterSuccess() {
        ResponseEntity<Map<String, Object>> response = controller.register(
                registerBody("Nguyen Van A", "nguyenvana", "Pass@1234", "0987654321"));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(Boolean.TRUE, response.getBody().get("success"));
    }

    @Test
    @DisplayName("Đăng nhập thiếu username hoặc mật khẩu -> 400")
    void testLoginMissingFields() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        ResponseEntity<Map<String, Object>> response = controller.login(Map.of("username", ""), request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @DisplayName("W1-AUTH-05: Đăng nhập với tài khoản không tồn tại -> 401")
    void testLoginUserNotFound() {
        when(db.queryForList(anyString(), eq("ghost"))).thenReturn(List.of());
        MockHttpServletRequest request = new MockHttpServletRequest();
        ResponseEntity<Map<String, Object>> response = controller.login(
                Map.of("username", "ghost", "password", "whatever1"), request);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("W1-AUTH-05: Đăng nhập sai mật khẩu -> 401")
    void testLoginWrongPassword() {
        Map<String, Object> stored = new HashMap<>();
        stored.put("id", 1);
        stored.put("fullname", "Nguyen Van A");
        stored.put("username", "nguyenvana");
        stored.put("password", "secret123"); // hash kiểu cũ (không tiền tố pbkdf2$) để so khớp trực tiếp
        stored.put("role", "user");
        stored.put("phone", "0987654321");
        when(db.queryForList(anyString(), eq("nguyenvana"))).thenReturn(List.of(stored));
        MockHttpServletRequest request = new MockHttpServletRequest();
        ResponseEntity<Map<String, Object>> response = controller.login(
                Map.of("username", "nguyenvana", "password", "wrongpass"), request);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("W1-AUTH-04: Đăng nhập đúng mật khẩu -> 200 và tạo session")
    void testLoginSuccessCreatesSession() {
        Map<String, Object> stored = new HashMap<>();
        stored.put("id", 1);
        stored.put("fullname", "Nguyen Van A");
        stored.put("username", "nguyenvana");
        stored.put("password", "secret123");
        stored.put("role", "user");
        stored.put("phone", "0987654321");
        when(db.queryForList(anyString(), eq("nguyenvana"))).thenReturn(List.of(stored));
        MockHttpServletRequest request = new MockHttpServletRequest();
        ResponseEntity<Map<String, Object>> response = controller.login(
                Map.of("username", "nguyenvana", "password", "secret123"), request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(request.getSession(false));
        assertEquals("user", request.getSession(false).getAttribute("role"));
    }

    @Test
    @DisplayName("W1-AUTH-06: Chưa đăng nhập gọi /api/auth/me -> 401")
    void testMeWithoutSessionReturnsUnauthorized() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        ResponseEntity<Map<String, Object>> response = controller.me(request);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    @DisplayName("W1-AUTH-06: Đăng xuất hủy session, /api/auth/me sau đó trả 401")
    void testLogoutInvalidatesSession() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user_id", 1);
        request.setSession(session);

        Map<String, Object> result = controller.logout(request);
        assertEquals(Boolean.TRUE, result.get("success"));
        assertTrue(session.isInvalid());

        ResponseEntity<Map<String, Object>> me = controller.me(request);
        assertEquals(HttpStatus.UNAUTHORIZED, me.getStatusCode());
    }

    @Test
    @DisplayName("Cập nhật hồ sơ khi chưa đăng nhập -> 401")
    void testProfileRequiresLogin() {
        ResponseEntity<Map<String, Object>> response = controller.profile(
                Map.of("fullname", "Nguyen Van A", "email", "a@example.com", "avatar_style", "forest"),
                new MockHttpServletRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Cập nhật hồ sơ từ chối email sai định dạng -> 400")
    void testProfileRejectsInvalidEmail() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));

        ResponseEntity<Map<String, Object>> response = controller.profile(
                Map.of("fullname", "Nguyen Van A", "phone", "0987654321", "email", "not-an-email",
                        "address", "", "avatar_style", "forest"), authenticatedRequest("user"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Cập nhật hồ sơ hợp lệ -> 200 và cập nhật session")
    void testProfileUpdatesUserAndSession() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));

        MockHttpServletRequest request = authenticatedRequest("user");
        ResponseEntity<Map<String, Object>> response = controller.profile(
                Map.of("fullname", "Nguyen Van B", "phone", "0987654321", "email", "b@example.com",
                        "address", "Quan 1", "avatar_style", "ocean"), request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Nguyen Van B", request.getSession(false).getAttribute("fullname"));
        verify(db).update(contains("UPDATE users SET fullname=?"), any(Object[].class));
    }

    @Test
    @DisplayName("Đổi mật khẩu không khớp xác nhận -> 400 và không ghi DB")
    void testChangePasswordRejectsMismatchedConfirmation() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));

        ResponseEntity<Map<String, Object>> response = controller.changePassword(
                Map.of("currentPassword", "CurrentPass123", "newPassword", "NewPass123",
                        "confirmPassword", "OtherPass123"), authenticatedRequest("user"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Đổi mật khẩu hợp lệ -> 200 và kết thúc session hiện tại")
    void testChangePasswordInvalidatesSession() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));

        MockHttpServletRequest request = authenticatedRequest("user");
        MockHttpSession session = (MockHttpSession) request.getSession(false);
        ResponseEntity<Map<String, Object>> response = controller.changePassword(
                Map.of("currentPassword", "CurrentPass123", "newPassword", "NewPass123",
                        "confirmPassword", "NewPass123"), request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(session.isInvalid());
        verify(db).update(contains("UPDATE users SET password=?"), any(Object[].class));
    }

    @Test
    @DisplayName("Admin không được xóa tài khoản qua endpoint tự xóa -> 403")
    void testAdminCannotDeleteOwnAccount() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("admin")));

        ResponseEntity<Map<String, Object>> response = controller.deleteAccount(
                Map.of("confirmation", "XOA TAI KHOAN", "currentPassword", "CurrentPass123"),
                authenticatedRequest("admin"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Không xóa tài khoản khi còn booking đang hiệu lực -> 409")
    void testDeleteAccountBlockedByActiveBooking() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));
        when(db.queryForObject(contains("FROM bookings WHERE customer_phone"), eq(Integer.class), eq("0987654321")))
                .thenReturn(1);

        ResponseEntity<Map<String, Object>> response = controller.deleteAccount(
                Map.of("confirmation", "XOA TAI KHOAN", "currentPassword", "CurrentPass123"),
                authenticatedRequest("user"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Chỉ xóa tài khoản sau khi xác nhận đúng, không còn booking -> 200")
    void testDeleteAccountAnonymizesHistoryAndInvalidatesSession() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));
        when(db.queryForObject(contains("FROM bookings WHERE customer_phone"), eq(Integer.class), eq("0987654321")))
                .thenReturn(0);
        MockHttpServletRequest request = authenticatedRequest("user");
        MockHttpSession session = (MockHttpSession) request.getSession(false);

        ResponseEntity<Map<String, Object>> response = controller.deleteAccount(
                Map.of("confirmation", "XOA TAI KHOAN", "currentPassword", "CurrentPass123"), request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(session.isInvalid());
        verify(db).update(contains("UPDATE bookings SET customer_name=?"), any(Object[].class));
        verify(db).update(contains("DELETE FROM users WHERE id=?"), any(Object[].class));
    }

    @Test
    @DisplayName("Tải avatar không đăng nhập -> 401")
    void testUploadAvatarRequiresLogin() {
        MockMultipartFile file = new MockMultipartFile("file", "avatar.png", "image/png", new byte[]{1, 2, 3});

        ResponseEntity<Map<String, Object>> response = controller.uploadAvatar(file, new MockHttpServletRequest());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Tải avatar từ chối nội dung không phải ảnh -> 400")
    void testUploadAvatarRejectsInvalidImageSignature() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));
        MockMultipartFile file = new MockMultipartFile("file", "avatar.png", "image/png",
                "not an image".getBytes());

        ResponseEntity<Map<String, Object>> response = controller.uploadAvatar(file, authenticatedRequest("user"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(db, never()).update(anyString(), any(Object[].class));
    }

    @Test
    @DisplayName("Khôi phục avatar mặc định khi đã đăng nhập -> 200")
    void testResetAvatarClearsStoredImage() {
        when(db.queryForList(anyString(), eq(1))).thenReturn(List.of(userRow("user")));

        ResponseEntity<Map<String, Object>> response = controller.resetAvatar(authenticatedRequest("user"));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(db).update(contains("UPDATE users SET avatar_image=''"), eq(1));
    }

    @Test
    @DisplayName("API khôi phục mật khẩu báo chưa triển khai, không ghi dữ liệu")
    void testPasswordRecoveryExplicitlyNotImplemented() {
        ResponseEntity<Map<String, Object>> response = controller.resetPassword();

        assertEquals(HttpStatus.NOT_IMPLEMENTED, response.getStatusCode());
        verifyNoInteractions(db);
    }
}
