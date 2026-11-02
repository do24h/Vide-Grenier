package ca.videgrenier.présentateur.publication

import ca.videgrenier.modèle.DepotArticles
import ca.videgrenier.modèle.Publication

class PresentateurPublication(
    private var vue: ContratPublication.Vue?
) : ContratPublication.Presentateur {

    private val photosSelectionnees = mutableListOf<String>()

    /**
     * Initialise les options du formulaire.
     */
    override fun demarrer() {
        vue?.afficherOptions(DepotArticles.obtenirOptionsPublication())
    }

    /**
     * Conserve une photo sélectionnée.
     */
    override fun selectionnerPhoto(nomPhoto: String) {
        if (
            nomPhoto !in photosSelectionnees &&
            photosSelectionnees.size < 5
        ) {
            photosSelectionnees.add(nomPhoto)
        }

        vue?.afficherPhotoSelectionnee(nomPhoto)
    }

    /**
     * Enregistre plusieurs photos sélectionnées.
     */
    fun selectionnerPhotos(photos: List<String>) {
        photos.forEach { photo ->
            if (
                photo !in photosSelectionnees &&
                photosSelectionnees.size < 5
            ) {
                photosSelectionnees.add(photo)
            }
        }
    }

    /**
     * Supprime une photo sélectionnée.
     */
    fun supprimerPhoto(photo: String) {
        photosSelectionnees.remove(photo)
    }

    /**
     * Retourne les photos sélectionnées.
     */
    fun obtenirPhotosSelectionnees(): List<String> =
        photosSelectionnees.toList()

    /**
     * Valide les informations et publie l'article.
     */
    override fun publier(
        titre: String,
        description: String,
        prix: String,
        categorie: String,
        taille: String,
        etat: String,
        marque: String,
        genre: String
    ) {
        vue?.effacerErreurs()

        var formulaireValide = true

        if (titre.isBlank()) {
            vue?.afficherErreur(
                "titre",
                "Le titre est obligatoire."
            )
            formulaireValide = false
        }

        if (description.isBlank()) {
            vue?.afficherErreur(
                "description",
                "La description est obligatoire."
            )
            formulaireValide = false
        }

        val prixNumerique =
            prix.replace(',', '.').toDoubleOrNull()

        if (
            prix.isBlank() ||
            prixNumerique == null ||
            !prixNumerique.isFinite() ||
            prixNumerique < 0
        ) {
            vue?.afficherErreur(
                "prix",
                "Entrez un prix valide et positif."
            )
            formulaireValide = false
        }

        if (!formulaireValide) {
            return
        }

        val publication = Publication(
            titre = titre.trim(),
            description = description.trim(),
            prix = prixNumerique!!,
            categorie = categorie,
            taille = taille,
            etat = etat,
            marque = marque.trim(),
            genre = genre,
            photoUri = photosSelectionnees.firstOrNull(),
            photosUri = photosSelectionnees.toList()
        )

        DepotArticles.publierArticle(publication)
        vue?.retournerAuCatalogue()
    }

    /**
     * Libère la référence à la vue.
     */
    override fun detacherVue() {
        vue = null
    }
}
