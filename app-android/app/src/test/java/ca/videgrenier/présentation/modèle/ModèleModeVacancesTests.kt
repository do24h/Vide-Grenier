package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceDonnéesTest
import ca.videgrenier.sourceDeDonnées.SourceDonnéesBidon
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.mockito.Mockito

class ModèleModeVacancesTests {
    /** Crée un article associé au vendeur choisi. */
    fun créerArticle(vendeur: String, marque: String = "Simons") = Article(
        "Chemise", 2000L, Taille.M, Catégorie.HAUTS, État.BON, marque,
        Genre.UNISEXE, "Chemise bleue", vendeur, "Verdun", 40, 60, 500L
    )

    /** Prépare une source contenant un article personnel et celui d'un autre vendeur. */
    suspend fun créerSource(estActivé: Boolean): SourceDonnéesTest {
        val source = Mockito.mock(SourceDonnéesTest::class.java)
        Mockito.`when`(source.obtenirUtilisateurConnecté()).thenReturn(Utilisateur("Camille", null, estActivé))
        Mockito.`when`(source.listerArticles(false)).thenReturn(listOf(créerArticle("Camille", "Nike"), créerArticle("Sophie")))
        Mockito.`when`(source.listerFavoris()).thenReturn(emptyList())
        Mockito.`when`(source.listerPanier()).thenReturn(emptyList())
        return source
    }

    /** Vérifie la lecture de l'état du vendeur connecté. */
    @Test
    fun `étant donné des vacances activées lorsque le modèle lit létat alors il retourne vrai`() = runTest {
        Assert.assertTrue(ModèleModeVacancesStandard(créerSource(true)).obtenirÉtat())
    }

    /** Vérifie la transmission du choix à la source. */
    @Test
    fun `étant donné un choix lorsquon modifie létat alors la source reçoit chaque valeur`() = runTest {
        val source = créerSource(false)
        val modèle = ModèleModeVacancesStandard(source)
        modèle.modifierÉtat(true)
        modèle.modifierÉtat(false)
        Mockito.verify(source).modifierModeVacances(true)
        Mockito.verify(source).modifierModeVacances(false)
    }

    /** Vérifie la conservation de l'état par la source bidon. */
    @Test
    fun `étant donné la source bidon lorsquon active puis désactive alors les lectures retrouvent le choix`() = runTest {
        val modèle = ModèleModeVacancesStandard(SourceDonnéesBidon("Camille"))
        Assert.assertFalse(modèle.obtenirÉtat())
        modèle.modifierÉtat(true)
        Assert.assertTrue(modèle.obtenirÉtat())
        modèle.modifierÉtat(false)
        Assert.assertFalse(modèle.obtenirÉtat())
    }

    /** Vérifie que seul le vendeur connecté est masqué du catalogue. */
    @Test
    fun `étant donné un vendeur en vacances lorsque le catalogue charge alors les autres vendeurs restent visibles`() = runTest {
        val source = créerSource(true)
        Assert.assertEquals(listOf("Sophie"), ModèleCatalogueStandard(source, source, source, source).listerArticles().map { it.article.vendeur })
        Mockito.verify(source, Mockito.never()).retirerDuPanier(créerArticle("Camille", "Nike"))
        Mockito.verify(source, Mockito.never()).basculerFavori(créerArticle("Camille", "Nike"))
    }

    /** Vérifie que la recherche partage la règle du catalogue avec un mot-clé et un filtre. */
    @Test
    fun `étant donné les vacances lorsque la recherche filtre une chemise alors mon article reste masqué`() = runTest {
        val modèle = ModèleRechercheStandard(créerCatalogue())
        val résultat = modèle.rechercherArticles("chemise", FiltreCatalogue.ParCatégorie(Catégorie.HAUTS))
        Assert.assertEquals(listOf("Sophie"), résultat.map { it.article.vendeur })
    }

    /** Vérifie le retour des articles dans les deux modèles après désactivation. */
    @Test
    fun `étant donné des vacances lorsquon les désactive alors les articles réapparaissent sans être recréés`() = runTest {
        val source = créerSource(true)
        val catalogue = ModèleCatalogueStandard(source, source, source, source)
        val recherche = ModèleRechercheStandard(catalogue)
        Assert.assertEquals(1, catalogue.listerArticles().size)
        Assert.assertEquals(1, recherche.rechercherArticles("chemise").size)
        Mockito.`when`(source.obtenirUtilisateurConnecté()).thenReturn(Utilisateur("Camille", null, false))
        Assert.assertEquals(2, catalogue.listerArticles().size)
        Assert.assertEquals(2, recherche.rechercherArticles("chemise").size)
    }

    /** Vérifie que les filtres ne révèlent pas les marques des articles masqués. */
    @Test
    fun `étant donné les vacances lorsquon demande les marques alors les compteurs excluent mes articles`() = runTest {
        val résultat = créerCatalogue().listerValeursFiltre(CritèreClassement.MARQUE)
        Assert.assertEquals(listOf(ValeurFiltre(FiltreCatalogue.ParMarque("Simons"), 1)), résultat)
    }

    /** Vérifie un catalogue entièrement masqué. */
    @Test
    fun `étant donné uniquement mes articles et les vacances lorsque je recherche alors le résultat est vide`() = runTest {
        val source = créerSource(true)
        Mockito.`when`(source.listerArticles(false)).thenReturn(listOf(créerArticle("Camille")))
        Assert.assertTrue(ModèleRechercheStandard(ModèleCatalogueStandard(source, source, source, source)).rechercherArticles("chemise").isEmpty())
    }

    /** Vérifie la propagation d'une erreur de sauvegarde vers le présentateur. */
    @Test
    fun `étant donné une erreur de source lorsquon sauvegarde alors lerreur est propagée`() = runTest {
        val source = créerSource(false)
        val erreur = IllegalStateException()
        Mockito.`when`(source.modifierModeVacances(true)).thenThrow(erreur)
        try {
            ModèleModeVacancesStandard(source).modifierÉtat(true)
            Assert.fail()
        } catch (erreurReçue: IllegalStateException) {
            Assert.assertSame(erreur, erreurReçue)
        }
    }
    /** Injecte les interfaces actuelles dans le catalogue utilisé par les tests d'exclusion. */
    suspend fun créerCatalogue(): ModèleCatalogueStandard {
        val source = créerSource(true)
        return ModèleCatalogueStandard(source, source, source, source)
    }
}
