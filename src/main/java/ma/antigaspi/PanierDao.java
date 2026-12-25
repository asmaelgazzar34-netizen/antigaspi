package ma.antigaspi;
import jakarta.persistence.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

class PanierDao {
  static List<Panier> chercher(EntityManager em, Utilisateur u, String mot, BigDecimal max) {
    boolean vendeur = u.role.equals("COMMERCANT");
    var q = em.createQuery("from Panier p where lower(p.titre) like :q and p.prix <= :m and "
      + (vendeur ? "p.commerce.proprietaire.id = :u" : "p.stock > 0 and p.limiteRetrait > :n"), Panier.class)
      .setParameter("q", "%" + mot.toLowerCase() + "%").setParameter("m", max);
    if (vendeur) q.setParameter("u", u.id); else q.setParameter("n", LocalDateTime.now());
    return q.getResultList();
  }
  static Commerce commerceDe(EntityManager em, Long id) {
    return em.createQuery("from Commerce c where c.proprietaire.id = :u", Commerce.class).setParameter("u", id).getResultStream().findFirst()
      .orElseThrow(() -> new IllegalStateException("Aucun commerce ne vous est attribué."));
  }
  static boolean estReserve(EntityManager em, Long id) {
    return em.createQuery("select count(r) from Reservation r where r.panier.id = :p", Long.class).setParameter("p", id).getSingleResult() > 0;
  }
}