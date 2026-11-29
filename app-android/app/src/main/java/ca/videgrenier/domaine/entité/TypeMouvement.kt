package ca.videgrenier.domaine.entité

/**
 * Sorte de mouvement dans le portefeuille : une vente fait entrer de l'argent,
 * un achat ou un transfert vers la banque en fait sortir.
 */
enum class TypeMouvement {
    VENTE,
    ACHAT,
    TRANSFERT
}