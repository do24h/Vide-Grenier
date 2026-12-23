package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille

/**
 * Critère servant à classer les articles du catalogue.
 */
enum class CritèreClassement {
    CATÉGORIE,
    TAILLE,
    MARQUE,
    GENRE
}

/**
 * Ordre dans lequel les prix sont triés.
 */
enum class OrdrePrix {
    CROISSANT,
    DÉCROISSANT
}


/**
 * Filtre appliqué au catalogue : une valeur précise d'un critère.
 */
sealed class FiltreCatalogue {

    /** Critère que ce filtre limite. */
    abstract val critère: CritèreClassement

    /** Ne garde que les articles de cette catégorie. */
    data class ParCatégorie(val catégorie: Catégorie) : FiltreCatalogue() {
        override val critère = CritèreClassement.CATÉGORIE
    }

    /** Ne garde que les articles de cette taille. */
    data class ParTaille(val taille: Taille) : FiltreCatalogue() {
        override val critère = CritèreClassement.TAILLE
    }

    /** Ne garde que les articles de cette marque. */
    data class ParMarque(val marque: String) : FiltreCatalogue() {
        override val critère = CritèreClassement.MARQUE
    }

    /** Ne garde que les articles de ce genre. */
    data class ParGenre(val genre: Genre) : FiltreCatalogue() {
        override val critère = CritèreClassement.GENRE
    }
}

/**
 * Valeur proposée dans le menu des filtres, avec le nombre d'articles qui y correspondent.
 */
data class ValeurFiltre(
    val filtre: FiltreCatalogue,
    val nombreArticles: Int
)

/**
 * Article du catalogue avec l'état prêt à afficher : favori, baisse de prix et présence dans le panier.
 */
data class ArticleCatalogue(
    val article: Article,
    val estFavori: Boolean,
    val aBaisseDePrix: Boolean,
    val estDansPanier: Boolean
)

/**
 * Règles du catalogue : lister, classer, trier les prix, détecter les baisses de prix
 * et gérer les favoris et le panier depuis le catalogue.
 */
interface ModèleCatalogue {

    /**
     * Retourne les articles qui respectent tous les filtres, classés par critère,
     * puis triés par prix si un ordre est demandé, chacun avec son état de favori et de baisse de prix.
     */
    suspend fun listerArticles(
        critère: CritèreClassement? = null,
        ordrePrix: OrdrePrix? = null,
        filtres: List<FiltreCatalogue> = emptyList()
    ): List<ArticleCatalogue>

    /**
     * Retourne les valeurs possibles d'un critère, chacune avec le nombre d'articles qui y correspondent.
     */
    suspend fun listerValeursFiltre(critère: CritèreClassement): List<ValeurFiltre>

    /**
     * Indique si le prix de l'article a baissé par rapport à son prix précédent.
     */
    fun aBaisseDePrix(article: Article): Boolean

}