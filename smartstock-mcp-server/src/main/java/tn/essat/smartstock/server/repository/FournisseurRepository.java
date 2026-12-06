package tn.essat.smartstock.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.essat.smartstock.server.model.Fournisseur;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {}
