package ca.videgrenier.présentateur.détails

/**
 * Contrat de l'écran de détail d'un article : ce que la vue affiche et ce que le présentateur déclenche.
 */
interface DetailContract {

    /**
     * Ce que l'écran de détail sait afficher et faire.
     */
    interface View {

        /**
         * Retourne l'identifiant de l'article à afficher, reçu en argument de l'écran.
         */
        fun obtenirIdentifiantArticleDemande(): Long

        /**
         * Affiche les informations de l'article.
         */
        fun afficherArticle(article: ArticleDetail)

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
        fun fermerEcran()
    }

    /**
     * Ce que l'utilisateur peut déclencher sur l'écran de détail.
     */
    interface Presenter {

        /**
         * Associe la vue au présentateur.
         */
        fun attacherVue(vue: View)

        /**
         * Charge l'article demandé et demande à la vue de l'afficher.
         */
        fun demarrer()

        /**
         * Simule l'achat : ajoute l'article au panier.
         */
        fun acheter()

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
        fun detacherVue()
    }
}