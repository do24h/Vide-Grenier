package ca.videgrenier.sourceDeDonnées

import android.content.Context
import android.util.AtomicFile
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.OptionsPublication
import ca.videgrenier.domaine.entité.Publication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import ca.videgrenier.domaine.entité.Portefeuille
import ca.videgrenier.domaine.entité.Utilisateur

class SourceDonnéesLocale(
    contexte: Context,
    private val optionsPublication: OptionsPublication,
    private val marqueParDéfaut: String,
    private val nomVendeur: String
) : SourceDonnées {

    private val verrou = Mutex()

    private val fichier = AtomicFile(
        File(contexte.filesDir, "vide_grenier.json")
    )


    private val soldeInitial = 48.0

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
                        créerArticlesFictifs().map { article ->
                            ConvertisseurArticleJson.convertirEnJson(article)
                        }
                    )
                )
                put("favoris", JSONArray())
                put("panier", JSONArray())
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

    /** Reconstruit la liste des articles enregistrés. */
    public fun lireArticles(données: JSONObject): List<Article> {
        val tableauArticles = données.getJSONArray("articles")

        return List(tableauArticles.length()) { indice ->
            ConvertisseurArticleJson.convertirEnArticle(
                tableauArticles.getJSONObject(indice)
            )
        }
    }

    /** Retourne les identifiants enregistrés dans un tableau JSON. */
    public fun lireIdentifiants(
        données: JSONObject,
        clé: String
    ): MutableSet<Long> {
        val tableauIdentifiants = données.getJSONArray(clé)

        return MutableList(tableauIdentifiants.length()) { indice ->
            tableauIdentifiants.getLong(indice)
        }.toMutableSet()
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

    /** Retourne un article selon son identifiant. */
    public override suspend fun trouverArticleParIdentifiant(
        identifiant: Long
    ): Article? = withContext(Dispatchers.IO) {
        verrou.withLock {
            lireArticles(lireDonnées()).find {
                it.identifiant == identifiant
            }
        }
    }

    /** Indique si un article est dans les favoris. */
    public override suspend fun estFavori(
        identifiant: Long
    ): Boolean = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()

            identifiant in lireIdentifiants(données, "favoris")
        }
    }

    /** Ajoute ou retire un favori et retourne son nouvel état. */
    public override suspend fun basculerFavori(
        identifiant: Long
    ): Boolean = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val identifiantsFavoris =
                lireIdentifiants(données, "favoris")

            if (identifiant in identifiantsFavoris) {
                identifiantsFavoris.remove(identifiant)
            } else {
                identifiantsFavoris.add(identifiant)
            }

            données.put(
                "favoris",
                JSONArray(identifiantsFavoris.toList())
            )

            enregistrerDonnées(données)

            identifiant in identifiantsFavoris
        }
    }

    /** Retourne les articles favoris. */
    public override suspend fun listerFavoris():
            List<Article> = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val identifiantsFavoris =
                lireIdentifiants(données, "favoris")

            lireArticles(données).filter {
                it.identifiant in identifiantsFavoris
            }
        }
    }

    /** Ajoute un article au panier sans doublon. */
    public override suspend fun ajouterAuPanier(
        identifiant: Long
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val identifiantsPanier =
                lireIdentifiants(données, "panier")

            identifiantsPanier.add(identifiant)

            données.put(
                "panier",
                JSONArray(identifiantsPanier.toList())
            )

            enregistrerDonnées(données)
        }
    }

    /** Retire un article du panier et enregistre les modifications. */
    public override suspend fun retirerDuPanier(
        identifiant: Long
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val identifiantsPanier =
                lireIdentifiants(données, "panier")

            identifiantsPanier.remove(identifiant)

            données.put(
                "panier",
                JSONArray(identifiantsPanier.toList())
            )

            enregistrerDonnées(données)
        }
    }

    /** Retourne les articles du panier. */
    public override suspend fun listerPanier():
            List<Article> = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val identifiantsPanier =
                lireIdentifiants(données, "panier")

            lireArticles(données).filter {
                it.identifiant in identifiantsPanier
            }
        }
    }

    /** Retourne les choix disponibles pour la publication. */
    public override suspend fun obtenirOptionsPublication():
            OptionsPublication {
        return optionsPublication
    }

    /** Ajoute et enregistre l'article publié en tête du catalogue. */
    public override suspend fun publierArticle(
        publication: Publication
    ): Unit = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            val articles = lireArticles(données).toMutableList()

            val nouvelIdentifiant =
                (articles.maxOfOrNull { it.identifiant } ?: 0L) + 1L

            val photos = publication.photosUri.ifEmpty {
                listOfNotNull(publication.photoUri)
            }

            val nouvelArticle = Article(
                identifiant = nouvelIdentifiant,
                titre = publication.titre,
                prix = publication.prix,
                taille = publication.taille,
                catégorie = publication.catégorie,
                état = publication.état,
                marque = publication.marque.ifBlank { marqueParDéfaut },
                genre = publication.genre,
                description = publication.description,
                vendeur = nomVendeur,
                quartier = "Rosemont · La Petite-Patrie",
                largeurCm = 45,
                longueurCm = 60,
                prixLivraison = 5.0,
                photoUri = photos.firstOrNull(),
                photosUri = photos
            )

            articles.add(0, nouvelArticle)

            données.put(
                "articles",
                JSONArray(
                    articles.map { article ->
                        ConvertisseurArticleJson.convertirEnJson(article)
                    }
                )
            )

            enregistrerDonnées(données)
        }
    }


    /** Retourne l'utilisateur connecté de démonstration (GET /utilisateurs/{utilisateurId}). */
    public override suspend fun obtenirUtilisateur(identifiant: Long): Utilisateur =
        Utilisateur(
            identifiant = identifiant,
            prénom = nomVendeur,
            photo = null,
            modeVacances = false
        )

    /** Retourne le portefeuille enregistré dans le fichier local (GET /utilisateurs/{utilisateurId}/portefeuille). */
    public override suspend fun obtenirPortefeuille(
        utilisateurId: Long
    ): Portefeuille = withContext(Dispatchers.IO) {
        verrou.withLock {
            val données = lireDonnées()
            Portefeuille(
                utilisateurId = utilisateurId,
                solde = données.optDouble("solde", soldeInitial)
            )
        }
    }
}