package ca.videgrenier.domaine.paiement

/**
 * Résultat de la validation d'une carte : une erreur par champ, ou null si le champ est valide.
 */
data class RésultatValidationCarte(
    val erreurNuméro: ErreurCarte?,
    val erreurExpiration: ErreurCarte?,
    val erreurCvc: ErreurCarte?
) {
    /** Vrai si les trois champs sont valides. */
    val estValide: Boolean
        get() = erreurNuméro == null && erreurExpiration == null && erreurCvc == null
}

/**
 * Règles de validation d'une carte bancaire simulée.
 * Aucune carte n'est débitée : ces règles vérifient seulement que la saisie est vraisemblable.
 */
object ValidationCarte {

    private val FORMAT_EXPIRATION = Regex("""^(\d{2})/(\d{2})$""")

    /**
     * Valide les trois champs. Le mois et l'année actuels sont reçus en paramètres
     * pour que la règle d'expiration soit testable sans dépendre de la date du jour.
     */
    public fun valider(
        numéro: String,
        expiration: String,
        cvc: String,
        moisActuel: Int,
        annéeActuelle: Int
    ): RésultatValidationCarte =
        RésultatValidationCarte(
            erreurNuméro = if (numéroEstValide(numéro)) null else ErreurCarte.NUMÉRO_INVALIDE,
            erreurExpiration = vérifierExpiration(expiration, moisActuel, annéeActuelle),
            erreurCvc = if (cvcEstValide(cvc)) null else ErreurCarte.CVC_INVALIDE
        )

    /**
     * Vrai si le numéro a de 13 à 19 chiffres (espaces ignorés) et respecte la vérification de Luhn :
     * en partant de la droite, on double un chiffre sur deux (moins 9 si le double dépasse 9),
     * et la somme de tous les chiffres doit être un multiple de 10.
     */
    public fun numéroEstValide(numéro: String): Boolean {
        val chiffres = numéro.filterNot { it == ' ' }

        if (chiffres.length !in 13..19 || !chiffres.all { it.isDigit() }) {
            return false
        }

        val somme = chiffres.reversed().mapIndexed { indice, caractère ->
            val chiffre = caractère.digitToInt()
            if (indice % 2 == 1) {
                val double = chiffre * 2
                if (double > 9) double - 9 else double
            } else {
                chiffre
            }
        }.sum()

        return somme % 10 == 0
    }

    /**
     * Retourne null si l'expiration (MM/AA) est valide, sinon l'erreur.
     * Une carte reste valide jusqu'à la fin de son mois d'expiration.
     */
    public fun vérifierExpiration(
        expiration: String,
        moisActuel: Int,
        annéeActuelle: Int
    ): ErreurCarte? {
        val correspondance = FORMAT_EXPIRATION.matchEntire(expiration.trim())
            ?: return ErreurCarte.EXPIRATION_INVALIDE

        val mois = correspondance.groupValues[1].toInt()
        val année = 2000 + correspondance.groupValues[2].toInt()

        if (mois !in 1..12) {
            return ErreurCarte.EXPIRATION_INVALIDE
        }

        val estExpirée = année < annéeActuelle ||
                (année == annéeActuelle && mois < moisActuel)

        return if (estExpirée) ErreurCarte.CARTE_EXPIRÉE else null
    }

    /** Vrai si le CVC contient 3 ou 4 chiffres. */
    public fun cvcEstValide(cvc: String): Boolean =
        cvc.length in 3..4 && cvc.all { it.isDigit() }

    /** Rend seulement les 4 derniers chiffres du numéro : le reste n'est jamais gardé. */
    public fun quatreDerniersChiffres(numéro: String): String =
        numéro.filter { it.isDigit() }.takeLast(4)
}