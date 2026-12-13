package cstjean.mobile.dames;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Tests instrumentés de l'écran de saisie des noms.
 *
 * @author Morgane Gamache, Ian LeBlanc
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    /** La règle qui démarre l'activité d'accueil avant chaque test. */
    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    /**
     * Teste que les deux erreurs s'affichent quand aucun nom n'est saisi.
     */
    @Test
    public void testNomsObligatoires() {

        onView(withId(R.id.btnCommencer))
                .perform(click());

        onView(withText("Le nom du joueur blanc est obligatoire."))
                .check(matches(isDisplayed()));

        onView(withText("Le nom du joueur noir est obligatoire."))
                .check(matches(isDisplayed()));
    }

    /**
     * Teste que l'erreur du joueur blanc s'affiche quand seul le nom du joueur noir est saisi.
     */
    @Test
    public void testNomBlancObligatoire() {

        onView(withId(R.id.nomNoir))
                .perform(replaceText("Joueur noir"), closeSoftKeyboard());

        onView(withId(R.id.btnCommencer))
                .perform(click());

        onView(withText("Le nom du joueur blanc est obligatoire."))
                .check(matches(isDisplayed()));
    }

    /**
     * Teste que la partie démarre avec deux noms valides et que le tour est au joueur blanc.
     */
    @Test
    public void testNomsValides() {

        onView(withId(R.id.nomBlanc))
                .perform(replaceText("Alice"), closeSoftKeyboard());

        onView(withId(R.id.nomNoir))
                .perform(replaceText("Bob"), closeSoftKeyboard());

        onView(withId(R.id.btnCommencer))
                .perform(click());

        onView(withId(R.id.damier))
                .check(matches(isDisplayed()));

        onView(withId(R.id.txtTour))
                .check(matches(withText("Alice (BLANC)")));
    }
}
