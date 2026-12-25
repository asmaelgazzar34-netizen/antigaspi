package ma.antigaspi;
import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;

@WebServlet("/app/admin")
public class AdminServlet extends HttpServlet {
  private static Utilisateur admin(HttpServletRequest q) {
    var u = (Utilisateur) q.getSession().getAttribute("user");
    if (!u.role.equals("ADMIN")) throw new SecurityException("Réservé à l'administrateur");
    return u;
  }
  @Override protected void doGet(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    admin(q);
    q.setAttribute("utilisateurs", Db.tx(em -> em.createQuery("from Utilisateur order by nom", Utilisateur.class).getResultList()));
    q.setAttribute("commerces", Db.tx(em -> em.createQuery("from Commerce order by nom", Commerce.class).getResultList()));
    q.getRequestDispatcher("/WEB-INF/admin.jsp").forward(q, r);
  }
  @Override protected void doPost(HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException {
    var moi = admin(q);
    try {
      Db.tx(em -> {
        if ("commerce".equals(q.getParameter("type"))) commerce(em, q); else utilisateur(em, q, moi);
        return null;
      });
    } catch (IllegalStateException e) { q.getSession().setAttribute("message", e.getMessage()); }
    r.sendRedirect("admin");
  }
  private static long nombre(EntityManager em, String jpql, Object valeur) {
    return em.createQuery(jpql, Long.class).setParameter("v", valeur).getSingleResult();
  }
  private static void exiger(boolean ok, String message) { if (!ok) throw new IllegalStateException(message); }
  private static Long id(HttpServletRequest q) {
    String s = q.getParameter("id"); return s == null || s.isBlank() ? null : Long.valueOf(s);
  }

  private static void utilisateur(EntityManager em, HttpServletRequest q, Utilisateur moi) {
    Long id = id(q);
    var u = id == null ? new Utilisateur() : em.find(Utilisateur.class, id);
    exiger(u != null, "Utilisateur introuvable.");
    if ("supprimer".equals(q.getParameter("action"))) {
      exiger(!u.id.equals(moi.id), "Vous ne pouvez pas supprimer votre compte.");
      exiger(nombre(em, "select count(c) from Commerce c where c.proprietaire.id = :v", u.id) == 0
          && nombre(em, "select count(x) from Reservation x where x.client.id = :v", u.id) == 0, "Ce compte a un commerce ou des réservations.");
      em.remove(u); return;
    }
    String nom = q.getParameter("nom").trim(), email = q.getParameter("email").trim().toLowerCase();
    String role = q.getParameter("role"), mdp = q.getParameter("mdp");
    exiger(!nom.isEmpty() && !email.isEmpty() && java.util.List.of("CLIENT", "COMMERCANT", "ADMIN").contains(role), "Champs invalides.");
    exiger(email.equals(u.email) || nombre(em, "select count(x) from Utilisateur x where x.email = :v", email) == 0, "E-mail déjà utilisé.");
    if (id != null && !role.equals(u.role)) {
      exiger(!u.id.equals(moi.id), "Vous ne pouvez pas changer votre rôle.");
      exiger(nombre(em, "select count(c) from Commerce c where c.proprietaire.id = :v", id) == 0, "Ce compte possède un commerce.");
    }
    if (id == null || !mdp.isEmpty()) { exiger(mdp.length() >= 8, "Mot de passe : 8 caractères minimum."); u.motDePasse = Hash.creer(mdp); }
    u.nom = nom; u.email = email; u.role = role;
    if (id == null) em.persist(u);
  }

  private static void commerce(EntityManager em, HttpServletRequest q) {
    Long id = id(q);
    var c = id == null ? new Commerce() : em.find(Commerce.class, id);
    exiger(c != null, "Commerce introuvable.");
    if ("supprimer".equals(q.getParameter("action"))) {
      exiger(nombre(em, "select count(p) from Panier p where p.commerce.id = :v", c.id) == 0, "Ce commerce a des paniers.");
      em.remove(c); return;
    }
    var p = em.find(Utilisateur.class, Long.valueOf(q.getParameter("proprietaire")));
    exiger(p != null && p.role.equals("COMMERCANT"), "Le propriétaire doit être un commerçant.");
    exiger((c.proprietaire != null && c.proprietaire.id.equals(p.id))
        || nombre(em, "select count(x) from Commerce x where x.proprietaire.id = :v", p.id) == 0, "Ce commerçant a déjà un commerce.");
    c.nom = q.getParameter("nom").trim(); c.adresse = q.getParameter("adresse").trim(); c.proprietaire = p;
    exiger(!c.nom.isEmpty() && !c.adresse.isEmpty(), "Nom et adresse obligatoires.");
    if (id == null) em.persist(c);
  }
}
