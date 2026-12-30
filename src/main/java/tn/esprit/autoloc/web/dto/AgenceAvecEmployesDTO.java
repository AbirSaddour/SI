package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgenceAvecEmployesDTO {

    private Long idAgence;
    private String nom;
    private String ville;
    private String adresse;
    private String telephone;
    private Integer effectif;
    private List<EmployeDTO> employes;
}
