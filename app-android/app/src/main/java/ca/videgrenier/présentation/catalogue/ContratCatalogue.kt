package ca.videgrenier.présentation.catalogue

import ca.videgrenier.domaine.entité.Article

/**
 * Contrat de l'écran Catalogue ce que la vue affiche et ce que l'utilisateur déclenche.
 */
interface ContratCatalogue {

    interface Vue {

        /**
         * Affiche la grille d'articles et indique lesquels sont des favoris.
         */
        fun afficherArticles(articles: List<Article>, identifiantsFavoris: Set<Long>)

        /**
         * Ouvre l'écran de détail de l'article choisi.
         */
        fun ouvrirDetailArticle(identifiant: Long)

        /**
         * Affiche un message court de confirmation ou d'information.
         */
        fun afficherMessage(message: String)
    }

    interface Presentateur {

        /**
         * Charge les articles depuis le modèle partagé et les envoie à la vue.
         */
        fun chargerArticles()

        /**
         * Bascule entre le tri par prix croissant et l'ordre par défaut.
         */
        fun basculerTriParPrix()

        /**
         * Demande à la vue d'ouvrir le détail de l'article choisi.
         */
        fun choisirArticle(identifiant: Long)

        /**
         * Ajoute l'article aux favoris, ou l'en retire s'il y est déjà.
         */
        fun basculerFavori(identifiant: Long)

        /**
         * Ajoute l'article au panier simulé et confirme à l'utilisateur.
         */
        fun ajouterAuPanier(identifiant: Long)

        /**
         * Libère la référence à la vue quand l'écran est détruit.
         */
        fun detacherVue()
    }
}