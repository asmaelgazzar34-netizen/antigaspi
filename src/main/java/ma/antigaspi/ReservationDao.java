package ma.antigaspi;
import jakarta.persistence.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

class ReservationDao {
  static List<Reservation> lister(EntityManager em, Utilisateur u, String statut) {
    String champ = u.role.equals("CLIENT") ? "r.client.id" : "r.panier.commerce.proprietaire.id";
    return em.createQuery("from Reservation r where " + champ + " = :u and (:s = '' or r.statut = :s) order by r.date desc", Reservation.class)
      .setParameter("u", u.id).setParameter("s", statut).getResultList();
  }
}