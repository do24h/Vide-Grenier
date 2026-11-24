package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.OrdrePrix

/**
 * Contrat de l'écran Catalogue : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratCatalogue {

    interface Vue {

        /**
         * Affiche la grille d'articles et indique lesquels sont des favoris.
         */
        fun afficherArticles(articles: List<ArticleCatalogue>)

        /**
         * Ouvre l'écran de détail de l'article choisi.
         */
        fun ouvrirDétailArticle()

        /**
         * Indique si un classement ou un tri des prix est actif.
         */
        fun afficherClassementActif(actif: Boolean)

        /**
         * Ouvre l'écran Profil.
         */
        fun ouvrirProfil()
    }

    interface Présentateur {

        /**
         * Réagit à l'affichage de l'écran en chargeant les articles.
         */
        fun traiterDémarrage()

        /**
         * Réagit au choix d'un critère de classement, en gardant l'ordre des prix choisi.
         */
        fun traiterClassement(critère: CritèreClassement)

        /**
         * Réagit au choix d'un ordre de prix, en gardant le critère de classement choisi.
         */
        fun traiterTri(ordre: OrdrePrix)

        /**
         * Réagit à la demande de revenir à l'ordre de départ, sans classement ni tri.
         */
        fun traiterRéinitialisation()

        /**
         * Réagit au choix de l'article affiché à cette position.
         */
        fun traiterSélectionArticle(position: Int)

        /**
         * Réagit au toucher de l'icône du profil.
         */
        fun traiterSélectionProfil()

        /**
         * Réagit au toucher du cœur de l'article affiché à cette position.
         */
        fun traiterFavori(position: Int)

        /**
         * Réagit au toucher du bouton Panier de l'article affiché à cette position.
         */
        fun traiterAjoutPanier(position: Int)

        /**
         * Libère la référence à la vue quand l'écran est détruit.
         */
        fun détacherVue()
    }
}