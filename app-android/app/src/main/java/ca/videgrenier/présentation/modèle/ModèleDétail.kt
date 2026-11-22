package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Résultat de la recherche d'un article : trouvé, ou introuvable.
 */
sealed class RésultatArticle {

    /**
     * L'article demandé existe.
     */
    data class Trouve(val article: Article) : RésultatArticle()

    /**
     * Aucun article n'a été choisi.
     */
    object Introuvable : RésultatArticle()
}

/**
 * Règles de l'écran de détail : retenir l'article choisi dans une liste et le fournir à l'écran.
 */
interface ModèleDétail {

    /**
     * Retient l'article choisi dans le catalogue ou les favoris.
     */
    fun sélectionnerArticle(article: Article)

    /**
     * Retourne l'article choisi, ou [RésultatArticle.Introuvable] si aucun article n'a été choisi.
     */
    suspend fun obtenirArticle(): RésultatArticle
}