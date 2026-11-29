package ca.videgrenier.sourceDeDonnées

import android.content.Context
import android.util.AtomicFile
import ca.videgrenier.domaine.entité.EntitéCommande
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.Annonce
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import ca.videgrenier.domaine.entité.Mouvement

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
    public fun lireDonnées(): JSONObject {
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
    public fun enregistrerDonnées(données: JSONObject) {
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
    public fun lireObjetsArticles(données: JSONObject): List<JSONObject> {
        val tableauArticles = données.getJSONArray("articles")

        return List(tableauArticles.length()) { indice ->
            tableauArticles.getJSONObject(indice)
        }
    }

    /** Reconstruit la liste des articles enregistrés. */
    public fun lireArticles(données: JSONObject): List<Article> =
        lireObjetsArticles(données).map { objetJson ->
            ConvertisseurArticleJson.convertirEnArticle(objetJson)
        }

    /** Retourne les clés internes enregistrées dans une liste JSON (« favoris » ou « panier »). */
    public fun lireClés(
        données: JSONObject,
        nomListe: String
    ): MutableSet<Long> {
        val tableauClés = données.getJSONArray(nomListe)

        return MutableList(tableauClés.length()) { indice ->
            tableauClés.getLong(indice)
        }.toMutableSet()
    }

    /** Retrouve la clé interne de l'article, ou null s'il n'est pas dans le catalogue. */
    public fun trouverClé(données: JSONObject, article: Article): Long? =
        lireObjetsArticles(données)
            .firstOrNull { objetJson ->
                ConvertisseurArticleJson.convertirEnArticle(objetJson) == article
            }
            ?.let { objetJson -> ConvertisseurArticleJson.lireClé(objetJson) }

    /** Retourne, dans l'ordre du catalogue, les articles dont la clé figure dans la liste JSON. */
    public fun lireArticlesDeLaListe(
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
    ): List<Article> = withContext(Dispatchers.IO) {
        verrou.withLock {
            val articles = lireArticles(lireDonnées())

            if (trierParPrix) {
                articles.sortedBy { it.prix }
            } else {
                articles
            }
        }
    }

    /** Indique si un article est dans les favoris. */
    public override suspend fun estFavori(
        article: Article
    ): Boolean = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val clé = trouverClé(données, article) ?: return@withLock false

            clé in lireClés(données, "favoris")
        }
    }

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(
        article: Article
    ): Boolean = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val clé = trouverClé(données, article) ?: return@withLock false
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
    }

    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris():
            List<Article> = withContext(Dispatchers.IO) {
        verrou.withLock {
            lireArticlesDeLaListe(lireDonnées(), "favoris")
        }
    }

    /** Ajoute un article au panier sans doublon. */
    public override suspend fun ajouterAuPanier(
        article: Article
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val clé = trouverClé(données, article) ?: return@withLock
            val clésPanier = lireClés(données, "panier")

            clésPanier.add(clé)

            données.put("panier", JSONArray(clésPanier.toList()))

            enregistrerDonnées(données)
        }
    }

    /** Retire un article du panier et enregistre les modifications. */
    public override suspend fun retirerDuPanier(
        article: Article
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val clé = trouverClé(données, article) ?: return@withLock
            val clésPanier = lireClés(données, "panier")

            clésPanier.remove(clé)

            données.put("panier", JSONArray(clésPanier.toList()))

            enregistrerDonnées(données)
        }
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier():
            List<Article> = withContext(Dispatchers.IO) {
        verrou.withLock {
            lireArticlesDeLaListe(lireDonnées(), "panier")
        }
    }


    /** Enregistre l'article publié en tête du catalogue, avec une nouvelle clé interne. */
    public override suspend fun publierArticle(
        article: Article
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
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
    }

    /** Retourne l'utilisateur connecté et son état de vacances enregistré. */
    public override suspend fun obtenirUtilisateurConnecté(): Utilisateur = withContext(Dispatchers.IO) {
        verrou.withLock {
            Utilisateur(
                prénom = nomVendeur,
                photo = null,
                modeVacances = lireDonnées().optBoolean("modeVacances", false)
            )
        }
    }

    /** Enregistre le mode vacances sans modifier les articles, les favoris ou le panier. */
    public override suspend fun modifierModeVacances(estActivé: Boolean): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            données.put("modeVacances", estActivé)
            enregistrerDonnées(données)
        }
    }

    /** Retourne le portefeuille enregistré dans le fichier local (GET /utilisateurs/{utilisateurId}/portefeuille). */
    public override suspend fun obtenirPortefeuille(): Portefeuille = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            Portefeuille(
                solde = MontantsJson.lireCents(données, "soldeCents", "solde") ?: soldeInitial,
                montantEnAttente = MontantsJson.lireCents(données, "montantEnAttenteCents", "montantEnAttente")
                    ?: montantEnAttenteInitial
            )
        }
    }

    /** Retourne une liste vide tant que les commandes du paiement ne sont pas raccordées. */
    public override suspend fun listerCommandes(): List<EntitéCommande> = emptyList()

    /** Retourne les mouvements enregistrés dans le fichier local. */
    public override suspend fun listerMouvements(): List<Mouvement> = withContext(Dispatchers.IO) {
        verrou.withLock {
            lireMouvements(lireDonnées())
        }
    }

    /** Retire le montant du transfert du solde, ajoute le mouvement en tête et enregistre le fichier. */
    public override suspend fun enregistrerTransfert(
        mouvement: Mouvement
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val solde = MontantsJson.lireCents(données, "soldeCents", "solde") ?: soldeInitial
            val mouvements = listOf(mouvement) + lireMouvements(données)

            données.put("soldeCents", solde - mouvement.montant)
            données.remove("solde")
            données.put(
                "mouvements",
                JSONArray(mouvements.map { ConvertisseurMouvementJson.convertirEnJson(it) })
            )

            enregistrerDonnées(données)
        }
    }

    /** Retourne les articles publiés par l'utilisateur, puis ses ventes finalisées de démonstration. */
    public override suspend fun listerAnnonces(): List<Annonce> = withContext(Dispatchers.IO) {
        verrou.withLock {
            val annoncesActives = lireArticles(lireDonnées())
                .filter { it.vendeur == nomVendeur }
                .map { article -> créerAnnonce(article, false) }

            annoncesActives + créerAnnoncesVendues(créerCommandesFictives(nomVendeur))
        }
    }

    /** Retourne les mouvements du fichier, ou les mouvements fictifs s'il n'en contient pas encore. */
    public fun lireMouvements(données: JSONObject): List<Mouvement> {
        val tableauMouvements =
            données.optJSONArray("mouvements") ?: return créerMouvementsFictifs()

        return List(tableauMouvements.length()) { indice ->
            ConvertisseurMouvementJson.convertirEnMouvement(tableauMouvements.getJSONObject(indice))
        }
    }
}