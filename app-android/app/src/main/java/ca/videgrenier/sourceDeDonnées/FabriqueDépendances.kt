package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.présentation.modèle.ModèleFavorisStandard
import ca.videgrenier.présentation.modèle.ModèleFavoris
import android.content.Context
import ca.videgrenier.R
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.présentation.favoris.ContratFavoris
import ca.videgrenier.présentation.favoris.PrésentateurFavoris
import kotlinx.coroutines.Dispatchers
import ca.videgrenier.présentation.catalogue.ContratCatalogue
import ca.videgrenier.présentation.catalogue.PrésentateurCatalogue
import ca.videgrenier.présentation.modèle.ModèleCatalogue
import ca.videgrenier.présentation.modèle.ModèleCatalogueStandard
import ca.videgrenier.présentation.modèle.ModèlePublicationStandard
import ca.videgrenier.présentation.publication.ContratPublication
import ca.videgrenier.présentation.publication.PresentateurPublication
import ca.videgrenier.présentation.modèle.ModèlePanier
import ca.videgrenier.présentation.modèle.ModelePanierStandard
import ca.videgrenier.présentation.modèle.ModèleProfil
import ca.videgrenier.présentation.modèle.ModèleProfilStandard
import ca.videgrenier.présentation.profil.ContratProfil
import ca.videgrenier.présentation.profil.PrésentateurProfil

object FabriqueDépendances {

    private const val UTILISER_SOURCE_LOCALE = true


    private const val identifiantUtilisateurConnecté = 1L

    lateinit var sourceDonnees: SourceDonnées
        private set

    lateinit var modèleFavoris: ModèleFavoris
        private set

    lateinit var modèleCatalogue: ModèleCatalogue
        private set

    lateinit var modèlePanier: ModèlePanier
        private set


    lateinit var modèleProfil: ModèleProfil
        private set

    /** Initialise une seule source partagée avec les textes des ressources. */
    public fun initialiser(contexte: Context) {
        if (::sourceDonnees.isInitialized) {
            return
        }

        val ressources = contexte.resources

        val optionsPublication = OptionsPublication(
            categories = ressources.getStringArray(
                R.array.publication_categories
            ).toList(),
            tailles = ressources.getStringArray(
                R.array.publication_tailles
            ).toList(),
            etats = ressources.getStringArray(
                R.array.publication_etats
            ).toList(),
            genres = ressources.getStringArray(
                R.array.publication_genres
            ).toList()
        )

        val marqueParDefaut = contexte.getString(
            R.string.publication_marque_par_defaut
        )

        val nomVendeur = contexte.getString(
            R.string.publication_vendeur_actuel
        )

        sourceDonnees = if (UTILISER_SOURCE_LOCALE) {
            SourceDonnéesLocale(
                contexte = contexte.applicationContext,
                optionsPublication = optionsPublication,
                marqueParDefaut = marqueParDefaut,
                nomVendeur = nomVendeur
            )
        } else {
            SourceDonnéesBidon(
                optionsPublication = optionsPublication,
                marqueParDefaut = marqueParDefaut,
                nomVendeur = nomVendeur
            )
        }

        modèleFavoris = ModèleFavorisStandard(sourceDonnees)
        modèleCatalogue = ModèleCatalogueStandard(sourceDonnees)
        modèlePanier = ModelePanierStandard(sourceDonnees)
        modèleProfil = ModèleProfilStandard(sourceDonnees, identifiantUtilisateurConnecté)
    }

    /** Crée le Présentateur Favoris avec le modèle partagé et ses répartiteurs. */
    public fun créerPrésentateurFavoris(
        vue: ContratFavoris.Vue
    ): ContratFavoris.Presentateur =
        PrésentateurFavoris(
            vue = vue,
            modèleFavoris = modèleFavoris,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /** Crée le Présentateur Catalogue avec les modèles partagés et ses répartiteurs. */
    /** Crée le Présentateur Catalogue avec les modèles partagés et ses répartiteurs. */
    public fun créerPrésentateurCatalogue(
        vue: ContratCatalogue.Vue
    ): ContratCatalogue.Presentateur =
        PrésentateurCatalogue(
            vue = vue,
            modèleCatalogue = modèleCatalogue,
            modèleFavoris = modèleFavoris,
            modèlePanier = modèlePanier,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /** Crée le Présentateur Publication avec son modèle et ses répartiteurs. */
    fun créerPrésentateurPublication(
        vue: ContratPublication.Vue
    ): ContratPublication.Presentateur =
        PresentateurPublication(
            vue = vue,
            modèlePublication = ModèlePublicationStandard(sourceDonnees),
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )


    /** Crée le Présentateur Profil avec le modèle partagé et ses répartiteurs. */
    public fun créerPrésentateurProfil(
        vue: ContratProfil.Vue
    ): ContratProfil.Presentateur =
        PrésentateurProfil(
            vue = vue,
            modèleProfil = modèleProfil,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )
}
