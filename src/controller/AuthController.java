package controller;

import model.User;
import service.AuthService;
import util.Session;

public class AuthController {
    private final AuthService service = new AuthService();

    /** Dang nhap; thanh cong thi luu nguoi dung vao Session. Nem AppException neu sai. */
    public User login(String username, String password) {
        User u = service.login(username, password);
        Session.set(u);
        return u;
    }

    public void logout() {
        Session.set(null);
    }

    public void changePassword(String oldPassword, String newPassword, String confirm) {
        service.changePassword(Session.get(), oldPassword, newPassword, confirm);
    }
}
