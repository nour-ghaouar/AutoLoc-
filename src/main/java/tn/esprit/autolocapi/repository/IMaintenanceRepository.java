package tn.esprit.autolocapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autolocapi.domain.Maintenance;

import java.util.Optional;

public interface IMaintenanceRepository
        extends JpaRepository<Maintenance, Long> {

    Optional<Maintenance> findByDescription(
            String description
    );
}