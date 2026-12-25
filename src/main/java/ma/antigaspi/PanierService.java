package ma.antigaspi;
import jakarta.persistence.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

class PanierService {
  static Panier mien(EntityManager em, String id, Utilisateur u) {
    var p = em.find(Panier.class, Long.valueOf(id));
    if (p == null || !p.commerce.proprietaire.id.equals(u.id)) throw new SecurityException("Accès refusé");
    return p;
  }
  static void enregistrer(EntityManager em, Utilisateur u, String id, String titre, String prix, String stock, String limite) {
    var p = id == null || id.isBlank() ? new Panier() : mien(em, id, u);
    p.titre = titre; p.prix = new BigDecimal(prix); p.stock = Integer.parseInt(stock); p.limiteRetrait = LocalDateTime.parse(limite);
    if (p.id == null) { p.commerce = PanierDao.commerceDe(em, u.id); em.persist(p); }
  }
  static void supprimer(EntityManager em, Utilisateur u, String id) {
    var p = mien(em, id, u);
    if (PanierDao.estReserve(em, p.id)) throw new IllegalStateException("Ce panier a des réservations. Mettez son stock à 0.");
    em.remove(p);
  }
}