package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.OptionsPublication

enum class RésultatSélectionPhoto {
    ACCEPTEE,
    DOUBLON,
    LIMITE_ATTEINTE,
    INVALIDE
}

interface ModèlePublication {

    /** Retourne les options disponibles pour la publication. */
    suspend fun obtenirOptionsPublication(): OptionsPublication

    /** Indique si de nouvelles photos peuvent être ajoutées. */
    fun peutAjouterPhotos(): Boolean

    /** Ajoute une photo et retourne le résultat de la sélection. */
    fun selectionnerPhoto(nomPhoto: String): RésultatSélectionPhoto

    /** Ajoute plusieurs photos et retourne le résultat de chaque sélection. */
    fun selectionnerPhotos(photos: List<String>): List<RésultatSélectionPhoto>

    /** Supprime une photo sélectionnée. */
    fun supprimerPhoto(photo: String)

    /** Retourne les photos sélectionnées. */
    fun obtenirPhotosSelectionnees(): List<String>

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
        categorie: String,
        taille: String,
        etat: String,
        marque: String,
        genre: String
    )
}