package ca.videgrenier.présentation.modevacances

interface ContratModeVacances {
    interface Vue {
        /** Affiche l'état réellement enregistré. */
        fun afficherÉtat(estActivé: Boolean)
        /** Active ou désactive l'interrupteur pendant une opération. */
        fun afficherChargement(enCours: Boolean)
        /** Affiche une erreur traduite sans annoncer une modification réussie. */
        fun afficherErreur()
    }
    interface Présentateur {
        /** Charge l'état enregistré à l'ouverture. */
        fun traiterDémarrage()
        /** Enregistre le choix reçu de l'interrupteur. */
        fun traiterModificationÉtat(estActivé: Boolean)
        /** Annule les tâches et libère la vue. */
        fun détacherVue()
    }
}
