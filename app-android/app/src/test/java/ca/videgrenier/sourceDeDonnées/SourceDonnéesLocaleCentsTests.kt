package ca.videgrenier.sourceDeDonnées

import android.content.Context
import android.util.AtomicFile
import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.TypeMouvement
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito
import java.io.FileOutputStream
import ca.videgrenier.domaine.entité.État
import ca.videgrenier.domaine.erreur.ErreurDonnées

class SourceDonnéesLocaleCentsTests {
    @get:Rule
    val dossierTemporaire = TemporaryFolder()

    /** Crée un fichier local contenant des montants en cents. */
    fun créerDonnéesEnCents(): JSONObject = JSONObject().apply {
        put(
            "articles",
            JSONArray().put(
                ConvertisseurArticleJson.convertirEnJson(
                    MontantsJsonTests().créerArticle(), 1L
                )
            )
        )
        put("favoris", JSONArray().put(1L))
        put("panier", JSONArray().put(1L))
        put("soldeCents", 1250L)
        put("montantEnAttenteCents", 5L)
        put(
            "mouvements",
            JSONArray().put(
                JSONObject()
                    .put("titre", "Vente")
                    .put("montantCents", 29L)
                    .put("date", "2026-11-29")
                    .put("type", "VENTE")
            )
        )
    }

    /** Exécute la source réelle sur un fichier temporaire ; seuls Context et AtomicFile sont remplacés. */
    suspend fun avecSourceLocale(
        données: JSONObject,
        scénario: suspend (SourceDonnéesLocale, () -> SourceDonnéesLocale) -> Unit
    ) {
        val dossier = dossierTemporaire.newFolder()
        val fichier = dossier.resolve("vide_grenier.json")
        fichier.writeText(données.toString(), Charsets.UTF_8)
        val contexte = Mockito.mock(Context::class.java)
        Mockito.`when`(contexte.filesDir).thenReturn(dossier)

        Mockito.mockConstruction(AtomicFile::class.java) { atomique, _ ->
            Mockito.`when`(atomique.readFully()).thenAnswer { fichier.readBytes() }
            Mockito.`when`(atomique.startWrite()).thenAnswer { FileOutputStream(fichier) }
            Mockito.doAnswer { appel ->
                appel.getArgument<FileOutputStream>(0).close()
                null
            }.`when`(atomique).finishWrite(Mockito.any(FileOutputStream::class.java))
        }.use {
            val recréer = { SourceDonnéesLocale(contexte, "Camille") }
            scénario(recréer(), recréer)
        }
    }

    /** Vérifie la conservation des prix en cents dans le catalogue, les favoris et le panier. */
    @Test
    fun `étant donné un fichier en cents lorsquon lit le catalogue favoris et panier alors les montants restent identiques`() = runTest {
        avecSourceLocale(créerDonnéesEnCents()) { source, _ ->
            val article = source.listerArticles(false).single()
            assertEquals(1250L, article.prix)
            assertEquals(5L, article.prixLivraison)
            assertEquals(1999L, article.prixPrécédent)
            assertEquals(listOf(article), source.listerFavoris())
            assertEquals(listOf(article), source.listerPanier())
        }
    }

    /** Vérifie la conservation des montants du portefeuille. */
    @Test
    fun `étant donné un portefeuille en cents lorsquon lit alors les montants restent identiques`() = runTest {
        avecSourceLocale(créerDonnéesEnCents()) { source, _ ->
            assertEquals(1250L, source.obtenirPortefeuille().solde)
            assertEquals(5L, source.obtenirPortefeuille().montantEnAttente)
            assertEquals(29L, source.listerMouvements().single().montant)
        }
    }

    /** Vérifie que les anciennes clés du portefeuille sont ignorées. */
    @Test
    fun `étant donné un fichier mixte lorsquon relance la source alors seules les clés en cents sont lues`() = runTest {
        val données = créerDonnéesEnCents()
            .put("soldeCents", 2500L)
            .put("montantEnAttenteCents", 0L)
            .put("solde", 99.99)
            .put("montantEnAttente", 12.5)

        avecSourceLocale(données) { source, recréer ->
            assertEquals(2500L, source.obtenirPortefeuille().solde)
            assertEquals(0L, source.obtenirPortefeuille().montantEnAttente)
            assertEquals(2500L, recréer().obtenirPortefeuille().solde)
        }
    }

    /** Vérifie un transfert exact et la conservation du solde après redémarrage. */
    @Test
    fun `étant donné un solde en cents lorsquon transfère un cent puis relance alors le solde vaut 1249 cents`() = runTest {
        avecSourceLocale(créerDonnéesEnCents()) { source, recréer ->
            source.enregistrerTransfert(
                Mouvement("", 1L, "2026-11-29", TypeMouvement.TRANSFERT)
            )

            val relancée = recréer()

            assertEquals(1249L, relancée.obtenirPortefeuille().solde)
            assertEquals(5L, relancée.obtenirPortefeuille().montantEnAttente)
            assertEquals(listOf(1L, 29L), relancée.listerMouvements().map { it.montant })
            assertEquals(1250L, relancée.listerArticles(false).single().prix)
        }
    }

    /** Vérifie que le mode vacances reste enregistré après la recréation de la source. */
    @Test
    fun `le mode vacances est conservé après redémarrage`() = runTest {
        avecSourceLocale(créerDonnéesEnCents()) { source, recréer ->
            assertFalse(source.obtenirUtilisateurConnecté().modeVacances)

            source.modifierModeVacances(true)

            val relancée = recréer()
            assertTrue(relancée.obtenirUtilisateurConnecté().modeVacances)

            relancée.modifierModeVacances(false)

            assertFalse(recréer().obtenirUtilisateurConnecté().modeVacances)
        }
    }

    /** Vérifie la lecture d'un état connu dans le fichier local. */
    @Test
    fun `étant donné un état connu lorsquon lit alors létat est conservé`() = runTest {
        val données = créerAnciennesDonnées()
        données.getJSONArray("articles")
            .getJSONObject(0)
            .put("etat", "TRÈS_BON")

        avecSourceLocale(données) { source, _ ->
            val article = source.listerArticles(false).single()
            assertEquals(État.TRÈS_BON, article.état)
        }
    }

    /** Vérifie qu'un état inconnu provoque une erreur imprévue. */
    @Test
    fun `étant donné un état inconnu lorsquon lit alors une erreur imprévue est levée`() = runTest {
        val données = créerAnciennesDonnées()
        données.getJSONArray("articles")
            .getJSONObject(0)
            .put("etat", "INCONNU")

        avecSourceLocale(données) { source, _ ->
            try {
                source.listerArticles(false)
                fail("Une erreur imprévue était attendue")
            } catch (erreur: ErreurDonnées.Imprévue) {
                assertNotNull(erreur)
            }
        }
    }
}