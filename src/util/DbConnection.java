package util;

import org.flywaydb.core.Flyway;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Doc cau hinh ket noi tu config/db.properties (ngoai ma nguon) hoac bien moi truong
 * QLK_DB_URL, QLK_DB_USER, QLK_DB_PASSWORD, va cung cap Connection cho DAO.
 */
public final class DbConnection {
    private static final Path CONFIG_FILE = Path.of("config", "db.properties");
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/quanlykho_example?useUnicode=true&characterEncoding=UTF-8"
                    + "&serverTimezone=Asia/Ho_Chi_Minh&useSSL=false&allowPublicKeyRetrieval=true";

    private static Properties props;

    private DbConnection() {
    }

    private static synchronized Properties config() {
        if (props == null) {
            Properties p = new Properties();
            if (Files.exists(CONFIG_FILE)) {
                try (InputStream in = Files.newInputStream(CONFIG_FILE)) {
                    p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
                } catch (IOException e) {
                    throw new AppException("Không đọc được file cấu hình " + CONFIG_FILE, e);
                }
            }
            override(p, "db.url", "QLK_DB_URL");
            override(p, "db.user", "QLK_DB_USER");
            override(p, "db.password", "QLK_DB_PASSWORD");
            props = p;
        }
        return props;
    }

    private static void override(Properties p, String key, String envName) {
        String v = System.getenv(envName);
        if (v != null && !v.isBlank()) {
            p.setProperty(key, v);
        }
    }

    public static Connection getConnection() {
        Properties c = config();
        try {
            return DriverManager.getConnection(
                    c.getProperty("db.url", DEFAULT_URL),
                    c.getProperty("db.user", "root"),
                    c.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new AppException("Không kết nối được cơ sở dữ liệu. Kiểm tra MySQL và file "
                    + CONFIG_FILE + ".\nChi tiết: " + e.getMessage(), e);
        }
    }

    /** Chay Flyway migrate neu app.migrate != false. */
    public static void migrateIfEnabled() {
        Properties c = config();
        if (!Boolean.parseBoolean(c.getProperty("app.migrate", "true"))) {
            return;
        }
        try {
            Flyway.configure()
                    .dataSource(c.getProperty("db.url", DEFAULT_URL),
                            c.getProperty("db.user", "root"),
                            c.getProperty("db.password", ""))
                    .locations(c.getProperty("app.migrationLocation", "filesystem:database/migrations"))
                    .load()
                    .migrate();
        } catch (RuntimeException e) {
            throw new AppException("Không chạy được migration CSDL.\nChi tiết: " + e.getMessage(), e);
        }
    }

    /** Doi SQLException thanh AppException de hien thi cho nguoi dung. */
    public static AppException translate(SQLException e) {
        int code = e.getErrorCode();
        if (code == 1062) {
            return new AppException("Dữ liệu bị trùng (mã/tên/mã vạch đã tồn tại).", e);
        }
        if (code == 1451) {
            return new ReferencedException("Bản ghi đang được sử dụng ở nơi khác nên không thể xóa.", e);
        }
        if (code == 1452) {
            return new AppException("Dữ liệu tham chiếu không hợp lệ.", e);
        }
        if (code == 3819) {
            return new AppException("Dữ liệu vi phạm ràng buộc (số lượng/giá trị không hợp lệ).", e);
        }
        return new AppException("Lỗi cơ sở dữ liệu: " + e.getMessage(), e);
    }
}
