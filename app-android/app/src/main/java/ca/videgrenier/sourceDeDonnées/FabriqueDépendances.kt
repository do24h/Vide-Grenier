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
import ca.videgrenier.présentation.modèle.ModèlePublication
import ca.videgrenier.présentation.modèle.ModèlePublicationStandard
import ca.videgrenier.présentation.modèle.ModèlePanierStandard
import ca.videgrenier.présentation.modèle.ModèleAnnonces
import ca.videgrenier.présentation.modèle.ModèleAnnoncesStandard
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
import ca.videgrenier.présentation.panier.ContratPanier
import ca.videgrenier.présentation.panier.PrésentateurPanier
import ca.videgrenier.présentation.commandes.ContratCommandes
import ca.videgrenier.présentation.commandes.PrésentateurCommandes
import ca.videgrenier.présentation.modèle.ModèleCommandes
import ca.videgrenier.présentation.modèle.ModèleCommandesStandard
import ca.videgrenier.présentation.modèle.ModèleRecherche
import ca.videgrenier.présentation.modèle.ModèleRechercheStandard
import ca.videgrenier.présentation.recherche.ContratRecherche
import ca.videgrenier.présentation.recherche.PrésentateurRecherche
import ca.videgrenier.présentation.annonces.ContratAnnonces
import ca.videgrenier.présentation.annonces.PrésentateurAnnonces
import ca.videgrenier.présentation.modevacances.ContratModeVacances
import ca.videgrenier.présentation.modevacances.PrésentateurModeVacances
import ca.videgrenier.présentation.modèle.ModèleModeVacancesStandard
import ca.videgrenier.présentation.carte.ContratCarte
import ca.videgrenier.présentation.carte.PrésentateurCarte

object FabriqueDépendances {

    private const val UTILISER_SOURCE_LOCALE = true

    lateinit var sourceDonnées: SourceDonnées
        private set

    lateinit var modèleFavoris: ModèleFavoris
        private set

    lateinit var modèleCatalogue: ModèleCatalogue
        private set

    lateinit var modèleRecherche: ModèleRecherche
        private set

    lateinit var modèlePanier: ModèlePanier
        private set

    lateinit var modèleDétail: ModèleDétail
        private set

    lateinit var modèleCommandes: ModèleCommandes
        private set

    lateinit var modèleProfil: ModèleProfil
        private set

    lateinit var modèlePortefeuille: ModèlePortefeuille
        private set

    lateinit var modèlePublication: ModèlePublication
        private set

    lateinit var modèleAnnonces: ModèleAnnonces
        private set

    private lateinit var optionsPublication: OptionsPublication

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
        modèleCatalogue = ModèleCatalogueStandard(
            sourceArticles = sourceDonnées,
            sourceFavoris = sourceDonnées,
            sourcePanier = sourceDonnées,
            sourceUtilisateurs = sourceDonnées
        )
        modèleRecherche = ModèleRechercheStandard(modèleCatalogue)
        modèlePanier = ModèlePanierStandard(sourceDonnées)
        modèleDétail = ModèleDétailStandard()
        modèleProfil = ModèleProfilStandard(
            sourceUtilisateurs = sourceDonnées,
            sourcePortefeuille = sourceDonnées
        )
        modèleCommandes = ModèleCommandesStandard(SourceDonnéesBidon(nomVendeur))
        modèleAnnonces = ModèleAnnoncesStandard(sourceDonnées)
        modèlePortefeuille = ModèlePortefeuilleStandard(sourceDonnées)
        modèlePublication = ModèlePublicationStandard(
            sourceArticles = sourceDonnées,
            optionsPublication = optionsPublication,
            nomVendeur = nomVendeur
        )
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
     * Crée le présentateur Recherche avec les modèles partagés et ses répartiteurs.
     */
    public fun créerPrésentateurRecherche(
        vue: ContratRecherche.Vue
    ): ContratRecherche.Présentateur =
        PrésentateurRecherche(
            vue = vue,
            modèleRecherche = modèleRecherche,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            modèleDétail = modèleDétail,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /**
     * Crée le présentateur Publication avec le modèle partagé et ses répartiteurs.
     */
    public fun créerPrésentateurPublication(
        vue: ContratPublication.Vue
    ): ContratPublication.Présentateur =
        PrésentateurPublication(
            vue = vue,
            modèlePublication = modèlePublication,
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


    /** Crée le présentateur des commandes de démonstration en attendant le raccordement au paiement. */
    public fun créerPrésentateurCommandes(vue: ContratCommandes.Vue): ContratCommandes.Présentateur =
        PrésentateurCommandes(
            vue = vue,
            modèle = modèleCommandes,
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
    /** Crée le présentateur Panier avec les modèles partagés et ses répartiteurs. */
    fun créerPrésentateurPanier(vue: ContratPanier.Vue): ContratPanier.Présentateur =
        PrésentateurPanier(
            vue = vue,
            modèlePanier = modèlePanier,
            modèleDétail = modèleDétail,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /**
     * Crée le présentateur Mes annonces avec les modèles partagés et ses répartiteurs.
     */
    public fun créerPrésentateurAnnonces(
        vue: ContratAnnonces.Vue
    ): ContratAnnonces.Présentateur =
        PrésentateurAnnonces(
            vue = vue,
            modèleAnnonces = modèleAnnonces,
            modèleDétail = modèleDétail,
            modèleProfil = modèleProfil,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /** Crée le présentateur Mode vacances avec la source partagée et les répartiteurs adaptés. */
    public fun créerPrésentateurModeVacances(vue: ContratModeVacances.Vue): ContratModeVacances.Présentateur =
        PrésentateurModeVacances(
            vue = vue,
            modèle = ModèleModeVacancesStandard(sourceDonnées),
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )


    /** Crée le présentateur de la carte bancaire simulée. */
    public fun créerPrésentateurCarte(vue: ContratCarte.Vue): ContratCarte.Présentateur =
        PrésentateurCarte(vue = vue)
}