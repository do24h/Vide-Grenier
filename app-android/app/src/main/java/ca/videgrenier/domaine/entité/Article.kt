package ca.videgrenier.domaine.entité

/**
 * Article mis en vente dans l'application.
 */
data class Article(
    val titre: String,
    val prix: Long,
    val taille: Taille,
    val catégorie: Catégorie,
    val état: État,
    val marque: String,
    val genre: Genre,
    val description: String,
    val vendeur: String,
    val quartier: String,
    val largeurCm: Int,
    val longueurCm: Int,
    val prixLivraison: Long,
    val prixPrécédent: Long? = null,
    val courrielVendeur: String = "vendeur@example.com",
    val photoUri: String? = null,
    val photosUri: List<String> = emptyList()
)