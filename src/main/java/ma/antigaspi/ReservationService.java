package ma.antigaspi;
import jakarta.persistence.*;
import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.logging.Logger;

class ReservationService {
  private static final Logger LOG = Logger.getLogger("antigaspi");
  static void executer(EntityManager em, Utilisateur u, String action, Long id) {
    if (action.equals("reserver")) {
      if (!u.role.equals("CLIENT")) throw new SecurityException("Réservé aux clients");
      var p = em.find(Panier.class, id, LockModeType.PESSIMISTIC_WRITE);
      if (p == null || p.stock < 1 || p.limiteRetrait.isBefore(LocalDateTime.now())) throw new IllegalStateException("Ce panier n'est plus disponible.");
      p.stock--;
      var x = new Reservation(); x.client = u; x.panier = p; x.date = LocalDateTime.now(); x.statut = "RESERVEE"; em.persist(x);
    } else {
      var x = em.find(Reservation.class, id, LockModeType.PESSIMISTIC_WRITE);
      boolean client = !action.equals("retirer");
      if (x == null || !u.id.equals(client ? x.client.id : x.panier.commerce.proprietaire.id)) throw new SecurityException("Accès refusé");
      if (action.equals("supprimer") && x.statut.equals("ANNULEE")) { em.remove(x); return; }
      if (!x.statut.equals("RESERVEE")) throw new IllegalStateException("Réservation déjà traitée.");
      if (action.equals("annuler")) { x.statut = "ANNULEE"; x.panier.stock++; }
      else if (action.equals("retirer")) x.statut = "RETIREE";
      else throw new IllegalStateException("Action impossible.");
    }
    LOG.info(action + " " + id + " par utilisateur " + u.id);
  }
}