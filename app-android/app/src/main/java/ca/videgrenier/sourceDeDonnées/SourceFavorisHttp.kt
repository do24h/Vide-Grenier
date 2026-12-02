package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceFavoris

/**
 * Source des favoris branchée sur l'API Vide Grenier.
 * Les identifiants et le JSON restent dans la couche des données.
 */
class SourceFavorisHttp(
    private val client: ClientHttp,
    private val registre: RegistreArticles
) : SourceFavoris {

    /** Retourne les articles favoris de l'utilisateur connecté. */
    public override suspend fun listerFavoris(): List<Article> =
        lireFavoris().map { favori -> favori.article }

    /** Indique si l'article est dans les favoris. */
    public override suspend fun estFavori(article: Article): Boolean =
        trouverFavori(article) != null

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(article: Article): Boolean =
        convertir {
            val identifiant = registre.identifiantDe(article)
                ?: throw ErreurDonnées.DonnéeInvalide(
                    "Identifiant de l'article introuvable"
                )

            val favori = trouverFavori(article)

            if (favori != null) {
                retirerFavori(favori.identifiant)
                false
            } else {
                ajouterFavori(identifiant)
                true
            }
        }

    /** Ajoute un article aux favoris. */
    private fun ajouterFavori(articleId: Int) {
        val corps = ConvertisseurFavoriApi
            .convertirEnJsonCréation(articleId)

        try {
            client.post("/favoris", corps)
        } catch (erreur: ErreurDonnées.Conflit) {
            // L'article est déjà dans les favoris.
        }
    }

    /** Retire un favori à partir de son identifiant API. */
    private fun retirerFavori(favoriId: Int) {
        client.delete("/favoris/$favoriId")
    }

    /** Récupère les favoris depuis l'API. */
    private fun lireFavoris(): List<ConvertisseurFavoriApi.FavoriLu> =
        convertir {
            ConvertisseurFavoriApi.lireFavoris(
                client.get("/favoris"),
                registre
            )
        }

    /** Retrouve le favori correspondant à l'article. */
    private fun trouverFavori(
        article: Article
    ): ConvertisseurFavoriApi.FavoriLu? {
        val identifiant = registre.identifiantDe(article)
            ?: return null

        return lireFavoris().firstOrNull { favori ->
            registre.identifiantDe(favori.article) == identifiant
        }
    }

    /** Convertit les erreurs de lecture en erreurs du domaine. */
    private fun <T> convertir(opération: () -> T): T =
        try {
            opération()
        } catch (erreur: ErreurDonnées) {
            throw erreur
        } catch (exception: Exception) {
            throw ErreurDonnées.Imprévue()
        }
}