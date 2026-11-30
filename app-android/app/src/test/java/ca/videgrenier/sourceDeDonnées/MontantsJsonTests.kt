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
    fun créerArticle() = Article("Chemise", 1250L, Taille.M, Catégorie.HAUTS, État.BON,
        "Simons", Genre.UNISEXE, "Chemise bleue", "Camille", "Verdun", 40, 60, 5L, 1999L)

    /** Crée les anciennes clés numériques à partir d'un article complet. */
    fun créerAncienArticle(): JSONObject = ConvertisseurArticleJson.convertirEnJson(créerArticle(), 1L).apply {
        remove("prixCents")
        remove("prixLivraisonCents")
        remove("prixPrecedentCents")
        put("prix", 12.5)
        put("prixLivraison", 0.05)
        put("prixPrecedent", 19.99)
    }

    /** Vérifie les anciennes valeurs réellement stockées comme nombres JSON. */
    @Test
    fun `étant donné des anciens Double lorsquon lit les montants alors les cents sont exacts`() {
        for ((dollars, cents) in listOf(0.0 to 0L, 0.05 to 5L, 0.29 to 29L, 12.5 to 1250L, 19.99 to 1999L)) {
            val objet = JSONObject(JSONObject().put("prix", dollars).toString())
            assertEquals(cents, MontantsJson.lireCents(objet, "prixCents", "prix"))
        }
    }

    /** Vérifie l'élimination du résidu de l'ancienne addition flottante. */
    @Test
    fun `étant donné un ancien calcul de 0 point 1 plus 0 point 2 lorsquon lit alors on retrouve 30 cents`() {
        val objet = JSONObject().put("prix", 0.1 + 0.2)
        assertEquals(30L, MontantsJson.lireCents(objet, "prixCents", "prix"))
    }

    /** Vérifie que les nouvelles clés priment sur les anciennes. */
    @Test
    fun `étant donné des clés anciennes et nouvelles lorsquon lit alors les cents ont priorité`() {
        val objet = JSONObject().put("prixCents", 2500L).put("prix", 99.99)
        assertEquals(2500L, MontantsJson.lireCents(objet, "prixCents", "prix"))
    }

    /** Vérifie l'absence de nouvelle multiplication par cent et la préservation d'un Long précis. */
    @Test
    fun `étant donné un montant déjà en cents lorsquon lit alors il nest pas reconverti`() {
        for (cents in listOf(0L, 5L, 2500L, 9007199254740993L, Long.MAX_VALUE)) {
            assertEquals(cents, MontantsJson.lireCents(JSONObject().put("prixCents", cents), "prixCents", "prix"))
        }
    }

    /** Vérifie les montants facultatifs absents ou explicitement nuls. */
    @Test
    fun `étant donné des montants absents ou nuls lorsquon lit alors on retourne null`() {
        assertNull(MontantsJson.lireCents(JSONObject(), "prixCents", "prix"))
        assertNull(MontantsJson.lireCents(JSONObject().put("prixCents", JSONObject.NULL).put("prix", JSONObject.NULL), "prixCents", "prix"))
        assertEquals(1250L, MontantsJson.lireCents(JSONObject().put("prixCents", JSONObject.NULL).put("prix", 12.5), "prixCents", "prix"))
    }

    /** Vérifie la règle explicite HALF_UP sur les anciennes fractions de cent. */
    @Test
    fun `étant donné une ancienne fraction de cent lorsquon migre alors HALF_UP est respecté`() {
        assertEquals(101L, MontantsJson.lireCents(JSONObject().put("prix", 1.005), "prixCents", "prix"))
        assertEquals(-101L, MontantsJson.lireCents(JSONObject().put("prix", -1.005), "prixCents", "prix"))
    }

    /** Vérifie qu'un dépassement de Long ne devient pas un montant tronqué. */
    @Test(expected = ArithmeticException::class)
    fun `étant donné un ancien montant trop grand lorsquon migre alors le dépassement est refusé`() {
        MontantsJson.lireCents(JSONObject().put("prix", "92233720368547758.08"), "prixCents", "prix")
    }

    /** Vérifie les trois montants de l'article migré depuis un fichier ancien. */
    @Test
    fun `étant donné un article ancien lorsquon le reconstruit alors prix livraison et ancien prix sont convertis`() {
        assertEquals(créerArticle(), ConvertisseurArticleJson.convertirEnArticle(JSONObject(créerAncienArticle().toString())))
    }

    /** Vérifie qu'une nouvelle écriture ne réintroduit aucune clé en dollars. */
    @Test
    fun `étant donné un article en cents lorsquon écrit puis relit alors les montants restent identiques`() {
        val objet = ConvertisseurArticleJson.convertirEnJson(créerArticle(), 1L)
        assertFalse(objet.has("prix"))
        assertFalse(objet.has("prixLivraison"))
        assertFalse(objet.has("prixPrecedent"))
        assertEquals(1250L, objet.getLong("prixCents"))
        assertEquals(créerArticle(), ConvertisseurArticleJson.convertirEnArticle(JSONObject(objet.toString())))
    }

    /** Vérifie les anciens mouvements du portefeuille. */
    @Test
    fun `étant donné un ancien mouvement lorsquon le lit puis le réécrit alors son montant devient entier`() {
        val objet = JSONObject().put("titre", "Vente").put("montant", 12.5).put("date", "2026-11-29").put("type", "VENTE")
        val mouvement = ConvertisseurMouvementJson.convertirEnMouvement(objet)
        assertEquals(Mouvement("Vente", 1250L, "2026-11-29", TypeMouvement.VENTE), mouvement)
        val nouveau = ConvertisseurMouvementJson.convertirEnJson(mouvement)
        assertEquals(1250L, nouveau.getLong("montantCents"))
        assertFalse(nouveau.has("montant"))
    }
}
