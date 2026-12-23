package ca.videgrenier.sourceDeDonnées.http

import ca.videgrenier.domaine.entité.Article
import java.util.concurrent.ConcurrentHashMap

/**
 * Retient l'identifiant de l'API de chaque article reçu.
 * Le domaine n'a pas d'identifiant : les sources HTTP retrouvent ici celui d'un article
 * pour appeler une route comme POST /favoris. Les identifiants ne sortent jamais de la couche des données.
 */
class RegistreArticles {

    private val identifiants = ConcurrentHashMap<Article, Int>()

    /** Retient l'identifiant de l'API de cet article. */
    public fun retenir(article: Article, identifiant: Int) {
        identifiants[article] = identifiant
    }

    /** Retourne l'identifiant de l'API de cet article, ou null s'il n'a jamais été reçu. */
    public fun identifiantDe(article: Article): Int? = identifiants[article]
}