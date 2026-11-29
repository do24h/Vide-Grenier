package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.FiltreCatalogue
import ca.videgrenier.présentation.modèle.OrdrePrix
import ca.videgrenier.présentation.modèle.ValeurFiltre
import ca.videgrenier.présentation.VueErreur

/**
 * Contrat de l'écran Catalogue : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratCatalogue {

    interface Vue : VueErreur {

        /**
         * Affiche la grille d'articles et indique lesquels sont des favoris.
         */
        fun afficherArticles(articles: List<ArticleCatalogue>)

        /**
         * Ouvre l'écran de détail de l'article choisi.
         */
        fun ouvrirDétailArticle()

        /**
         * Indique si un classement, un tri des prix ou un filtre est actif.
         */
        fun afficherClassementActif(actif: Boolean)

        /**
         * Ouvre l'écran Profil.
         */
        fun ouvrirProfil()

        /**
         * Ouvre l'écran de recherche.
         */
        fun ouvrirRecherche()

        /**
         * Propose les valeurs d'un critère, chacune avec son nombre d'articles.
         */
        fun afficherValeursFiltre(valeurs: List<ValeurFiltre>)

        /**
         * Affiche une capsule pour chaque filtre actif, ou aucune s'il n'y en a pas.
         */
        fun afficherFiltresActifs(filtres: List<FiltreCatalogue>)

        /**
         * Affiche ou cache le message indiquant qu'aucun article ne correspond aux filtres.
         */
        fun afficherAucunArticle(visible: Boolean)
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
         * Réagit à la demande de revenir à l'ordre de départ, sans classement, ni tri, ni filtre.
         */
        fun traiterRéinitialisation()

        /**
         * Réagit au choix d'un critère dans « Filtrer par » en chargeant ses valeurs.
         */
        fun traiterDemandeValeursFiltre(critère: CritèreClassement)

        /**
         * Réagit au choix de la valeur affichée à cette position dans le menu des filtres.
         */
        fun traiterSélectionValeurFiltre(position: Int)

        /**
         * Réagit au toucher du ✕ de la capsule du filtre à cette position.
         */
        fun traiterRetraitFiltre(position: Int)

        /**
         * Réagit au choix de l'article affiché à cette position.
         */
        fun traiterSélectionArticle(position: Int)

        /**
         * Réagit au toucher de l'icône du profil.
         */
        fun traiterSélectionProfil()

        /**
         * Réagit au toucher de la loupe de recherche.
         */
        fun traiterSélectionRecherche()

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