package ca.videgrenier.présentation.portemonnaie

/**
 * Mouvement prêt à afficher : son titre, sa date au format AAAA-MM-JJ, son montant avec son signe,
 * et s'il s'agit d'un transfert, dont l'écran affiche le titre dans la langue du téléphone.
 */
data class MouvementAffichage(
    val titre: String,
    val date: String,
    val montantSigné: Double,
    val estTransfert: Boolean = false
)

/**
 * Contrat de l'écran Mon porte-monnaie : ce que la vue affiche et les événements qu'elle signale au Présentateur.
 */
interface ContratPorteMonnaie {

    interface Vue {

        /** Affiche le montant disponible et le montant en attente. */
        fun afficherMontants(solde: Double, montantEnAttente: Double)

        /** Affiche l'historique des mouvements, du plus récent au plus ancien. */
        fun afficherMouvements(mouvements: List<MouvementAffichage>)

        /** Affiche ou cache le message indiquant qu'il n'y a encore aucun mouvement. */
        fun afficherAucunMouvement(visible: Boolean)

        /** Affiche ou cache l'explication du montant en attente. */
        fun afficherExplicationEnAttente(visible: Boolean)

        /** Affiche dans l'écran que le porte-monnaie n'a pas pu être chargé. */
        fun afficherErreurChargement()

        /** Active le bouton Transférer seulement si un transfert est possible. */
        fun afficherTransfertPossible(possible: Boolean)

        /** Demande à l'utilisateur de confirmer le transfert de ce montant. */
        fun afficherConfirmationTransfert(montant: Double)

        /** Affiche dans l'écran que le transfert est effectué. */
        fun afficherTransfertEffectué()

        /** Affiche dans l'écran que le transfert n'a pas pu être fait. */
        fun afficherErreurTransfert()

        /** Ouvre le catalogue pour acheter avec le solde. */
        fun ouvrirCatalogue()

        /** Ferme l'écran et revient à l'écran précédent. */
        fun fermerÉcran()
    }

    interface Présentateur {

        /** Réagit à l'affichage de l'écran en chargeant le porte-monnaie. */
        fun traiterDémarrage()

        /** Réagit au toucher de l'icône d'information du montant en attente. */
        fun traiterSélectionInformationEnAttente()

        /** Réagit au toucher du bouton Transférer. */
        fun traiterTransfert()

        /** Réagit à la confirmation du transfert. */
        fun traiterConfirmationTransfert()

        /** Réagit à l'annulation du transfert. */
        fun traiterAnnulationTransfert()

        /** Réagit au toucher du bouton Acheter. */
        fun traiterAchat()

        /** Réagit au toucher de la flèche de retour. */
        fun traiterRetour()

        /** Annule les tâches en cours et libère la référence à la vue. */
        fun détacherVue()
    }
}