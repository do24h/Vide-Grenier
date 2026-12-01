package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.erreur.ErreurDonnées
import ca.videgrenier.sourceDeDonnées.SourceArticles

/**
 * Source des articles branchée sur l'API Vide Grenier.
 * Elle rend des entités du domaine : le JSON et les identifiants de l'API ne sortent pas d'ici.
 * Elle ne change pas de fil d'exécution : les présentateurs appellent les modèles en arrière-plan.
 */
class SourceArticlesHttp(
    private val client: ClientHttp,
    private val registre: RegistreArticles,
    private val identifiantUtilisateur: Int = UTILISATEUR_COURANT
) : SourceArticles {

    /** Retourne les articles disponibles, triés par prix si demandé (GET /articles). */
    public override suspend fun listerArticles(trierParPrix: Boolean): List<Article> = convertir {
        val chemin = if (trierParPrix) "/articles?tri=prix_asc" else "/articles"
        ConvertisseurArticleApi.lireArticles(client.get(chemin), registre)
    }

    /** Remplacé au child item suivant (POST /articles). */
    public override suspend fun publierArticle(article: Article) {
        throw ErreurDonnées.Imprévue()
    }

    /** Remplacé au child item #336 (GET /utilisateurs/{id}/articles). */
    public override suspend fun listerAnnonces(): List<Annonce> {
        throw ErreurDonnées.Imprévue()
    }

    /**
     * Exécute une conversion de la réponse de l'API. Le ClientHttp convertit déjà les erreurs
     * HTTP et réseau ; une réponse au JSON inattendu devient ici ErreurDonnées.Imprévue.
     */
    private fun <T> convertir(opération: () -> T): T =
        try {
            opération()
        } catch (erreur: ErreurDonnées) {
            throw erreur
        } catch (exception: Exception) {
            throw ErreurDonnées.Imprévue()
        }

    private companion object {
        /** Utilisateur courant de l'API tant que la connexion n'est pas branchée. */
        const val UTILISATEUR_COURANT = 1
    }
}