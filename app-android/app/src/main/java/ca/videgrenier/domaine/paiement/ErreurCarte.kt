package ca.videgrenier.domaine.paiement

/** Erreur de saisie d'une carte bancaire, pour un champ du formulaire. */
enum class ErreurCarte {
    NUMÉRO_INVALIDE,
    EXPIRATION_INVALIDE,
    CARTE_EXPIRÉE,
    CVC_INVALIDE
}