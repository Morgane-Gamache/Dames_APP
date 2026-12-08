package cstjean.mobile.dames;

import java.util.ArrayList;
import java.util.List;

import cstjean.mobile.dames.jeu.Deplacement;
import cstjean.mobile.dames.jeu.Partie;

/**
 * Singleton qui conserve la partie en cours, son historique complet et la position
 * de consultation, pour que l'état survive aux changements d'activité et de rotation.
 */
public class SingletonDames {
    private static SingletonDames instance = null;

    private Partie partie = null;
    private String nomBlanc;
    private String nomNoir;
    private final List<Deplacement> historiqueComplet = new ArrayList<>();
    private int positionActuelle = 0;

    private SingletonDames() {
    }

    public static SingletonDames getInstance() {
        if (instance == null) {
            instance = new SingletonDames();
        }
        return instance;
    }

    /**
     * Démarre une nouvelle partie et efface l'historique précédent.
     */
    public void nouvellePartie(String nomBlanc, String nomNoir) {
        this.nomBlanc = nomBlanc;
        this.nomNoir = nomNoir;
        historiqueComplet.clear();
        positionActuelle = 0;
        partie = new Partie(nomBlanc, nomNoir);
    }

    public boolean estPartieCommencee() {
        return partie != null;
    }

    public Partie getPartie() {
        return partie;
    }

    public String getNomBlanc() {
        return nomBlanc;
    }

    public String getNomNoir() {
        return nomNoir;
    }

    public Deplacement getDeplacement(int index) {
        return historiqueComplet.get(index);
    }

    public int getNbDeplacements() {
        return historiqueComplet.size();
    }

    public int getPositionActuelle() {
        return positionActuelle;
    }

    /**
     * Indique si l'on consulte un coup passé (le jeu est alors bloqué).
     */
    public boolean estEnConsultation() {
        return positionActuelle < historiqueComplet.size();
    }

    /**
     * Joue un déplacement et l'ajoute à l'historique.
     *
     * @throws IllegalArgumentException si le déplacement est invalide.
     */
    public void jouer(int depart, int arrivee) {
        partie.jouer(depart, arrivee);
        historiqueComplet.add(partie.getDeplacement(partie.getNombreDeplacements() - 1));
        positionActuelle = historiqueComplet.size();
    }

    public void coupPrecedent() {
        if (positionActuelle > 0) {
            positionActuelle--;
            reconstruirePartie(positionActuelle);
        }
    }

    public void coupSuivant() {
        if (estEnConsultation()) {
            positionActuelle++;
            reconstruirePartie(positionActuelle);
        }
    }

    private void reconstruirePartie(int nombreDeCoups) {
        partie = new Partie(nomBlanc, nomNoir);
        for (int i = 0; i < nombreDeCoups; i++) {
            Deplacement deplacement = historiqueComplet.get(i);
            partie.jouer(deplacement.getDepart(), deplacement.getArrivee());
        }
    }
}
