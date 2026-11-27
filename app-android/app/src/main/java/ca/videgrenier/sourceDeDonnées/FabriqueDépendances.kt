package ca.videgrenier.sourceDeDonnées

import android.content.Context
import ca.videgrenier.R
import ca.videgrenier.présentation.modèle.OptionsPublication
import ca.videgrenier.présentation.catalogue.ContratCatalogue
import ca.videgrenier.présentation.catalogue.PrésentateurCatalogue
import ca.videgrenier.présentation.détails.ContratDétail
import ca.videgrenier.présentation.détails.PrésentateurDétail
import ca.videgrenier.présentation.favoris.ContratFavoris
import ca.videgrenier.présentation.favoris.PrésentateurFavoris
import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleCatalogueStandard
import ca.videgrenier.présentation.modèle.ModèleDétail
import ca.videgrenier.présentation.modèle.ModèleDétailStandard
import ca.videgrenier.présentation.modèle.ModèleFavoris
import ca.videgrenier.présentation.modèle.ModèleFavorisStandard
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.ModèlePublicationStandard
import ca.videgrenier.présentation.modèle.ModèlePanierStandard
import ca.videgrenier.présentation.publication.ContratPublication
import ca.videgrenier.présentation.publication.PrésentateurPublication
import ca.videgrenier.présentation.modèle.ModèleProfil
import ca.videgrenier.présentation.modèle.ModèleProfilStandard
import ca.videgrenier.présentation.profil.ContratProfil
import ca.videgrenier.présentation.profil.PrésentateurProfil
import kotlinx.coroutines.Dispatchers
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.présentation.modèle.ModèlePortefeuille
import ca.videgrenier.présentation.modèle.ModèlePortefeuilleStandard
import ca.videgrenier.présentation.portemonnaie.ContratPorteMonnaie
import ca.videgrenier.présentation.portemonnaie.PrésentateurPorteMonnaie

object FabriqueDépendances {

    private const val UTILISER_SOURCE_LOCALE = true


    lateinit var sourceDonnées: SourceDonnées
        private set

    lateinit var modèleFavoris: ModèleFavoris
        private set

    lateinit var modèleCatalogue: ModèleCatalogue
        private set

    lateinit var modèlePanier: ModèlePanier
        private set

    lateinit var modèleDétail: ModèleDétail
        private set

    lateinit var modèleProfil: ModèleProfil
        private set

    lateinit var modèlePortefeuille: ModèlePortefeuille
        private set

    private lateinit var optionsPublication: OptionsPublication

    private lateinit var marqueParDéfaut: String

    private lateinit var nomVendeur: String

    /**
     * Initialise une seule source partagée avec les textes des ressources.
     */
    public fun initialiser(contexte: Context) {
        if (::sourceDonnées.isInitialized) {
            return
        }

        optionsPublication = OptionsPublication(
            catégories = Catégorie.entries,
            tailles = Taille.entries,
            états = État.entries,
            genres = Genre.entries
        )

        marqueParDéfaut = contexte.getString(
            R.string.publication_marque_par_defaut
        )

        nomVendeur = contexte.getString(
            R.string.publication_vendeur_actuel
        )

        sourceDonnées = if (UTILISER_SOURCE_LOCALE) {
            SourceDonnéesLocale(
                contexte = contexte.applicationContext,
                nomVendeur = nomVendeur
            )
        } else {
            SourceDonnéesBidon(
                nomVendeur = nomVendeur
            )
        }

        modèleFavoris = ModèleFavorisStandard(sourceDonnées)
        modèleCatalogue = ModèleCatalogueStandard(sourceDonnées)
        modèlePanier = ModèlePanierStandard(sourceDonnées)
        modèleDétail = ModèleDétailStandard()
        modèleProfil = ModèleProfilStandard(sourceDonnées)
        modèlePortefeuille = ModèlePortefeuilleStandard(sourceDonnées)
    }

    /**
     * Crée le présentateur Favoris avec le modèle partagé et ses répartiteurs.
     */
    public fun créerPrésentateurFavoris(
        vue: ContratFavoris.Vue
    ): ContratFavoris.Présentateur =
        PrésentateurFavoris(
            vue = vue,
            modèleFavoris = modèleFavoris,
            modèleDétail = modèleDétail,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /**
     * Crée le présentateur Catalogue avec les modèles partagés et ses répartiteurs.
     */
    public fun créerPrésentateurCatalogue(
        vue: ContratCatalogue.Vue
    ): ContratCatalogue.Présentateur =
        PrésentateurCatalogue(
            vue = vue,
            modèleCatalogue = modèleCatalogue,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            modèleDétail = modèleDétail,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /**
     * Crée le présentateur Publication avec son modèle et ses répartiteurs.
     */
    public fun créerPrésentateurPublication(
        vue: ContratPublication.Vue
    ): ContratPublication.Présentateur =
        PrésentateurPublication(
            vue = vue,
            modèlePublication = ModèlePublicationStandard(
                sourceDonnées = sourceDonnées,
                optionsPublication = optionsPublication,
                marqueParDéfaut = marqueParDéfaut,
                nomVendeur = nomVendeur
            ),
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /**
     * Crée le présentateur Détail avec ses modèles et ses répartiteurs.
     */
    public fun créerPrésentateurDétail(
        vue: ContratDétail.Vue,
        messageArticleIntrouvable: String,
        formatAttributs: String,
        formatDimensions: String,
        formatLivraison: String,
        formatVendeur: String,
        texteRetirerFavori: String,
        texteAjouterFavori: String,
        formatPrix: String
    ): ContratDétail.Présentateur =
        PrésentateurDétail(
            vue = vue,
            modèleDétail = modèleDétail,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO,
            messageArticleIntrouvable = messageArticleIntrouvable,
            formatAttributs = formatAttributs,
            formatDimensions = formatDimensions,
            formatLivraison = formatLivraison,
            formatVendeur = formatVendeur,
            texteRetirerFavori = texteRetirerFavori,
            texteAjouterFavori = texteAjouterFavori,
            formatPrix = formatPrix
        )

    /**
     * Crée le présentateur Profil avec le modèle partagé et ses répartiteurs.
     */
    public fun créerPrésentateurProfil(
        vue: ContratProfil.Vue
    ): ContratProfil.Présentateur =
        PrésentateurProfil(
            vue = vue,
            modèleProfil = modèleProfil,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )


    /**
     * Crée le présentateur Porte-monnaie avec le modèle partagé et ses répartiteurs.
     */
    public fun créerPrésentateurPorteMonnaie(
        vue: ContratPorteMonnaie.Vue
    ): ContratPorteMonnaie.Présentateur =
        PrésentateurPorteMonnaie(
            vue = vue,
            modèlePortefeuille = modèlePortefeuille,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )
}