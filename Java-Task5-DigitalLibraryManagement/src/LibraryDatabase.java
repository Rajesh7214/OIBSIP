import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class LibraryDatabase {
    private static final String DB_URL = "jdbc:sqlite:library.db";
    public static final int LOAN_DAYS = 14;
    public static final int FINE_PER_DAY = 5;

    public static class Book {
        public final int id;
        public final String title;
        public final String author;
        public final String isbn;
        public final String category;
        public final int totalQty;
        public final int availableQty;

        public Book(int id, String title, String author, String isbn, String category, int totalQty, int availableQty) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.isbn = isbn;
            this.category = category;
            this.totalQty = totalQty;
            this.availableQty = availableQty;
        }
    }

    public static class Member {
        public final int id;
        public final String username;
        public final String fullName;
        public final String email;
        public final String role;

        public Member(int id, String username, String fullName, String email, String role) {
            this.id = id;
            this.username = username;
            this.fullName = fullName;
            this.email = email;
            this.role = role;
        }
    }

    public static class IssueRecord {
        public final int id;
        public final String bookTitle;
        public final String username;
        public final String issueDate;
        public final String dueDate;
        public final String returnDate;
        public final int fineAmount;
        public final boolean finePaid;

        public IssueRecord(int id, String bookTitle, String username, String issueDate,
                           String dueDate, String returnDate, int fineAmount, boolean finePaid) {
            this.id = id;
            this.bookTitle = bookTitle;
            this.username = username;
            this.issueDate = issueDate;
            this.dueDate = dueDate;
            this.returnDate = returnDate;
            this.fineAmount = fineAmount;
            this.finePaid = finePaid;
        }
    }

    public static class ReservationRecord {
        public final int id;
        public final String bookTitle;
        public final String username;
        public final String reservedDate;
        public final String status;

        public ReservationRecord(int id, String bookTitle, String username, String reservedDate, String status) {
            this.id = id;
            this.bookTitle = bookTitle;
            this.username = username;
            this.reservedDate = reservedDate;
            this.status = status;
        }
    }

    public static class QueryRecord {
        public final int id;
        public final String name;
        public final String email;
        public final String message;
        public final String createdAt;

        public QueryRecord(int id, String name, String email, String message, String createdAt) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.message = message;
            this.createdAt = createdAt;
        }
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static boolean init() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        full_name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL DEFAULT 'USER'
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS books (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        author TEXT NOT NULL,
                        isbn TEXT NOT NULL UNIQUE,
                        category TEXT NOT NULL,
                        total_qty INTEGER NOT NULL,
                        available_qty INTEGER NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS issues (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        book_id INTEGER NOT NULL,
                        user_id INTEGER NOT NULL,
                        issue_date TEXT NOT NULL,
                        due_date TEXT NOT NULL,
                        return_date TEXT,
                        fine_amount INTEGER NOT NULL DEFAULT 0,
                        fine_paid INTEGER NOT NULL DEFAULT 0,
                        FOREIGN KEY (book_id) REFERENCES books (id),
                        FOREIGN KEY (user_id) REFERENCES users (id)
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS reservations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        book_id INTEGER NOT NULL,
                        user_id INTEGER NOT NULL,
                        reserved_date TEXT NOT NULL,
                        status TEXT NOT NULL DEFAULT 'WAITING',
                        FOREIGN KEY (book_id) REFERENCES books (id),
                        FOREIGN KEY (user_id) REFERENCES users (id)
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS queries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        message TEXT NOT NULL,
                        created_at TEXT NOT NULL
                    )
                    """);

            seedData(conn);
            return true;
        } catch (SQLException e) {
            System.err.println("Database setup failed: " + e.getMessage());
            return false;
        }
    }

    private static void seedData(Connection conn) throws SQLException {
        String insertUser = "INSERT OR IGNORE INTO users (username, full_name, email, password_hash, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
            ps.setString(1, "admin");
            ps.setString(2, "Library Admin");
            ps.setString(3, "admin@library.local");
            ps.setString(4, hashPassword("admin123"));
            ps.setString(5, "ADMIN");
            ps.executeUpdate();

            ps.setString(1, "student1");
            ps.setString(2, "Riya Patel");
            ps.setString(3, "riya@example.com");
            ps.setString(4, hashPassword("pass123"));
            ps.setString(5, "USER");
            ps.executeUpdate();
        }

        Object[][] books = {
                {"Effective Java", "Joshua Bloch", "978-0134685991", "Programming", 3, 3},
                {"Clean Code", "Robert C. Martin", "978-0132350884", "Programming", 2, 2},
                {"Introduction to Algorithms", "Thomas H. Cormen", "978-0262046305", "Computer Science", 1, 1},
                {"Database System Concepts", "Abraham Silberschatz", "978-0078022159", "Database", 2, 2},
                {"Atomic Habits", "James Clear", "978-0735211292", "Self-Help", 2, 2},
                {"The Alchemist", "Paulo Coelho", "978-0062315007", "Fiction", 2, 2}
        };

        String insertBook = """
                INSERT OR IGNORE INTO books (title, author, isbn, category, total_qty, available_qty)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(insertBook)) {
            for (Object[] b : books) {
                ps.setString(1, (String) b[0]);
                ps.setString(2, (String) b[1]);
                ps.setString(3, (String) b[2]);
                ps.setString(4, (String) b[3]);
                ps.setInt(5, (int) b[4]);
                ps.setInt(6, (int) b[5]);
                ps.executeUpdate();
            }
        }
    }

    public static SessionStore.Session authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, username, full_name, role FROM users WHERE username = ? AND password_hash = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new SessionStore.Session(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role")
                );
            }
        }
    }

    public static void registerUser(String username, String fullName, String email, String password) throws SQLException {
        String sql = "INSERT INTO users (username, full_name, email, password_hash, role) VALUES (?, ?, ?, ?, 'USER')";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setString(3, email);
            ps.setString(4, hashPassword(password));
            ps.executeUpdate();
        }
    }

    public static List<String> getCategories() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT category FROM books ORDER BY category")) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public static List<Book> searchBooks(String category, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM books WHERE 1=1");
        List<String> params = new ArrayList<>();

        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(author) LIKE ?)");
            String pattern = "%" + keyword.toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY title");

        List<Book> books = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }
        }
        return books;
    }

    public static Book findBook(int id) throws SQLException {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBook(rs) : null;
            }
        }
    }

    public static void addBook(String title, String author, String isbn, String category, int qty) throws SQLException {
        String sql = "INSERT INTO books (title, author, isbn, category, total_qty, available_qty) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setString(4, category);
            ps.setInt(5, qty);
            ps.setInt(6, qty);
            ps.executeUpdate();
        }
    }

    public static String updateBook(int id, String title, String author, String isbn, String category, int newTotal)
            throws SQLException {
        try (Connection conn = connect()) {
            Book existing = findBook(id);
            if (existing == null) {
                return "Book not found.";
            }
            int issuedOut = existing.totalQty - existing.availableQty;
            if (newTotal < issuedOut) {
                return "Quantity cannot be less than copies currently issued (" + issuedOut + ").";
            }
            int newAvailable = newTotal - issuedOut;
            String sql = "UPDATE books SET title=?, author=?, isbn=?, category=?, total_qty=?, available_qty=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, title);
                ps.setString(2, author);
                ps.setString(3, isbn);
                ps.setString(4, category);
                ps.setInt(5, newTotal);
                ps.setInt(6, newAvailable);
                ps.setInt(7, id);
                ps.executeUpdate();
            }
            return null;
        }
    }

    public static String deleteBook(int id) throws SQLException {
        try (Connection conn = connect()) {
            String activeCheck = "SELECT COUNT(*) FROM issues WHERE book_id = ? AND return_date IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(activeCheck)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Cannot delete a book that currently has active loans.";
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM reservations WHERE book_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM issues WHERE book_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return null;
        }
    }

    public static String issueBook(int bookId, int userId) throws SQLException {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                String dup = "SELECT 1 FROM issues WHERE book_id = ? AND user_id = ? AND return_date IS NULL";
                try (PreparedStatement ps = conn.prepareStatement(dup)) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            conn.rollback();
                            return "You already have this book issued.";
                        }
                    }
                }

                String dec = "UPDATE books SET available_qty = available_qty - 1 WHERE id = ? AND available_qty > 0";
                try (PreparedStatement ps = conn.prepareStatement(dec)) {
                    ps.setInt(1, bookId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return "Book is currently out of stock. You can reserve it instead.";
                    }
                }

                LocalDate today = LocalDate.now();
                LocalDate due = today.plusDays(LOAN_DAYS);
                String ins = "INSERT INTO issues (book_id, user_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(ins)) {
                    ps.setInt(1, bookId);
                    ps.setInt(2, userId);
                    ps.setString(3, today.toString());
                    ps.setString(4, due.toString());
                    ps.executeUpdate();
                }

                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static int returnBook(int issueId, int userId, boolean isAdmin) throws SQLException {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try {
                String sel = isAdmin
                        ? "SELECT book_id, due_date, return_date FROM issues WHERE id = ?"
                        : "SELECT book_id, due_date, return_date FROM issues WHERE id = ? AND user_id = ?";
                int bookId;
                String dueDateStr;
                try (PreparedStatement ps = conn.prepareStatement(sel)) {
                    ps.setInt(1, issueId);
                    if (!isAdmin) {
                        ps.setInt(2, userId);
                    }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getString("return_date") != null) {
                            conn.rollback();
                            return -1;
                        }
                        bookId = rs.getInt("book_id");
                        dueDateStr = rs.getString("due_date");
                    }
                }

                LocalDate today = LocalDate.now();
                long lateDays = Math.max(0, ChronoUnit.DAYS.between(LocalDate.parse(dueDateStr), today));
                int fine = (int) lateDays * FINE_PER_DAY;

                String updIssue = "UPDATE issues SET return_date = ?, fine_amount = ?, fine_paid = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(updIssue)) {
                    ps.setString(1, today.toString());
                    ps.setInt(2, fine);
                    ps.setInt(3, fine == 0 ? 1 : 0);
                    ps.setInt(4, issueId);
                    ps.executeUpdate();
                }

                String incBook = "UPDATE books SET available_qty = available_qty + 1 WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(incBook)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                String markReady = """
                        UPDATE reservations SET status = 'READY'
                        WHERE id = (
                            SELECT id FROM reservations
                            WHERE book_id = ? AND status = 'WAITING'
                            ORDER BY id ASC LIMIT 1
                        )
                        """;
                try (PreparedStatement ps = conn.prepareStatement(markReady)) {
                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                conn.commit();
                return fine;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static String reserveBook(int bookId, int userId) throws SQLException {
        Book book = findBook(bookId);
        if (book == null) {
            return "Book not found.";
        }
        if (book.availableQty > 0) {
            return "This book is available right now — issue it directly.";
        }
        String dup = "SELECT 1 FROM reservations WHERE book_id = ? AND user_id = ? AND status = 'WAITING'";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(dup)) {
            ps.setInt(1, bookId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return "You already have an active reservation for this book.";
                }
            }
        }
        String ins = "INSERT INTO reservations (book_id, user_id, reserved_date, status) VALUES (?, ?, ?, 'WAITING')";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(ins)) {
            ps.setInt(1, bookId);
            ps.setInt(2, userId);
            ps.setString(3, LocalDate.now().toString());
            ps.executeUpdate();
        }
        return null;
    }

    public static void markFinePaid(int issueId) throws SQLException {
        String sql = "UPDATE issues SET fine_paid = 1 WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, issueId);
            ps.executeUpdate();
        }
    }

    public static List<IssueRecord> getIssuesForUser(int userId) throws SQLException {
        String sql = """
                SELECT i.id, b.title, u.username, i.issue_date, i.due_date,
                       i.return_date, i.fine_amount, i.fine_paid
                FROM issues i
                JOIN books b ON i.book_id = b.id
                JOIN users u ON i.user_id = u.id
                WHERE i.user_id = ?
                ORDER BY i.id DESC
                """;
        List<IssueRecord> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapIssue(rs));
                }
            }
        }
        return list;
    }

    public static List<IssueRecord> getAllIssues() throws SQLException {
        String sql = """
                SELECT i.id, b.title, u.username, i.issue_date, i.due_date,
                       i.return_date, i.fine_amount, i.fine_paid
                FROM issues i
                JOIN books b ON i.book_id = b.id
                JOIN users u ON i.user_id = u.id
                ORDER BY i.id DESC
                """;
        List<IssueRecord> list = new ArrayList<>();
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapIssue(rs));
            }
        }
        return list;
    }

    public static List<ReservationRecord> getReservationsForUser(int userId) throws SQLException {
        String sql = """
                SELECT r.id, b.title, u.username, r.reserved_date, r.status
                FROM reservations r
                JOIN books b ON r.book_id = b.id
                JOIN users u ON r.user_id = u.id
                WHERE r.user_id = ?
                ORDER BY r.id DESC
                """;
        List<ReservationRecord> list = new ArrayList<>();
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ReservationRecord(
                            rs.getInt("id"), rs.getString("title"), rs.getString("username"),
                            rs.getString("reserved_date"), rs.getString("status")));
                }
            }
        }
        return list;
    }

    public static List<Member> getAllMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT id, username, full_name, email, role FROM users ORDER BY role, username";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Member(
                        rs.getInt("id"), rs.getString("username"), rs.getString("full_name"),
                        rs.getString("email"), rs.getString("role")));
            }
        }
        return list;
    }

    public static String deleteMember(int memberId) throws SQLException {
        try (Connection conn = connect()) {
            String roleCheck = "SELECT role FROM users WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(roleCheck)) {
                ps.setInt(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return "Member not found.";
                    }
                    if ("ADMIN".equals(rs.getString("role"))) {
                        return "Admin accounts cannot be deleted.";
                    }
                }
            }
            String activeCheck = "SELECT COUNT(*) FROM issues WHERE user_id = ? AND return_date IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(activeCheck)) {
                ps.setInt(1, memberId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "Member still has unreturned books.";
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM reservations WHERE user_id = ?")) {
                ps.setInt(1, memberId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM issues WHERE user_id = ?")) {
                ps.setInt(1, memberId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
                ps.setInt(1, memberId);
                ps.executeUpdate();
            }
            return null;
        }
    }

    public static void addQuery(String name, String email, String message) throws SQLException {
        String sql = "INSERT INTO queries (name, email, message, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, message);
            ps.setString(4, LocalDate.now().toString());
            ps.executeUpdate();
        }
    }

    public static List<QueryRecord> getAllQueries() throws SQLException {
        List<QueryRecord> list = new ArrayList<>();
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM queries ORDER BY id DESC")) {
            while (rs.next()) {
                list.add(new QueryRecord(
                        rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("message"), rs.getString("created_at")));
            }
        }
        return list;
    }

    public static int projectedFine(String dueDateStr) {
        long days = Math.max(0, ChronoUnit.DAYS.between(LocalDate.parse(dueDateStr), LocalDate.now()));
        return (int) days * FINE_PER_DAY;
    }

    private static Book mapBook(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getString("category"),
                rs.getInt("total_qty"),
                rs.getInt("available_qty")
        );
    }

    private static IssueRecord mapIssue(ResultSet rs) throws SQLException {
        return new IssueRecord(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("username"),
                rs.getString("issue_date"),
                rs.getString("due_date"),
                rs.getString("return_date"),
                rs.getInt("fine_amount"),
                rs.getInt("fine_paid") == 1
        );
    }

    private static String hashPassword(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
