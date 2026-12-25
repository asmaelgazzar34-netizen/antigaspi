package ma.antigaspi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.util.UUID;

@WebFilter("/app/*")
public class Filtre extends HttpFilter {
  @Override protected void doFilter(HttpServletRequest q, HttpServletResponse r, FilterChain ch) throws IOException, ServletException {
    q.setCharacterEncoding("UTF-8");
    var s = q.getSession();
    if (s.getAttribute("csrf") == null) s.setAttribute("csrf", UUID.randomUUID().toString());
    boolean post = q.getMethod().equals("POST");
    if (post && !s.getAttribute("csrf").equals(q.getParameter("csrf"))) { r.sendError(403); return; }
    if (s.getAttribute("user") == null && !q.getServletPath().equals("/app/login")) { r.sendRedirect(q.getContextPath() + "/app/login"); return; }
    ch.doFilter(q, r);
  }
}