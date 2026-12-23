package ca.videgrenier.présentation.modèle

import ca.videgrenier.sourceDeDonnées.SourcePortefeuille
import ca.videgrenier.sourceDeDonnées.SourceUtilisateurs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.Mockito

class ModèleProfilTests {

    /** Crée un profil avec la photo donnée. */
    private fun créerProfil(photo: String?) =
        ProfilUtilisateur(
            prénom = "Camille",
            photo = photo,
            solde = 4800L,
            modeVacances = false
        )

    /** Vérifie que la photo d'une URL est demandée à la source avec cette URL. */
    @Test
    fun `étant donné une photo distante lorsque le modèle obtient la photo alors la source la télécharge`() = runTest {
        val utilisateurs = Mockito.mock(SourceUtilisateurs::class.java)
        val octets = byteArrayOf(1, 2, 3)
        Mockito.`when`(utilisateurs.obtenirPhoto("https://exemple.com/photo.jpg")).thenReturn(octets)
        val modèle = ModèleProfilStandard(utilisateurs, Mockito.mock(SourcePortefeuille::class.java))

        val résultat = modèle.obtenirPhoto(créerProfil("https://exemple.com/photo.jpg"))

        assertArrayEquals(octets, résultat)
    }

    /** Vérifie que sans photo, aucune requête n'est envoyée. */
    @Test
    fun `étant donné un profil sans photo lorsque le modèle obtient la photo alors aucune requête n'est envoyée`() = runTest {
        val utilisateurs = Mockito.mock(SourceUtilisateurs::class.java)
        val modèle = ModèleProfilStandard(utilisateurs, Mockito.mock(SourcePortefeuille::class.java))

        val résultat = modèle.obtenirPhoto(créerProfil(null))

        assertNull(résultat)
        Mockito.verify(utilisateurs, Mockito.never()).obtenirPhoto(Mockito.anyString())
    }

    /** Vérifie qu'une adresse vide est traitée comme l'absence de photo. */
    @Test
    fun `étant donné une photo vide lorsque le modèle obtient la photo alors aucune requête n'est envoyée`() = runTest {
        val utilisateurs = Mockito.mock(SourceUtilisateurs::class.java)
        val modèle = ModèleProfilStandard(utilisateurs, Mockito.mock(SourcePortefeuille::class.java))

        val résultat = modèle.obtenirPhoto(créerProfil("  "))

        assertNull(résultat)
        Mockito.verify(utilisateurs, Mockito.never()).obtenirPhoto(Mockito.anyString())
    }
}