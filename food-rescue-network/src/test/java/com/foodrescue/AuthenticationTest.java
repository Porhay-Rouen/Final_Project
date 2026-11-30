package com.foodrescue;

import static org.junit.jupiter.api.Assertions.*;

import com.foodrescue.exception.AuthenticationException;
import com.foodrescue.model.org.Ecosystem;
import com.foodrescue.model.role.ShelterManagerRole;
import com.foodrescue.model.user.Session;
import com.foodrescue.model.user.User;
import com.foodrescue.security.AuthService;
import com.foodrescue.security.PasswordUtil;
import com.foodrescue.util.DataSeeder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AuthenticationTest {
    static Ecosystem eco;
    static AuthService auth;

    @BeforeAll
    static void setUp() {
        eco = DataSeeder.seed();
        auth = new AuthService(eco);
    }

    @Test
    void loginWithCorrectPasswordWorks() {
        Session s = auth.login("shelter.manager.a", DataSeeder.DEMO_PASSWORD);
        assertTrue(s.isActive());
        assertEquals("Shelter Manager", s.getUser().getRole().getName());
    }

    @Test
    void usernameIsNotCaseSensitive() {
        assertDoesNotThrow(() -> auth.login("SYSADMIN", DataSeeder.DEMO_PASSWORD));
    }

    @Test
    void wrongPasswordAndUnknownUserGiveTheSameMessage() {
        AuthenticationException wrongPw = assertThrows(AuthenticationException.class,
                () -> auth.login("sysadmin", "WrongPass1"));
        AuthenticationException noUser = assertThrows(AuthenticationException.class,
                () -> auth.login("nobody", "WrongPass1"));
        assertEquals(wrongPw.getMessage(), noUser.getMessage());
    }

    @Test
    void blankLoginIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> auth.login("", ""));
        assertThrows(IllegalArgumentException.class, () -> auth.login(null, null));
    }

    @Test
    void logoutEndsTheSession() {
        Session s = auth.login("netadmin", DataSeeder.DEMO_PASSWORD);
        auth.logout(s);
        assertFalse(s.isActive());
        assertNotNull(s.getLogoutTime());
    }

    @Test
    void usernamesMustBeUniqueIgnoringCase() {
        var shelter = eco.findOrganization("Community Shelter A").orElseThrow();
        assertThrows(IllegalArgumentException.class, () ->
                auth.registerOrgUser("Shelter.Manager.A", "Copy Cat", "Password123", new ShelterManagerRole(), shelter));
    }

    @Test
    void passwordsAreHashedAndSalted() {
        String h1 = PasswordUtil.hash("Password123");
        String h2 = PasswordUtil.hash("Password123");
        assertNotEquals(h1, h2);                       // different salt each time
        assertFalse(h1.contains("Password123"));       // never stored in plain text
        assertTrue(PasswordUtil.verify("Password123", h1));
        assertFalse(PasswordUtil.verify("password123", h1));
        User user = new User("user.one", "User One", "Password123", new ShelterManagerRole());
        assertTrue(user.checkPassword("Password123"));
        assertFalse(user.checkPassword("Password124"));
        assertFalse(user.checkPassword(null));
    }

    @Test
    void weakPasswordsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("weak.user", "Weak", "short1", new ShelterManagerRole()));
        assertThrows(IllegalArgumentException.class, () -> new User("weak.user", "Weak", "onlyletters", new ShelterManagerRole()));
        assertThrows(IllegalArgumentException.class, () -> new User("weak.user", "Weak", "12345678", new ShelterManagerRole()));
    }

    @Test
    void roleScopeDecidesWhatMustBeGiven() {
        assertThrows(IllegalArgumentException.class, () ->
                auth.registerUser("no.org", "No Org", "Password123", new ShelterManagerRole(), null, null));
    }
}
