package ma.antigaspi;
import jakarta.validation.constraints.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="panier")
public class Panier {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
@NotBlank(message="Titre obligatoire") public String titre;
@NotNull @Positive(message="Prix positif requis") public BigDecimal prix;
@Min(value=0,message="Stock négatif interdit") public int stock;
@NotNull(message="Date obligatoire") public LocalDateTime limiteRetrait;
@ManyToOne public Commerce commerce;
public Long getId(){return id;}
public String getTitre(){return titre;}
public BigDecimal getPrix(){return prix;}
public int getStock(){return stock;}
public LocalDateTime getLimiteRetrait(){return limiteRetrait;}
public Commerce getCommerce(){return commerce;}
}