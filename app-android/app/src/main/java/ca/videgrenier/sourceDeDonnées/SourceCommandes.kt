package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.EntitéCommande

/** Source des ventes et des achats de l'utilisateur connecté. */
interface SourceCommandes {

    /** Retourne les ventes et les achats de l'utilisateur connecté. */
    suspend fun listerCommandes(): List<EntitéCommande>
}