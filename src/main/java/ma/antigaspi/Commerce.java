package ma.antigaspi;
import jakarta.validation.constraints.*;
import jakarta.persistence.*;
@Entity @Table(name="commerce")
public class Commerce {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank(message="Nom obligatoire") public String nom;
@NotBlank(message="Adresse obligatoire") public String adresse;
@ManyToOne public Utilisateur proprietaire;
public Long getId(){return id;}
public String getNom(){return nom;}
public String getAdresse(){return adresse;}
public Utilisateur getProprietaire(){return proprietaire;}
}