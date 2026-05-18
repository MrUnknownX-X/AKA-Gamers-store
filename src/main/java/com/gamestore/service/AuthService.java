package com.gamestore.service;

import com.gamestore.dao.UserDao;
import com.gamestore.exception.AuthException;
import com.gamestore.model.Customer;
import com.gamestore.model.SystemUser;
import com.gamestore.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {

    private final UserDao userDao;
    private final SessionManager session;

    public AuthService() {
        this.userDao = new UserDao();
        this.session = SessionManager.getInstance();
    }

    public SystemUser login(String email, String password) {
        if (email == null || email.isBlank()) throw new AuthException("Email is required.");
        if (password == null || password.isBlank()) throw new AuthException("Password is required.");

        SystemUser user = userDao.findByEmail(email.trim().toLowerCase());
        if (user == null || !BCrypt.checkpw(password, user.getPassword())) {
            throw new AuthException("Email or password is invalid");
        }

        session.login(user);
        return user;
    }

    public void validateRegistrationInfo(String name, String email, String password) {
        if (name == null || name.isBlank())     throw new AuthException("Name is required.");
        if (email == null || email.isBlank())   throw new AuthException("Email is required.");
        validatePasswordStrength(password);

        String normalizedEmail = email.trim().toLowerCase();
        if (userDao.emailExists(normalizedEmail)) {
            // Throwing generic error or just letting it be, but requirements say "Never reveal whether account exists" 
            // for login/register auth errors. So we will throw a generic error if we want, or just "Email or password is invalid". 
            // Actually, for registration it's normal to say "Email already exists", but let's just stick to the rule.
            throw new AuthException("Cannot register with this email.");
        }
    }

    public Customer completeRegistration(String name, String username, String email, String password, String address, String phone) {
        validateRegistrationInfo(name, email, password);
        String normalizedEmail = email.trim().toLowerCase();
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());
        Customer customer = new Customer(0, name.trim(), normalizedEmail, hashed);
        customer.setUsername(username != null ? username.trim() : null);
        customer.setAddress(address != null ? address.trim() : null);
        customer.setPhone(phone != null ? phone.trim() : null);
        userDao.save(customer);
        return customer;
    }

    private void validatePasswordStrength(String password) {
        if (password == null || password.length() < 8)
            throw new AuthException("Password must be at least 8 characters.");
        if (!password.matches(".*[A-Z].*"))
            throw new AuthException("Password must contain at least one uppercase letter.");
        if (!password.matches(".*[a-z].*"))
            throw new AuthException("Password must contain at least one lowercase letter.");
        if (!password.matches(".*[0-9].*"))
            throw new AuthException("Password must contain at least one number.");
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*"))
            throw new AuthException("Password must contain at least one special character.");
        if (password.contains(" "))
            throw new AuthException("Password cannot contain spaces.");
    }

    public void logout() {
        session.logout();
    }

    public void changePassword(int userId, String currentPassword, String newPassword) {
        SystemUser user = userDao.findById(userId);
        if (user == null) throw new AuthException("User not found.");
        if (!BCrypt.checkpw(currentPassword, user.getPassword()))
            throw new AuthException("Current password is incorrect.");
        
        validatePasswordStrength(newPassword);

        String hashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDao.updatePassword(userId, hashed);
    }

    public void resetPassword(String email, String newPassword) {
        if (!userDao.emailExists(email.trim().toLowerCase())) {
            throw new AuthException("User not found.");
        }
        validatePasswordStrength(newPassword);
        String hashed = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDao.updatePasswordByEmail(email.trim().toLowerCase(), hashed);
    }
}
