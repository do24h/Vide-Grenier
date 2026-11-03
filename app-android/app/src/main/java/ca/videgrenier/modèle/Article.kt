package ca.videgrenier.modèle

/**
 * Article mis en vente dans l'application.
 */
data class Article(
    val identifiant: Long,
    val titre: String,
    val prix: Double,
    val taille: String,
    val categorie: String,
    val etat: String,
    val marque: String,
    val genre: String,
    val description: String,
    val vendeur: String,
    val quartier: String,
    val largeurCm: Int,
    val longueurCm: Int,
    val prixLivraison: Double,
    val prixPrecedent: Double? = null,
    val courrielVendeur: String = "vendeur@example.com",
    val photoUri: String? = null,
    val photosUri: List<String> = emptyList()
) {
    /**
     * Indique si le prix de l'article a diminué.
     */
    fun aBaisseDePrix(): Boolean =
        prixPrecedent != null && prixPrecedent > prix
}

/**
 * Données saisies par le vendeur dans l'écran de publication.
 */
data class Publication(
    val titre: String,
    val description: String,
    val prix: Double,
    val categorie: String,
    val taille: String,
    val etat: String,
    val marque: String,
    val genre: String,
    val photoUri: String? = null,
    val photosUri: List<String> = emptyList()
)

/**
 * Choix proposés dans les listes déroulantes de l'écran de publication.
 */
data class OptionsPublication(
    val categories: List<String>,
    val tailles: List<String>,
    val etats: List<String>,
    val genres: List<String>
)
