package ca.videgrenier.sourceDeDonnées

import ca.videgrenier.domaine.entité.Article
import ca.videgrenier.domaine.entité.Catégorie
import ca.videgrenier.domaine.entité.Genre
import ca.videgrenier.domaine.entité.Mouvement
import ca.videgrenier.domaine.entité.Taille
import ca.videgrenier.domaine.entité.TypeMouvement
import ca.videgrenier.domaine.entité.État
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class MontantsJsonTests {

    /** Crée un article complet dans le format actuel. */
    fun créerArticle() = Article(
        "Chemise", 1250L, Taille.M, Catégorie.HAUTS, État.BON,
        "Simons", Genre.UNISEXE, "Chemise bleue", "Camille",
        "Verdun", 40, 60, 5L, 1999L
    )

    /** Vérifie que les anciennes clés sont ignorées. */
    @Test
    fun `étant donné des clés anciennes et nouvelles lorsquon lit alors seuls les cents sont lus`() {
        val objet = JSONObject()
            .put("prixCents", 2500L)
            .put("prix", 99.99)

        assertEquals(2500L, MontantsJson.lireCents(objet, "prixCents"))
        assertNull(MontantsJson.lireCents(JSONObject().put("prix", 12.5), "prixCents"))
    }

    /** Vérifie la conservation des montants en cents. */
    @Test
    fun `étant donné un montant déjà en cents lorsquon lit alors il nest pas reconverti`() {
        for (cents in listOf(0L, 5L, 2500L, 9007199254740993L, Long.MAX_VALUE)) {
            assertEquals(
                cents,
                MontantsJson.lireCents(
                    JSONObject().put("prixCents", cents),
                    "prixCents"
                )
            )
        }
    }

    /** Vérifie les montants facultatifs absents ou explicitement nuls. */
    @Test
    fun `étant donné des montants absents ou nuls lorsquon lit alors on retourne null`() {
        assertNull(MontantsJson.lireCents(JSONObject(), "prixCents"))

        assertNull(
            MontantsJson.lireCents(
                JSONObject().put("prixCents", JSONObject.NULL),
                "prixCents"
            )
        )

        assertNull(
            MontantsJson.lireCents(
                JSONObject().put("prixCents", JSONObject.NULL).put("prix", 12.5),
                "prixCents"
            )
        )
    }

    /** Vérifie que les montants de l'article restent identiques. */
    @Test
    fun `étant donné un article en cents lorsquon écrit puis relit alors les montants restent identiques`() {
        val objet = ConvertisseurArticleJson.convertirEnJson(créerArticle(), 1L)

        assertFalse(objet.has("prix"))
        assertFalse(objet.has("prixLivraison"))
        assertFalse(objet.has("prixPrecedent"))

        assertEquals(1250L, objet.getLong("prixCents"))
        assertEquals(5L, objet.getLong("prixLivraisonCents"))
        assertEquals(1999L, objet.getLong("prixPrecedentCents"))

        assertEquals(
            créerArticle(),
            ConvertisseurArticleJson.convertirEnArticle(JSONObject(objet.toString()))
        )
    }

    /** Vérifie la conservation du montant d'un mouvement du portefeuille. */
    @Test
    fun `étant donné un mouvement en cents lorsquon écrit puis relit alors son montant reste identique`() {
        val mouvement = Mouvement(
            "Vente", 1250L, "2026-11-29", TypeMouvement.VENTE
        )

        val objet = ConvertisseurMouvementJson.convertirEnJson(mouvement)

        assertEquals(1250L, objet.getLong("montantCents"))
        assertFalse(objet.has("montant"))

        assertEquals(
            mouvement,
            ConvertisseurMouvementJson.convertirEnMouvement(JSONObject(objet.toString()))
        )
    }
}