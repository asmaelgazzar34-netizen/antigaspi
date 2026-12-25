package ma.antigaspi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;

@WebServlet({"/app/login","/app/logout"})
public class AuthServlet extends HttpServlet {
  @Override protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    q.getRequestDispatcher("/WEB-INF/login.jsp").forward(q, r);
  }
  @Override protected void doPost(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    if (q.getServletPath().endsWith("logout")) { q.getSession().invalidate(); r.sendRedirect("login"); return; }
    String email = q.getParameter("email").trim().toLowerCase(), mdp = q.getParameter("mdp"), nom = q.getParameter("nom");
    boolean inscription = "inscrire".equals(q.getParameter("action"));
    Utilisateur u = Db.tx(em -> {
      var l = em.createQuery("from Utilisateur where email = :e", Utilisateur.class).setParameter("e", email).getResultList();
      if (!inscription) return !l.isEmpty() && Hash.verifier(mdp, l.get(0).motDePasse) ? l.get(0) : null;
      if (!l.isEmpty() || nom.isBlank() || email.isBlank() || mdp.length() < 8) return null;
      var n = new Utilisateur(); n.nom = nom; n.email = email; n.role = "CLIENT"; n.motDePasse = Hash.creer(mdp); em.persist(n); return n;
    });
    if (u == null) { q.setAttribute("erreur", inscription ? "Inscription refusée : nom, e-mail non utilisé et 8 caractères minimum." : "E-mail ou mot de passe incorrect."); doGet(q, r); return; }
    q.changeSessionId(); q.getSession().setAttribute("user", u); r.sendRedirect(u.role.equals("ADMIN") ? "admin" : "paniers");
  }
}