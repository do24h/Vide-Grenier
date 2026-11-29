package ca.videgrenier.présentation.recherche

import ca.videgrenier.présentation.VueErreur
import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.FiltreCatalogue

interface ContratRecherche {

    interface Vue : VueErreur{

        /** Affiche les articles correspondant à la recherche. */
        fun afficherArticles(articles: List<ArticleCatalogue>)

        /** Affiche le nombre d'articles correspondant à la recherche. */
        fun afficherNombreRésultats(nombreArticles: Int)

        /** Indique le filtre actuellement sélectionné. */
        fun afficherFiltreActif(filtre: FiltreCatalogue?)

        /** Affiche ou masque le message indiquant qu'aucun article ne correspond. */
        fun afficherAucunArticle(visible: Boolean)

        /** Ouvre la fiche détaillée de l'article sélectionné. */
        fun ouvrirDétailArticle()

        /** Retourne à l'écran du catalogue. */
        fun revenirAuCatalogue()
    }

    interface Présentateur {

        /** Charge les articles au démarrage de l'écran. */
        fun traiterDémarrage()

        /** Réagit à la modification du mot-clé recherché. */
        fun traiterModificationMotClé(motClé: String)

        /** Réagit à la sélection d'un filtre de recherche. */
        fun traiterSélectionFiltre(filtre: FiltreCatalogue?)

        /** Réagit à la sélection d'un article. */
        fun traiterSélectionArticle(position: Int)

        /** Réagit à l'ajout ou au retrait d'un article des favoris. */
        fun traiterFavori(position: Int)

        /** Réagit à l'ajout d'un article au panier. */
        fun traiterAjoutPanier(position: Int)

        /** Réagit au toucher de la flèche de retour. */
        fun traiterRetour()

        /** Libère la référence à la vue et annule les tâches en cours. */
        fun détacherVue()
    }
}