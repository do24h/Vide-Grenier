package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ModèleFavorisStandard(
    private val sourceDonnées: SourceDonnées
) : ModèleFavoris {
    private val verrouFavoris = Mutex()

    /** Indique si l’article figure dans les favoris. */
    public override suspend fun estFavori(identifiant: Long): Boolean =
        sourceDonnées.estFavori(identifiant)

    /** Inverse l’état du favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(identifiant: Long): Boolean =
        verrouFavoris.withLock { sourceDonnées.basculerFavori(identifiant) }

    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris(): List<Article> =
        sourceDonnées.listerFavoris()

    /** Retire l’article des favoris s’il y figure. */
    public override suspend fun retirerFavori(identifiant: Long) {
        verrouFavoris.withLock {
            if (sourceDonnées.estFavori(identifiant)) {
                sourceDonnées.basculerFavori(identifiant)
            }
        }
    }

    /** Indique si le prix actuel est inférieur au prix précédent. */
    public override fun aBaisseDePrix(article: Article): Boolean =
        article.prixPrécédent?.let { prixPrécédent -> prixPrécédent > article.prix } ?: false
}