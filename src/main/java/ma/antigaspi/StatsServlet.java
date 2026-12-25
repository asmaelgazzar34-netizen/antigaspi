package ma.antigaspi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;

@WebServlet("/app/stats")
public class StatsServlet extends HttpServlet {
  @Override protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    if (!u.role.equals("COMMERCANT")) { r.sendError(403); return; }
    q.setAttribute("stats", Db.tx(em -> em.createQuery("select r.statut, count(r), sum(r.panier.prix) from Reservation r where r.panier.commerce.proprietaire.id = :u group by r.statut", Object[].class).setParameter("u", u.id).getResultList()));
    q.getRequestDispatcher("/WEB-INF/stats.jsp").forward(q, r);
  }
}