package ma.antigaspi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/app/reservations")
public class ReservationServlet extends HttpServlet {
  @Override protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    String s = q.getParameter("statut") == null ? "" : q.getParameter("statut");
    var liste = Db.tx(em -> ReservationDao.lister(em, u, s));
    if (q.getParameter("csv") != null) {
      r.setContentType("text/csv; charset=UTF-8"); r.setHeader("Content-Disposition", "attachment; filename=reservations.csv");
      var out = r.getWriter(); out.println("\uFEFFNuméro;Date;Client;Panier;Prix;Statut");
      for (var x : liste) out.println(x.id + ";" + x.date + ";" + csv(x.client.nom) + ";" + csv(x.panier.titre) + ";" + x.panier.prix + ";" + x.statut);
      return;
    }
    q.setAttribute("reservations", liste);
    q.getRequestDispatcher("/WEB-INF/reservations.jsp").forward(q, r);
  }
  private static String csv(String v) {
    if (v.matches("(?s)^[=+@\\-].*")) v = "'" + v;
    return "\"" + v.replace("\"", "\"\"") + "\"";
  }
  @Override protected void doPost(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    try {
      Db.tx(em -> { ReservationService.executer(em, u, q.getParameter("action"), Long.valueOf(q.getParameter("id"))); return null; });
    } catch (IllegalStateException e) { q.getSession().setAttribute("message", e.getMessage()); }
    r.sendRedirect("reservations");
  }
}