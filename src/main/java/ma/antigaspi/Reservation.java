package ma.antigaspi;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="reservation")
public class Reservation {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@ManyToOne public Utilisateur client;
@ManyToOne public Panier panier;
public LocalDateTime date;
public String statut;
public Long getId(){return id;}
public Utilisateur getClient(){return client;}
public Panier getPanier(){return panier;}
public LocalDateTime getDate(){return date;}
public String getStatut(){return statut;}
}