package ca.videgrenier.présentation

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test

class FormateurMontantTests {
    /** Vérifie la conversion de 2500 cents sans symbole monétaire dans le formateur. */
    @Test
    fun `étant donné 2500 cents lorsquon formate en français alors on obtient 25 virgule 00`() {
        assertEquals("25,00", FormateurMontant.formater(2500L, Locale.FRANCE))
    }

    /** Vérifie le maintien du zéro avant une fraction de dollar. */
    @Test
    fun `étant donné 5 cents lorsquon formate en français alors on obtient 0 virgule 05`() {
        assertEquals("0,05", FormateurMontant.formater(5L, Locale.FRANCE))
    }

    /** Vérifie les deux décimales pour un montant nul. */
    @Test
    fun `étant donné zéro cent lorsquon formate en français alors on obtient 0 virgule 00`() {
        assertEquals("0,00", FormateurMontant.formater(0L, Locale.FRANCE))
    }

    /** Vérifie la plus petite unité positive. */
    @Test
    fun `étant donné un cent lorsquon formate alors il reste un cent`() {
        assertEquals("0,01", FormateurMontant.formater(1L, Locale.FRANCE))
    }

    /** Vérifie un montant juste inférieur à un dollar. */
    @Test
    fun `étant donné 99 cents lorsquon formate alors aucun arrondi ne crée un dollar`() {
        assertEquals("0,99", FormateurMontant.formater(99L, Locale.FRANCE))
    }

    /** Vérifie le séparateur décimal anglais. */
    @Test
    fun `étant donné 2500 cents lorsquon formate en anglais alors le séparateur est un point`() {
        assertEquals("25.00", FormateurMontant.formater(2500L, Locale.US))
    }

    /** Vérifie le séparateur décimal espagnol. */
    @Test
    fun `étant donné 5 cents lorsquon formate en espagnol alors le séparateur est une virgule`() {
        assertEquals("0,05", FormateurMontant.formater(5L, Locale.forLanguageTag("es-ES")))
    }

    /** Vérifie le signe et la précision d'un mouvement négatif. */
    @Test
    fun `étant donné moins 5 cents lorsquon formate alors le signe est conservé`() {
        assertEquals("-0,05", FormateurMontant.formater(-5L, Locale.FRANCE))
    }

    /** Vérifie une valeur dépassant la précision entière exacte d'un Double. */
    @Test
    fun `étant donné un grand montant lorsquon formate alors le dernier cent reste exact`() {
        val montant = FormateurMontant.formater(9007199254740993L, Locale.FRANCE)
            .replace("\u202f", "").replace("\u00a0", "")
        assertEquals("90071992547409,93", montant)
    }

    /** Vérifie les trois exemples du ticket avec la ressource française réellement utilisée par les écrans. */
    @Test
    fun `étant donné les exemples du ticket lorsquon applique la ressource française alors les montants incluent le dollar`() {
        assertEquals("25,00 $", formaterPrixAffiché(2500L, Locale.FRANCE, "values"))
        assertEquals("0,05 $", formaterPrixAffiché(5L, Locale.FRANCE, "values"))
        assertEquals("0,00 $", formaterPrixAffiché(0L, Locale.FRANCE, "values"))
    }

    /** Vérifie le symbole avant le montant dans les ressources anglaises. */
    @Test
    fun `étant donné les ressources anglaises lorsquon affiche 2500 cents alors on obtient dollar 25 point 00`() {
        assertEquals("$25.00", formaterPrixAffiché(2500L, Locale.US, "values-en"))
    }

    /** Vérifie les trois exemples avec les ressources espagnoles. */
    @Test
    fun `étant donné les ressources espagnoles lorsquon affiche les exemples alors le dollar suit le montant`() {
        val langue = Locale.forLanguageTag("es-ES")
        assertEquals("25,00 $", formaterPrixAffiché(2500L, langue, "values-es"))
        assertEquals("0,05 $", formaterPrixAffiché(5L, langue, "values-es"))
        assertEquals("0,00 $", formaterPrixAffiché(0L, langue, "values-es"))
    }

    /** Lit la ressource de prix du projet pour vérifier le montant final sans dépendre d'Android. */
    fun formaterPrixAffiché(cents: Long, langue: Locale, dossierLangue: String): String {
        val cheminRelatif = "src/main/res/$dossierLangue/strings.xml"
        val fichier = listOf(File(cheminRelatif), File("app", cheminRelatif)).first { it.isFile }
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(fichier)
        val textes = document.getElementsByTagName("string")
        val ressource = (0 until textes.length).map { textes.item(it) }
            .single { it.attributes.getNamedItem("name").nodeValue == "format_prix_article" }
            .textContent
        return String.format(langue, ressource, FormateurMontant.formater(cents, langue))
    }
}
