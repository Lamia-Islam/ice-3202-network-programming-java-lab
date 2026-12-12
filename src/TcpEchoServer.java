import java.io.*;
import java.net.*;

/** Multi-threaded TCP server. Each client gets its own thread; replies with the upper-case text. Type "bye" to close. */
public class TcpEchoServer {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Listening on port " + port);
            while (true) {
                Socket client = server.accept();
                new Thread(() -> handle(client)).start();
            }
        }
    }
    static void handle(Socket s) {
        try (s; BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            String line;
            while ((line = in.readLine()) != null && !line.equals("bye")) out.println(line.toUpperCase());
        } catch (IOException e) { System.out.println("client error: " + e.getMessage()); }
    }
}
