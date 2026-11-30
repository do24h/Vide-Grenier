package ca.videgrenier.sourceDeDonnées

import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ca.videgrenier.domaine.erreur.ErreurDonnées
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SourceDonnéesLocaleTests {

    @get:Rule
    val dossierTemporaire = TemporaryFolder()

    private lateinit var source: SourceDonnéesLocale
    private lateinit var fichier: File

    @Before
    fun initialiser() {
        val contexteApplication =
            InstrumentationRegistry.getInstrumentation().targetContext

        val dossier = dossierTemporaire.newFolder()

        val contexte = object : ContextWrapper(contexteApplication) {
            override fun getFilesDir(): File = dossier
        }

        fichier = File(contexte.filesDir, "vide_grenier.json")
        source = SourceDonnéesLocale(contexte, "Vendeur")
    }

    @Test
    fun fichierJsonCorrompuProduitErreurImprévue() {
        fichier.writeText("JSON invalide")

        assertThrows(ErreurDonnées.Imprévue::class.java) {
            runBlocking {
                source.listerArticles(false)
            }
        }
    }

    @Test
    fun fichierIllisibleProduitErreurImprévue() {
        check(fichier.mkdir())

        assertThrows(ErreurDonnées.Imprévue::class.java) {
            runBlocking {
                source.listerArticles(false)
            }
        }
    }
}