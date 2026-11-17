package ca.videgrenier.présentation.publication

import ca.videgrenier.présentation.modèle.ModèlePublication
import ca.videgrenier.présentation.modèle.RésultatSélectionPhoto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PresentateurPublication(
    private var vue: ContratPublication.Vue?,
    private val modèlePublication: ModèlePublication
) : ContratPublication.Presentateur {

    private val portee =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /**
     * Initialise les options du formulaire.
     */
    override fun demarrer() {
        portee.launch {
            val options = modèlePublication.obtenirOptionsPublication()
            vue?.afficherOptions(options)
        }
    }

    /**
     * Vérifie si de nouvelles photos peuvent être ajoutées.
     */
    override fun demanderAjoutPhotos() {
        if (modèlePublication.peutAjouterPhotos()) {
            vue?.ouvrirSelecteurPhotos()
        } else {
            vue?.afficherLimitePhotos()
        }
    }

    /**
     * Transmet la sélection d'une photo au modèle.
     */
    override fun selectionnerPhoto(nomPhoto: String) {
        when (modèlePublication.selectionnerPhoto(nomPhoto)) {
            RésultatSélectionPhoto.ACCEPTEE ->
                vue?.afficherPhotoSelectionnee(nomPhoto)

            RésultatSélectionPhoto.DOUBLON ->
                vue?.afficherPhotoDoublon()

            RésultatSélectionPhoto.LIMITE_ATTEINTE ->
                vue?.afficherLimitePhotos()

            RésultatSélectionPhoto.INVALIDE ->
                vue?.afficherPhotoInvalide()
        }
    }

    /**
     * Transmet la sélection de plusieurs photos au modèle.
     */
    fun selectionnerPhotos(photos: List<String>) {
        val resultats = modèlePublication.selectionnerPhotos(photos)

        if (RésultatSélectionPhoto.LIMITE_ATTEINTE in resultats) {
            vue?.afficherLimitePhotos()
        } else if (RésultatSélectionPhoto.DOUBLON in resultats) {
            vue?.afficherPhotoDoublon()
        } else if (RésultatSélectionPhoto.INVALIDE in resultats) {
            vue?.afficherPhotoInvalide()
        }
    }

    /**
     * Demande au modèle de supprimer une photo sélectionnée.
     */
    fun supprimerPhoto(photo: String) {
        modèlePublication.supprimerPhoto(photo)
    }

    /**
     * Retourne les photos sélectionnées dans le modèle.
     */
    fun obtenirPhotosSelectionnees(): List<String> {
        return modèlePublication.obtenirPhotosSelectionnees()
    }

    /**
     * Demande au modèle de valider et de publier l'article.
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

        val erreurs = modèlePublication.validerPublication(
            titre,
            description,
            prix
        )

        if (erreurs.isNotEmpty()) {
            erreurs.forEach { (champ, message) ->
                vue?.afficherErreur(champ, message)
            }
            return
        }

        portee.launch {
            modèlePublication.publierArticle(
                titre = titre,
                description = description,
                prix = prix,
                categorie = categorie,
                taille = taille,
                etat = etat,
                marque = marque,
                genre = genre
            )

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