package ca.videgrenier.présentation.modèle


enum class RésultatSélectionPhoto {
    ACCEPTÉE,
    DOUBLON,
    LIMITE_ATTEINTE,
    INVALIDE
}

/**
 * Choix proposés dans les listes déroulantes de l'écran de publication.
 */
data class OptionsPublication(
    val catégories: List<String>,
    val tailles: List<String>,
    val états: List<String>,
    val genres: List<String>
)

interface ModèlePublication {

    /** Retourne les options disponibles pour la publication. */
    suspend fun obtenirOptionsPublication(): OptionsPublication

    /** Indique si de nouvelles photos peuvent être ajoutées. */
    fun peutAjouterPhotos(): Boolean

    /** Ajoute une photo et retourne le résultat de la sélection. */
    fun sélectionnerPhoto(nomPhoto: String): RésultatSélectionPhoto

    /** Ajoute plusieurs photos et retourne le résultat de chaque sélection. */
    fun sélectionnerPhotos(photos: List<String>): List<RésultatSélectionPhoto>

    /** Supprime une photo sélectionnée. */
    fun supprimerPhoto(photo: String)

    /** Retourne les photos sélectionnées. */
    fun obtenirPhotosSélectionnées(): List<String>

    /** Valide les champs du formulaire et retourne les erreurs. */
    fun validerPublication(
        titre: String,
        description: String,
        prix: String
    ): Map<String, String>

    /** Crée et enregistre une publication valide. */
    suspend fun publierArticle(
        titre: String,
        description: String,
        prix: String,
        catégorie: String,
        taille: String,
        état: String,
        marque: String,
        genre: String
    )
}