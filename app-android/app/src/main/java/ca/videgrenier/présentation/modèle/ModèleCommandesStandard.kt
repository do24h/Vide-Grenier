package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.sourceDeDonnées.SourceCommandes

class ModèleCommandesStandard(
    private val sourceCommandes: SourceCommandes
) : ModèleCommandes {

    /**
     * Filtre les commandes par rôle et, si précisé, par état sans modifier la source.
     * Conserve l'ordre initial et propage les erreurs d'accès aux données.
     */
    public override suspend fun listerCommandes(
        rôle: RôleCommande,
        état: ÉtatCommande?
    ): List<EntitéCommande> = sourceCommandes.listerCommandes().filter { commande ->
        commande.rôle == rôle && (état == null || commande.état == état)
    }
}
