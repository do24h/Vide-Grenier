package ca.videgrenier.présentation.annonces

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import ca.videgrenier.R
import ca.videgrenier.databinding.FragmentAnnoncesBinding
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances

/**
 * Écran Mes annonces : affiche les articles de l'utilisateur, actifs ou vendus.
 */
class FragmentAnnonces :
    Fragment(R.layout.fragment_annonces),
    ContratAnnonces.Vue {

    private var liaison: FragmentAnnoncesBinding? = null
    private var présentateur: ContratAnnonces.Présentateur? = null
    private var actualisationSélection = false

    /**
     * Prépare la grille, branche les capsules et démarre le chargement.
     */
    public override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val liaisonCréée = FragmentAnnoncesBinding.bind(view)
        liaison = liaisonCréée

        val présentateurCréé = FabriqueDépendances.créerPrésentateurAnnonces(this)
        présentateur = présentateurCréé
        présentateurCréé.attacherVue(this)

        liaisonCréée.listeAnnonces.layoutManager = GridLayoutManager(
            requireContext(),
            resources.getInteger(R.integer.colonnes_favoris)
        )
        liaisonCréée.listeAnnonces.adapter = AdaptateurAnnonces { position ->
            présentateurCréé.traiterSélectionAnnonce(position)
        }

        liaisonCréée.boutonRetourAnnonces.setOnClickListener {
            findNavController().navigateUp()
        }

        liaisonCréée.filtresAnnonces.setOnCheckedStateChangeListener { _, identifiants ->
            if (!actualisationSélection) {
                présentateurCréé.traiterSélectionStatut(
                    identifiants.firstOrNull() == R.id.filtre_vendus
                )
            }
        }

        présentateurCréé.traiterDémarrage()
    }

    /**
     * Affiche les cartes fournies par le présentateur et masque une ancienne erreur.
     */
    public override fun afficherAnnonces(annonces: List<AnnonceAffichage>) {
        val liaisonActuelle = liaison ?: return
        liaisonActuelle.erreurAnnonces.visibility = View.GONE

        val adaptateur = liaisonActuelle.listeAnnonces.adapter as? AdaptateurAnnonces
        adaptateur?.afficherAnnonces(annonces)
    }

    /**
     * Affiche le nombre d'articles de la sélection courante.
     */
    public override fun afficherNombreAnnonces(nombre: Int) {
        liaison?.compteurAnnonces?.text = resources.getQuantityString(
            R.plurals.annonces_compteur,
            nombre,
            nombre
        )
    }

    /**
     * Affiche le nom de l'utilisateur connecté dans l'en-tête.
     */
    public override fun afficherNomUtilisateur(nom: String) {
        liaison?.nomUtilisateurAnnonces?.text = nom
    }

    /**
     * Synchronise la capsule sélectionnée sans déclencher un autre chargement.
     */
    public override fun afficherSélection(vendues: Boolean) {
        val liaisonActuelle = liaison ?: return
        actualisationSélection = true

        try {
            liaisonActuelle.filtresAnnonces.check(
                if (vendues) R.id.filtre_vendus else R.id.filtre_actifs
            )
        } finally {
            actualisationSélection = false
        }
    }

    /**
     * Affiche le message vide ou la liste des annonces.
     */
    public override fun afficherÉtatVide(estVide: Boolean) {
        liaison?.messageAnnoncesVide?.visibility = if (estVide) View.VISIBLE else View.GONE
        liaison?.listeAnnonces?.visibility = if (estVide) View.GONE else View.VISIBLE
    }

    /**
     * Cache les résultats précédents et affiche l'erreur de chargement.
     */
    public override fun afficherErreurAnnonces() {
        liaison?.erreurAnnonces?.visibility = View.VISIBLE
        liaison?.messageAnnoncesVide?.visibility = View.GONE
        liaison?.listeAnnonces?.visibility = View.GONE
    }

    /**
     * Ouvre le détail de l'article choisi.
     */
    public override fun ouvrirDétailArticle() {
        findNavController().navigate(R.id.action_annonces_to_detail)
    }

    /**
     * Détache le présentateur et libère la liaison avec la vue.
     */
    public override fun onDestroyView() {
        présentateur?.détacherVue()
        présentateur = null
        liaison?.listeAnnonces?.adapter = null
        liaison = null
        super.onDestroyView()
    }
}