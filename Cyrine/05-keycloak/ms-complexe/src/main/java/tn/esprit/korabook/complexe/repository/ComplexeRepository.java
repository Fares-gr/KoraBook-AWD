package tn.esprit.korabook.complexe.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.korabook.complexe.entity.Complexe;
import tn.esprit.korabook.complexe.entity.StatutComplexe;

public interface ComplexeRepository extends JpaRepository<Complexe, Long> {

    List<Complexe> findByVilleIgnoreCase(String ville);

    long countByStatut(StatutComplexe statut);
}
