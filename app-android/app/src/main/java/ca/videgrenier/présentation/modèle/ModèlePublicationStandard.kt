package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Publication
import ca.videgrenier.sourceDeDonnées.SourceDonnées

class ModèlePublicationStandard(
    private val sourceDonnées: SourceDonnées
) : ModèlePublication {

    private val photosSelectionnees = mutableListOf<String>()
    private val nombreMaximumPhotos = 5

    /** Retourne les options disponibles pour la publication. */
    override suspend fun obtenirOptionsPublication(): OptionsPublication {
        return sourceDonnées.obtenirOptionsPublication()
    }

    /** Indique si de nouvelles photos peuvent être ajoutées. */
    override fun peutAjouterPhotos(): Boolean {
        return photosSelectionnees.size < nombreMaximumPhotos
    }

    /** Ajoute une photo et retourne le résultat de la sélection. */
    override fun selectionnerPhoto(nomPhoto: String): RésultatSélectionPhoto {
        if (nomPhoto.isBlank()) {
            return RésultatSélectionPhoto.INVALIDE
        }

        if (nomPhoto in photosSelectionnees) {
            return RésultatSélectionPhoto.DOUBLON
        }

        if (!peutAjouterPhotos()) {
            return RésultatSélectionPhoto.LIMITE_ATTEINTE
        }

        photosSelectionnees.add(nomPhoto)

        return RésultatSélectionPhoto.ACCEPTEE
    }

    /** Ajoute plusieurs photos et retourne le résultat de chaque sélection. */
    override fun selectionnerPhotos(
        photos: List<String>
    ): List<RésultatSélectionPhoto> {
        return photos.map { photo ->
            selectionnerPhoto(photo)
        }
    }

    /** Supprime une photo sélectionnée. */
    override fun supprimerPhoto(photo: String) {
        photosSelectionnees.remove(photo)
    }

    /** Retourne les photos sélectionnées. */
    override fun obtenirPhotosSelectionnees(): List<String> {
        return photosSelectionnees.toList()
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

        val prixNumerique = prix.trim()
            .replace(',', '.')
            .toDoubleOrNull()

        if (
            prixNumerique == null ||
            !prixNumerique.isFinite() ||
            prixNumerique <= 0
        ) {
            erreurs["prix"] = "publication_erreur_prix"
        }

        if (photosSelectionnees.isEmpty()) {
            erreurs["photos"] = "publication_erreur_photos"
        }

        return erreurs
    }

    /** Crée et enregistre une publication valide. */
    override suspend fun publierArticle(
        titre: String,
        description: String,
        prix: String,
        categorie: String,
        taille: String,
        etat: String,
        marque: String,
        genre: String
    ) {
        require(
            validerPublication(titre, description, prix).isEmpty()
        )

        val prixNumerique = prix.trim()
            .replace(',', '.')
            .toDouble()

        val publication = Publication(
            titre = titre.trim(),
            description = description.trim(),
            prix = prixNumerique,
            categorie = categorie,
            taille = taille,
            etat = etat,
            marque = marque.trim(),
            genre = genre,
            photoUri = photosSelectionnees.firstOrNull(),
            photosUri = photosSelectionnees.toList()
        )

        sourceDonnées.publierArticle(publication)
    }
}