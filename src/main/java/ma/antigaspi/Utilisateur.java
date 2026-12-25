package ma.antigaspi;
import jakarta.validation.constraints.*;
import jakarta.persistence.*;
@Entity @Table(name="utilisateur")
public class Utilisateur {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank(message="Nom obligatoire") public String nom;
@NotBlank @Email(message="E-mail invalide") public String email;
public String motDePasse;
public String role;
public Long getId(){return id;}
public String getNom(){return nom;}
public String getEmail(){return email;}
public String getMotDePasse(){return motDePasse;}
public String getRole(){return role;}
}