package ca.videgrenier.sourceDeDonnées.http

import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ConvertisseurUtilisateurApiTests {

    @Test
    fun `un utilisateur avec une photo est correctement converti`() {
        val corps = """{"id":1,"prenom":"Emma","photo":"https://exemple.com/photo.jpg"}"""

        val utilisateur = ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)

        assertEquals("Emma", utilisateur.prénom)
        assertEquals("https://exemple.com/photo.jpg", utilisateur.photo)
        assertFalse(utilisateur.modeVacances)
    }

    @Test
    fun `une photo nulle reste nulle`() {
        val corps = """{"id":1,"prenom":"Emma","photo":null}"""

        val utilisateur = ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)

        assertNull(utilisateur.photo)
    }

    @Test
    fun `une photo absente reste nulle`() {
        val corps = """{"id":1,"prenom":"Emma"}"""

        val utilisateur = ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)

        assertNull(utilisateur.photo)
    }

    @Test
    fun `le mode vacances activé est conservé`() {
        val corps = """{"id":1,"prenom":"Emma","photo":null}"""

        val utilisateur = ConvertisseurUtilisateurApi.lireUtilisateur(corps, true)

        assertTrue(utilisateur.modeVacances)
    }

    @Test
    fun `un prénom absent produit une exception JSON`() {
        val corps = """{"id":1,"photo":null}"""

        assertThrows(JSONException::class.java) {
            ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)
        }
    }

    @Test
    fun `un prénom nul produit une exception JSON`() {
        val corps = """{"id":1,"prenom":null}"""

        assertThrows(JSONException::class.java) {
            ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)
        }
    }

    @Test
    fun `un JSON invalide produit une exception JSON`() {
        val corps = "JSON invalide"

        assertThrows(JSONException::class.java) {
            ConvertisseurUtilisateurApi.lireUtilisateur(corps, false)
        }
    }
}