package murach.data;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class DBUtil {
    // 1. Khai báo URL và các biến theo phong cách bạn muốn
    private static final String URL = "jdbc:mysql://mysql-chapter12-ltw-nguyenquockhoa00725005-1806.g.aivencloud.com:17861/database_chapter13";

    // Dùng toán tử 3 ngôi: Nếu biến môi trường có thì lấy, không thì dùng "root"
    private static final String USER = System.getenv("DB_USER") != null
            ? System.getenv("DB_USER")
            : "root";

    private static final String PASSWORD = System.getenv("DB_PASS") != null
            ? System.getenv("DB_PASS")
            : "password";

    private static final EntityManagerFactory emf;

    static {
        // 2. Tạo Map để chứa cấu hình đè lên persistence.xml
        Map<String, String> properties = new HashMap<>();

        // 3. Nạp giá trị từ các biến static phía trên vào Map
        properties.put("javax.persistence.jdbc.url", URL);
        properties.put("javax.persistence.jdbc.user", USER);
        properties.put("javax.persistence.jdbc.password", PASSWORD);

        // 4. Khởi tạo EntityManagerFactory với Map cấu hình này
        // Lưu ý: "emailListPU" phải trùng tên trong persistence.xml
        try {
            emf = Persistence.createEntityManagerFactory("emailListPU", properties);
        } catch (Throwable ex) {
            System.err.println("Initial EntityManagerFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static EntityManagerFactory getEmf() {
        return emf;
    }
}