package ca.videgrenier.présentation.favoris
data class ArticleFavoriAffichage(
    val titre: String,
    val prix: Long,
    val taille: String,
    val quartier: String,
    val prixPrécédent: Long?,
    val baisseDePrix: Boolean,
    val photoUri: String? = null
)
interface ContratFavoris {
    interface Vue {

        /** Signale qu’une opération sur les favoris a échoué. */
        fun afficherErreurFavoris()


        /**
         * Affiche les favoris, leurs prix et les baisses de prix simulées.
         */
        fun afficherFavoris(articles: List<ArticleFavoriAffichage>)

        /**
         * Affiche ou masque le message indiquant l'absence de favoris.
         */
        fun afficherÉtatVide(estVide: Boolean)

        /**
         * Ouvre le détail de l'article sélectionné.
         */
        fun ouvrirDétailArticle()
    }

    interface Présentateur {

        /**
         * Associe la vue au Présentateur.
         */
        fun attacherVue(vue: Vue)

        /**
         * Traite le démarrage et charge les favoris et actualise leur affichage.
         */
        fun traiterDémarrage()

        /**
         * Traite la sélection et demande l'ouverture du détail de l'article affiché à cette position.
         */
        fun traiterSélection(position: Int)

        /**
         * Traite le retrait des favoris l'article affiché à cette position et actualise leur affichage.
         */
        fun traiterRetrait(position: Int)

        /**
         * Libère la référence à la vue lorsque son affichage est détruit.
         */
        fun détacherVue()
    }
}
