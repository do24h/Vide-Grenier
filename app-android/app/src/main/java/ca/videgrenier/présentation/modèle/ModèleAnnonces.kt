package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce

/**
 * Règles de l'écran Mes annonces : lister les articles publiés par l'utilisateur connecté.
 */
interface ModèleAnnonces {

    /**
     * Retourne seulement les annonces actives.
     * L'ordre fourni par la source est conservé. Retourne une liste vide si aucune annonce
     * ne correspond et propage les erreurs de la source.
     */
    suspend fun listerAnnonces(): List<Annonce>
}