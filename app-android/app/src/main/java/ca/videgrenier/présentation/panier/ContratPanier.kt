package ca.videgrenier.présentation.panier

interface ContratPanier {

    interface Vue {

        /** Affiche les articles du panier dans leur ordre de sélection. */
        fun afficherArticles(articles: List<ArticlePanierAffichage>)

        /** Affiche le total des prix des articles et de leurs frais de livraison. */
        fun afficherTotal(total: Double)

        /** Affiche le message de panier vide et masque le total lorsque le panier est vide. */
        fun afficherÉtatVide(estVide: Boolean)

        /** Signale une erreur de chargement ou de modification du panier. */
        fun afficherErreurPanier()

        /** Ouvre le détail de l'article sélectionné dans le modèle Détail. */
        fun ouvrirDétailArticle()
    }

    interface Présentateur {

        /** Associe la vue et renouvelle la portée des tâches du présentateur. */
        fun attacherVue(vue: Vue)

        /** Charge les articles et le total lorsque l'écran devient actif. */
        fun traiterDémarrage()

        /** Retire l'article affiché à cette position, puis actualise le panier et le total. */
        fun traiterRetrait(position: Int)

        /** Sélectionne l'article affiché à cette position et demande l'ouverture de son détail. */
        fun traiterSélection(position: Int)

        /** Annule les tâches en cours et libère la référence à la vue. */
        fun détacherVue()
    }
}
