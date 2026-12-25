package ma.antigaspi;
import jakarta.persistence.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import java.util.function.Function;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@WebListener
public class Db implements ServletContextListener {
  private static EntityManagerFactory emf;
  public static <T> T tx(Function<EntityManager,T> action) {
    var em = emf.createEntityManager(); var t = em.getTransaction();
    try { t.begin(); T r = action.apply(em); t.commit(); return r; }
    catch (RuntimeException e) {
      for (Throwable c = e; c != null; c = c.getCause())
        if (c instanceof jakarta.validation.ConstraintViolationException v)
          throw new IllegalStateException(v.getConstraintViolations().iterator().next().getMessage());
      throw e;
    }
    finally { if (t.isActive()) t.rollback(); em.close(); }
  }
  @Override public void contextInitialized(ServletContextEvent e) {
    emf = Persistence.createEntityManagerFactory("pu");
    tx(em -> {
      if (em.createQuery("select count(u) from Utilisateur u where u.role = 'ADMIN'", Long.class).getSingleResult() == 0)
        user(em, "Admin", "admin@test.ma", "ADMIN");
      return null;
    });
    tx(em -> {
      if (em.createQuery("select count(u) from Utilisateur u where u.role <> 'ADMIN'", Long.class).getSingleResult() > 0) return null;
      var v = user(em, "Boulangerie", "commerce@test.ma", "COMMERCANT");
      user(em, "Client", "client@test.ma", "CLIENT");
      var c = new Commerce(); c.nom = "Boulangerie Atlas"; c.adresse = "Guéliz"; c.proprietaire = v; em.persist(c);
      var p = new Panier(); p.titre = "Panier surprise"; p.prix = new BigDecimal("25"); p.stock = 3;
      p.limiteRetrait = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0); p.commerce = c; em.persist(p);
      return null;
    });
  }
  private static Utilisateur user(EntityManager em, String nom, String email, String role) {
    var u = new Utilisateur(); u.nom = nom; u.email = email; u.role = role; u.motDePasse = Hash.creer("test1234"); em.persist(u); return u;
  }
  @Override public void contextDestroyed(ServletContextEvent e) { emf.close(); }
}