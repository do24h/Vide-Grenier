package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande

interface ModèleCommandes {

    /**
     * Retourne les commandes de l'utilisateur connecté pour le rôle demandé.
     * Un état nul conserve tous les états. L'ordre fourni par la source est conservé.
     * Retourne une liste vide si aucune commande ne correspond et propage les erreurs de la source.
     */
    suspend fun listerCommandes(
        rôle: RôleCommande,
        état: ÉtatCommande? = null
    ): List<EntitéCommande>
}
