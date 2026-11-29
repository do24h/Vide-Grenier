package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande

private const val VUES_DE_BASE = 20
private const val VUES_PAR_LETTRE = 9

/**
 * Crée l'annonce d'un article avec des vues et des favoris fictifs, calculés à partir du titre
 * pour rester identiques d'un chargement à l'autre en attendant l'API.
 */
public fun créerAnnonce(article: Article, estVendue: Boolean): Annonce =
    Annonce(
        article = article,
        estVendue = estVendue,
        nombreVues = VUES_DE_BASE + article.titre.length * VUES_PAR_LETTRE,
        nombreFavoris = article.titre.length
    )

/**
 * Crée les annonces vendues à partir des ventes finalisées de l'utilisateur.
 */
public fun créerAnnoncesVendues(commandes: List<EntitéCommande>): List<Annonce> =
    commandes
        .filter { commande ->
            commande.rôle == RôleCommande.VENTE && commande.état == ÉtatCommande.FINALISÉE
        }
        .map { commande -> créerAnnonce(commande.article, true) }