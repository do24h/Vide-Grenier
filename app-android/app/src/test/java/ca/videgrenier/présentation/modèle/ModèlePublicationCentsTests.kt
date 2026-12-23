package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Annonce
import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceArticles
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ModèlePublicationCentsTests {
    /** Crée un formulaire complet et un modèle réel utilisant une source de test. */
    fun créerModèle(source: FausseSourceArticles): ModèlePublicationStandard =
        ModèlePublicationStandard(source,
            OptionsPublication(Catégorie.entries, Taille.entries, État.entries, Genre.entries), "Camille")
            .also { it.sélectionnerPhoto("photo.jpg") }

    /** Publie le prix saisi et retourne le prix effectivement transmis à la source. */
    suspend fun publierPrix(prixSaisi: String): Long {
        val source = FausseSourceArticles()
        créerModèle(source).publierArticle("Chemise", "Chemise bleue", prixSaisi,
            Catégorie.HAUTS, Taille.M, État.BON, "Simons", Genre.UNISEXE)
        return source.articles.single().prix
    }

    /** Vérifie la saisie française demandée dans le ticket. */
    @Test
    fun `étant donné 12 virgule 5 lorsquon publie alors la source reçoit 1250 cents`() = runTest {
        assertEquals(1250L, publierPrix("12,5"))
    }

    /** Vérifie la saisie décimale avec un point. */
    @Test
    fun `étant donné 12 point 50 lorsquon publie alors la source reçoit 1250 cents`() = runTest {
        assertEquals(1250L, publierPrix("12.50"))
    }

    /** Vérifie les montants d'un et de cinq cents. */
    @Test
    fun `étant donné de petits prix lorsquon publie alors les zéros décimaux sont respectés`() = runTest {
        assertEquals(1L, publierPrix("0,01"))
        assertEquals(5L, publierPrix("0.05"))
    }

    /** Vérifie une saisie entière et les espaces périphériques. */
    @Test
    fun `étant donné un prix entier ou entouré despaces lorsquon publie alors la conversion reste exacte`() = runTest {
        assertEquals(1200L, publierPrix("12"))
        assertEquals(1250L, publierPrix(" 12,50 "))
    }

    /** Vérifie qu'une valeur dépassant deux décimales est refusée sans arrondi silencieux. */
    @Test
    fun `étant donné des fractions de cent lorsquon valide alors les prix sont refusés`() {
        val modèle = créerModèle(FausseSourceArticles())
        for (prix in listOf("12.501", "0,009", "12.500")) {
            assertTrue(modèle.validerPublication("Chemise", "Description", prix, "Simons").containsKey("prix"))
        }
    }

    /** Vérifie les valeurs nulles, négatives et non numériques. */
    @Test
    fun `étant donné un prix invalide lorsquon valide alors une erreur de prix est retournée`() {
        val modèle = créerModèle(FausseSourceArticles())
        for (prix in listOf("0", "0.00", "-0,01", "texte", "", "NaN", "Infinity")) {
            assertTrue(prix, modèle.validerPublication("Chemise", "Description", prix, "Simons").containsKey("prix"))
        }
    }

    /** Vérifie qu'une erreur de prix ne transmet aucun article à la source. */
    @Test
    fun `étant donné un prix invalide lorsquon tente de publier alors aucune annonce nest enregistrée`() = runTest {
        val source = FausseSourceArticles()
        try {
            créerModèle(source).publierArticle("Chemise", "Description", "0,009",
                Catégorie.HAUTS, Taille.M, État.BON, "Simons", Genre.UNISEXE)
            fail()
        } catch (erreur: IllegalArgumentException) {
            assertTrue(source.articles.isEmpty())
        }
    }

    /** Vérifie les limites du stockage Long sans perte de précision. */
    @Test
    fun `étant donné la limite de Long lorsquon publie alors le montant exact est accepté et le dépassement refusé`() = runTest {
        assertEquals(Long.MAX_VALUE, publierPrix("92233720368547758.07"))
        assertTrue(créerModèle(FausseSourceArticles())
            .validerPublication("Chemise", "Description", "92233720368547758.08", "Simons").containsKey("prix"))
    }

    class FausseSourceArticles : SourceArticles {
        val articles = mutableListOf<Article>()
        /** Retourne une copie des articles publiés pendant le scénario. */
        override suspend fun listerArticles(trierParPrix: Boolean): List<Article> = articles.toList()
        /** Retient exactement l'article reçu du modèle. */
        override suspend fun publierArticle(article: Article) { articles.add(article) }
        /** Retourne un historique d'annonces vide pour ces tests. */
        override suspend fun listerAnnonces(): List<Annonce> = emptyList()
    }
}
