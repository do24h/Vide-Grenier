package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande

/** Crée une vente et un achat de démonstration pour chaque état de commande. */
public fun créerCommandesFictives(nomVendeur: String): List<EntitéCommande> {
    val articles = créerArticlesFictifs()
    return RôleCommande.entries.flatMapIndexed { positionRôle, rôle ->
        ÉtatCommande.entries.mapIndexed { positionÉtat, état ->
            val articleInitial = articles[positionRôle * ÉtatCommande.entries.size + positionÉtat]
            val article = if (rôle == RôleCommande.VENTE) {
                articleInitial.copy(vendeur = nomVendeur)
            } else {
                articleInitial
            }
            EntitéCommande(
                article = article,
                prix = article.prix,
                rôle = rôle,
                état = état
            )
        }
    }
}
