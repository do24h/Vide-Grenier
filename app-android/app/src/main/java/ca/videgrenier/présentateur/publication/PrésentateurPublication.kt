package ca.videgrenier.présentateur.publication

import ca.videgrenier.modèle.DepotArticles
import ca.videgrenier.modèle.Publication

class PresentateurPublication(
    private var vue: ContratPublication.Vue?
) : ContratPublication.Presentateur {

    /**
     * Initialise les options du formulaire.
     */
    override fun demarrer() {
        vue?.afficherOptions(DepotArticles.obtenirOptionsPublication())
    }

    /**
     * Simule la sélection d'une photo.
     */
    override fun selectionnerPhoto(nomPhoto: String) {
        vue?.afficherPhotoSelectionnee(nomPhoto)
    }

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
            vue?.afficherErreur("titre", "Le titre est obligatoire.")
            formulaireValide = false
        }

        if (description.isBlank()) {
            vue?.afficherErreur("description", "La description est obligatoire.")
            formulaireValide = false
        }

        val prixNumerique = prix.replace(',', '.').toDoubleOrNull()

        if (prix.isBlank() || prixNumerique == null || !prixNumerique.isFinite() || prixNumerique < 0) {
            vue?.afficherErreur("prix", "Entrez un prix valide et positif.")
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
            genre = genre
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
