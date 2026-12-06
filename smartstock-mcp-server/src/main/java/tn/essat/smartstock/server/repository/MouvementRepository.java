package tn.essat.smartstock.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstock.server.model.Mouvement;

public interface MouvementRepository extends JpaRepository<Mouvement, Long> {}
