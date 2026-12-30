package tn.esprit.autoloc.repository;

public record AgenceVehiculeCountDTO(
        Long idAgence,
        String nom,
        Long nbVehicules,     // gardez le nom et le type que vous avez déjà
        Integer effectif,     // nouveau
        Long nbEmployes       // nouveau
) {}