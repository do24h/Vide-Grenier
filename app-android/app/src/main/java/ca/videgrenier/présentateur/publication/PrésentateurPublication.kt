package ca.videgrenier.présentateur.publication

import ca.videgrenier.sourceDeDonnées.SourceDonnées
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import ca.videgrenier.modèle.Publication

class PresentateurPublication(
    private var vue: ContratPublication.Vue?,
    private val sourceDonnees: SourceDonnées
) : ContratPublication.Presentateur {

    private val portee =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val photosSelectionnees = mutableListOf<String>()
    private val nombreMaximumPhotos = 5

    /**
     * Initialise les options du formulaire.
     */
    override fun demarrer() {
        portee.launch {
            val options = sourceDonnees.obtenirOptionsPublication()
            vue?.afficherOptions(options)
        }
    }

    /**
     * Vérifie si de nouvelles photos peuvent être ajoutées.
     */
    override fun demanderAjoutPhotos() {
        if (photosSelectionnees.size >= nombreMaximumPhotos) {
            vue?.afficherLimitePhotos()
        } else {
            vue?.ouvrirSelecteurPhotos()
        }
    }

    /**
     * Conserve une photo sélectionnée.
     */
    override fun selectionnerPhoto(nomPhoto: String) {
        if (
            nomPhoto !in photosSelectionnees &&
            photosSelectionnees.size < nombreMaximumPhotos
        ) {
            photosSelectionnees.add(nomPhoto)
            vue?.afficherPhotoSelectionnee(nomPhoto)
        }
    }

    /**
     * Enregistre plusieurs photos sélectionnées.
     */
    fun selectionnerPhotos(photos: List<String>) {
        val nombreAvant = photosSelectionnees.size

        photos.forEach { photo ->
            if (
                photo !in photosSelectionnees &&
                photosSelectionnees.size < nombreMaximumPhotos
            ) {
                photosSelectionnees.add(photo)
            }
        }

        if (photosSelectionnees.size - nombreAvant < photos.size) {
            vue?.afficherLimitePhotos()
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
                "publication_erreur_titre"
            )
            formulaireValide = false
        }

        if (description.isBlank()) {
            vue?.afficherErreur(
                "description",
                "publication_erreur_description"
            )
            formulaireValide = false
        }

        val prixNumerique =
            prix.replace(',', '.').toDoubleOrNull()

        if (
            prix.isBlank() ||
            prixNumerique == null ||
            !prixNumerique.isFinite() ||
            prixNumerique <= 0
        ) {
            vue?.afficherErreur(
                "prix",
                "publication_erreur_prix"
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

        portee.launch {
            sourceDonnees.publierArticle(publication)
            vue?.retournerAuCatalogue()
        }
    }

    /**
     * Libère la référence à la vue.
     */
    override fun detacherVue() {
        portee.cancel()
        vue = null
    }
}
