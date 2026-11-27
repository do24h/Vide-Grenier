package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.BrouillonPublication
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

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
    val catégories: List<Catégorie>,
    val tailles: List<Taille>,
    val états: List<État>,
    val genres: List<Genre>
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

    /** Sauvegarde les informations du formulaire en cours. */
    fun sauvegarderBrouillon(
        titre: String,
        description: String,
        prix: String,
        marque: String,
        catégorie: Catégorie?,
        taille: Taille?,
        état: État?,
        genre: Genre?
    )

    /** Retourne le brouillon s'il n'a pas expiré. */
    fun obtenirBrouillon(): BrouillonPublication?

    /** Supprime le brouillon et les photos sélectionnées. */
    fun viderBrouillon()

    /** Valide les champs du formulaire et retourne les erreurs. */
    fun validerPublication(
        titre: String,
        description: String,
        prix: String,
        marque: String
    ): Map<String, String>

    /** Vérifie qu'une valeur a été choisie dans chaque liste et retourne les erreurs. */
    fun validerSélections(
        catégorie: Catégorie?,
        taille: Taille?,
        état: État?,
        genre: Genre?
    ): Map<String, String>

    /** Crée et enregistre une publication valide. */
    suspend fun publierArticle(
        titre: String,
        description: String,
        prix: String,
        catégorie: Catégorie,
        taille: Taille,
        état: État,
        marque: String,
        genre: Genre
    )
}