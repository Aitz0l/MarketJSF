package bean.eredua;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/sale-images/*")
public class ImageServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final Path IMAGES_DIR = Paths.get("src/main/resources/images");

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		String info = req.getPathInfo();
		if (info == null || info.length() < 2) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		Path file = IMAGES_DIR.resolve(Paths.get(info).getFileName().toString());
		if (!Files.isRegularFile(file)) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		String type = Files.probeContentType(file);
		resp.setContentType(type != null ? type : "application/octet-stream");
		resp.setContentLengthLong(Files.size(file));
		Files.copy(file, resp.getOutputStream());
	}
}