package ca.videgrenier.présentation

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Seul endroit où un montant en cents redevient un nombre à afficher.
 * Le symbole « $ » vient des strings de chaque écran.
 */
object FormateurMontant {

    /** 2500 → « 25,00 » en français, « 25.00 » en anglais. */
    public fun formater(cents: Long, langue: Locale): String =
        NumberFormat.getNumberInstance(langue).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(BigDecimal.valueOf(cents, 2))
}