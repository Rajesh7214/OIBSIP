import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        if (!LibraryDatabase.init()) {
            System.err.println("Make sure sqlite-jdbc.jar is inside the lib/ folder.");
            return;
        }

        int port = 8080;
        LibraryServer server = new LibraryServer(port);
        server.start();

        System.out.println("Digital Library running at http://localhost:" + port);
        System.out.println("Admin login: admin / admin123");
        System.out.println("User login:  student1 / pass123");
        System.out.println("Press Ctrl+C to stop.");
    }
}
