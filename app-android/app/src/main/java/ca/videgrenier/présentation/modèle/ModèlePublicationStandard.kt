package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.BrouillonPublication
import ca.videgrenier.sourceDeDonnées.SourceArticles
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import java.math.BigDecimal

class ModèlePublicationStandard(
    private val sourceArticles: SourceArticles,
    private val optionsPublication: OptionsPublication,
    private val nomVendeur: String,
    private val obtenirHeureActuelle: () -> Long = System::currentTimeMillis
) : ModèlePublication {

    private val photosSélectionnées = mutableListOf<String>()
    private val nombreMaximumPhotos = 5
    private val duréeExpirationBrouillon = 5 * 60 * 1000L
    private var brouillonPublication: BrouillonPublication? = null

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

    /** Sauvegarde les informations du formulaire en cours. */
    override fun sauvegarderBrouillon(
        titre: String,
        description: String,
        prix: String,
        marque: String,
        catégorie: Catégorie?,
        taille: Taille?,
        état: État?,
        genre: Genre?
    ) {
        brouillonPublication = BrouillonPublication(
            titre = titre,
            description = description,
            prix = prix,
            marque = marque,
            catégorie = catégorie,
            taille = taille,
            état = état,
            genre = genre,
            photos = photosSélectionnées.toList(),
            dernièreModification = obtenirHeureActuelle()
        )
    }

    /** Retourne le brouillon s'il n'a pas expiré. */
    override fun obtenirBrouillon(): BrouillonPublication? {
        val brouillon = brouillonPublication ?: return null

        val duréeÉcoulée =
            obtenirHeureActuelle() - brouillon.dernièreModification

        if (duréeÉcoulée >= duréeExpirationBrouillon) {
            viderBrouillon()
            return null
        }

        photosSélectionnées.clear()
        photosSélectionnées.addAll(brouillon.photos)

        return brouillon
    }

    /** Supprime le brouillon et les photos sélectionnées. */
    override fun viderBrouillon() {
        brouillonPublication = null
        photosSélectionnées.clear()
    }

    /** Valide les champs du formulaire et retourne les erreurs. */
    override fun validerPublication(
        titre: String,
        description: String,
        prix: String,
        marque: String
    ): Map<String, String> {
        val erreurs = mutableMapOf<String, String>()

        if (titre.isBlank()) {
            erreurs["titre"] = "publication_erreur_titre"
        }

        if (description.isBlank()) {
            erreurs["description"] = "publication_erreur_description"
        }

        val prixEnCents = convertirEnCents(prix)

        if (prixEnCents == null || prixEnCents <= 0) {
            erreurs["prix"] = "publication_erreur_prix"
        }

        if (photosSélectionnées.isEmpty()) {
            erreurs["photos"] = "publication_erreur_photos"
        }

        if (marque.isBlank()) {
            erreurs["marque"] = "publication_erreur_marque"
        }

        return erreurs
    }

    /** Vérifie qu'une valeur a été choisie dans chaque liste et retourne les erreurs. */
    override fun validerSélections(
        catégorie: Catégorie?,
        taille: Taille?,
        état: État?,
        genre: Genre?
    ): Map<String, String> {
        val erreurs = mutableMapOf<String, String>()

        if (catégorie == null) {
            erreurs["catégorie"] = "publication_erreur_selection"
        }

        if (taille == null) {
            erreurs["taille"] = "publication_erreur_selection"
        }

        if (état == null) {
            erreurs["état"] = "publication_erreur_selection"
        }

        if (genre == null) {
            erreurs["genre"] = "publication_erreur_selection"
        }

        return erreurs
    }

    /** Construit l'article à partir du formulaire valide, puis l'enregistre. */
    override suspend fun publierArticle(
        titre: String,
        description: String,
        prix: String,
        catégorie: Catégorie,
        taille: Taille,
        état: État,
        marque: String,
        genre: Genre
    ) {
        require(
            validerPublication(titre, description, prix, marque).isEmpty()
        )

        val prixEnCents = requireNotNull(convertirEnCents(prix))

        val article = Article(
            titre = titre.trim(),
            prix = prixEnCents,
            taille = taille,
            catégorie = catégorie,
            état = état,
            marque = marque.trim(),
            genre = genre,
            description = description.trim(),
            vendeur = nomVendeur,
            quartier = "Rosemont · La Petite-Patrie",
            largeurCm = 45,
            longueurCm = 60,
            prixLivraison = 500,
            photoUri = photosSélectionnées.firstOrNull(),
            photosUri = photosSélectionnées.toList()
        )

        sourceArticles.publierArticle(article)

        viderBrouillon()
    }

    /**
     * Convertit le prix saisi en cents : « 12 » donne 1200, « 12,5 » et « 12.50 » donnent 1250.
     * Retourne null si le texte n'est pas un prix valide (lettres, plus de 2 décimales…).
     */
    private fun convertirEnCents(prix: String): Long? =
        try {
            val montant = BigDecimal(prix.trim().replace(',', '.'))
            if (montant.scale() > 2) null else montant.movePointRight(2).longValueExact()
        } catch (exception: NumberFormatException) {
            null
        } catch (exception: ArithmeticException) {
            null
        }
}