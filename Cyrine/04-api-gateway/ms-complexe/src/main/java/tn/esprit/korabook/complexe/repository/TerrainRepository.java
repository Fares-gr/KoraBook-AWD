package tn.esprit.korabook.complexe.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.korabook.complexe.entity.StatutTerrain;
import tn.esprit.korabook.complexe.entity.Terrain;

public interface TerrainRepository extends JpaRepository<Terrain, Long> {

    List<Terrain> findByComplexeId(Long complexeId);

    long countByStatut(StatutTerrain statut);
}
