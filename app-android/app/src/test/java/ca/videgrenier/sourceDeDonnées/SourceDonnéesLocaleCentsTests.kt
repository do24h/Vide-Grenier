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

    /** Crée un fichier conforme à l'ancien format avec des valeurs numériques en dollars. */
    fun créerAnciennesDonnées(): JSONObject = JSONObject().apply {
        put("articles", JSONArray().put(MontantsJsonTests().créerAncienArticle()))
        put("favoris", JSONArray().put(1L))
        put("panier", JSONArray().put(1L))
        put("solde", 12.5)
        put("montantEnAttente", 0.05)
        put("mouvements", JSONArray().put(JSONObject().put("titre", "Vente").put("montant", 0.29)
            .put("date", "2026-11-29").put("type", "VENTE")))
    }

    /** Exécute la source réelle sur un fichier temporaire ; seuls Context et AtomicFile sont remplacés. */
    suspend fun avecSourceLocale(données: JSONObject, scénario: suspend (SourceDonnéesLocale, () -> SourceDonnéesLocale) -> Unit) {
        val dossier = dossierTemporaire.newFolder()
        val fichier = dossier.resolve("vide_grenier.json")
        fichier.writeText(données.toString(), Charsets.UTF_8)
        val contexte = Mockito.mock(Context::class.java)
        Mockito.`when`(contexte.filesDir).thenReturn(dossier)
        Mockito.mockConstruction(AtomicFile::class.java) { atomique, _ ->
            Mockito.`when`(atomique.readFully()).thenAnswer { fichier.readBytes() }
            Mockito.`when`(atomique.startWrite()).thenAnswer { FileOutputStream(fichier) }
            Mockito.doAnswer { appel -> appel.getArgument<FileOutputStream>(0).close(); null }
                .`when`(atomique).finishWrite(Mockito.any(FileOutputStream::class.java))
        }.use {
            val recréer = { SourceDonnéesLocale(contexte, "Camille") }
            scénario(recréer(), recréer)
        }
    }

    /** Vérifie la lecture des prix anciens à travers les opérations publiques de la source. */
    @Test
    fun `étant donné un fichier ancien lorsquon lit le catalogue favoris et panier alors les montants sont des cents`() = runTest {
        avecSourceLocale(créerAnciennesDonnées()) { source, _ ->
            val article = source.listerArticles(false).single()
            assertEquals(1250L, article.prix)
            assertEquals(5L, article.prixLivraison)
            assertEquals(1999L, article.prixPrécédent)
            assertEquals(listOf(article), source.listerFavoris())
            assertEquals(listOf(article), source.listerPanier())
        }
    }

    /** Vérifie les anciens soldes et mouvements du portefeuille par la source réelle. */
    @Test
    fun `étant donné un ancien portefeuille lorsquon lit alors solde attente et mouvements sont convertis exactement`() = runTest {
        avecSourceLocale(créerAnciennesDonnées()) { source, _ ->
            assertEquals(1250L, source.obtenirPortefeuille().solde)
            assertEquals(5L, source.obtenirPortefeuille().montantEnAttente)
            assertEquals(29L, source.listerMouvements().single().montant)
        }
    }

    /** Vérifie la priorité des clés en cents et l'absence de double conversion après relecture. */
    @Test
    fun `étant donné un fichier mixte lorsquon relance la source alors les clés en cents restent prioritaires`() = runTest {
        val données = créerAnciennesDonnées().put("soldeCents", 2500L).put("montantEnAttenteCents", 0L)
        avecSourceLocale(données) { source, recréer ->
            assertEquals(2500L, source.obtenirPortefeuille().solde)
            assertEquals(0L, source.obtenirPortefeuille().montantEnAttente)
            assertEquals(2500L, recréer().obtenirPortefeuille().solde)
        }
    }

    /** Vérifie un transfert exact après migration et une nouvelle instance de la source. */
    @Test
    fun `étant donné un ancien solde lorsquon transfère un cent puis relance alors le solde vaut 1249 cents`() = runTest {
        avecSourceLocale(créerAnciennesDonnées()) { source, recréer ->
            source.enregistrerTransfert(Mouvement("", 1L, "2026-11-29", TypeMouvement.TRANSFERT))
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
        avecSourceLocale(créerAnciennesDonnées()) { source, recréer ->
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