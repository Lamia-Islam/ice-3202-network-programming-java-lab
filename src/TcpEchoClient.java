import java.io.*;
import java.net.*;

/** Connects to the echo server, sends each command line argument, prints the replies. */
public class TcpEchoClient {
    public static void main(String[] args) throws IOException {
        try (Socket s = new Socket("localhost", 5000);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            for (String msg : args) { out.println(msg); System.out.println(msg + " -> " + in.readLine()); }
            out.println("bye");
        }
    }
}
