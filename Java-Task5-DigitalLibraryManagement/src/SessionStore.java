import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionStore {
    public static class Session {
        public final int userId;
        public final String username;
        public final String fullName;
        public final String role;

        public Session(int userId, String username, String fullName, String role) {
            this.userId = userId;
            this.username = username;
            this.fullName = fullName;
            this.role = role;
        }
    }

    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    public static String create(int userId, String username, String fullName, String role) {
        String token = UUID.randomUUID().toString();
        SESSIONS.put(token, new Session(userId, username, fullName, role));
        return token;
    }

    public static Session get(String token) {
        return token == null ? null : SESSIONS.get(token);
    }

    public static void remove(String token) {
        if (token != null) {
            SESSIONS.remove(token);
        }
    }
}
