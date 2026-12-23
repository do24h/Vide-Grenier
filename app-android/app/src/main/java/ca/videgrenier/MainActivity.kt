package ca.videgrenier

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import ca.videgrenier.databinding.ActiviteMainBinding
import androidx.navigation.NavController
import androidx.navigation.navOptions
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import java.util.WeakHashMap

class MainActivity : AppCompatActivity() {

    /**
     * Initialise l'hébergement des Fragments et la navigation du bas.
     */
    public override fun onCreate(savedInstanceState: Bundle?) {
        FabriqueDépendances.initialiser(applicationContext)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val binding = ActiviteMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ajusterDéfilementSousNavigation(binding)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host) as NavHostFragment

        val navController = navHostFragment.navController

        binding.bottomNavigation.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.catalogFragment,
                R.id.favorites,
                R.id.publishFragment,
                R.id.panierFragment -> {
                    ouvrirDestination(navController, menuItem.itemId)
                    true
                }

                else -> false
            }
        }

        binding.bottomNavigation.setOnItemReselectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.catalogFragment,
                R.id.favorites,
                R.id.publishFragment,
                R.id.panierFragment -> {
                    ouvrirDestination(navController, menuItem.itemId)
                }
            }
        }

        navController.addOnDestinationChangedListener { _, destination, arguments ->
            val selectedDestinationId = when (destination.id) {
                R.id.rechercheFragment -> R.id.catalogFragment

                R.id.detailFragment -> {
                    when (arguments?.getString("origin")) {
                        "favorites" -> R.id.favorites
                        "panier" -> R.id.panierFragment
                        else -> R.id.catalogFragment
                    }
                }

                else -> destination.id
            }

            binding.bottomNavigation.menu
                .findItem(selectedDestinationId)
                ?.isChecked = true
        }
    }

    /** Réserve la hauteur mesurée de la barre à la fin des contenus défilants. */
    public fun ajusterDéfilementSousNavigation(liaison: ActiviteMainBinding) {
        val margesIntérieuresInitiales = WeakHashMap<View, Int>()
        val identifiantsContenus = intArrayOf(
            R.id.listeArticles,
            R.id.liste_favoris,
            R.id.defilement_publication,
            R.id.defilement_detail,
            R.id.contenu_panier,
            R.id.contenu_commandes,
            R.id.liste_annonces,
            R.id.contenu_mode_vacances,
            R.id.contenu_carte
        )

        liaison.root.viewTreeObserver.addOnGlobalLayoutListener {
            val dégagement = (
                    liaison.navHost.bottom - liaison.bottomNavigation.top
                    ).coerceAtLeast(0)

            for (identifiantContenu in identifiantsContenus) {
                val contenu = liaison.navHost.findViewById<View>(identifiantContenu)
                    ?: continue

                val margeIntérieureInitiale = margesIntérieuresInitiales.getOrPut(contenu) {
                    contenu.paddingBottom
                }

                val margeIntérieureBasse = margeIntérieureInitiale + dégagement

                if (contenu.paddingBottom != margeIntérieureBasse) {
                    contenu.setPaddingRelative(
                        contenu.paddingStart,
                        contenu.paddingTop,
                        contenu.paddingEnd,
                        margeIntérieureBasse
                    )
                }
            }
        }
    }

    /**
     * Ouvre l'écran de l'onglet sans restaurer un ancien écran Détail.
     */
    public fun ouvrirDestination(
        navController: NavController,
        identifiantDestination: Int
    ) {
        if (navController.currentDestination?.id == identifiantDestination) {
            return
        }

        navController.navigate(
            identifiantDestination,
            null,
            navOptions {
                popUpTo(R.id.catalogFragment) {
                    inclusive = false
                }
                launchSingleTop = true
                restoreState = false
            }
        )
    }
}
