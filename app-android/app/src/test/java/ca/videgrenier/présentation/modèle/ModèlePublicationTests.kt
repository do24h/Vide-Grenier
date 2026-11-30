package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import org.mockito.Mockito
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.BrouillonPublication
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État

class ModèlePublicationTests {

    private val optionsVides = OptionsPublication(
        catégories = emptyList(),
        tailles = emptyList(),
        états = emptyList(),
        genres = emptyList()
    )

    /** Crée le modèle avec des valeurs de test pour les options, le vendeur et l'heure actuelle. */
    public fun créerModèle(
        sourceDonnées: SourceDonnéesTest,
        optionsPublication: OptionsPublication = optionsVides,
        obtenirHeureActuelle: () -> Long = System::currentTimeMillis
    ): ModèlePublicationStandard =
        ModèlePublicationStandard(
            sourceArticles = sourceDonnées,
            optionsPublication = optionsPublication,
            nomVendeur = "Camille",
            obtenirHeureActuelle = obtenirHeureActuelle
        )

    /** Crée l'article que le modèle doit construire à partir du formulaire de test. */
    public fun créerArticleAttendu(
        description: String = "Bon état",
        prix: Long = 2000L,
        photos: List<String> = listOf("1.jpg")
    ): Article = Article(
        titre = "Chandail",
        prix = prix,
        taille = Taille.M,
        catégorie = Catégorie.HAUTS,
        état = État.BON,
        marque = "Nike",
        genre = Genre.FEMME,
        description = description,
        vendeur = "Camille",
        quartier = "Rosemont · La Petite-Patrie",
        largeurCm = 45,
        longueurCm = 60,
        prixLivraison = 500L,
        photoUri = photos.firstOrNull(),
        photosUri = photos
    )

    /** Vérifie que les options de publication sont retournées sans passer par la source. */
    @Test
    public fun `étant donné des options disponibles lorsqu'on demande les options alors elles sont retournées`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val options = OptionsPublication(
            catégories = listOf(Catégorie.HAUTS, Catégorie.PANTALONS),
            tailles = listOf(Taille.S, Taille.M, Taille.L),
            états = listOf(État.NEUF, État.BON),
            genres = listOf(Genre.FEMME, Genre.HOMME)
        )

        val modèle = créerModèle(sourceDonnées, options)

        assertEquals(options, modèle.obtenirOptionsPublication())
        Mockito.verifyNoInteractions(sourceDonnées)
    }

    /** Vérifie que les options peuvent être vides. */
    @Test
    public fun `étant donné des options vides lorsqu'on demande les options alors les listes sont vides`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)

        val modèle = créerModèle(sourceDonnées, optionsVides)

        assertEquals(optionsVides, modèle.obtenirOptionsPublication())
    }

    /** Vérifie que la liste initiale des photos est vide. */
    @Test
    public fun `étant donné un nouveau modèle lorsqu'on demande les photos alors la liste est vide`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
    }

    /** Vérifie que l'ajout de photos est initialement permis. */
    @Test
    public fun `étant donné aucune photo lorsqu'on vérifie la possibilité d'ajout alors l'ajout est permis`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        assertTrue(modèle.peutAjouterPhotos())
    }

    /** Vérifie qu'une photo valide est acceptée. */
    @Test
    public fun `étant donné une photo valide lorsqu'on la sélectionne alors elle est acceptée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val résultat = modèle.sélectionnerPhoto("photo1.jpg")

        assertEquals(RésultatSélectionPhoto.ACCEPTÉE, résultat)
        assertEquals(
            listOf("photo1.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie qu'une photo ne peut pas être sélectionnée deux fois. */
    @Test
    public fun `étant donné une photo sélectionnée lorsqu'on la sélectionne de nouveau alors le doublon est refusé`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("photo1.jpg")

        val résultat = modèle.sélectionnerPhoto("photo1.jpg")

        assertEquals(RésultatSélectionPhoto.DOUBLON, résultat)
        assertEquals(
            listOf("photo1.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie qu'un nom de photo vide est refusé. */
    @Test
    public fun `étant donné un nom de photo vide lorsqu'on sélectionne la photo alors elle est invalide`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val résultat = modèle.sélectionnerPhoto("")

        assertEquals(RésultatSélectionPhoto.INVALIDE, résultat)
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
    }

    /** Vérifie qu'un nom de photo composé d'espaces est refusé. */
    @Test
    public fun `étant donné un nom de photo composé d'espaces lorsqu'on sélectionne la photo alors elle est invalide`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val résultat = modèle.sélectionnerPhoto("   ")

        assertEquals(RésultatSélectionPhoto.INVALIDE, résultat)
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
    }

    /** Vérifie qu'un ajout est encore possible avec quatre photos. */
    @Test
    public fun `étant donné quatre photos lorsqu'on vérifie la possibilité d'ajout alors l'ajout est permis`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhotos(
            listOf("1.jpg", "2.jpg", "3.jpg", "4.jpg")
        )

        assertTrue(modèle.peutAjouterPhotos())
    }

    /** Vérifie que cinq photos atteignent la limite autorisée. */
    @Test
    public fun `étant donné cinq photos valides lorsqu'on les sélectionne alors la limite est atteinte`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val photos = listOf(
            "1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg"
        )

        val résultats = modèle.sélectionnerPhotos(photos)

        assertEquals(
            List(5) { RésultatSélectionPhoto.ACCEPTÉE },
            résultats
        )

        assertEquals(photos, modèle.obtenirPhotosSélectionnées())
        assertFalse(modèle.peutAjouterPhotos())
    }

    /** Vérifie que la sixième photo est refusée. */
    @Test
    public fun `étant donné cinq photos sélectionnées lorsqu'on ajoute une sixième photo alors elle est refusée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val photos = listOf(
            "1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg"
        )

        modèle.sélectionnerPhotos(photos)

        val résultat = modèle.sélectionnerPhoto("6.jpg")

        assertEquals(
            RésultatSélectionPhoto.LIMITE_ATTEINTE,
            résultat
        )

        assertEquals(photos, modèle.obtenirPhotosSélectionnées())
    }

    /** Vérifie le résultat de chaque sélection de photo. */
    @Test
    public fun `étant donné plusieurs photos valides et invalides lorsqu'on les sélectionne alors chaque résultat est retourné`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val résultats = modèle.sélectionnerPhotos(
            listOf("1.jpg", "", "1.jpg", "2.jpg")
        )

        assertEquals(
            listOf(
                RésultatSélectionPhoto.ACCEPTÉE,
                RésultatSélectionPhoto.INVALIDE,
                RésultatSélectionPhoto.DOUBLON,
                RésultatSélectionPhoto.ACCEPTÉE
            ),
            résultats
        )

        assertEquals(
            listOf("1.jpg", "2.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie que la sélection d'une liste vide ne modifie pas les photos. */
    @Test
    public fun `étant donné une liste de photos vide lorsqu'on la sélectionne alors aucun résultat n'est retourné`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val résultats = modèle.sélectionnerPhotos(emptyList())

        assertTrue(résultats.isEmpty())
        assertEquals(
            listOf("1.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie que les photos dépassant la limite sont refusées. */
    @Test
    public fun `étant donné six photos lorsqu'on les sélectionne ensemble alors seules les cinq premières sont acceptées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val photos = listOf(
            "1.jpg", "2.jpg", "3.jpg",
            "4.jpg", "5.jpg", "6.jpg"
        )

        val résultats = modèle.sélectionnerPhotos(photos)

        assertEquals(
            List(5) { RésultatSélectionPhoto.ACCEPTÉE } +
                    RésultatSélectionPhoto.LIMITE_ATTEINTE,
            résultats
        )

        assertEquals(
            photos.take(5),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie qu'une photo sélectionnée peut être supprimée. */
    @Test
    public fun `étant donné deux photos sélectionnées lorsqu'on en supprime une alors seule l'autre reste`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhotos(
            listOf("1.jpg", "2.jpg")
        )

        modèle.supprimerPhoto("1.jpg")

        assertEquals(
            listOf("2.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie que la suppression d'une photo inexistante ne modifie pas la liste. */
    @Test
    public fun `étant donné une photo inexistante lorsqu'on la supprime alors les photos sélectionnées restent inchangées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.supprimerPhoto("2.jpg")

        assertEquals(
            listOf("1.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie qu'une suppression permet un nouvel ajout. */
    @Test
    public fun `étant donné cinq photos lorsqu'on en supprime une alors une nouvelle photo peut être ajoutée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhotos(
            listOf("1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg")
        )

        modèle.supprimerPhoto("3.jpg")

        assertTrue(modèle.peutAjouterPhotos())

        val résultat = modèle.sélectionnerPhoto("6.jpg")

        assertEquals(RésultatSélectionPhoto.ACCEPTÉE, résultat)

        assertEquals(
            listOf("1.jpg", "2.jpg", "4.jpg", "5.jpg", "6.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie que la liste retournée est indépendante des sélections suivantes. */
    @Test
    public fun `étant donné une liste de photos récupérée lorsqu'on ajoute une photo alors la liste précédente reste inchangée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val photos = modèle.obtenirPhotosSélectionnées()

        modèle.sélectionnerPhoto("2.jpg")

        assertEquals(listOf("1.jpg"), photos)

        assertEquals(
            listOf("1.jpg", "2.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie qu'une publication valide ne retourne aucune erreur. */
    @Test
    public fun `étant donné une publication valide lorsqu'on la valide alors aucune erreur n'est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            titre = "Chandail",
            description = "Chandail en bon état",
            prix = "20",
            marque = "Nike"
        )

        assertTrue(erreurs.isEmpty())
    }

    /** Vérifie qu'un titre vide ou composé d'espaces est invalide. */
    @Test
    public fun `étant donné un titre vide lorsqu'on valide la publication alors une erreur de titre est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        for (titre in listOf("", "   ")) {
            val erreurs = modèle.validerPublication(
                titre = titre,
                description = "Chandail en bon état",
                prix = "20",
                marque = "Nike"
            )

            assertEquals(
                mapOf("titre" to "publication_erreur_titre"),
                erreurs
            )
        }
    }

    /** Vérifie qu'une description vide ou composée d'espaces est invalide. */
    @Test
    public fun `étant donné une description vide lorsqu'on valide la publication alors une erreur de description est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        for (description in listOf("", "   ")) {
            val erreurs = modèle.validerPublication(
                titre = "Chandail",
                description = description,
                prix = "20",
                marque = "Nike"
            )

            assertEquals(
                mapOf(
                    "description" to "publication_erreur_description"
                ),
                erreurs
            )
        }
    }

    /** Vérifie qu'un prix vide est invalide. */
    @Test
    public fun `étant donné un prix vide lorsqu'on valide la publication alors une erreur de prix est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "", "Nike"
        )

        assertEquals(
            mapOf("prix" to "publication_erreur_prix"),
            erreurs
        )
    }

    /** Vérifie qu'un prix non numérique est invalide. */
    @Test
    public fun `étant donné un prix non numérique lorsqu'on valide la publication alors une erreur de prix est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "abc", "Nike"
        )

        assertEquals(
            mapOf("prix" to "publication_erreur_prix"),
            erreurs
        )
    }

    /** Vérifie qu'un prix négatif est invalide. */
    @Test
    public fun `étant donné un prix négatif lorsqu'on valide la publication alors une erreur de prix est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "-10", "Nike"
        )

        assertEquals(
            mapOf("prix" to "publication_erreur_prix"),
            erreurs
        )
    }

    /** Vérifie qu'un prix égal à zéro est invalide. */
    @Test
    public fun `étant donné un prix égal à zéro lorsqu'on valide la publication alors une erreur de prix est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "0", "Nike"
        )

        assertEquals(
            mapOf("prix" to "publication_erreur_prix"),
            erreurs
        )
    }

    /** Vérifie qu'un prix non fini est invalide. */
    @Test
    public fun `étant donné un prix non fini lorsqu'on valide la publication alors une erreur de prix est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        for (prix in listOf("NaN", "Infinity", "-Infinity")) {
            val erreurs = modèle.validerPublication(
                "Chandail", "Bon état", prix, "Nike"
            )

            assertEquals(
                mapOf("prix" to "publication_erreur_prix"),
                erreurs
            )
        }
    }

    /** Vérifie qu'un prix décimal avec un point est valide. */
    @Test
    public fun `étant donné un prix décimal avec un point lorsqu'on valide la publication alors aucune erreur n'est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "19.99", "Nike"
        )

        assertTrue(erreurs.isEmpty())
    }

    /** Vérifie qu'un prix décimal avec une virgule est valide. */
    @Test
    public fun `étant donné un prix décimal avec une virgule lorsqu'on valide la publication alors aucune erreur n'est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "19,99", "Nike"
        )

        assertTrue(erreurs.isEmpty())
    }

    /** Vérifie qu'un prix entouré d'espaces est valide. */
    @Test
    public fun `étant donné un prix entouré d'espaces lorsqu'on valide la publication alors aucune erreur n'est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "  20  ", "Nike"
        )

        assertTrue(erreurs.isEmpty())
    }

    /** Vérifie qu'une publication sans photo est invalide. */
    @Test
    public fun `étant donné aucune photo lorsqu'on valide la publication alors une erreur de photos est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerPublication(
            "Chandail", "Bon état", "20", "Nike"
        )

        assertEquals(
            mapOf("photos" to "publication_erreur_photos"),
            erreurs
        )
    }

    /** Vérifie qu'une marque vide ou composée d'espaces est invalide. */
    @Test
    public fun `étant donné une marque vide lorsqu'on valide la publication alors une erreur de marque est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        for (marque in listOf("", "   ")) {
            val erreurs = modèle.validerPublication(
                titre = "Chandail",
                description = "Bon état",
                prix = "20",
                marque = marque
            )

            assertEquals(
                mapOf("marque" to "publication_erreur_marque"),
                erreurs
            )
        }
    }

    /** Vérifie que toutes les erreurs de validation sont retournées. */
    @Test
    public fun `étant donné tous les champs invalides lorsqu'on valide la publication alors toutes les erreurs sont retournées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerPublication(
            titre = "",
            description = "",
            prix = "-10",
            marque = ""
        )

        assertEquals(
            mapOf(
                "titre" to "publication_erreur_titre",
                "description" to "publication_erreur_description",
                "prix" to "publication_erreur_prix",
                "photos" to "publication_erreur_photos",
                "marque" to "publication_erreur_marque"
            ),
            erreurs
        )
    }

    /** Vérifie qu'une publication valide est transmise à la source de données. */
    @Test
    public fun `étant donné une publication valide lorsqu'on publie l'article alors il est transmis à la source de données`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.publierArticle(
            titre = "Chandail",
            description = "Chandail en bon état",
            prix = "20",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            marque = "Nike",
            genre = Genre.FEMME
        )

        val articleAttendu = créerArticleAttendu(
            description = "Chandail en bon état"
        )

        Mockito.verify(sourceDonnées)
            .publierArticle(articleAttendu)
    }

    /** Vérifie que les espaces superflus sont retirés avant la publication. */
    @Test
    public fun `étant donné des champs entourés d'espaces lorsqu'on publie l'article alors les espaces sont retirés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.publierArticle(
            titre = "  Chandail  ",
            description = "  Bon état  ",
            prix = "  20  ",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            marque = "  Nike  ",
            genre = Genre.FEMME
        )

        val articleAttendu = créerArticleAttendu()

        Mockito.verify(sourceDonnées)
            .publierArticle(articleAttendu)
    }

    /** Vérifie que le prix décimal est correctement converti. */
    @Test
    public fun `étant donné un prix avec une virgule lorsqu'on publie l'article alors le prix numérique est correctement transmis`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.publierArticle(
            titre = "Chandail",
            description = "Bon état",
            prix = "19,99",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            marque = "Nike",
            genre = Genre.FEMME
        )

        val articleAttendu = créerArticleAttendu(prix = 1999L)

        Mockito.verify(sourceDonnées)
            .publierArticle(articleAttendu)
    }

    /** Vérifie que toutes les photos sont transmises dans leur ordre de sélection. */
    @Test
    public fun `étant donné plusieurs photos lorsqu'on publie l'article alors toutes les photos sont transmises et la première est principale`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val photos = listOf("1.jpg", "2.jpg", "3.jpg")

        modèle.sélectionnerPhotos(photos)

        modèle.publierArticle(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            marque = "Nike",
            genre = Genre.FEMME
        )

        val articleAttendu = créerArticleAttendu(photos = photos)

        Mockito.verify(sourceDonnées)
            .publierArticle(articleAttendu)
    }

    /** Vérifie qu'une publication avec un prix invalide est refusée. */
    @Test
    public fun `étant donné un prix invalide lorsqu'on publie l'article alors une exception est levée et rien n'est enregistré`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        try {
            modèle.publierArticle(
                titre = "Chandail",
                description = "Bon état",
                prix = "-10",
                catégorie = Catégorie.HAUTS,
                taille = Taille.M,
                état = État.BON,
                marque = "Nike",
                genre = Genre.FEMME
            )

            fail("Une IllegalArgumentException était attendue")
        } catch (exception: IllegalArgumentException) {
            Mockito.verifyNoInteractions(sourceDonnées)
        }
    }

    /** Vérifie qu'une publication sans photo est refusée. */
    @Test
    public fun `étant donné une publication sans photo lorsqu'on publie l'article alors une exception est levée et rien n'est enregistré`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        try {
            modèle.publierArticle(
                titre = "Chandail",
                description = "Bon état",
                prix = "20",
                catégorie = Catégorie.HAUTS,
                taille = Taille.M,
                état = État.BON,
                marque = "Nike",
                genre = Genre.FEMME
            )

            fail("Une IllegalArgumentException était attendue")
        } catch (exception: IllegalArgumentException) {
            Mockito.verifyNoInteractions(sourceDonnées)
        }
    }

    /** Vérifie qu'une publication avec une marque vide est refusée. */
    @Test
    public fun `étant donné une marque vide lorsqu'on publie l'article alors une exception est levée et rien n'est enregistré`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        for (marque in listOf("", "   ")) {
            try {
                modèle.publierArticle(
                    titre = "Chandail",
                    description = "Bon état",
                    prix = "20",
                    catégorie = Catégorie.HAUTS,
                    taille = Taille.M,
                    état = État.BON,
                    marque = marque,
                    genre = Genre.FEMME
                )

                fail("Une IllegalArgumentException était attendue")
            } catch (exception: IllegalArgumentException) {
                Mockito.verifyNoInteractions(sourceDonnées)
            }
        }
    }

    /** Vérifie qu'une erreur est retournée pour chaque liste sans valeur choisie. */
    @Test
    public fun `étant donné aucune valeur choisie lorsqu'on valide les sélections alors chaque liste a une erreur`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(null, null, null, null)

        assertEquals(
            mapOf(
                "catégorie" to "publication_erreur_selection",
                "taille" to "publication_erreur_selection",
                "état" to "publication_erreur_selection",
                "genre" to "publication_erreur_selection"
            ),
            erreurs
        )
    }

    /** Vérifie qu'aucune erreur n'est retournée quand chaque liste a une valeur. */
    @Test
    public fun `étant donné une valeur dans chaque liste lorsqu'on valide les sélections alors il n'y a aucune erreur`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(
            Catégorie.HAUTS,
            Taille.M,
            État.BON,
            Genre.FEMME
        )

        assertTrue(erreurs.isEmpty())
    }

    /** Vérifie qu'une catégorie manquante retourne uniquement une erreur de catégorie. */
    @Test
    public fun `étant donné aucune catégorie choisie lorsqu'on valide les sélections alors une erreur de catégorie est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(
            catégorie = null,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        assertEquals(
            mapOf("catégorie" to "publication_erreur_selection"),
            erreurs
        )
    }

    /** Vérifie qu'une taille manquante retourne uniquement une erreur de taille. */
    @Test
    public fun `étant donné aucune taille choisie lorsqu'on valide les sélections alors une erreur de taille est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(
            catégorie = Catégorie.HAUTS,
            taille = null,
            état = État.BON,
            genre = Genre.FEMME
        )

        assertEquals(
            mapOf("taille" to "publication_erreur_selection"),
            erreurs
        )
    }

    /** Vérifie qu'un état manquant retourne uniquement une erreur d'état. */
    @Test
    public fun `étant donné aucun état choisi lorsqu'on valide les sélections alors une erreur d'état est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = null,
            genre = Genre.FEMME
        )

        assertEquals(
            mapOf("état" to "publication_erreur_selection"),
            erreurs
        )
    }

    /** Vérifie qu'un genre manquant retourne uniquement une erreur de genre. */
    @Test
    public fun `étant donné aucun genre choisi lorsqu'on valide les sélections alors une erreur de genre est retournée`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        val erreurs = modèle.validerSélections(
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = null
        )

        assertEquals(
            mapOf("genre" to "publication_erreur_selection"),
            erreurs
        )
    }

    /** Vérifie qu'un nouveau modèle ne contient aucun brouillon. */
    @Test
    public fun `étant donné un nouveau modèle lorsqu'on demande le brouillon alors aucun brouillon n'est retourné`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        assertNull(modèle.obtenirBrouillon())
    }

    /** Vérifie que toutes les informations du formulaire sont conservées. */
    @Test
    public fun `étant donné un formulaire rempli lorsqu'on sauvegarde le brouillon alors toutes les informations sont conservées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        val photos = listOf("1.jpg", "2.jpg")

        modèle.sélectionnerPhotos(photos)

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        val brouillonAttendu = BrouillonPublication(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME,
            photos = photos,
            dernièreModification = heureActuelle
        )

        assertEquals(
            brouillonAttendu,
            modèle.obtenirBrouillon()
        )

        assertEquals(
            photos,
            modèle.obtenirPhotosSélectionnées()
        )

        Mockito.verifyNoInteractions(sourceDonnées)
    }

    /** Vérifie qu'un formulaire incomplet peut être sauvegardé. */
    @Test
    public fun `étant donné un formulaire incomplet lorsqu'on sauvegarde le brouillon alors les informations sont conservées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "",
            prix = "",
            marque = "",
            catégorie = null,
            taille = null,
            état = null,
            genre = null
        )

        val brouillonAttendu = BrouillonPublication(
            titre = "Chandail",
            description = "",
            prix = "",
            marque = "",
            catégorie = null,
            taille = null,
            état = null,
            genre = null,
            photos = emptyList(),
            dernièreModification = heureActuelle
        )

        assertEquals(
            brouillonAttendu,
            modèle.obtenirBrouillon()
        )
    }

    /** Vérifie que le brouillon est conservé avant cinq minutes. */
    @Test
    public fun `étant donné un brouillon sauvegardé lorsque moins de cinq minutes se sont écoulées alors le brouillon est conservé`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        var heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        modèle.sélectionnerPhoto("1.jpg")

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        val brouillonAttendu = modèle.obtenirBrouillon()

        heureActuelle += 299_999L

        assertTrue(brouillonAttendu != null)

        assertEquals(
            brouillonAttendu,
            modèle.obtenirBrouillon()
        )

        assertEquals(
            listOf("1.jpg"),
            modèle.obtenirPhotosSélectionnées()
        )
    }

    /** Vérifie que le brouillon expire exactement après cinq minutes. */
    @Test
    public fun `étant donné un brouillon sauvegardé lorsque cinq minutes se sont écoulées alors le brouillon expire`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        var heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        modèle.sélectionnerPhoto("1.jpg")

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        heureActuelle += 300_000L

        assertNull(modèle.obtenirBrouillon())
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
    }

    /** Vérifie que le brouillon et les photos sont supprimés après expiration. */
    @Test
    public fun `étant donné un brouillon avec des photos lorsque plus de cinq minutes se sont écoulées alors le brouillon et les photos sont supprimés`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        var heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        modèle.sélectionnerPhotos(
            listOf("1.jpg", "2.jpg")
        )

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        heureActuelle += 300_001L

        assertNull(modèle.obtenirBrouillon())
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
        assertTrue(modèle.peutAjouterPhotos())
    }

    /** Vérifie qu'une nouvelle sauvegarde réinitialise le délai d'expiration. */
    @Test
    public fun `étant donné un brouillon modifié lorsqu'on le sauvegarde de nouveau alors le délai d'expiration est réinitialisé`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        var heureActuelle = 1000L

        val modèle = créerModèle(
            sourceDonnées,
            obtenirHeureActuelle = { heureActuelle }
        )

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "",
            prix = "",
            marque = "",
            catégorie = null,
            taille = null,
            état = null,
            genre = null
        )

        heureActuelle += 240_000L

        modèle.sauvegarderBrouillon(
            titre = "Chandail noir",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        val heureDernièreSauvegarde = heureActuelle

        heureActuelle += 120_000L

        val brouillon = modèle.obtenirBrouillon()

        assertTrue(brouillon != null)
        assertEquals("Chandail noir", brouillon?.titre)
        assertEquals("Bon état", brouillon?.description)
        assertEquals(
            heureDernièreSauvegarde,
            brouillon?.dernièreModification
        )

        heureActuelle += 180_000L

        assertNull(modèle.obtenirBrouillon())
    }

    /** Vérifie que le vidage supprime le brouillon et les photos. */
    @Test
    public fun `étant donné un brouillon avec des photos lorsqu'on vide le brouillon alors toutes les informations sont supprimées`() {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhotos(
            listOf("1.jpg", "2.jpg")
        )

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        assertTrue(modèle.obtenirBrouillon() != null)

        modèle.viderBrouillon()

        assertNull(modèle.obtenirBrouillon())
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())

        Mockito.verifyNoInteractions(sourceDonnées)
    }

    /** Vérifie que la publication réussie supprime le brouillon et les photos. */
    @Test
    public fun `étant donné un brouillon valide lorsqu'on publie l'article alors le brouillon et les photos sont supprimés`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        assertTrue(modèle.obtenirBrouillon() != null)

        modèle.publierArticle(
            titre = "Chandail",
            description = "Bon état",
            prix = "20",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            marque = "Nike",
            genre = Genre.FEMME
        )

        Mockito.verify(sourceDonnées)
            .publierArticle(créerArticleAttendu())

        assertNull(modèle.obtenirBrouillon())
        assertTrue(modèle.obtenirPhotosSélectionnées().isEmpty())
    }

    /** Vérifie qu'une publication invalide ne supprime pas le brouillon. */
    @Test
    public fun `étant donné un brouillon invalide lorsqu'on tente de publier l'article alors le brouillon est conservé`() = runTest {
        val sourceDonnées = Mockito.mock(SourceDonnéesTest::class.java)
        val modèle = créerModèle(sourceDonnées)

        modèle.sélectionnerPhoto("1.jpg")

        modèle.sauvegarderBrouillon(
            titre = "Chandail",
            description = "Bon état",
            prix = "-10",
            marque = "Nike",
            catégorie = Catégorie.HAUTS,
            taille = Taille.M,
            état = État.BON,
            genre = Genre.FEMME
        )

        val brouillonAttendu = modèle.obtenirBrouillon()

        assertTrue(brouillonAttendu != null)

        try {
            modèle.publierArticle(
                titre = "Chandail",
                description = "Bon état",
                prix = "-10",
                catégorie = Catégorie.HAUTS,
                taille = Taille.M,
                état = État.BON,
                marque = "Nike",
                genre = Genre.FEMME
            )

            fail("Une IllegalArgumentException était attendue")
        } catch (exception: IllegalArgumentException) {
            Mockito.verifyNoInteractions(sourceDonnées)

            assertEquals(
                brouillonAttendu,
                modèle.obtenirBrouillon()
            )

            assertEquals(
                listOf("1.jpg"),
                modèle.obtenirPhotosSélectionnées()
            )
        }
    }
}