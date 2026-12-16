package util;

/** Loi nghiep vu/du lieu co thong bao than thien de hien cho nguoi dung. */
public class AppException extends RuntimeException {
    public AppException(String message) {
        super(message);
    }

    public AppException(String message, Throwable cause) {
        super(message, cause);
    }
}
