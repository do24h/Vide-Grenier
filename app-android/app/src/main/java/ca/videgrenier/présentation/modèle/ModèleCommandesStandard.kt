package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande
import ca.videgrenier.sourceDeDonnées.SourceDonnées

class ModèleCommandesStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleCommandes {

    /**
     * Filtre les commandes par rôle et, si précisé, par état sans modifier la source.
     * Conserve l'ordre initial et propage les erreurs d'accès aux données.
     */
    public override suspend fun listerCommandes(
        rôle: RôleCommande,
        état: ÉtatCommande?
    ): List<EntitéCommande> = sourceDonnées.listerCommandes().filter { commande ->
        commande.rôle == rôle && (état == null || commande.état == état)
    }
}
