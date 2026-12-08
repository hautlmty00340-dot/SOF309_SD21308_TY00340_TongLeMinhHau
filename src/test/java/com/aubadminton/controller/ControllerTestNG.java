package com.aubadminton.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** TestNG checks for AU Badminton REST controllers; database access is mocked. */
public class ControllerTestNG {

    @Test(groups = "smoke", description = "Health endpoint reports a reachable database")
    public void healthReportsDatabaseAvailable() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        when(db.queryForObject("SELECT 1", Integer.class)).thenReturn(1);

        Map<String, Object> response = new HealthController(db).health();

        Assert.assertEquals(response.get("success"), Boolean.TRUE);
        Assert.assertEquals(response.get("status"), "OK");
    }

    @Test(groups = "regression", description = "Health endpoint reports a database failure")
    public void healthReportsDatabaseUnavailable() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        when(db.queryForObject("SELECT 1", Integer.class)).thenThrow(new RuntimeException("connection refused"));

        Map<String, Object> response = new HealthController(db).health();

        Assert.assertEquals(response.get("success"), Boolean.FALSE);
        Assert.assertEquals(response.get("status"), "ERROR");
    }

    @Test(groups = "regression", description = "Registration rejects a username below the minimum length")
    public void registrationRejectsShortUsername() {
        AuthController controller = new AuthController(mock(JdbcTemplate.class));
        Map<String, String> body = Map.of(
                "fullname", "Valid Name", "username", "ab", "password", "Pass@1234", "phone", "0987654321");

        Assert.assertEquals(controller.register(body).getStatusCode(), HttpStatus.BAD_REQUEST);
    }

    @Test(groups = "smoke", description = "Login rejects an empty username")
    public void loginRejectsMissingUsername() {
        AuthController controller = new AuthController(mock(JdbcTemplate.class));
        MockHttpServletRequest request = new MockHttpServletRequest();

        Assert.assertEquals(controller.login(Map.of("username", "", "password", "Pass@1234"), request)
                .getStatusCode(), HttpStatus.BAD_REQUEST);
    }

    @Test(groups = "smoke", description = "Profile update requires an authenticated session")
    public void profileUpdateRequiresLogin() {
        AuthController controller = new AuthController(mock(JdbcTemplate.class));
        MockHttpServletRequest request = new MockHttpServletRequest();

        Assert.assertEquals(controller.profile(Map.of("fullname", "Valid Name"), request).getStatusCode(),
                HttpStatus.UNAUTHORIZED);
    }

    @Test(groups = "smoke", description = "Public court list returns data from the controller")
    public void publicCourtListReturnsSuccess() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        CourtsController controller = new CourtsController();
        ReflectionTestUtils.setField(controller, "jdbcTemplate", db);
        when(db.queryForList(anyString())).thenReturn(List.of(Map.of("court_id", 1, "name", "Court 1")));

        var response = controller.getCourts();

        Assert.assertEquals(response.getStatusCode(), HttpStatus.OK);
        Assert.assertEquals(response.getBody().get("success"), Boolean.TRUE);
    }

    @Test(groups = "regression", description = "Missing court detail returns 404")
    public void missingCourtReturnsNotFound() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        CourtsController controller = new CourtsController();
        ReflectionTestUtils.setField(controller, "jdbcTemplate", db);
        when(db.queryForList(anyString(), eq(999999))).thenReturn(List.of());

        Assert.assertEquals(controller.getCourtById(999999).getStatusCode(), HttpStatus.NOT_FOUND);
    }

    @Test(groups = "regression", description = "Booking history is denied when the session has no phone number")
    public void bookingHistoryWithoutPhoneIsDenied() {
        JdbcTemplate db = mock(JdbcTemplate.class);
        SettingsController settings = new SettingsController(db);
        BookingsController controller = new BookingsController(db, settings);

        var response = controller.getBookings(null, null, null, null, new MockHttpServletRequest());

        Assert.assertEquals(response.getStatusCode(), HttpStatus.FORBIDDEN);
    }
}
