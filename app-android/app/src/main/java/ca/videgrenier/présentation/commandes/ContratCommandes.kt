package ca.videgrenier.présentation.commandes

import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.RôleCommande
import ca.videgrenier.domaine.entité.ÉtatCommande

interface ContratCommandes {
    interface Vue {
        /** Affiche les commandes correspondant à l'onglet et au filtre sélectionnés. */
        fun afficherCommandes(commandes: List<EntitéCommande>)

        /** Actualise l'onglet et la capsule sélectionnés ; un état nul désigne Toutes. */
        fun afficherSélection(rôle: RôleCommande, état: ÉtatCommande?)

        /** Affiche le message vide ou la liste des commandes. */
        fun afficherÉtatVide(estVide: Boolean)

        /** Affiche une erreur de chargement avec un texte traduit par la vue. */
        fun afficherErreurCommandes()
    }

    interface Présentateur {
        /** Associe la vue et renouvelle la portée des tâches. */
        fun attacherVue(vue: Vue)

        /** Charge les commandes ; le premier chargement sélectionne Ventes et Toutes. */
        fun traiterDémarrage()

        /** Charge les commandes du rôle choisi en conservant le filtre d'état. */
        fun traiterSélectionRôle(rôle: RôleCommande)

        /** Charge les commandes de l'état choisi ; null affiche tous les états. */
        fun traiterSélectionÉtat(état: ÉtatCommande?)

        /** Annule les tâches et libère la vue. */
        fun détacherVue()
    }
}
