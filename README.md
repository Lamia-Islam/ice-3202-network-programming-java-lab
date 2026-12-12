# ICE-3202: Network Programming with Java Sessional

Java network programs built from the course syllabus: sockets, threads, streams, datagrams and HTTP.

These are written from the syllabus topics. They are not my original lab questions, which I no longer have. Everything runs on localhost only.

## Contents

| File | What it does |
|---|---|
| `src/TcpEchoServer.java` | Multi-threaded TCP server, one thread per client, replies in upper case |
| `src/TcpEchoClient.java` | Client for the server above |
| `src/NetworkLab.java` | Runs six demos in one program: InetAddress and URL parsing; TCP echo with 3 concurrent clients; UDP round trip; 200 KB file transfer checked with SHA-256; HTTP server and client (GET, POST, 404); loopback port check |
| `results/` | `network_lab_output.txt` and `echo_client_output.txt` |

## Run

Needs Java 11 or later.

```bash
java src/NetworkLab.java
java src/TcpEchoServer.java 5000      # in one terminal
java src/TcpEchoClient.java hello java  # in another
```

## Notes and limitations

- The port check connects with TCP only. The UDP demo port therefore shows as closed, which is correct.
- Java applets from the syllabus are not covered, because modern Java no longer supports them.
- GUI programming from the syllabus is not covered.
- The client in `TcpEchoClient.java` always connects to port 5000.
