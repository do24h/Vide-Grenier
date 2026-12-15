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
}