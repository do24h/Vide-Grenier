package ca.videgrenier.présentateur.catalogue

import ca.videgrenier.modèle.DepotArticles

/**
 * Présentateur de l'écran Catalogue, sans aucune dépendance à Android.
 */
class CataloguePresenter(
    private var vue: CatalogueContract.View?,
    private val depotArticles: DepotArticles = DepotArticles
) : CatalogueContract.Presenter {

    private var triParPrixActif = false

    override fun chargerArticles() {
        val articles = depotArticles.listerArticles(triParPrixActif)
        val identifiantsFavoris = articles
            .filter { article -> depotArticles.estFavori(article.identifiant) }
            .map { article -> article.identifiant }
            .toSet()
        vue?.afficherArticles(articles, identifiantsFavoris)
    }

    override fun basculerTriParPrix() {
        triParPrixActif = !triParPrixActif
        chargerArticles()
        val message = if (triParPrixActif) "Prix croissants" else "Ordre par défaut"
        vue?.afficherMessage(message)
    }

    override fun choisirArticle(identifiant: Long) {
        vue?.ouvrirDetailArticle(identifiant)
    }

    override fun basculerFavori(identifiant: Long) {
        depotArticles.basculerFavori(identifiant)
        chargerArticles()
    }

    override fun ajouterAuPanier(identifiant: Long) {
        depotArticles.ajouterAuPanier(identifiant)
        vue?.afficherMessage("Article ajouté au panier simulé")
    }

    override fun detacherVue() {
        vue = null
    }
}