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

object FabriqueDépendances {

    lateinit var sourceDonnees: SourceDonnées
        private set

    lateinit var modèleFavoris: ModèleFavoris
        private set

    lateinit var modèleCatalogue: ModèleCatalogue
        private set

    /** Initialise une seule source partagée avec les textes des ressources. */
    fun initialiser(contexte: Context) {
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

        sourceDonnees = SourceDonnéesBidon(
            optionsPublication = optionsPublication,
            marqueParDefaut = contexte.getString(
                R.string.publication_marque_par_defaut
            ),
            nomVendeur = contexte.getString(
                R.string.publication_vendeur_actuel
            )
        )
        modèleFavoris = ModèleFavorisStandard(sourceDonnees)
        modèleCatalogue = ModèleCatalogueStandard(sourceDonnees)
    }
    /** Crée le Présentateur Favoris avec le modèle partagé et ses répartiteurs. */
    fun créerPrésentateurFavoris(
        vue: ContratFavoris.Vue
    ): ContratFavoris.Presentateur =
        PrésentateurFavoris(
            vue = vue,
            modèleFavoris = modèleFavoris,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO
        )

    /** Crée le Présentateur Catalogue avec les modèles partagés et ses répartiteurs. */
    fun créerPrésentateurCatalogue(
        vue: ContratCatalogue.Vue,
        messageTriPrix: String,
        messageOrdreInitial: String,
        messageAjoutPanier: String
    ): ContratCatalogue.Presentateur =
        PrésentateurCatalogue(
            vue = vue,
            modèleCatalogue = modèleCatalogue,
            modèleFavoris = modèleFavoris,
            répartiteurPrincipal = Dispatchers.Main.immediate,
            répartiteurArrièrePlan = Dispatchers.IO,
            messageTriPrix = messageTriPrix,
            messageOrdreInitial = messageOrdreInitial,
            messageAjoutPanier = messageAjoutPanier
        )
}
