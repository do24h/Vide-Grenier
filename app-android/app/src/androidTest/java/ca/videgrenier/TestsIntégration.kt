package ca.videgrenier

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import ca.videgrenier.sourceDeDonnées.FabriqueDépendances
import com.google.android.material.textfield.TextInputLayout
import org.hamcrest.Matchers.allOf
import org.junit.Assert.assertEquals
import androidx.test.espresso.action.ViewActions.scrollTo

@RunWith(AndroidJUnit4::class)
class TestsIntégration {

    /** Vérifie que chaque onglet ouvre l'écran correspondant. */
    @Test
    public fun chaqueOngletOuvreSonÉcran() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.favorites)).perform(click())
            onView(withText(R.string.titre_favoris))
                .check(matches(isDisplayed()))

            onView(withId(R.id.publishFragment)).perform(click())
            onView(withId(R.id.titrePage))
                .check(matches(isDisplayed()))

            onView(withId(R.id.panierFragment)).perform(click())
            onView(withText(R.string.panier_titre))
                .check(matches(isDisplayed()))

            onView(withId(R.id.catalogFragment)).perform(click())
            onView(withId(R.id.titreCatalogue))
                .check(matches(isDisplayed()))
        }
    }

    /** Vérifie que la publication d'un formulaire vide affiche les erreurs. */
    @Test
    public fun formulaireVideAfficheLesErreurs() {
        ActivityScenario.launch(MainActivity::class.java).use { scénario ->
            scénario.onActivity {
                FabriqueDépendances.modèlePublication.viderBrouillon()
            }

            onView(withId(R.id.publishFragment)).perform(click())

            scénario.onActivity { activité ->
                activité.findViewById<android.view.View>(R.id.boutonPublier)
                    .performClick()
            }

            val erreursChamps = mapOf(
                R.id.champTitre to R.string.publication_erreur_titre,
                R.id.champDescription to R.string.publication_erreur_description,
                R.id.champPrix to R.string.publication_erreur_prix,
                R.id.champMarque to R.string.publication_erreur_marque
            )

            erreursChamps.forEach { (identifiant, message) ->
                onView(withId(identifiant))
                    .perform(scrollTo())
                    .check { vue, _ ->
                        val champ = vue as TextInputLayout
                        assertEquals(
                            champ.context.getString(message),
                            champ.error?.toString()
                        )
                    }
            }

            onView(withId(R.id.etatPhotos))
                .perform(scrollTo())
                .check(matches(allOf(
                    withText(R.string.publication_erreur_photos),
                    isDisplayed()
                )))

            val identifiantsErreurs = listOf(
                R.id.erreurCategorie,
                R.id.erreurTaille,
                R.id.erreurEtat,
                R.id.erreurGenre
            )

            identifiantsErreurs.forEach { identifiant ->
                onView(allOf(
                    withId(identifiant),
                    withText(R.string.publication_erreur_selection)
                ))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()))
            }

            onView(withId(R.id.titrePage))
                .perform(scrollTo())
                .check(matches(isDisplayed()))
        }
    }
}