package ca.videgrenier.présentation.carte

import ca.videgrenier.domaine.paiement.RésultatValidationCarte
import ca.videgrenier.domaine.paiement.ValidationCarte
import java.util.Calendar

/**
 * Présentateur de la carte bancaire simulée.
 * La validation est instantanée : aucun fil d'arrière-plan n'est nécessaire.
 * Le numéro n'est jamais conservé : seuls les 4 derniers chiffres sortent du présentateur.
 */
class PrésentateurCarte(
    private var vue: ContratCarte.Vue?,
    private val obtenirMoisEtAnnée: () -> Pair<Int, Int> = ::moisEtAnnéeActuels
) : ContratCarte.Présentateur {

    public override fun traiterSaisieCarte(numéro: String, expiration: String, cvc: String) {
        vue?.activerBoutonPayer(valider(numéro, expiration, cvc).estValide)
    }

    public override fun traiterFinSaisieChamp(
        champ: ChampCarte,
        numéro: String,
        expiration: String,
        cvc: String
    ) {
        val résultat = valider(numéro, expiration, cvc)

        when (champ) {
            ChampCarte.NUMÉRO -> vue?.afficherErreurNuméro(
                if (numéro.isBlank()) null else résultat.erreurNuméro?.let(LibellésCarte::messageDe)
            )
            ChampCarte.EXPIRATION -> vue?.afficherErreurExpiration(
                if (expiration.isBlank()) null else résultat.erreurExpiration?.let(LibellésCarte::messageDe)
            )
            ChampCarte.CVC -> vue?.afficherErreurCvc(
                if (cvc.isBlank()) null else résultat.erreurCvc?.let(LibellésCarte::messageDe)
            )
        }
    }

    public override fun traiterPaiementCarte(numéro: String, expiration: String, cvc: String) {
        val résultat = valider(numéro, expiration, cvc)

        if (!résultat.estValide) {
            afficherToutesLesErreurs(résultat)
            vue?.activerBoutonPayer(false)
            return
        }

        vue?.afficherCarteAcceptée(ValidationCarte.quatreDerniersChiffres(numéro))
    }

    public override fun détacherVue() {
        vue = null
    }

    /** Valide la carte avec le mois et l'année du jour. */
    private fun valider(numéro: String, expiration: String, cvc: String): RésultatValidationCarte {
        val (mois, année) = obtenirMoisEtAnnée()
        return ValidationCarte.valider(numéro, expiration, cvc, mois, année)
    }

    /** Affiche l'erreur de chaque champ, ou l'efface s'il est valide. */
    private fun afficherToutesLesErreurs(résultat: RésultatValidationCarte) {
        vue?.afficherErreurNuméro(résultat.erreurNuméro?.let(LibellésCarte::messageDe))
        vue?.afficherErreurExpiration(résultat.erreurExpiration?.let(LibellésCarte::messageDe))
        vue?.afficherErreurCvc(résultat.erreurCvc?.let(LibellésCarte::messageDe))
    }
}

/** Retourne le mois (1 à 12) et l'année du jour. */
private fun moisEtAnnéeActuels(): Pair<Int, Int> {
    val calendrier = Calendar.getInstance()
    return Pair(calendrier.get(Calendar.MONTH) + 1, calendrier.get(Calendar.YEAR))
}