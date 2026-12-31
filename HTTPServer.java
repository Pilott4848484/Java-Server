import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.Date;
public class HTTPServer {
	public static void main(String[] args) throws Exception {
		final ServerSocket server = new ServerSocket(8080);
		System.out.println("Listening for connection on port 8080...");
		while (true) {
			try (Socket clientSocket = server.accept()) {
				InputStreamReader isr = new InputStreamReader(clientSocket.getInputStream());
				BufferedReader reader = new BufferedReader(isr);
				String line = reader.readLine();   // e.g. "GET /myinput HTTP/1.1"
				String in = "";
				if (line != null && line.startsWith("GET ")) {
					in = line.split(" ")[1].substring(1);   // "/myinput" -> "myinput"
					System.out.println("Saved input " + in);
				}
				while (line != null && !line.isEmpty()) {
					System.out.println(line);
					line = reader.readLine();
				}

				Date today = new Date();

				// Escape the input so it displays as text and can't run as HTML
				String safeIn = in.replace("&", "&amp;")
								.replace("<", "&lt;")
								.replace(">", "&gt;");

				String html = """
						<!DOCTYPE html>
						<html>
						<head>
							<title>My Java Server</title>
						</head>
						<body>
							<h1>Hello from Java!</h1>
							<p>Date: %s</p>
							<p>You typed: <b>%s</b></p>
						</body>
						</html>
						""".formatted(today, safeIn);

				String httpResponse = "HTTP/1.1 200 OK\r\n"
						+ "Content-Type: text/html; charset=utf-8\r\n"
						+ "\r\n"
						+ html;

				clientSocket.getOutputStream()
							.write(httpResponse.getBytes("UTF-8"));
			}
		}
	}
}