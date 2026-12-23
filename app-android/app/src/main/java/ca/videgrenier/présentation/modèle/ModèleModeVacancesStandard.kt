package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs

class ModèleModeVacancesStandard(private val sourceUtilisateurs: SourceUtilisateurs) : ModèleModeVacances {
    /** Lit l'état du vendeur connecté dans la source partagée. */
    override suspend fun obtenirÉtat(): Boolean = sourceUtilisateurs.obtenirUtilisateurConnecté().modeVacances

    /** Enregistre l'état dans la source partagée sans supprimer les articles. */
    override suspend fun modifierÉtat(estActivé: Boolean) {
        sourceUtilisateurs.modifierModeVacances(estActivé)
    }
}
