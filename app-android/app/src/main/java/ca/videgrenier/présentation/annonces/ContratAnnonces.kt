package ca.videgrenier.présentation.annonces

/**
 * Contrat de l'écran Mes annonces : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratAnnonces {

    interface Vue {

        /**
         * Affiche le nom de l'utilisateur connecté dans l'en-tête.
         */
        fun afficherNomUtilisateur(nom: String)

        /**
         * Affiche les cartes des annonces de la sélection courante.
         */
        fun afficherAnnonces(annonces: List<AnnonceAffichage>)

        /**
         * Affiche le nombre d'articles de la sélection courante.
         */
        fun afficherNombreAnnonces(nombre: Int)

        /**
         * Actualise la capsule sélectionnée : Vendus si [vendues] est vrai, sinon Actifs.
         */
        fun afficherSélection(vendues: Boolean)

        /**
         * Affiche le message vide ou la liste des annonces.
         */
        fun afficherÉtatVide(estVide: Boolean)

        /**
         * Affiche dans l'écran que les annonces n'ont pas pu être chargées.
         */
        fun afficherErreurAnnonces()

        /**
         * Ouvre le détail de l'article choisi.
         */
        fun ouvrirDétailArticle()
    }

    interface Présentateur {

        /**
         * Associe la vue au Présentateur et renouvelle la portée des tâches.
         */
        fun attacherVue(vue: Vue)

        /**
         * Charge les annonces ; le premier chargement sélectionne Actifs.
         */
        fun traiterDémarrage()

        /**
         * Charge les annonces vendues ou actives selon la capsule choisie.
         */
        fun traiterSélectionStatut(vendues: Boolean)

        /**
         * Retient l'article de l'annonce affichée à cette position et demande l'ouverture de son détail.
         */
        fun traiterSélectionAnnonce(position: Int)

        /**
         * Annule les tâches en cours et libère la référence à la vue.
         */
        fun détacherVue()
    }
}