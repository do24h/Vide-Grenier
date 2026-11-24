package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article

/**
 * Modèle de l'écran de détail : retient l'article choisi dans le catalogue ou les favoris.
 */
class ModèleDétailStandard : ModèleDétail {

    @Volatile
    private var articleSélectionné: Article? = null

    /**
     * Retient l'article choisi.
     */
    public override fun sélectionnerArticle(article: Article) {
        articleSélectionné = article
    }

    /**
     * Retourne l'article choisi, ou [RésultatArticle.Introuvable] si aucun article n'a été choisi.
     */
    public override suspend fun obtenirArticle(): RésultatArticle {
        val article = articleSélectionné ?: return RésultatArticle.Introuvable
        return RésultatArticle.Trouve(article)
    }
}