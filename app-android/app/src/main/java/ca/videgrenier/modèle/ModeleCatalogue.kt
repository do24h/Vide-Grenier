package ca.videgrenier.modèle

/**
 * Critère servant à classer les articles du catalogue.
 */
enum class CritereClassement {
    CATEGORIE,
    TAILLE,
    MARQUE,
    GENRE
}

/**
 * Ordre dans lequel les prix sont triés.
 */
enum class OrdrePrix {
    CROISSANT,
    DECROISSANT
}

/**
 * Règles du catalogue : lister, classer, trier les prix et détecter les baisses de prix.
 */
interface ModeleCatalogue {

    suspend fun listerArticles(
        critere: CritereClassement? = null,
        ordrePrix: OrdrePrix? = null
    ): List<Article>

    fun aBaisseDePrix(article: Article): Boolean
}