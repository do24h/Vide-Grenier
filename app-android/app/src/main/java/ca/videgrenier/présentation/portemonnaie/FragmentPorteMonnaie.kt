package ca.videgrenier.présentation.portemonnaie

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentPorteMonnaieBinding
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import java.text.NumberFormat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Écran Mon porte-monnaie : affiche ce que le Présentateur demande et lui transmet les choix de l'utilisateur.
 */
class FragmentPorteMonnaie : Fragment(R.layout.fragment_porte_monnaie), ContratPorteMonnaie.Vue {

    private var liaison: FragmentPorteMonnaieBinding? = null
    private var présentateur: ContratPorteMonnaie.Présentateur? = null
    private var adaptateur: AdaptateurMouvements? = null

    /**
     * Crée le Présentateur, prépare la liste des mouvements, branche les boutons et charge le porte-monnaie.
     */
    public override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCréée = FragmentPorteMonnaieBinding.bind(view)
        val présentateurCréé = FabriqueDépendances.créerPrésentateurPorteMonnaie(this)
        val adaptateurCréé = AdaptateurMouvements()

        liaison = liaisonCréée
        présentateur = présentateurCréé
        adaptateur = adaptateurCréé

        liaisonCréée.listeMouvements.layoutManager = LinearLayoutManager(requireContext())
        liaisonCréée.listeMouvements.adapter = adaptateurCréé
        liaisonCréée.boutonRetour.setOnClickListener { présentateurCréé.traiterRetour() }
        liaisonCréée.boutonInformationEnAttente.setOnClickListener {
            présentateurCréé.traiterSélectionInformationEnAttente()
        }
        liaisonCréée.boutonAcheter.setOnClickListener { présentateurCréé.traiterAchat() }
        liaisonCréée.boutonTransferer.setOnClickListener { présentateurCréé.traiterTransfert() }

        présentateurCréé.traiterDémarrage()
    }

    /**
     * Affiche le montant disponible et le montant en attente au format de la langue du téléphone.
     */
    public override fun afficherMontants(solde: Double, montantEnAttente: Double) {
        val liaisonActuelle = liaison ?: return

        liaisonActuelle.texteErreurPorteMonnaie.visibility = View.GONE
        liaisonActuelle.contenuPorteMonnaie.visibility = View.VISIBLE
        liaisonActuelle.soldePorteMonnaie.text = formaterMontant(solde)
        liaisonActuelle.montantEnAttentePorteMonnaie.text = formaterMontant(montantEnAttente)
    }

    /**
     * Retourne un montant au format de la langue du téléphone, par exemple « 48,00 $ ».
     */
    public fun formaterMontant(montant: Double): String {
        val formatNombre = NumberFormat.getNumberInstance(resources.configuration.locales[0]).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return getString(R.string.porte_monnaie_montant, formatNombre.format(montant))
    }

    /**
     * Affiche l'historique des mouvements.
     */
    public override fun afficherMouvements(mouvements: List<MouvementAffichage>) {
        adaptateur?.remplacerMouvements(mouvements)
    }

    /**
     * Affiche le message « aucun mouvement » à la place de la liste, ou l'inverse.
     */
    public override fun afficherAucunMouvement(visible: Boolean) {
        val liaisonActuelle = liaison ?: return
        liaisonActuelle.messageAucunMouvement.visibility = if (visible) View.VISIBLE else View.GONE
        liaisonActuelle.listeMouvements.visibility = if (visible) View.GONE else View.VISIBLE
    }

    /**
     * Affiche ou cache l'explication du montant en attente.
     */
    public override fun afficherExplicationEnAttente(visible: Boolean) {
        liaison?.explicationEnAttente?.visibility = if (visible) View.VISIBLE else View.GONE
    }

    /**
     * Cache le contenu et affiche que le porte-monnaie n'a pas pu être chargé.
     */
    public override fun afficherErreurChargement() {
        liaison?.apply {
            contenuPorteMonnaie.visibility = View.GONE
            texteErreurPorteMonnaie.visibility = View.VISIBLE
        }
    }

    /**
     * Active ou désactive le bouton Transférer.
     */
    public override fun afficherTransfertPossible(possible: Boolean) {
        liaison?.boutonTransferer?.isEnabled = possible
    }

    /**
     * Demande de confirmer le transfert de ce montant, et transmet la réponse au Présentateur.
     */
    public override fun afficherConfirmationTransfert(montant: Double) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.porte_monnaie_confirmation_titre)
            .setMessage(getString(R.string.porte_monnaie_confirmation_message, formaterMontant(montant)))
            .setPositiveButton(R.string.porte_monnaie_transferer) { _, _ ->
                présentateur?.traiterConfirmationTransfert()
            }
            .setNegativeButton(R.string.porte_monnaie_annuler) { _, _ ->
                présentateur?.traiterAnnulationTransfert()
            }
            .show()
    }

    /**
     * Affiche dans la carte que le transfert est effectué.
     */
    public override fun afficherTransfertEffectué() {
        liaison?.messageTransfert?.apply {
            text = getString(R.string.porte_monnaie_transfert_effectue)
            visibility = View.VISIBLE
        }
    }

    /**
     * Affiche dans la carte que le transfert n'a pas pu être fait.
     */
    public override fun afficherErreurTransfert() {
        liaison?.messageTransfert?.apply {
            text = getString(R.string.porte_monnaie_erreur_transfert)
            visibility = View.VISIBLE
        }
    }

    /**
     * Revient au catalogue s'il est derrière dans la navigation, sinon l'ouvre.
     */
    public override fun ouvrirCatalogue() {
        val navigation = findNavController()
        if (!navigation.popBackStack(R.id.catalogFragment, false)) {
            navigation.navigate(R.id.catalogFragment)
        }
    }

    /**
     * Revient à l'écran précédent.
     */
    public override fun fermerÉcran() {
        findNavController().navigateUp()
    }

    /**
     * Libère le Présentateur, l'adaptateur et la liaison avec la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        adaptateur = null
        liaison = null
        super.onDestroyView()
    }
}