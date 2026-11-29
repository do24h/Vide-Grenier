package ca.videgrenier.domaine.entité

/**
 * Mouvement d'argent dans le portefeuille.
 * Le montant est toujours positif : le type dit si l'argent entre ou sort.
 * La date est écrite au format AAAA-MM-JJ.
 */
data class Mouvement(
    val titre: String,
    val montant: Double,
    val date: String,
    val type: TypeMouvement
) {
    init {
        require(montant >= 0) { "Le montant d'un mouvement ne peut pas être négatif : $montant" }
    }
}