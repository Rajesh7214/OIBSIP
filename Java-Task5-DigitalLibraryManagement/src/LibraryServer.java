import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class LibraryServer {
    private static final String SESSION_COOKIE = "LIBRARY_SESSION";
    private final int port;

    public LibraryServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/style.css", this::handleCss);
        server.createContext("/", this::handleRoot);
        server.createContext("/login", this::handleLogin);
        server.createContext("/register", this::handleRegister);
        server.createContext("/logout", this::handleLogout);
        server.createContext("/books", this::handleBooks);
        server.createContext("/books/issue", this::handleIssueBook);
        server.createContext("/books/reserve", this::handleReserveBook);
        server.createContext("/my-books", this::handleMyBooks);
        server.createContext("/books/return", this::handleReturnBook);
        server.createContext("/contact", this::handleContact);
        server.createContext("/admin", this::handleAdmin);
        server.createContext("/admin/books/add", this::handleAdminAddBook);
        server.createContext("/admin/books/edit", this::handleAdminEditBook);
        server.createContext("/admin/books/delete", this::handleAdminDeleteBook);
        server.createContext("/admin/fines/paid", this::handleAdminPayFine);
        server.createContext("/admin/members/delete", this::handleAdminDeleteMember);

        server.setExecutor(null);
        server.start();
    }

    private void handleCss(HttpExchange ex) throws IOException {
        Path cssPath = Path.of("public", "style.css");
        byte[] bytes = Files.exists(cssPath) ? Files.readAllBytes(cssPath) : new byte[0];
        ex.getResponseHeaders().set("Content-Type", "text/css; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void handleRoot(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            sendHtml(ex, 404, Html.page("Not Found", currentSession(ex),
                    "<div class=\"card\"><h2>404 - Page Not Found</h2><a class=\"btn\" href=\"/books\">Go to Catalogue</a></div>"));
            return;
        }
        redirect(ex, "/books");
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        SessionStore.Session session = currentSession(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            String body = "<div class=\"card auth-card\"><h2>Sign In</h2>"
                    + Html.alert(q.get("msg"), q.get("err"))
                    + "<form method=\"post\" action=\"/login\">"
                    + "<label>Username</label><input type=\"text\" name=\"username\" required>"
                    + "<label>Password</label><input type=\"password\" name=\"password\" required>"
                    + "<br><button type=\"submit\">Login</button></form>"
                    + "<p class=\"muted\">Admin: admin / admin123 &nbsp;|&nbsp; Member: student1 / pass123</p>"
                    + "</div>";
            sendHtml(ex, 200, Html.page("Login", session, body));
            return;
        }

        Map<String, String> form = readForm(ex);
        String username = form.getOrDefault("username", "").trim();
        String password = form.getOrDefault("password", "");

        try {
            SessionStore.Session user = LibraryDatabase.authenticate(username, password);
            if (user == null) {
                redirect(ex, "/login?err=" + enc("Invalid username or password."));
                return;
            }
            String token = SessionStore.create(user.userId, user.username, user.fullName, user.role);
            ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + token + "; HttpOnly; Path=/; SameSite=Lax");
            redirect(ex, "ADMIN".equals(user.role) ? "/admin" : "/books");
        } catch (SQLException e) {
            redirect(ex, "/login?err=" + enc("Database error: " + e.getMessage()));
        }
    }

    private void handleRegister(HttpExchange ex) throws IOException {
        SessionStore.Session session = currentSession(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            String body = "<div class=\"card auth-card\"><h2>Register Member Account</h2>"
                    + Html.alert(q.get("msg"), q.get("err"))
                    + "<form method=\"post\" action=\"/register\">"
                    + "<label>Full Name</label><input type=\"text\" name=\"full_name\" required>"
                    + "<label>Username</label><input type=\"text\" name=\"username\" required>"
                    + "<label>Email</label><input type=\"email\" name=\"email\" required>"
                    + "<label>Password</label><input type=\"password\" name=\"password\" required minlength=\"4\">"
                    + "<br><button class=\"accent\" type=\"submit\">Create Account</button></form></div>";
            sendHtml(ex, 200, Html.page("Register", session, body));
            return;
        }

        Map<String, String> form = readForm(ex);
        String fullName = form.getOrDefault("full_name", "").trim();
        String username = form.getOrDefault("username", "").trim();
        String email = form.getOrDefault("email", "").trim();
        String password = form.getOrDefault("password", "");

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.length() < 4) {
            redirect(ex, "/register?err=" + enc("Fill all fields (password minimum 4 characters)."));
            return;
        }

        try {
            LibraryDatabase.registerUser(username, fullName, email, password);
            redirect(ex, "/login?msg=" + enc("Account created. You can log in now."));
        } catch (SQLException e) {
            redirect(ex, "/register?err=" + enc("Username already exists or database error."));
        }
    }

    private void handleLogout(HttpExchange ex) throws IOException {
        SessionStore.remove(readSessionToken(ex));
        ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=; HttpOnly; Path=/; Max-Age=0");
        redirect(ex, "/login?msg=" + enc("Logged out."));
    }

    private void handleBooks(HttpExchange ex) throws IOException {
        SessionStore.Session session = currentSession(ex);
        Map<String, String> q = queryParams(ex);
        String category = q.getOrDefault("category", "").trim();
        String keyword = q.getOrDefault("q", "").trim();

        try {
            List<String> categories = LibraryDatabase.getCategories();
            List<LibraryDatabase.Book> books = LibraryDatabase.searchBooks(category, keyword);

            StringBuilder body = new StringBuilder();
            body.append("<div class=\"card\"><h2>Book Catalogue</h2>")
                    .append(Html.alert(q.get("msg"), q.get("err")))
                    .append("<form class=\"filter-row\" method=\"get\" action=\"/books\">")
                    .append("<input type=\"text\" name=\"q\" placeholder=\"Search title or author\" value=\"")
                    .append(Html.esc(keyword)).append("\">")
                    .append("<select name=\"category\"><option value=\"\">All categories</option>");

            for (String cat : categories) {
                String sel = cat.equals(category) ? " selected" : "";
                body.append("<option value=\"").append(Html.esc(cat)).append("\"").append(sel).append(">")
                        .append(Html.esc(cat)).append("</option>");
            }
            body.append("</select><button class=\"small\" type=\"submit\">Filter</button></form>")
                    .append("<div class=\"table-wrap\"><table><thead><tr><th>Title</th><th>Author</th><th>ISBN</th><th>Category</th><th>Status</th><th>Action</th></tr></thead><tbody>");
            for (LibraryDatabase.Book b : books) {
                String statusBadge = b.availableQty > 0
                        ? "<span class=\"badge badge-ok\">" + b.availableQty + " / " + b.totalQty + " available</span>"
                        : "<span class=\"badge badge-warn\">Out of stock</span>";
                body.append("<tr>")
                        .append("<td><strong>").append(Html.esc(b.title)).append("</strong></td>")
                        .append("<td>").append(Html.esc(b.author)).append("</td>")
                        .append("<td>").append(Html.esc(b.isbn)).append("</td>")
                        .append("<td><span class=\"badge badge-info\">").append(Html.esc(b.category)).append("</span></td>")
                        .append("<td>").append(statusBadge).append("</td><td>");

                if (session == null) {
                    body.append("<a class=\"btn small secondary\" href=\"/login\">Login</a>");
                } else if (b.availableQty > 0) {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/books/issue\">")
                            .append("<input type=\"hidden\" name=\"book_id\" value=\"").append(b.id).append("\">")
                            .append("<button class=\"small accent\" type=\"submit\">Issue</button></form>");
                } else {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/books/reserve\">")
                            .append("<input type=\"hidden\" name=\"book_id\" value=\"").append(b.id).append("\">")
                            .append("<button class=\"small secondary\" type=\"submit\">Reserve</button></form>");
                }
                body.append("</td></tr>");
            }
            if (books.isEmpty()) {
                body.append("<tr><td colspan=\"6\">No books match your search.</td></tr>");
            }
            body.append("</tbody></table></div></div>");
            sendHtml(ex, 200, Html.page("Catalogue", session, body.toString()));
        } catch (SQLException e) {
            sendHtml(ex, 500, Html.page("Error", session, "<div class=\"error\">" + Html.esc(e.getMessage()) + "</div>"));
        }
    }

    private void handleIssueBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireUser(ex);
        if (session == null) return;

        int bookId = parseInt(readForm(ex).get("book_id"));
        try {
            String err = LibraryDatabase.issueBook(bookId, session.userId);
            if (err != null) {
                redirect(ex, "/books?err=" + enc(err));
            } else {
                redirect(ex, "/my-books?msg=" + enc("Book issued successfully (due in 14 days)."));
            }
        } catch (SQLException e) {
            redirect(ex, "/books?err=" + enc("Could not issue book: " + e.getMessage()));
        }
    }

    private void handleReserveBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireUser(ex);
        if (session == null) return;

        int bookId = parseInt(readForm(ex).get("book_id"));
        try {
            String err = LibraryDatabase.reserveBook(bookId, session.userId);
            if (err != null) {
                redirect(ex, "/books?err=" + enc(err));
            } else {
                redirect(ex, "/my-books?msg=" + enc("Advance booking saved. You will be queued when it is returned."));
            }
        } catch (SQLException e) {
            redirect(ex, "/books?err=" + enc("Could not reserve book: " + e.getMessage()));
        }
    }

    private void handleMyBooks(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireUser(ex);
        if (session == null) return;

        Map<String, String> q = queryParams(ex);
        try {
            List<LibraryDatabase.IssueRecord> issues = LibraryDatabase.getIssuesForUser(session.userId);
            List<LibraryDatabase.ReservationRecord> reservations = LibraryDatabase.getReservationsForUser(session.userId);

            StringBuilder body = new StringBuilder();
            body.append("<div class=\"card\"><h2>My Issued Books</h2>")
                    .append(Html.alert(q.get("msg"), q.get("err")))
                    .append("<div class=\"table-wrap\"><table><thead><tr><th>Book</th><th>Issued</th><th>Due</th><th>Status</th><th>Fine</th><th>Action</th></tr></thead><tbody>");

            for (LibraryDatabase.IssueRecord r : issues) {
                boolean returned = r.returnDate != null;
                int fine = returned ? r.fineAmount : LibraryDatabase.projectedFine(r.dueDate);
                String statusBadge = returned
                        ? "<span class=\"badge badge-ok\">Returned " + Html.esc(r.returnDate) + "</span>"
                        : "<span class=\"badge badge-info\">Issued</span>";
                String fineLabel = fine == 0
                        ? "<span class=\"badge badge-ok\">Rs. 0</span>"
                        : (returned
                                ? (r.finePaid
                                        ? "<span class=\"badge badge-ok\">Rs. " + fine + " Paid</span>"
                                        : "<span class=\"badge badge-danger\">Rs. " + fine + " Unpaid</span>")
                                : "<span class=\"badge badge-warn\">Rs. " + fine + " (if returned today)</span>");

                body.append("<tr>")
                        .append("<td><strong>").append(Html.esc(r.bookTitle)).append("</strong></td>")
                        .append("<td>").append(Html.esc(r.issueDate)).append("</td>")
                        .append("<td>").append(Html.esc(r.dueDate)).append("</td>")
                        .append("<td>").append(statusBadge).append("</td>")
                        .append("<td>").append(fineLabel).append("</td><td>");

                if (!returned) {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/books/return\">")
                            .append("<input type=\"hidden\" name=\"issue_id\" value=\"").append(r.id).append("\">")
                            .append("<button class=\"small accent\" type=\"submit\">Return</button></form>");
                }
                body.append("</td></tr>");
            }
            if (issues.isEmpty()) {
                body.append("<tr><td colspan=\"6\">No issued books yet.</td></tr>");
            }
            body.append("</tbody></table></div></div>");

            body.append("<div class=\"card\"><h3>My Advance Bookings</h3><div class=\"table-wrap\">")
                    .append("<table><thead><tr><th>Book</th><th>Reserved On</th><th>Status</th></tr></thead><tbody>");
            for (LibraryDatabase.ReservationRecord rr : reservations) {
                String resBadge = "READY".equals(rr.status)
                        ? "<span class=\"badge badge-ok\">READY</span>"
                        : "<span class=\"badge badge-warn\">" + Html.esc(rr.status) + "</span>";
                body.append("<tr><td><strong>").append(Html.esc(rr.bookTitle)).append("</strong></td>")
                        .append("<td>").append(Html.esc(rr.reservedDate)).append("</td>")
                        .append("<td>").append(resBadge).append("</td></tr>");
            }
            if (reservations.isEmpty()) {
                body.append("<tr><td colspan=\"3\">No reservations.</td></tr>");
            }
            body.append("</tbody></table></div></div>");

            sendHtml(ex, 200, Html.page("My Books", session, body.toString()));
        } catch (SQLException e) {
            sendHtml(ex, 500, Html.page("Error", session, "<div class=\"error\">" + Html.esc(e.getMessage()) + "</div>"));
        }
    }

    private void handleReturnBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireUser(ex);
        if (session == null) return;

        int issueId = parseInt(readForm(ex).get("issue_id"));
        try {
            int fine = LibraryDatabase.returnBook(issueId, session.userId, "ADMIN".equals(session.role));
            if (fine < 0) {
                redirect(ex, "/my-books?err=" + enc("Could not return book."));
            } else if (fine > 0) {
                redirect(ex, "/my-books?msg=" + enc("Book returned. Overdue fine generated: Rs. " + fine));
            } else {
                redirect(ex, "/my-books?msg=" + enc("Book returned on time. No fine."));
            }
        } catch (SQLException e) {
            redirect(ex, "/my-books?err=" + enc("Error returning book: " + e.getMessage()));
        }
    }

    private void handleContact(HttpExchange ex) throws IOException {
        SessionStore.Session session = currentSession(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> q = queryParams(ex);
            String body = "<div class=\"card auth-card\"><h2>Contact Library</h2>"
                    + Html.alert(q.get("msg"), q.get("err"))
                    + "<form method=\"post\" action=\"/contact\">"
                    + "<label>Your Name</label><input type=\"text\" name=\"name\" required>"
                    + "<label>Email</label><input type=\"email\" name=\"email\" required>"
                    + "<label>Message / Query</label><textarea name=\"message\" rows=\"4\" required></textarea>"
                    + "<br><button type=\"submit\">Send Query</button></form></div>";
            sendHtml(ex, 200, Html.page("Contact", session, body));
            return;
        }

        Map<String, String> form = readForm(ex);
        String name = form.getOrDefault("name", "").trim();
        String email = form.getOrDefault("email", "").trim();
        String message = form.getOrDefault("message", "").trim();
        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            redirect(ex, "/contact?err=" + enc("Please fill in all fields."));
            return;
        }

        try {
            LibraryDatabase.addQuery(name, email, message);
            redirect(ex, "/contact?msg=" + enc("Message sent. An admin will review it."));
        } catch (SQLException e) {
            redirect(ex, "/contact?err=" + enc("Could not save query: " + e.getMessage()));
        }
    }

    private void handleAdmin(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        Map<String, String> q = queryParams(ex);
        try {
            List<LibraryDatabase.Book> books = LibraryDatabase.searchBooks("", "");
            List<LibraryDatabase.IssueRecord> issues = LibraryDatabase.getAllIssues();
            List<LibraryDatabase.Member> members = LibraryDatabase.getAllMembers();
            List<LibraryDatabase.QueryRecord> queries = LibraryDatabase.getAllQueries();

            StringBuilder body = new StringBuilder();
            body.append(Html.alert(q.get("msg"), q.get("err")));

            int activeLoans = 0;
            int unpaidFines = 0;
            for (LibraryDatabase.IssueRecord r : issues) {
                if (r.returnDate == null) activeLoans++;
                if (r.returnDate != null && r.fineAmount > 0 && !r.finePaid) unpaidFines += r.fineAmount;
            }
            body.append("<div class=\"stats\">")
                    .append("<div class=\"stat-card\"><div class=\"stat-value\">").append(books.size())
                    .append("</div><div class=\"stat-label\">Book Titles</div></div>")
                    .append("<div class=\"stat-card accent\"><div class=\"stat-value\">").append(activeLoans)
                    .append("</div><div class=\"stat-label\">Active Loans</div></div>")
                    .append("<div class=\"stat-card warn\"><div class=\"stat-value\">Rs. ").append(unpaidFines)
                    .append("</div><div class=\"stat-label\">Unpaid Fines</div></div>")
                    .append("<div class=\"stat-card\"><div class=\"stat-value\">").append(queries.size())
                    .append("</div><div class=\"stat-label\">Contact Queries</div></div>")
                    .append("</div>");

            body.append("<div class=\"card\"><h2>Admin Panel &mdash; Add Book</h2>")
                    .append("<form method=\"post\" action=\"/admin/books/add\"><div class=\"form-grid\">")
                    .append("<div><label>Title</label><input type=\"text\" name=\"title\" required></div>")
                    .append("<div><label>Author</label><input type=\"text\" name=\"author\" required></div>")
                    .append("<div><label>ISBN</label><input type=\"text\" name=\"isbn\" required></div>")
                    .append("<div><label>Category</label><input type=\"text\" name=\"category\" required></div>")
                    .append("<div><label>Quantity</label><input type=\"number\" name=\"qty\" min=\"1\" value=\"1\" required></div>")
                    .append("</div><button class=\"accent\" type=\"submit\">Add Book</button></form></div>");

            body.append("<div class=\"card\"><h3>Manage Books</h3><div class=\"table-wrap\">")
                    .append("<table><thead><tr><th>Title</th><th>Author</th><th>ISBN</th><th>Category</th><th>Qty (Avail/Total)</th><th>Actions</th></tr></thead><tbody>");
            for (LibraryDatabase.Book b : books) {
                body.append("<tr><td><strong>").append(Html.esc(b.title)).append("</strong></td>")
                        .append("<td>").append(Html.esc(b.author)).append("</td>")
                        .append("<td>").append(Html.esc(b.isbn)).append("</td>")
                        .append("<td><span class=\"badge badge-info\">").append(Html.esc(b.category)).append("</span></td>")
                        .append("<td>").append(b.availableQty).append(" / ").append(b.totalQty).append("</td>")
                        .append("<td><a class=\"btn small\" href=\"/admin/books/edit?id=").append(b.id).append("\">Edit</a> ")
                        .append("<form class=\"inline\" method=\"post\" action=\"/admin/books/delete\">")
                        .append("<input type=\"hidden\" name=\"book_id\" value=\"").append(b.id).append("\">")
                        .append("<button class=\"small danger\" type=\"submit\">Delete</button></form></td></tr>");
            }
            body.append("</tbody></table></div></div>");

            body.append("<div class=\"card\"><h3>Issued Books &amp; Fines</h3><div class=\"table-wrap\">")
                    .append("<table><thead><tr><th>Book</th><th>Member</th><th>Issued</th><th>Due</th><th>Status</th><th>Fine</th><th>Action</th></tr></thead><tbody>");
            for (LibraryDatabase.IssueRecord r : issues) {
                boolean returned = r.returnDate != null;
                String statusBadge = returned
                        ? "<span class=\"badge badge-ok\">Returned " + Html.esc(r.returnDate) + "</span>"
                        : "<span class=\"badge badge-info\">Active</span>";
                String fineText = r.fineAmount == 0
                        ? "<span class=\"badge badge-ok\">Rs. 0</span>"
                        : (r.finePaid
                                ? "<span class=\"badge badge-ok\">Rs. " + r.fineAmount + " Paid</span>"
                                : "<span class=\"badge badge-danger\">Rs. " + r.fineAmount + " Unpaid</span>");
                body.append("<tr><td>").append(Html.esc(r.bookTitle)).append("</td>")
                        .append("<td>").append(Html.esc(r.username)).append("</td>")
                        .append("<td>").append(Html.esc(r.issueDate)).append("</td>")
                        .append("<td>").append(Html.esc(r.dueDate)).append("</td>")
                        .append("<td>").append(statusBadge).append("</td>")
                        .append("<td>").append(fineText).append("</td><td>");
                if (!returned) {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/books/return\">")
                            .append("<input type=\"hidden\" name=\"issue_id\" value=\"").append(r.id).append("\">")
                            .append("<button class=\"small accent\" type=\"submit\">Return</button></form>");
                } else if (r.fineAmount > 0 && !r.finePaid) {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/admin/fines/paid\">")
                            .append("<input type=\"hidden\" name=\"issue_id\" value=\"").append(r.id).append("\">")
                            .append("<button class=\"small\" type=\"submit\">Mark Paid</button></form>");
                }
                body.append("</td></tr>");
            }
            if (issues.isEmpty()) {
                body.append("<tr><td colspan=\"7\">No loan records yet.</td></tr>");
            }
            body.append("</tbody></table></div></div>");

            body.append("<div class=\"card\"><h3>Registered Members</h3><div class=\"table-wrap\">")
                    .append("<table><thead><tr><th>Username</th><th>Full Name</th><th>Email</th><th>Role</th><th>Action</th></tr></thead><tbody>");
            for (LibraryDatabase.Member m : members) {
                body.append("<tr><td>").append(Html.esc(m.username)).append("</td>")
                        .append("<td>").append(Html.esc(m.fullName)).append("</td>")
                        .append("<td>").append(Html.esc(m.email)).append("</td>")
                        .append("<td><span class=\"badge badge-info\">").append(Html.esc(m.role)).append("</span></td><td>");
                if (!"ADMIN".equals(m.role)) {
                    body.append("<form class=\"inline\" method=\"post\" action=\"/admin/members/delete\">")
                            .append("<input type=\"hidden\" name=\"member_id\" value=\"").append(m.id).append("\">")
                            .append("<button class=\"small danger\" type=\"submit\">Remove</button></form>");
                }
                body.append("</td></tr>");
            }
            body.append("</tbody></table></div></div>");

            body.append("<div class=\"card\"><h3>Contact Queries</h3><div class=\"table-wrap\">")
                    .append("<table><thead><tr><th>Date</th><th>Name</th><th>Email</th><th>Message</th></tr></thead><tbody>");
            for (LibraryDatabase.QueryRecord qr : queries) {
                body.append("<tr><td>").append(Html.esc(qr.createdAt)).append("</td>")
                        .append("<td>").append(Html.esc(qr.name)).append("</td>")
                        .append("<td>").append(Html.esc(qr.email)).append("</td>")
                        .append("<td>").append(Html.esc(qr.message)).append("</td></tr>");
            }
            if (queries.isEmpty()) {
                body.append("<tr><td colspan=\"4\">No messages yet.</td></tr>");
            }
            body.append("</tbody></table></div></div>");

            sendHtml(ex, 200, Html.page("Admin Panel", session, body.toString()));
        } catch (SQLException e) {
            sendHtml(ex, 500, Html.page("Error", session, "<div class=\"error\">" + Html.esc(e.getMessage()) + "</div>"));
        }
    }

    private void handleAdminAddBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        Map<String, String> f = readForm(ex);
        String title = f.getOrDefault("title", "").trim();
        String author = f.getOrDefault("author", "").trim();
        String isbn = f.getOrDefault("isbn", "").trim();
        String category = f.getOrDefault("category", "").trim();
        int qty = parseInt(f.get("qty"));

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() || category.isEmpty() || qty < 1) {
            redirect(ex, "/admin?err=" + enc("Fill all book fields with quantity >= 1."));
            return;
        }
        try {
            LibraryDatabase.addBook(title, author, isbn, category, qty);
            redirect(ex, "/admin?msg=" + enc("Book added."));
        } catch (SQLException e) {
            redirect(ex, "/admin?err=" + enc("Could not add book (check duplicate ISBN)."));
        }
    }

    private void handleAdminEditBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            int id = parseInt(queryParams(ex).get("id"));
            try {
                LibraryDatabase.Book b = LibraryDatabase.findBook(id);
                if (b == null) {
                    redirect(ex, "/admin?err=" + enc("Book not found."));
                    return;
                }
                String body = "<div class=\"card\"><h2>Edit Book</h2>"
                        + "<form method=\"post\" action=\"/admin/books/edit\">"
                        + "<input type=\"hidden\" name=\"id\" value=\"" + b.id + "\">"
                        + "<label>Title</label><input type=\"text\" name=\"title\" value=\"" + Html.esc(b.title) + "\" required>"
                        + "<label>Author</label><input type=\"text\" name=\"author\" value=\"" + Html.esc(b.author) + "\" required>"
                        + "<label>ISBN</label><input type=\"text\" name=\"isbn\" value=\"" + Html.esc(b.isbn) + "\" required>"
                        + "<label>Category</label><input type=\"text\" name=\"category\" value=\"" + Html.esc(b.category) + "\" required>"
                        + "<label>Total Quantity</label><input type=\"number\" name=\"qty\" min=\"1\" value=\"" + b.totalQty + "\" required>"
                        + "<br><button type=\"submit\">Save Changes</button> "
                        + "<a class=\"btn secondary\" href=\"/admin\">Cancel</a></form></div>";
                sendHtml(ex, 200, Html.page("Edit Book", session, body));
            } catch (SQLException e) {
                redirect(ex, "/admin?err=" + enc(e.getMessage()));
            }
            return;
        }

        Map<String, String> f = readForm(ex);
        int id = parseInt(f.get("id"));
        String title = f.getOrDefault("title", "").trim();
        String author = f.getOrDefault("author", "").trim();
        String isbn = f.getOrDefault("isbn", "").trim();
        String category = f.getOrDefault("category", "").trim();
        int qty = parseInt(f.get("qty"));

        try {
            String err = LibraryDatabase.updateBook(id, title, author, isbn, category, qty);
            if (err != null) {
                redirect(ex, "/admin?err=" + enc(err));
            } else {
                redirect(ex, "/admin?msg=" + enc("Book updated."));
            }
        } catch (SQLException e) {
            redirect(ex, "/admin?err=" + enc("Update failed: " + e.getMessage()));
        }
    }

    private void handleAdminDeleteBook(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        int id = parseInt(readForm(ex).get("book_id"));
        try {
            String err = LibraryDatabase.deleteBook(id);
            redirect(ex, err == null ? "/admin?msg=" + enc("Book deleted.") : "/admin?err=" + enc(err));
        } catch (SQLException e) {
            redirect(ex, "/admin?err=" + enc(e.getMessage()));
        }
    }

    private void handleAdminPayFine(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        int issueId = parseInt(readForm(ex).get("issue_id"));
        try {
            LibraryDatabase.markFinePaid(issueId);
            redirect(ex, "/admin?msg=" + enc("Fine marked as paid."));
        } catch (SQLException e) {
            redirect(ex, "/admin?err=" + enc(e.getMessage()));
        }
    }

    private void handleAdminDeleteMember(HttpExchange ex) throws IOException {
        SessionStore.Session session = requireAdmin(ex);
        if (session == null) return;

        int memberId = parseInt(readForm(ex).get("member_id"));
        try {
            String err = LibraryDatabase.deleteMember(memberId);
            redirect(ex, err == null ? "/admin?msg=" + enc("Member removed.") : "/admin?err=" + enc(err));
        } catch (SQLException e) {
            redirect(ex, "/admin?err=" + enc(e.getMessage()));
        }
    }

    private SessionStore.Session requireUser(HttpExchange ex) throws IOException {
        SessionStore.Session s = currentSession(ex);
        if (s == null) {
            redirect(ex, "/login?err=" + enc("Please log in first."));
            return null;
        }
        return s;
    }

    private SessionStore.Session requireAdmin(HttpExchange ex) throws IOException {
        SessionStore.Session s = requireUser(ex);
        if (s == null) return null;
        if (!"ADMIN".equals(s.role)) {
            sendHtml(ex, 403, Html.page("Forbidden", s,
                    "<div class=\"error\">Admin access required.</div>"));
            return null;
        }
        return s;
    }

    private SessionStore.Session currentSession(HttpExchange ex) {
        return SessionStore.get(readSessionToken(ex));
    }

    private String readSessionToken(HttpExchange ex) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) {
            return null;
        }
        for (String header : cookies) {
            for (String part : header.split(";")) {
                String trimmed = part.trim();
                if (trimmed.startsWith(SESSION_COOKIE + "=")) {
                    return trimmed.substring((SESSION_COOKIE + "=").length());
                }
            }
        }
        return null;
    }

    private Map<String, String> queryParams(HttpExchange ex) {
        return Html.parseParams(ex.getRequestURI().getRawQuery());
    }

    private Map<String, String> readForm(HttpExchange ex) throws IOException {
        byte[] bytes = ex.getRequestBody().readAllBytes();
        return Html.parseParams(new String(bytes, StandardCharsets.UTF_8));
    }

    private void sendHtml(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
