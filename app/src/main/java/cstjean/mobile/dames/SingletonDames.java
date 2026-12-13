package cstjean.mobile.dames;

import cstjean.mobile.dames.jeu.Deplacement;
import cstjean.mobile.dames.jeu.Partie;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton qui conserve la partie en cours, son historique complet et la position
 * de consultation, pour que l'état survive aux changements d'activité et de rotation.
 *
 * @author Morgane, Ian
 */
public class SingletonDames {
    /** L'instance unique du singleton. */
    private static SingletonDames instance = null;

    /** La partie en cours. */
    private Partie partie = null;
    /** Le nom du joueur blanc. */
    private String nomBlanc;
    /** Le nom du joueur noir. */
    private String nomNoir;
    /** Tous les déplacements joués, même ceux après la position consultée. */
    private final List<Deplacement> historiqueComplet = new ArrayList<>();
    /** Le nombre de déplacements affichés sur le damier. */
    private int positionActuelle = 0;

    private SingletonDames() {
    }

    /**
     * Donne l'instance unique du singleton.
     *
     * @return L'instance du singleton.
     */
    public static SingletonDames getInstance() {
        if (instance == null) {
            instance = new SingletonDames();
        }
        return instance;
    }

    /**
     * Démarre une nouvelle partie et efface l'historique précédent.
     *
     * @param nomBlanc Le nom du joueur blanc.
     * @param nomNoir Le nom du joueur noir.
     */
    public void nouvellePartie(String nomBlanc, String nomNoir) {
        this.nomBlanc = nomBlanc;
        this.nomNoir = nomNoir;
        historiqueComplet.clear();
        positionActuelle = 0;
        partie = new Partie(nomBlanc, nomNoir);
    }

    /**
     * Vérifie si une partie existe.
     *
     * @return Vrai si une partie a été créée.
     */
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

    /**
     * Donne un déplacement de l'historique.
     *
     * @param index L'index du déplacement.
     * @return Le déplacement.
     */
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
     *
     * @return Vrai si la position consultée n'est pas le dernier coup.
     */
    public boolean estEnConsultation() {
        return positionActuelle < historiqueComplet.size();
    }

    /**
     * Joue un déplacement et l'ajoute à l'historique.
     *
     * @param depart La case de départ.
     * @param arrivee La case d'arrivée.
     * @throws IllegalArgumentException si le déplacement est invalide.
     */
    public void jouer(int depart, int arrivee) {
        partie.jouer(depart, arrivee);
        historiqueComplet.add(partie.getDeplacement(partie.getNombreDeplacements() - 1));
        positionActuelle = historiqueComplet.size();
    }

    /**
     * Recule d'un coup dans l'historique.
     */
    public void coupPrecedent() {
        if (positionActuelle > 0) {
            positionActuelle--;
            reconstruirePartie(positionActuelle);
        }
    }

    /**
     * Avance d'un coup dans l'historique.
     */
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
