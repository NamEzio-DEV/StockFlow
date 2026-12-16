package util;

import model.User;

/** Nguoi dung dang dang nhap. */
public final class Session {
    private static User current;

    private Session() {
    }

    public static User get() {
        return current;
    }

    public static void set(User user) {
        current = user;
    }

    public static boolean isAdmin() {
        return current != null && "ADMIN".equals(current.roleName());
    }
}
