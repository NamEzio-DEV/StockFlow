package util;

/** Ban ghi dang duoc bang khac tham chieu nen khong the xoa vat ly. */
public class ReferencedException extends AppException {
    public ReferencedException(String message, Throwable cause) {
        super(message, cause);
    }
}
