package ca.videgrenier.présentation.carte

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentCarteBinding
import ca.videgrenier.présentation.afficherSnackbarErreur
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import android.view.WindowManager

/**
 * Écran de saisie d'une carte bancaire simulée.
 * Le fragment transmet la saisie au présentateur et ne garde jamais le numéro.
 */
class FragmentCarte : Fragment(R.layout.fragment_carte), ContratCarte.Vue {

    private var liaison: FragmentCarteBinding? = null
    private var présentateur: ContratCarte.Présentateur? = null
    private var miseEnFormeEnCours = false

    /** Prépare les champs et transmet chaque événement au présentateur. */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val liaisonCréée = FragmentCarteBinding.bind(view)
        liaison = liaisonCréée
        val présentateurCréé = FabriqueDépendances.créerPrésentateurCarte(this)
        présentateur = présentateurCréé

        liaisonCréée.retourCarte.setOnClickListener { findNavController().navigateUp() }

        mettreEnForme(liaisonCréée.saisieNumeroCarte, ::formaterNuméro)
        mettreEnForme(liaisonCréée.saisieExpirationCarte, ::formaterExpiration)
        liaisonCréée.saisieCvcCarte.doAfterTextChanged { transmettreSaisie() }

        surSortieDuChamp(liaisonCréée.saisieNumeroCarte, ChampCarte.NUMÉRO)
        surSortieDuChamp(liaisonCréée.saisieExpirationCarte, ChampCarte.EXPIRATION)
        surSortieDuChamp(liaisonCréée.saisieCvcCarte, ChampCarte.CVC)

        liaisonCréée.boutonPayerCarte.setOnClickListener {
            présentateurCréé.traiterPaiementCarte(numéro(), expiration(), cvc())
        }
    }

    override fun afficherErreurNuméro(message: Int?) {
        liaison?.champNumeroCarte?.error = message?.let(::getString)
    }

    override fun afficherErreurExpiration(message: Int?) {
        liaison?.champExpirationCarte?.error = message?.let(::getString)
    }

    override fun afficherErreurCvc(message: Int?) {
        liaison?.champCvcCarte?.error = message?.let(::getString)
    }

    override fun activerBoutonPayer(actif: Boolean) {
        liaison?.boutonPayerCarte?.isEnabled = actif
    }

    /** Confirme le paiement simulé, puis efface la carte saisie. */
    override fun afficherCarteAcceptée(quatreDerniersChiffres: String) {
        liaison?.apply {
            saisieNumeroCarte.text?.clear()
            saisieExpirationCarte.text?.clear()
            saisieCvcCarte.text?.clear()
            boutonPayerCarte.isEnabled = false
            confirmationCarte.text = getString(R.string.carte_acceptee, quatreDerniersChiffres)
            confirmationCarte.visibility = View.VISIBLE
        }
    }

    /** Affiche le message d'une erreur du domaine en bas de l'écran. */
    override fun afficherMessageErreur(message: Int) = afficherSnackbarErreur(message)

    /** Empêche les captures d'écran et l'aperçu dans les applications récentes pendant la saisie. */
    override fun onResume() {
        super.onResume()
        requireActivity().window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    /** Rétablit les captures d'écran en quittant l'écran de la carte. */
    override fun onPause() {
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        super.onPause()
    }

    /** Libère le présentateur et la liaison. */
    override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        liaison = null
        super.onDestroyView()
    }

    /** Remet en forme le texte du champ à chaque frappe, puis prévient le présentateur. */
    private fun mettreEnForme(champ: EditText, formater: (String) -> String) {
        champ.doAfterTextChanged { texte ->
            if (miseEnFormeEnCours) return@doAfterTextChanged
            val formaté = formater(texte?.toString().orEmpty())
            if (formaté != texte?.toString()) {
                miseEnFormeEnCours = true
                champ.setText(formaté)
                champ.setSelection(formaté.length)
                miseEnFormeEnCours = false
            }
            transmettreSaisie()
        }
    }

    /** Prévient le présentateur quand l'utilisatrice quitte un champ. */
    private fun surSortieDuChamp(champ: EditText, champCarte: ChampCarte) {
        champ.setOnFocusChangeListener { _, aLeFocus ->
            if (!aLeFocus) {
                présentateur?.traiterFinSaisieChamp(champCarte, numéro(), expiration(), cvc())
            }
        }
    }

    private fun transmettreSaisie() {
        présentateur?.traiterSaisieCarte(numéro(), expiration(), cvc())
    }

    private fun numéro() = liaison?.saisieNumeroCarte?.text?.toString().orEmpty()
    private fun expiration() = liaison?.saisieExpirationCarte?.text?.toString().orEmpty()
    private fun cvc() = liaison?.saisieCvcCarte?.text?.toString().orEmpty()
}

/** « 4242424242424242 » → « 4242 4242 4242 4242 ». */
private fun formaterNuméro(texte: String): String =
    texte.filter { it.isDigit() }.take(19).chunked(4).joinToString(" ")

/** « 1228 » → « 12/28 ». */
private fun formaterExpiration(texte: String): String {
    val chiffres = texte.filter { it.isDigit() }.take(4)
    return if (chiffres.length > 2) "${chiffres.take(2)}/${chiffres.drop(2)}" else chiffres
}