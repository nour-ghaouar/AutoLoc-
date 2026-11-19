package tn.esprit.autolocapi.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autolocapi.domain.Agence;
import tn.esprit.autolocapi.domain.Vehicule;
import tn.esprit.autolocapi.exception.ResourceNotFoundException;
import tn.esprit.autolocapi.mapper.VehiculeMapper;
import tn.esprit.autolocapi.repository.IAgenceRepository;
import tn.esprit.autolocapi.repository.IVehiculeRepository;
import tn.esprit.autolocapi.web.dto.VehiculeDTO;
import tn.esprit.autolocapi.domain.Equipement;
import tn.esprit.autolocapi.domain.Maintenance;

import tn.esprit.autolocapi.repository.IEquipementRepository;
import tn.esprit.autolocapi.repository.IMaintenanceRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl
        implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;

    @Override
    public VehiculeDTO create(
            VehiculeDTO dto) {

        if (dto.idVehicule() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant"
            );
        }

        Vehicule vehicule =
                vehiculeMapper.toEntity(dto);

        if (dto.agenceId() != null) {
            vehicule.setAgence(
                    getAgence(dto.agenceId())
            );
        }

        vehicule =
                vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDTO(vehicule);
    }

    @Override
    public VehiculeDTO findById(Long id) {

        return vehiculeMapper.toDTO(
                getVehicule(id)
        );
    }

    @Override
    public List<VehiculeDTO> findAll() {

        return vehiculeRepository
                .findAll()
                .stream()
                .map(vehiculeMapper::toDTO)
                .toList();
    }

    @Override
    public VehiculeDTO update(
            Long id,
            VehiculeDTO dto) {

        Vehicule vehicule =
                getVehicule(id);

        vehiculeMapper.updateEntity(
                dto,
                vehicule
        );

        if (dto.agenceId() != null) {
            vehicule.setAgence(
                    getAgence(dto.agenceId())
            );
        } else {
            vehicule.setAgence(null);
        }

        vehicule =
                vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDTO(vehicule);
    }

    @Override
    public void deleteById(Long id) {

        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Vehicule",
                    id
            );
        }

        vehiculeRepository.deleteById(id);
    }

    private Vehicule getVehicule(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Vehicule",
                                id
                        ));
    }

    private Agence getAgence(Long id) {

        return agenceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Agence",
                                id
                        ));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement) {

        Vehicule vehicule =
                vehiculeRepository.findById(idVehicule)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Vehicule",
                                        idVehicule
                                ));

        Equipement equipement =
                equipementRepository.findById(idEquipement)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Equipement",
                                        idEquipement
                                ));

        vehicule.getEquipements()
                .add(equipement);

        Vehicule saved =
                vehiculeRepository.save(vehicule);

        return vehiculeMapper.toDTO(saved);
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation) {

        Maintenance maintenance =
                maintenanceRepository
                        .findByDescription(description)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Maintenance introuvable avec la description : "
                                                + description
                                ));

        Vehicule vehicule =
                vehiculeRepository
                        .findByImmatriculation(
                                immatriculation
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Vehicule introuvable avec l'immatriculation : "
                                                + immatriculation
                                ));

        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        return vehiculeMapper.toDTO(vehicule);
    }
}