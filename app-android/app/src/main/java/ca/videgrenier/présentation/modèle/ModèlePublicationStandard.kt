package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.sourceDeDonnées.SourceDonnées

class ModèlePublicationStandard(
    private val sourceDonnées: SourceDonnées,
    private val optionsPublication: OptionsPublication,
    private val marqueParDéfaut: String,
    private val nomVendeur: String
) : ModèlePublication {

    private val photosSélectionnées = mutableListOf<String>()
    private val nombreMaximumPhotos = 5

    /** Retourne les options disponibles pour la publication. */
    override suspend fun obtenirOptionsPublication(): OptionsPublication {
        return optionsPublication
    }

    /** Indique si de nouvelles photos peuvent être ajoutées. */
    override fun peutAjouterPhotos(): Boolean {
        return photosSélectionnées.size < nombreMaximumPhotos
    }

    /** Ajoute une photo et retourne le résultat de la sélection. */
    override fun sélectionnerPhoto(nomPhoto: String): RésultatSélectionPhoto {
        if (nomPhoto.isBlank()) {
            return RésultatSélectionPhoto.INVALIDE
        }

        if (nomPhoto in photosSélectionnées) {
            return RésultatSélectionPhoto.DOUBLON
        }

        if (!peutAjouterPhotos()) {
            return RésultatSélectionPhoto.LIMITE_ATTEINTE
        }

        photosSélectionnées.add(nomPhoto)

        return RésultatSélectionPhoto.ACCEPTÉE
    }

    /** Ajoute plusieurs photos et retourne le résultat de chaque sélection. */
    override fun sélectionnerPhotos(
        photos: List<String>
    ): List<RésultatSélectionPhoto> {
        return photos.map { photo ->
            sélectionnerPhoto(photo)
        }
    }

    /** Supprime une photo sélectionnée. */
    override fun supprimerPhoto(photo: String) {
        photosSélectionnées.remove(photo)
    }

    /** Retourne les photos sélectionnées. */
    override fun obtenirPhotosSélectionnées(): List<String> {
        return photosSélectionnées.toList()
    }

    /** Valide les champs du formulaire et retourne les erreurs. */
    override fun validerPublication(
        titre: String,
        description: String,
        prix: String
    ): Map<String, String> {
        val erreurs = mutableMapOf<String, String>()

        if (titre.isBlank()) {
            erreurs["titre"] = "publication_erreur_titre"
        }

        if (description.isBlank()) {
            erreurs["description"] = "publication_erreur_description"
        }

        val prixNumérique = prix.trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (
            prixNumérique == null ||
            !prixNumérique.isFinite() ||
            prixNumérique <= 0
        ) {
            erreurs["prix"] = "publication_erreur_prix"
        }

        if (photosSélectionnées.isEmpty()) {
            erreurs["photos"] = "publication_erreur_photos"
        }

        return erreurs
    }

    /** Construit l'article à partir du formulaire valide, puis l'enregistre */
    override suspend fun publierArticle(
        titre: String,
        description: String,
        prix: String,
        catégorie: String,
        taille: String,
        état: String,
        marque: String,
        genre: String
    ) {
        require(
            validerPublication(titre, description, prix).isEmpty()
        )

        val prixNumérique = prix.trim()
            .replace(',', '.')
            .toDouble()

        val article = Article(
            titre = titre.trim(),
            prix = prixNumérique,
            taille = taille,
            catégorie = catégorie,
            état = état,
            marque = marque.trim().ifBlank { marqueParDéfaut },
            genre = genre,
            description = description.trim(),
            vendeur = nomVendeur,
            quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45,
            longueurCm = 60,
            prixLivraison = 5.0,
            photoUri = photosSélectionnées.firstOrNull(),
            photosUri = photosSélectionnées.toList()
        )

        sourceDonnées.publierArticle(article)
    }
}