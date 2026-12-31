import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
public class HTTPServer {

	record Application(String company, String role, String status) {}
	
	private static String escapeHtml(String input) {
    if (input == null) return "";
		return input.replace("&", "&amp;")
					.replace("<", "&lt;")
					.replace(">", "&gt;")
					.replace("\"", "&quot;")
					.replace("'", "&#39;");
	}

	public static void main(String[] args) throws Exception {
		
		ArrayList<Application> list = new ArrayList<>();
		list.add(new Application("Google", "Software Engineer", "Applied"));
		list.add(new Application("Apple", "Developer", "Rejected"));
		list.add(new Application("Netflix", "Janitor", "Pending"));

		StringBuilder htmlTable = new StringBuilder();
		htmlTable.append("<table>\n");

		// Table Header
		htmlTable.append("  <thead>\n")
				.append("    <tr>\n")
				.append("      <th>Company</th>\n")
				.append("      <th>Role</th>\n")
				.append("      <th>Status</th>\n")
				.append("    </tr>\n")
				.append("  </thead>\n");

		// Table Body
		htmlTable.append("  <tbody>\n");
		for (Application a : list) {
			htmlTable.append("    <tr>\n")
					.append("      <td>").append(escapeHtml(a.company())).append("</td>\n")
					.append("      <td>").append(escapeHtml(a.role())).append("</td>\n")
					.append("      <td>").append(escapeHtml(a.status())).append("</td>\n")
					.append("    </tr>\n");
		}
		htmlTable.append("  </tbody>\n");
		htmlTable.append("</table>");

		String appsList = htmlTable.toString();



		final ServerSocket server = new ServerSocket(8080);
		System.out.println("Listening for connection on port 8080...");
		while (true) {
			try (Socket clientSocket = server.accept()) {
				InputStreamReader isr = new InputStreamReader(clientSocket.getInputStream());
				BufferedReader reader = new BufferedReader(isr);
				String line = reader.readLine();   // e.g. "GET /myinput HTTP/1.1"
				if (line == null) continue;   // browser connected but sent nothing
				String[] parts = line.split(" ");
				if (parts.length < 2) continue;
				String path = parts[1];       // "/", "/applications", etc.
				// while (line != null && !line.isEmpty()) {
				// 	System.out.println(line);
				// 	line = reader.readLine();
				// }

				// Escape the input so it displays as text and can't run as HTML
				String safePath = path.replace("&", "&amp;")
								.replace("<", "&lt;")
								.replace(">", "&gt;");

				

				String status = "200 OK";
				String body;

				switch (safePath) {
					case "/" -> body = "<h1>Home</h1><a href=\"/applications\">My applications</a>";
					case "/applications" -> body = "<h1>Applications</h1>"+appsList;
					default -> {
						status = "404 Not Found";
						body = "<h1>404: Page not found</h1>";
					}
				}

				String response = "HTTP/1.1 " + status + "\r\n"
						+ "Content-Type: text/html; charset=utf-8\r\n"
						+ "Connection: close\r\n"
						+ "\r\n"
						+ body;

				clientSocket.getOutputStream().write(response.getBytes("UTF-8"));
			}
			catch (Exception e) {
				System.out.println("Connection Error");
			}
		}
	}
}