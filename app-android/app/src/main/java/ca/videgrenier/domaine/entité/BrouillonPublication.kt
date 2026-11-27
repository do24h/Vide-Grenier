package ca.videgrenier.domaine.entité

data class BrouillonPublication(
    val titre: String,
    val description: String,
    val prix: String,
    val marque: String,
    val catégorie: Catégorie?,
    val taille: Taille?,
    val état: État?,
    val genre: Genre?,
    val photos: List<String>,
    val dernièreModification: Long
)