package ca.videgrenier.présentation.modèle

interface ModèleModeVacances {
    /** Retourne l'état enregistré du mode vacances. */
    suspend fun obtenirÉtat(): Boolean

    /** Enregistre le choix de masquer ou d'afficher les articles du vendeur connecté. */
    suspend fun modifierÉtat(estActivé: Boolean)
}
