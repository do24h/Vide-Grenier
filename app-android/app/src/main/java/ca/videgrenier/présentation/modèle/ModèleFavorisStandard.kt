package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceFavoris
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ModèleFavorisStandard(
    private val sourceFavoris: SourceFavoris
) : ModèleFavoris {
    private val verrouFavoris = Mutex()

    /** Indique si l’article figure dans les favoris. */
    public override suspend fun estFavori(article: Article): Boolean =
        sourceFavoris.estFavori(article)

    /** Inverse l’état du favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(article: Article): Boolean =
        verrouFavoris.withLock { sourceFavoris.basculerFavori(article) }
    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris(): List<Article> =
        sourceFavoris.listerFavoris()

    /** Retire l’article des favoris s’il y figure. */
    public override suspend fun retirerFavori(article: Article) {
        verrouFavoris.withLock {
            if (sourceFavoris.estFavori(article)) {
                sourceFavoris.basculerFavori(article)
            }
        }
    }

    /** Indique si le prix actuel est inférieur au prix précédent. */
    public override fun aBaisseDePrix(article: Article): Boolean =
        article.prixPrécédent?.let { prixPrécédent -> prixPrécédent > article.prix } ?: false
}