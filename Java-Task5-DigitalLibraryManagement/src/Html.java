import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Html {
    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String page(String title, SessionStore.Session session, String body) {
        StringBuilder nav = new StringBuilder();
        nav.append("<a href=\"/books\">Catalogue</a>");
        nav.append("<a href=\"/contact\">Contact</a>");

        if (session == null) {
            nav.append("<a href=\"/login\">Login</a>");
            nav.append("<a href=\"/register\">Register</a>");
        } else {
            nav.append("<a href=\"/my-books\">My Books</a>");
            if ("ADMIN".equals(session.role)) {
                nav.append("<a href=\"/admin\">Admin Panel</a>");
            }
            nav.append("<a href=\"/logout\">Logout (").append(esc(session.username)).append(")</a>");
        }

        return "<!DOCTYPE html>\n"
                + "<html lang=\"en\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">"
                + "<title>" + esc(title) + " - Digital Library</title>"
                + "<link rel=\"stylesheet\" href=\"/style.css\">"
                + "</head><body>"
                + "<header><div class=\"header-inner\">"
                + "<a class=\"brand\" href=\"/\">Digital Library</a>"
                + "<nav>" + nav + "</nav></div></header>"
                + "<main>" + body + "</main>"
                + "<footer>Digital Library Management System &bull; Loan period: 14 days &bull; Overdue fine: Rs. 5/day</footer>"
                + "</body></html>";
    }

    public static String alert(String msg, String err) {
        StringBuilder sb = new StringBuilder();
        if (msg != null && !msg.isEmpty()) {
            sb.append("<div class=\"notice\">").append(esc(msg)).append("</div>");
        }
        if (err != null && !err.isEmpty()) {
            sb.append("<div class=\"error\">").append(esc(err)).append("</div>");
        }
        return sb.toString();
    }

    public static Map<String, String> parseParams(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx < 0) {
                continue;
            }
            String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
            String val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
            map.put(key, val);
        }
        return map;
    }
}
