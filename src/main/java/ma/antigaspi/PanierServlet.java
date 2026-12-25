package ma.antigaspi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/app/paniers")
public class PanierServlet extends HttpServlet {
  @Override protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    String mot = q.getParameter("q") == null ? "" : q.getParameter("q"), m = q.getParameter("max"), id = q.getParameter("modifier");
    var max = new BigDecimal(m == null || m.isBlank() ? "999999" : m);
    q.setAttribute("paniers", Db.tx(em -> PanierDao.chercher(em, u, mot, max)));
    if (id != null && u.role.equals("COMMERCANT")) q.setAttribute("edition", Db.tx(em -> PanierService.mien(em, id, u)));
    q.getRequestDispatcher("/WEB-INF/paniers.jsp").forward(q, r);
  }
  @Override protected void doPost(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    if (!u.role.equals("COMMERCANT")) { r.sendError(403); return; }
    try {
      Db.tx(em -> {
        if ("supprimer".equals(q.getParameter("action"))) PanierService.supprimer(em, u, q.getParameter("id"));
        else PanierService.enregistrer(em, u, q.getParameter("id"), q.getParameter("titre"), q.getParameter("prix"), q.getParameter("stock"), q.getParameter("limite"));
        return null;
      });
    } catch (IllegalStateException e) { q.getSession().setAttribute("message", e.getMessage()); }
    r.sendRedirect("paniers");
  }
}