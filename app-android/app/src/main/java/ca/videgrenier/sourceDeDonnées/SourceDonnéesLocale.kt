package ca.videgrenier.sourceDeDonnées

import android.content.Context
import android.util.AtomicFile
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Annonce
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.erreur.ErreurDonnées

/**
 * Source enregistrée dans un fichier JSON local.
 * Chaque article y porte une clé interne, qui ne sort jamais de cette classe.
 */
class SourceDonnéesLocale(
    contexte: Context,
    private val nomVendeur: String
) : SourceArticles,
    SourceFavoris,
    SourcePanier,
    SourceUtilisateurs,
    SourcePortefeuille,
    SourceCommandes {

    private val verrou = Mutex()

    private val fichier = AtomicFile(
        File(contexte.filesDir, "vide_grenier.json")
    )

    private val soldeInitial = 4800L

    private val montantEnAttenteInitial = 1900L

    /** Lit les données enregistrées ou initialise le catalogue. */
    private fun lireDonnées(): JSONObject {
        return try {
            JSONObject(
                fichier.readFully().toString(Charsets.UTF_8)
            )
        } catch (exception: FileNotFoundException) {
            if (fichier.baseFile.exists() ||
                File("${fichier.baseFile.path}.bak").exists()
            ) {
                throw exception
            }

            val données = JSONObject().apply {
                put(
                    "articles",
                    JSONArray(
                        créerArticlesFictifs().mapIndexed { indice, article ->
                            ConvertisseurArticleJson.convertirEnJson(article, indice + 1L)
                        }
                    )
                )
                put("favoris", JSONArray())
                put("panier", JSONArray())
                put("modeVacances", false)
            }

            enregistrerDonnées(données)

            données
        }
    }

    /** Enregistre les données dans le fichier local. */
    private fun enregistrerDonnées(données: JSONObject) {
        val flux = fichier.startWrite()

        try {
            flux.write(
                données.toString().toByteArray(Charsets.UTF_8)
            )

            fichier.finishWrite(flux)
        } catch (exception: Exception) {
            fichier.failWrite(flux)
            throw exception
        }
    }

    /** Retourne les objets JSON des articles enregistrés. */
    private fun lireObjetsArticles(données: JSONObject): List<JSONObject> {
        val tableauArticles = données.getJSONArray("articles")

        return List(tableauArticles.length()) { indice ->
            tableauArticles.getJSONObject(indice)
        }
    }

    /** Reconstruit la liste des articles enregistrés. */
    private fun lireArticles(données: JSONObject): List<Article> =
        lireObjetsArticles(données).map { objetJson ->
            ConvertisseurArticleJson.convertirEnArticle(objetJson)
        }

    /** Retourne les clés internes enregistrées dans une liste JSON (« favoris » ou « panier »). */
    private fun lireClés(
        données: JSONObject,
        nomListe: String
    ): MutableSet<Long> {
        val tableauClés = données.getJSONArray(nomListe)

        return MutableList(tableauClés.length()) { indice ->
            tableauClés.getLong(indice)
        }.toMutableSet()
    }

    /** Retrouve la clé interne de l'article, ou null s'il n'est pas dans le catalogue. */
    private fun trouverClé(données: JSONObject, article: Article): Long? =
        lireObjetsArticles(données)
            .firstOrNull { objetJson ->
                ConvertisseurArticleJson.convertirEnArticle(objetJson) == article
            }
            ?.let { objetJson -> ConvertisseurArticleJson.lireClé(objetJson) }

    /** Retourne, dans l'ordre du catalogue, les articles dont la clé figure dans la liste JSON. */
    private fun lireArticlesDeLaListe(
        données: JSONObject,
        nomListe: String
    ): List<Article> {
        val clés = lireClés(données, nomListe)

        return lireObjetsArticles(données)
            .filter { objetJson -> ConvertisseurArticleJson.lireClé(objetJson) in clés }
            .map { objetJson -> ConvertisseurArticleJson.convertirEnArticle(objetJson) }
    }

    /** Retourne les articles, triés par prix si demandé. */
    public override suspend fun listerArticles(
        trierParPrix: Boolean
    ): List<Article> = accéder {
        val articles = lireArticles(lireDonnées())

        if (trierParPrix) {
            articles.sortedBy { it.prix }
        } else {
            articles
        }
    }

    /** Indique si un article est dans les favoris. */
    public override suspend fun estFavori(
        article: Article
    ): Boolean = accéder {
        val données = lireDonnées()
        val clé = trouverClé(données, article) ?: return@accéder false

        clé in lireClés(données, "favoris")
    }

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(
        article: Article
    ): Boolean = accéder {
        val données = lireDonnées()
        val clé = trouverClé(données, article) ?: return@accéder false
        val clésFavoris = lireClés(données, "favoris")

        if (clé in clésFavoris) {
            clésFavoris.remove(clé)
        } else {
            clésFavoris.add(clé)
        }

        données.put("favoris", JSONArray(clésFavoris.toList()))

        enregistrerDonnées(données)

        clé in clésFavoris
    }

    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris():
            List<Article> = accéder {
        lireArticlesDeLaListe(lireDonnées(), "favoris")
    }

    /** Retourne les articles enregistrés dans le panier local. */
    private fun lireArticlesPanier(données: JSONObject): List<Article> {
        val tableauPanier = données.getJSONArray("panier")

        return List(tableauPanier.length()) { indice ->
            val élément = tableauPanier.get(indice)

            when (élément) {
                is JSONObject ->
                    ConvertisseurArticleJson.convertirEnArticle(élément)

                is Number ->
                    lireObjetsArticles(données)
                        .firstOrNull { objetJson ->
                            ConvertisseurArticleJson.lireClé(objetJson) ==
                                    élément.toLong()
                        }
                        ?.let { objetJson ->
                            ConvertisseurArticleJson.convertirEnArticle(objetJson)
                        }

                else -> null
            }
        }.filterNotNull()
    }

    /** Enregistre les articles complets dans le panier local. */
    private fun enregistrerArticlesPanier(
        données: JSONObject,
        articles: List<Article>
    ) {
        données.put(
            "panier",
            JSONArray(
                articles.mapIndexed { indice, article ->
                    ConvertisseurArticleJson.convertirEnJson(
                        article,
                        indice + 1L
                    )
                }
            )
        )

        enregistrerDonnées(données)
    }

    /** Ajoute un article au panier sans doublon. */
    public override suspend fun ajouterAuPanier(
        article: Article
    ): Unit = accéder {
        val données = lireDonnées()
        val articlesPanier = lireArticlesPanier(données).toMutableList()

        if (article !in articlesPanier) {
            articlesPanier.add(article)
            enregistrerArticlesPanier(données, articlesPanier)
        }
    }

    /** Retire un article du panier et enregistre les modifications. */
    public override suspend fun retirerDuPanier(
        article: Article
    ): Unit = accéder {
        val données = lireDonnées()
        val articlesPanier = lireArticlesPanier(données).toMutableList()

        if (articlesPanier.remove(article)) {
            enregistrerArticlesPanier(données, articlesPanier)
        }
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier(): List<Article> = accéder {
        lireArticlesPanier(lireDonnées())
    }


    /** Enregistre l'article publié en tête du catalogue, avec une nouvelle clé interne. */
    public override suspend fun publierArticle(
        article: Article
    ): Unit = accéder {
        val données = lireDonnées()
        val objetsArticles = lireObjetsArticles(données)

        val nouvelleClé =
            (objetsArticles.maxOfOrNull { ConvertisseurArticleJson.lireClé(it) } ?: 0L) + 1L

        val tableauArticles = JSONArray().apply {
            put(ConvertisseurArticleJson.convertirEnJson(article, nouvelleClé))
            objetsArticles.forEach { objetJson -> put(objetJson) }
        }

        données.put("articles", tableauArticles)

        enregistrerDonnées(données)
    }

    /** Retourne l'utilisateur connecté et son état de vacances enregistré. */
    public override suspend fun obtenirUtilisateurConnecté(): Utilisateur = accéder {
        Utilisateur(
            prénom = nomVendeur,
            photo = null,
            modeVacances = lireDonnées().optBoolean("modeVacances", false)
        )
    }

    /** Enregistre le mode vacances sans modifier les articles, les favoris ou le panier. */
    public override suspend fun modifierModeVacances(estActivé: Boolean): Unit = accéder {
        val données = lireDonnées()
        données.put("modeVacances", estActivé)
        enregistrerDonnées(données)
    }

    /** Ne télécharge rien : la source locale n'a pas de photo à fournir. */
    public override suspend fun obtenirPhoto(url: String): ByteArray? = null

    /** Retourne le portefeuille enregistré dans le fichier local (GET /utilisateurs/{utilisateurId}/portefeuille). */
    public override suspend fun obtenirPortefeuille(): Portefeuille = accéder {
        val données = lireDonnées()
        Portefeuille(
            solde = MontantsJson.lireCents(données, "soldeCents") ?: soldeInitial,
            montantEnAttente = MontantsJson.lireCents(données, "montantEnAttenteCents")
                ?: montantEnAttenteInitial
        )
    }

    /** Retourne une liste vide tant que les commandes du paiement ne sont pas raccordées. */
    public override suspend fun listerCommandes(): List<EntitéCommande> = emptyList()

    /** Retourne les mouvements enregistrés dans le fichier local. */
    public override suspend fun listerMouvements(): List<Mouvement> = accéder {
        lireMouvements(lireDonnées())
    }

    /** Retire le montant du transfert du solde, ajoute le mouvement en tête et enregistre le fichier. */
    public override suspend fun enregistrerTransfert(
        mouvement: Mouvement
    ): Unit = accéder {
        val données = lireDonnées()
        val solde = MontantsJson.lireCents(données, "soldeCents") ?: soldeInitial
        val mouvements = listOf(mouvement) + lireMouvements(données)

        données.put("soldeCents", solde - mouvement.montant)
        données.put(
            "mouvements",
            JSONArray(mouvements.map { ConvertisseurMouvementJson.convertirEnJson(it) })
        )

        enregistrerDonnées(données)
    }

    /** Retourne les articles publiés par l'utilisateur, puis ses ventes finalisées de démonstration. */
    public override suspend fun listerAnnonces(): List<Annonce> = accéder {
        val annoncesActives = lireArticles(lireDonnées())
            .filter { it.vendeur == nomVendeur }
            .map { article -> créerAnnonce(article, false) }

        annoncesActives + créerAnnoncesVendues(créerCommandesFictives(nomVendeur))
    }

    /** Retourne les mouvements du fichier, ou les mouvements fictifs s'il n'en contient pas encore. */
    private fun lireMouvements(données: JSONObject): List<Mouvement> {
        val tableauMouvements =
            données.optJSONArray("mouvements") ?: return créerMouvementsFictifs()

        return List(tableauMouvements.length()) { indice ->
            ConvertisseurMouvementJson.convertirEnMouvement(tableauMouvements.getJSONObject(indice))
        }
    }

    /**
     * Exécute une opération sur le fichier, une seule à la fois.
     * Une erreur de lecture, d'écriture ou de JSON devient une ErreurDonnées.Imprévue :
     * aucune exception propre au stockage ne sort de la source.
     */
    private suspend fun <T> accéder(opération: () -> T): T =
        verrou.withLock {
            try {
                opération()
            } catch (erreur: ErreurDonnées) {
                throw erreur
            } catch (exception: Exception) {
                throw ErreurDonnées.Imprévue()
            }
        }
}