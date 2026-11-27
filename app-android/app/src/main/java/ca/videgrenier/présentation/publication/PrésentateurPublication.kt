package ca.videgrenier.présentation.publication

import ca.videgrenier.présentation.modèle.ModèlePublication
import ca.videgrenier.présentation.modèle.OptionsPublication
import ca.videgrenier.présentation.modèle.RésultatSélectionPhoto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PrésentateurPublication(
    private var vue: ContratPublication.Vue?,
    private val modèlePublication: ModèlePublication,
    private val répartiteurPrincipal: CoroutineDispatcher,
    private val répartiteurArrièrePlan: CoroutineDispatcher
) : ContratPublication.Présentateur {

    private val portée =
        CoroutineScope(SupervisorJob() + répartiteurPrincipal)

    private var publicationEnCours = false
    private var publicationTerminée = false
    private var optionsAffichées: OptionsPublication? = null

    /**
     * Initialise les options du formulaire et restaure le brouillon.
     */
    override fun demarrer() {
        portée.launch {
            val options = withContext(répartiteurArrièrePlan) {
                modèlePublication.obtenirOptionsPublication()
            }

            optionsAffichées = options
            vue?.afficherOptions(options)

            val brouillon = modèlePublication.obtenirBrouillon()

            if (brouillon != null) {
                vue?.afficherBrouillon(brouillon)
            }
        }
    }

    /**
     * Demande l'ouverture du sélecteur de photos.
     */
    override fun demanderAjoutPhotos() {
        if (publicationEnCours) return

        if (modèlePublication.peutAjouterPhotos()) {
            vue?.ouvrirSélecteurPhotos()
        } else {
            vue?.afficherLimitePhotos()
        }
    }

    /**
     * Traite la sélection d'une photo.
     */
    override fun sélectionnerPhoto(nomPhoto: String) {
        if (publicationEnCours) return

        when (modèlePublication.sélectionnerPhoto(nomPhoto)) {
            RésultatSélectionPhoto.ACCEPTÉE ->
                vue?.afficherPhotoSélectionnée(nomPhoto)

            RésultatSélectionPhoto.DOUBLON ->
                vue?.afficherPhotoDoublon()

            RésultatSélectionPhoto.LIMITE_ATTEINTE ->
                vue?.afficherLimitePhotos()

            RésultatSélectionPhoto.INVALIDE ->
                vue?.afficherPhotoInvalide()
        }
    }

    /**
     * Traite la sélection de plusieurs photos.
     */
    override fun sélectionnerPhotos(photos: List<String>) {
        if (publicationEnCours) return

        val résultats = modèlePublication.sélectionnerPhotos(photos)

        if (RésultatSélectionPhoto.LIMITE_ATTEINTE in résultats) {
            vue?.afficherLimitePhotos()
        } else if (RésultatSélectionPhoto.DOUBLON in résultats) {
            vue?.afficherPhotoDoublon()
        } else if (RésultatSélectionPhoto.INVALIDE in résultats) {
            vue?.afficherPhotoInvalide()
        }
    }

    /**
     * Supprime une photo sélectionnée.
     */
    override fun supprimerPhoto(photo: String) {
        if (publicationEnCours) return

        modèlePublication.supprimerPhoto(photo)
    }

    /**
     * Retourne les photos sélectionnées.
     */
    override fun obtenirPhotosSélectionnées(): List<String> {
        return modèlePublication.obtenirPhotosSélectionnées()
    }

    /**
     * Sauvegarde les informations du formulaire avant de quitter l'écran.
     */
    override fun sauvegarderBrouillon(
        titre: String,
        description: String,
        prix: String,
        positionCatégorie: Int,
        positionTaille: Int,
        positionÉtat: Int,
        marque: String,
        positionGenre: Int
    ) {
        if (publicationTerminée || vue == null) return

        val options = optionsAffichées ?: return

        val catégorie =
            options.catégories.getOrNull(positionCatégorie)

        val taille =
            options.tailles.getOrNull(positionTaille)

        val état =
            options.états.getOrNull(positionÉtat)

        val genre =
            options.genres.getOrNull(positionGenre)

        modèlePublication.sauvegarderBrouillon(
            titre = titre,
            description = description,
            prix = prix,
            marque = marque,
            catégorie = catégorie,
            taille = taille,
            état = état,
            genre = genre
        )
    }

    /**
     * Valide le formulaire et publie l'article.
     */
    override fun publier(
        titre: String,
        description: String,
        prix: String,
        positionCatégorie: Int,
        positionTaille: Int,
        positionÉtat: Int,
        marque: String,
        positionGenre: Int
    ) {
        if (publicationEnCours || publicationTerminée || vue == null) return

        vue?.effacerErreurs()

        val catégorie =
            optionsAffichées?.catégories?.getOrNull(positionCatégorie)

        val taille =
            optionsAffichées?.tailles?.getOrNull(positionTaille)

        val état =
            optionsAffichées?.états?.getOrNull(positionÉtat)

        val genre =
            optionsAffichées?.genres?.getOrNull(positionGenre)

        val erreurs = modèlePublication.validerPublication(
            titre,
            description,
            prix,
            marque
        ) + modèlePublication.validerSélections(
            catégorie,
            taille,
            état,
            genre
        )

        if (
            erreurs.isNotEmpty() ||
            catégorie == null ||
            taille == null ||
            état == null ||
            genre == null
        ) {
            erreurs.forEach { (champ, message) ->
                vue?.afficherErreur(champ, message)
            }

            return
        }

        publicationEnCours = true

        portée.launch {
            try {
                withContext(répartiteurArrièrePlan) {
                    modèlePublication.publierArticle(
                        titre = titre,
                        description = description,
                        prix = prix,
                        catégorie = catégorie,
                        taille = taille,
                        état = état,
                        marque = marque,
                        genre = genre
                    )
                }

                publicationTerminée = true

                vue?.retournerAuCatalogue()
            } finally {
                publicationEnCours = false
            }
        }
    }

    /**
     * Détache la vue et annule les coroutines.
     */
    override fun détacherVue() {
        portée.cancel()
        vue = null
    }
}