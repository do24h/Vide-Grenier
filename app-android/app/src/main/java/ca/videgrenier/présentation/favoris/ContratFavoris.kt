package ca.videgrenier.présentation.favoris
data class ArticleFavoriAffichage(
    val titre: String,
    val prix: Double,
    val taille: String,
    val quartier: String,
    val prixPrécédent: Double?,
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
        fun ouvrirDétailArticle(identifiant: Long)
    }

    interface Présentateur {

        /**
         * Associe la vue au Présentateur.
         */
        fun attacherVue(vue: Vue)

        /**
         * Charge les favoris et actualise leur affichage.
         */
        fun chargerFavoris()

        /**
         * Demande l'ouverture du détail de l'article affiché à cette position.
         */
        fun selectionnerArticle(position: Int)

        /**
         * Retire des favoris l'article affiché à cette position et actualise leur affichage.
         */
        fun retirerFavori(position: Int)

        /**
         * Libère la référence à la vue lorsque son affichage est détruit.
         */
        fun détacherVue()
    }
}
