package cstjean.mobile.dames;

import junit.framework.TestCase;

/**
 * Tests pour le singleton de la partie.
 *
 * @author Morgane Gamache, Ian LeBlanc
 */
public class TestSingletonDames extends TestCase {
    /**
     * Teste qu'il y a une seule instance.
     */
    public void testInstanceUnique() {
        assertSame(SingletonDames.getInstance(), SingletonDames.getInstance());
    }

    /**
     * Teste jouer, reculer et avancer dans l'historique.
     */
    public void testHistorique() {
        SingletonDames singleton = SingletonDames.getInstance();
        assertFalse(singleton.estPartieCommencee());
        singleton.nouvellePartie("Ian", "Morgane");
        assertTrue(singleton.estPartieCommencee());
        assertEquals("Ian", singleton.getNomBlanc());
        assertEquals("Morgane", singleton.getNomNoir());

        singleton.coupPrecedent();
        singleton.coupSuivant();
        assertEquals(0, singleton.getPositionActuelle());

        singleton.jouer(31, 27);
        singleton.jouer(18, 22);
        assertEquals(2, singleton.getNbDeplacements());
        assertEquals("31-27", singleton.getDeplacement(0).toString());
        assertFalse(singleton.estEnConsultation());

        singleton.coupPrecedent();
        assertTrue(singleton.estEnConsultation());
        assertEquals(1, singleton.getPositionActuelle());
        assertNull(singleton.getPartie().getDamier().getPion(22));

        singleton.coupSuivant();
        assertFalse(singleton.estEnConsultation());
        assertNotNull(singleton.getPartie().getDamier().getPion(22));
    }
}
