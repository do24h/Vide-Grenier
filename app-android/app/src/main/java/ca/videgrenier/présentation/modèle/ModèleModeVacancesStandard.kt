package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnées

class ModèleModeVacancesStandard(private val sourceDonnées: SourceDonnées) : ModèleModeVacances {
    /** Lit l'état du vendeur connecté dans la source partagée. */
    override suspend fun obtenirÉtat(): Boolean = sourceDonnées.obtenirUtilisateurConnecté().modeVacances

    /** Enregistre l'état dans la source partagée sans supprimer les articles. */
    override suspend fun modifierÉtat(estActivé: Boolean) {
        sourceDonnées.modifierModeVacances(estActivé)
    }
}
