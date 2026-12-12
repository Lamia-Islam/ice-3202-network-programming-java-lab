import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** Runs every network programming demo on localhost and prints the results. Run with: java NetworkLab.java */
public class NetworkLab {
    static void title(String s) { System.out.println("\n== " + s + " =="); }

    public static void main(String[] args) throws Exception {
        title("1. InetAddress and URL parsing");
        InetAddress lo = InetAddress.getByName("localhost");
        System.out.println("localhost -> " + lo.getHostAddress() + ", loopback: " + lo.isLoopbackAddress());
        URL u = new URL("https://example.com:8443/path/page.html?id=7&lang=en#top");
        System.out.println("protocol=" + u.getProtocol() + " host=" + u.getHost() + " port=" + u.getPort() + " path=" + u.getPath() + " query=" + u.getQuery() + " ref=" + u.getRef());
        System.out.println("URL-encoded 'a b&c=d': " + URLEncoder.encode("a b&c=d", StandardCharsets.UTF_8));

        title("2. TCP: multi-threaded echo server with 3 concurrent clients");
        ServerSocket ss = new ServerSocket(0); int port = ss.getLocalPort();
        ExecutorService pool = Executors.newCachedThreadPool();
        pool.submit(() -> { try { while (true) { Socket c = ss.accept(); pool.submit(() -> echo(c)); } } catch (IOException e) { } });
        List<Future<String>> replies = new ArrayList<>();
        for (int i = 1; i <= 3; i++) { final int id = i; replies.add(pool.submit(() -> { try (Socket s = new Socket("localhost", port)) { PrintWriter o = new PrintWriter(s.getOutputStream(), true); BufferedReader r = new BufferedReader(new InputStreamReader(s.getInputStream())); o.println("client " + id + " says hello"); return r.readLine(); } })); }
        for (Future<String> f : replies) System.out.println("reply: " + f.get(5, TimeUnit.SECONDS));

        title("3. UDP datagram round trip");
        DatagramSocket server = new DatagramSocket(0); int uport = server.getLocalPort();
        Thread t = new Thread(() -> { try { byte[] b = new byte[256]; DatagramPacket p = new DatagramPacket(b, b.length); server.receive(p); String m = new String(p.getData(), 0, p.getLength()); byte[] rep = ("ack:" + m).getBytes(); server.send(new DatagramPacket(rep, rep.length, p.getAddress(), p.getPort())); } catch (IOException e) { } }); t.start();
        try (DatagramSocket c = new DatagramSocket()) { byte[] m = "ping".getBytes(); c.send(new DatagramPacket(m, m.length, lo, uport)); byte[] b = new byte[256]; DatagramPacket p = new DatagramPacket(b, b.length); c.setSoTimeout(3000); c.receive(p); System.out.println("UDP reply: " + new String(p.getData(), 0, p.getLength())); }
        t.join();

        title("4. File transfer over a socket with SHA-256 check");
        byte[] data = new byte[200_000]; new Random(1).nextBytes(data);
        ServerSocket fs = new ServerSocket(0); byte[][] received = new byte[1][];
        Thread rx = new Thread(() -> { try (Socket s = fs.accept(); DataInputStream in = new DataInputStream(s.getInputStream())) { int n = in.readInt(); byte[] b = new byte[n]; in.readFully(b); received[0] = b; } catch (IOException e) { } }); rx.start();
        try (Socket s = new Socket("localhost", fs.getLocalPort()); DataOutputStream out = new DataOutputStream(s.getOutputStream())) { out.writeInt(data.length); out.write(data); }
        rx.join(); fs.close();
        System.out.println("sent " + data.length + " bytes, received " + received[0].length + " bytes, hashes match: " + sha(data).equals(sha(received[0])));

        title("5. HTTP server and client");
        HttpServer http = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        http.createContext("/hello", ex -> { byte[] body = ("Hello " + Optional.ofNullable(ex.getRequestURI().getQuery()).orElse("world")).getBytes(); ex.getResponseHeaders().add("Content-Type", "text/plain"); ex.sendResponseHeaders(200, body.length); ex.getResponseBody().write(body); ex.close(); });
        http.createContext("/echo", ex -> { byte[] in = ex.getRequestBody().readAllBytes(); byte[] body = new StringBuilder(new String(in)).reverse().toString().getBytes(); ex.sendResponseHeaders(200, body.length); ex.getResponseBody().write(body); ex.close(); });
        http.start(); String base = "http://localhost:" + http.getAddress().getPort();
        HttpClient hc = HttpClient.newHttpClient();
        HttpResponse<String> r1 = hc.send(HttpRequest.newBuilder(URI.create(base + "/hello?Lamia")).build(), HttpResponse.BodyHandlers.ofString());
        HttpResponse<String> r2 = hc.send(HttpRequest.newBuilder(URI.create(base + "/echo")).POST(HttpRequest.BodyPublishers.ofString("network")).build(), HttpResponse.BodyHandlers.ofString());
        HttpResponse<String> r3 = hc.send(HttpRequest.newBuilder(URI.create(base + "/missing")).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /hello?Lamia -> " + r1.statusCode() + " " + r1.body() + " (Content-Type " + r1.headers().firstValue("Content-Type").orElse("?") + ")");
        System.out.println("POST /echo 'network' -> " + r2.statusCode() + " " + r2.body());
        System.out.println("GET /missing -> " + r3.statusCode());
        http.stop(0);

        title("6. Port scan of this machine's own loopback (3 test ports)");
        for (int p : new int[]{port, uport, 1}) { try (Socket s = new Socket()) { s.connect(new InetSocketAddress("localhost", p), 300); System.out.println("port " + (p == port ? "(echo server)" : p) + " open"); } catch (IOException e) { System.out.println("port " + p + " closed"); } }
        ss.close(); server.close(); pool.shutdownNow();
    }
    static void echo(Socket c) { try (c) { BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream())); PrintWriter o = new PrintWriter(c.getOutputStream(), true); String l = r.readLine(); if (l != null) o.println(l.toUpperCase()); } catch (IOException e) { } }
    static String sha(byte[] b) throws Exception { return new java.math.BigInteger(1, MessageDigest.getInstance("SHA-256").digest(b)).toString(16); }
}
