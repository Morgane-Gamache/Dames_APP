package cstjean.mobile.dames.jeu;

import junit.framework.TestSuite;

/**
 * Tests pour l'ensemble du projet.
 *
 * @author Morgane Gamache, Ian LeBlanc
 *
 */
public class TestComplet {
    /**  Retourne une suite de tests.
     *
     * @return La suite contenant les tests.
     * */
    public static TestSuite suite() {
        TestSuite suite = new TestSuite();
        suite.addTestSuite(TestPion.class);
        suite.addTestSuite(TestDamier.class);
        suite.addTestSuite(TestAffichage.class);
        suite.addTestSuite(TestDame.class);
        suite.addTestSuite(TestJoueur.class);
        suite.addTestSuite(TestDeplacement.class);
        suite.addTestSuite(TestPartie.class);
        return suite;
    }
}
