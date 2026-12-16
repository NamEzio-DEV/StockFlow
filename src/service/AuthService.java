package service;

import dao.UserDao;
import model.User;
import util.AppException;
import util.PasswordUtil;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public User login(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new AppException("Vui lòng nhập tên đăng nhập.");
        }
        if (password == null || password.isEmpty()) {
            throw new AppException("Vui lòng nhập mật khẩu.");
        }
        User u = userDao.findByUsername(username.trim());
        if (u == null || !u.active() || !PasswordUtil.matches(password, u.passwordHash())) {
            throw new AppException("Sai tên đăng nhập hoặc mật khẩu.");
        }
        return u;
    }

    public void changePassword(User user, String oldPassword, String newPassword, String confirm) {
        User fresh = userDao.findByUsername(user.username());
        if (fresh == null || !PasswordUtil.matches(oldPassword, fresh.passwordHash())) {
            throw new AppException("Mật khẩu hiện tại không đúng.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new AppException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (newPassword.length() > 72) {
            throw new AppException("Mật khẩu mới tối đa 72 ký tự.");
        }
        if (!newPassword.equals(confirm)) {
            throw new AppException("Mật khẩu xác nhận không khớp.");
        }
        userDao.updatePassword(user.userId(), PasswordUtil.hash(newPassword));
    }
}
