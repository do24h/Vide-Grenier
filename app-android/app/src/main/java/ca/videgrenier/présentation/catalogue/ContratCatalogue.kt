package ca.videgrenier.présentation.catalogue

import ca.videgrenier.présentation.modèle.ArticleCatalogue
import ca.videgrenier.présentation.modèle.CritèreClassement
import ca.videgrenier.présentation.modèle.OrdrePrix

/**
 * Contrat de l'écran Catalogue ce que la vue affiche et ce que l'utilisateur déclenche.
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
        fun ouvrirDétailArticle(identifiant: Long)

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
         * Charge les articles depuis le modèle partagé et les envoie à la vue.
         */
        fun chargerArticles()

        /**
         * Classe les articles selon le critère choisi, en gardant l'ordre des prix choisi.
         */
        fun classerPar(critère: CritèreClassement)

        /**
         * Trie les prix dans l'ordre choisi, en gardant le critère de classement choisi.
         */
        fun trierPrix(ordre: OrdrePrix)

        /**
         * Revient à l'ordre de départ, sans classement ni tri des prix.
         */
        fun reinitialiserClassement()

        /**
         * Demande à la vue d'ouvrir le détail de l'article affiché à cette position.
         */
        fun choisirArticle(position: Int)


        /**
         * Demande à la vue d'ouvrir l'écran Profil.
         */
        fun choisirProfil()

        /**
         * Ajoute aux favoris l'article affiché à cette position, ou l'en retire s'il y est déjà.
         */
        fun basculerFavori(position: Int)

        /**
         * Ajoute au panier l'article affiché à cette position, puis actualise le catalogue.
         */
        fun ajouterAuPanier(position: Int)

        /**
         * Libère la référence à la vue quand l'écran est détruit.
         */
        fun détacherVue()
    }
}