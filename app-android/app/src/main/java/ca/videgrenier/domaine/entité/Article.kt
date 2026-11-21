package ca.videgrenier.domaine.entité

/**
 * Article mis en vente dans l'application.
 */
data class Article(
    val identifiant: Long,
    val titre: String,
    val prix: Double,
    val taille: String,
    val catégorie: String,
    val état: String,
    val marque: String,
    val genre: String,
    val description: String,
    val vendeur: String,
    val quartier: String,
    val largeurCm: Int,
    val longueurCm: Int,
    val prixLivraison: Double,
    val prixPrécédent: Double? = null,
    val courrielVendeur: String = "vendeur@example.com",
    val photoUri: String? = null,
    val photosUri: List<String> = emptyList()
)

/**
 * Données saisies par le vendeur dans l'écran de publication.
 */
data class Publication(
    val titre: String,
    val description: String,
    val prix: Double,
    val catégorie: String,
    val taille: String,
    val état: String,
    val marque: String,
    val genre: String,
    val photoUri: String? = null,
    val photosUri: List<String> = emptyList()
)

/**
 * Choix proposés dans les listes déroulantes de l'écran de publication.
 */
data class OptionsPublication(
    val catégories: List<String>,
    val tailles: List<String>,
    val états: List<String>,
    val genres: List<String>
)
