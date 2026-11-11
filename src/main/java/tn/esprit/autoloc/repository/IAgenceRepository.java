package tn.esprit.autoloc.repository;
import tn.esprit.autoloc.repository.IAgenceRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {
}