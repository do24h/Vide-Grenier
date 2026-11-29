package ca.videgrenier.présentation.détails

import ca.videgrenier.présentation.VueErreur
import ca.videgrenier.présentation.modèle.ModèleDétailAffichage

/**
 * Contrat de l'écran de détail d'un article : ce que la vue affiche et ce que le présentateur déclenche.
 */
interface ContratDétail {

    /**
     * Ce que l'écran de détail sait afficher et faire.
     */
    interface Vue : VueErreur {

        /**
         * Affiche les informations de l'article.
         */
        fun afficherArticle(article: ModèleDétailAffichage)

        /**
         * Affiche un message court à l'utilisateur.
         */
        fun afficherMessage(message: String)

        /**
         * Ouvre l'application de courriel avec un message adressé au vendeur,
         * dont le sujet mentionne l'article.
         */
        fun ouvrirCourrielVendeur(courriel: String, titreArticle: String)

        /**
         * Ferme l'écran et revient à l'écran précédent.
         */
        fun fermerÉcran()
    }

    /**
     * Ce que l'utilisateur peut déclencher sur l'écran de détail.
     */
    interface Présentateur {

        /**
         * Associe la vue au présentateur.
         */
        fun attacherVue(vue: Vue)

        /**
         * Charge l'article demandé et demande à la vue de l'afficher.
         */
        fun demarrer()

        /**
         * Ajoute l'article au panier ou l'en retire, puis actualise l'écran.
         */
        fun basculerPanier()

        /**
         * Ajoute l'article aux favoris, ou l'en retire, puis réaffiche l'écran.
         */
        fun basculerFavori()

        /**
         * Demande à la vue d'ouvrir l'application de courriel pour écrire au vendeur de l'article.
         */
        fun contacterVendeur()

        /**
         * Libère la référence à la vue quand l'écran est détruit.
         */
        fun détacherVue()
    }
}