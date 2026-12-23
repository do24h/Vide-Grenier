package ca.videgrenier.présentation.modèle

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.Utilisateur
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.sourceDeDonnées.SourceArticles
import ca.videgrenier.sourceDeDonnées.SourceFavoris
import ca.videgrenier.sourceDeDonnées.SourcePanier
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.mockito.Mockito

class ModèleModeVacancesTests {

    fun créerArticle(vendeur: String, marque: String = "Simons") = Article(
        "Chemise", 2000L, Taille.M, Catégorie.HAUTS, État.BON, marque,
        Genre.UNISEXE, "Chemise bleue", vendeur, "Verdun", 40, 60, 500L
    )

    private suspend fun créerSources(estActivé: Boolean): SourcesCatalogue {
        val articles = Mockito.mock(SourceArticles::class.java)
        val favoris = Mockito.mock(SourceFavoris::class.java)
        val panier = Mockito.mock(SourcePanier::class.java)
        val utilisateurs = Mockito.mock(SourceUtilisateurs::class.java)

        Mockito.`when`(utilisateurs.obtenirUtilisateurConnecté())
            .thenReturn(Utilisateur("Camille", null, estActivé))

        Mockito.`when`(articles.listerArticles(false))
            .thenReturn(listOf(créerArticle("Camille", "Nike"), créerArticle("Sophie")))

        Mockito.`when`(favoris.listerFavoris()).thenReturn(emptyList())
        Mockito.`when`(panier.listerPanier()).thenReturn(emptyList())

        return SourcesCatalogue(articles, favoris, panier, utilisateurs)
    }

    @Test
    fun `étant donné des vacances activées lorsque le modèle lit létat alors il retourne vrai`() = runTest {
        val sources = créerSources(true)

        Assert.assertTrue(
            ModèleModeVacancesStandard(sources.utilisateurs).obtenirÉtat()
        )
    }

    @Test
    fun `étant donné un choix lorsquon modifie létat alors la source reçoit chaque valeur`() = runTest {
        val sources = créerSources(false)
        val modèle = ModèleModeVacancesStandard(sources.utilisateurs)

        modèle.modifierÉtat(true)
        modèle.modifierÉtat(false)

        Mockito.verify(sources.utilisateurs).modifierModeVacances(true)
        Mockito.verify(sources.utilisateurs).modifierModeVacances(false)
    }

    @Test
    fun `étant donné la source bidon lorsquon active puis désactive alors les lectures retrouvent le choix`() = runTest {
        val utilisateurs = ca.videgrenier.sourceDeDonnées.SourceDonnéesBidon("Camille")

        val modèle = ModèleModeVacancesStandard(utilisateurs)

        Assert.assertFalse(modèle.obtenirÉtat())
        modèle.modifierÉtat(true)
        Assert.assertTrue(modèle.obtenirÉtat())
        modèle.modifierÉtat(false)
        Assert.assertFalse(modèle.obtenirÉtat())
    }

    @Test
    fun `étant donné un vendeur en vacances lorsque le catalogue charge alors les autres vendeurs restent visibles`() = runTest {
        val sources = créerSources(true)
        val catalogue = sources.créerCatalogue()

        Assert.assertEquals(
            listOf("Sophie"),
            catalogue.listerArticles().map { it.article.vendeur }
        )

        Mockito.verify(sources.panier, Mockito.never())
            .retirerDuPanier(créerArticle("Camille", "Nike"))

        Mockito.verify(sources.favoris, Mockito.never())
            .basculerFavori(créerArticle("Camille", "Nike"))
    }

    @Test
    fun `étant donné les vacances lorsque la recherche filtre une chemise alors mon article reste masqué`() = runTest {
        val catalogue = créerSources(true).créerCatalogue()
        val modèle = ModèleRechercheStandard(catalogue)

        val résultat = modèle.rechercherArticles(
            "chemise",
            FiltreCatalogue.ParCatégorie(Catégorie.HAUTS)
        )

        Assert.assertEquals(
            listOf("Sophie"),
            résultat.map { it.article.vendeur }
        )
    }

    @Test
    fun `étant donné des vacances lorsquon les désactive alors les articles réapparaissent sans être recréés`() = runTest {
        val sources = créerSources(true)
        val catalogue = sources.créerCatalogue()
        val recherche = ModèleRechercheStandard(catalogue)

        Assert.assertEquals(1, catalogue.listerArticles().size)
        Assert.assertEquals(1, recherche.rechercherArticles("chemise").size)

        Mockito.`when`(sources.utilisateurs.obtenirUtilisateurConnecté())
            .thenReturn(Utilisateur("Camille", null, false))

        Assert.assertEquals(2, catalogue.listerArticles().size)
        Assert.assertEquals(2, recherche.rechercherArticles("chemise").size)
    }

    @Test
    fun `étant donné les vacances lorsquon demande les marques alors les compteurs excluent mes articles`() = runTest {
        val catalogue = créerSources(true).créerCatalogue()

        val résultat = catalogue.listerValeursFiltre(CritèreClassement.MARQUE)

        Assert.assertEquals(
            listOf(ValeurFiltre(FiltreCatalogue.ParMarque("Simons"), 1)),
            résultat
        )
    }

    @Test
    fun `étant donné uniquement mes articles et les vacances lorsque je recherche alors le résultat est vide`() = runTest {
        val sources = créerSources(true)

        Mockito.`when`(sources.articles.listerArticles(false))
            .thenReturn(listOf(créerArticle("Camille")))

        val modèle = ModèleRechercheStandard(sources.créerCatalogue())

        Assert.assertTrue(modèle.rechercherArticles("chemise").isEmpty())
    }

    @Test
    fun `étant donné une erreur de source lorsquon sauvegarde alors lerreur est propagée`() = runTest {
        val sources = créerSources(false)
        val erreur = IllegalStateException()

        Mockito.`when`(sources.utilisateurs.modifierModeVacances(true))
            .thenThrow(erreur)

        try {
            ModèleModeVacancesStandard(sources.utilisateurs).modifierÉtat(true)
            Assert.fail()
        } catch (erreurReçue: IllegalStateException) {
            Assert.assertSame(erreur, erreurReçue)
        }
    }

    private data class SourcesCatalogue(
        val articles: SourceArticles,
        val favoris: SourceFavoris,
        val panier: SourcePanier,
        val utilisateurs: SourceUtilisateurs
    ) {
        fun créerCatalogue() = ModèleCatalogueStandard(
            articles,
            favoris,
            panier,
            utilisateurs
        )
    }
}
