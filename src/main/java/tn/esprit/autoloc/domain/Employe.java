package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "employe")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Employe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idEmploye;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleEmploye role;

    @JsonIgnoreProperties("employes")
    @ManyToOne
    @JoinColumn(name = "id_agence")
    private Agence agence;

    /** Méthode de symétrie : affecte l'employé à une agence et met à jour la liste côté agence. */
    public void setAgenceSymetrique(Agence agence) {
        if (this.agence != null) {
            this.agence.getEmployes().remove(this);
        }
        this.agence = agence;
        if (agence != null) {
            agence.getEmployes().add(this);
        }
    }
}
