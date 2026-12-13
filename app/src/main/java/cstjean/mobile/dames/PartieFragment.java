package cstjean.mobile.dames;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import cstjean.mobile.dames.jeu.Dame;
import cstjean.mobile.dames.jeu.Damier;
import cstjean.mobile.dames.jeu.Deplacement;
import cstjean.mobile.dames.jeu.Joueur;
import cstjean.mobile.dames.jeu.Pion;
import java.util.ArrayList;
import java.util.List;

/**
 * Fragment de la partie : damier, historique des coups et navigation.
 * @author Morgane, Ian
 */
public class PartieFragment extends Fragment {
    /** La clé pour conserver la case sélectionnée lors d'une rotation. */
    private static final String KEY_POSITION_SELECTIONNEE = "positionselectionnee";

    /** La grille qui affiche le damier. */
    private GridLayout damier;
    /** Le texte qui indique à qui est le tour. */
    private TextView txtTour;
    /** Le texte qui indique le mode (partie en cours ou consultation). */
    private TextView txtMode;
    /** Le texte qui indique la position dans l'historique. */
    private TextView txtPosition;
    /** Le bouton pour revenir au coup précédent. */
    private Button btnPrecedent;
    /** Le bouton pour aller au coup suivant. */
    private Button btnSuivant;
    /** La liste des déplacements joués. */
    private RecyclerView listeDeplacements;
    /** L'adapter de la liste des déplacements. */
    private DeplacementListAdapter adapterDeplacement;

    /** Le singleton qui contient la partie en cours. */
    private final SingletonDames singletonDames = SingletonDames.getInstance();
    /** La case de la pièce sélectionnée (0 si aucune). */
    private int positionSelectionnee = 0;
    /** Les cases où la pièce sélectionnée peut se déplacer. */
    private final List<Integer> deplacementsPossibles = new ArrayList<>();
    /** L'activité qui fournit les noms des joueurs. */
    private Callbacks callbacks = null;
    /** Le dialogue de fin de partie (null s'il n'est pas affiché). */
    private AlertDialog dialogueFin = null;

    /**
     * Ce que l'activité doit fournir au fragment.
     */
    interface Callbacks {
        /**
         * Donne le nom du joueur blanc.
         *
         * @return Le nom du joueur blanc.
         */
        String getNomBlanc();

        /**
         * Donne le nom du joueur noir.
         *
         * @return Le nom du joueur noir.
         */
        String getNomNoir();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        callbacks = (Callbacks) context;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        callbacks = null;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!singletonDames.estPartieCommencee()) {
            singletonDames.nouvellePartie(callbacks.getNomBlanc(), callbacks.getNomNoir());
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            positionSelectionnee = savedInstanceState.getInt(KEY_POSITION_SELECTIONNEE, 0);
        }
        View view = inflater.inflate(R.layout.fragment_partie, container, false);
        damier = view.findViewById(R.id.damier);
        txtTour = view.findViewById(R.id.txtTour);
        txtMode = view.findViewById(R.id.txtMode);
        txtPosition = view.findViewById(R.id.txtPosition);
        btnPrecedent = view.findViewById(R.id.btnPrecedent);
        btnSuivant = view.findViewById(R.id.btnSuivant);

        listeDeplacements = view.findViewById(R.id.listeDeplacements);
        listeDeplacements.setLayoutManager(new LinearLayoutManager(getActivity()));

        btnPrecedent.setOnClickListener(v -> coupPrecedent());
        btnSuivant.setOnClickListener(v -> coupSuivant());
        return view;
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_POSITION_SELECTIONNEE, positionSelectionnee);
    }

    @Override
    public void onResume() {
        super.onResume();
        adapterDeplacement = new DeplacementListAdapter();
        listeDeplacements.setAdapter(adapterDeplacement);

        if (positionSelectionnee != 0) {
            selectionnerPiece(positionSelectionnee);
        }
        afficher();

        if (!singletonDames.estEnConsultation() && singletonDames.getPartie().estTerminee()) {
            afficherGagnant();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (dialogueFin != null) {
            dialogueFin.dismiss();
            dialogueFin = null;
        }
    }

    private void afficher() {
        afficherTour();
        afficherDamier();
        afficherHistorique();
        afficherNavigation();
    }

    private void afficherTour() {
        Joueur joueur = singletonDames.getPartie().getJoueurCourant();
        txtTour.setText(getString(R.string.txt_tour, joueur.getNom(), joueur.getCouleur()));
    }

    private void afficherDamier() {
        damier.removeAllViews();

        for (int ligne = 0; ligne < Damier.TAILLE; ligne++) {
            for (int colonne = 0; colonne < Damier.TAILLE; colonne++) {
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.columnSpec = GridLayout.spec(colonne, 1f);
                params.rowSpec = GridLayout.spec(ligne, 1f);

                FrameLayout caseDamier = new FrameLayout(requireContext());
                caseDamier.setLayoutParams(params);

                int numero = Damier.getNumero(ligne, colonne);
                if (numero == 0) {
                    caseDamier.setBackgroundResource(R.drawable.case_claire);
                } else {
                    afficherCase(caseDamier, numero);
                    if (!singletonDames.estEnConsultation()) {
                        caseDamier.setOnClickListener(v -> cliquerCase(numero));
                    }
                }
                damier.addView(caseDamier);
            }
        }
    }

    private void afficherCase(FrameLayout caseDamier, int numero) {
        Pion pion = singletonDames.getPartie().getDamier().getPion(numero);

        if (numero == positionSelectionnee) {
            caseDamier.setBackgroundResource(R.drawable.case_selectionnee);
        } else if (deplacementsPossibles.contains(numero)) {
            caseDamier.setBackgroundResource(R.drawable.case_possible);
        } else {
            caseDamier.setBackgroundResource(R.drawable.case_foncee);
        }

        if (pion != null) {
            TextView piece = new TextView(requireContext());
            piece.setLayoutParams(new FrameLayout.LayoutParams(75, 75, Gravity.CENTER));

            if (pion.getCouleur() == Pion.Couleur.BLANC) {
                piece.setBackgroundResource(R.drawable.piece_blanche);
            } else {
                piece.setBackgroundResource(R.drawable.piece_noire);
            }

            if (pion instanceof Dame) {
                int couleurDame = R.color.dame_noire;
                if (pion.getCouleur() == Pion.Couleur.BLANC) {
                    couleurDame = R.color.dame_blanche;
                }
                piece.setText(R.string.symbole_dame);
                piece.setTextSize(17);
                piece.setGravity(Gravity.CENTER);
                piece.setTextColor(requireContext().getColor(couleurDame));
            }

            caseDamier.addView(piece);
        }
    }

    private void cliquerCase(int position) {
        if (singletonDames.estEnConsultation()) {
            return;
        }

        Pion pion = singletonDames.getPartie().getDamier().getPion(position);

        if (positionSelectionnee != 0 && deplacementsPossibles.contains(position)) {
            effectuerDeplacement(position);
            return;
        }

        if (pion != null && pion.getCouleur() == singletonDames.getPartie().getJoueurCourant().getCouleur()) {
            selectionnerPiece(position);
        } else {
            annulerSelection();
        }
    }

    private void selectionnerPiece(int position) {
        positionSelectionnee = position;
        deplacementsPossibles.clear();

        List<Deplacement> deplacements = singletonDames.getPartie().getDamier().getDeplacementsValides(position);
        for (Deplacement deplacement : deplacements) {
            deplacementsPossibles.add(deplacement.getArrivee());
        }
        afficherDamier();
    }

    private void annulerSelection() {
        positionSelectionnee = 0;
        deplacementsPossibles.clear();
        afficherDamier();
    }

    private void effectuerDeplacement(int arrivee) {
        try {
            singletonDames.jouer(positionSelectionnee, arrivee);
            annulerSelection();
            afficher();

            if (singletonDames.getPartie().estTerminee()) {
                afficherGagnant();
            }
        } catch (IllegalArgumentException e) {
            Toast.makeText(getActivity(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void afficherHistorique() {
        adapterDeplacement.notifyDataSetChanged();

        int positionActuelle = singletonDames.getPositionActuelle();
        if (positionActuelle > 0) {
            listeDeplacements.scrollToPosition(positionActuelle - 1);
        }
    }

    private void afficherNavigation() {
        int positionActuelle = singletonDames.getPositionActuelle();
        int nbDeplacements = singletonDames.getNbDeplacements();

        btnPrecedent.setEnabled(positionActuelle > 0);
        btnSuivant.setEnabled(singletonDames.estEnConsultation());
        txtPosition.setText(getString(R.string.txt_position, positionActuelle, nbDeplacements));

        if (singletonDames.estEnConsultation()) {
            txtMode.setText(R.string.txt_mode_consultation);
        } else {
            txtMode.setText(R.string.txt_mode_en_cours);
        }

        btnPrecedent.setAlpha(positionActuelle > 0 ? 1f : 0.4f);
        btnSuivant.setAlpha(singletonDames.estEnConsultation() ? 1f : 0.4f);
    }

    private void coupPrecedent() {
        singletonDames.coupPrecedent();
        annulerSelection();
        afficher();
    }

    private void coupSuivant() {
        singletonDames.coupSuivant();
        annulerSelection();
        afficher();

        if (!singletonDames.estEnConsultation() && singletonDames.getPartie().estTerminee()) {
            afficherGagnant();
        }
    }

    private void afficherGagnant() {
        if (dialogueFin != null && dialogueFin.isShowing()) {
            return;
        }
        String gagnant = singletonDames.getPartie().getGagnant().getNom();

        dialogueFin = new AlertDialog.Builder(requireContext()).setTitle(R.string.titre_fin_partie)
                .setMessage(getString(R.string.msg_fin_partie, gagnant))
                .setCancelable(false)
                .setPositiveButton(R.string.btn_nouvelle_partie,
                        (dialog, which) -> requireActivity().finish())
                .show();
    }

}
