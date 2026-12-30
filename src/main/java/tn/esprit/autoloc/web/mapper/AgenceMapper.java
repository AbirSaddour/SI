package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.AgenceAvecEmployesDTO;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.EmployeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {

    AgenceDTO toDto(Agence agence);

    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    Agence toEntity(AgenceDTO dto);

    List<AgenceDTO> toDtoList(List<Agence> agences);

    List<Agence> toEntityList(List<AgenceDTO> dtos);

    @Mapping(target = "agence", ignore = true)
    Employe toEmployeEntity(EmployeDTO dto);

    List<Employe> toEmployeEntityList(List<EmployeDTO> dtos);

    @Mapping(target = "vehicules", ignore = true)
    Agence toEntity(AgenceAvecEmployesDTO dto);
}