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

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import cstjean.mobile.dames.jeu.Dame;
import cstjean.mobile.dames.jeu.Damier;
import cstjean.mobile.dames.jeu.Deplacement;
import cstjean.mobile.dames.jeu.Joueur;
import cstjean.mobile.dames.jeu.Pion;

/**
 * Fragment de la partie : damier, historique des coups et navigation.
 */
public class PartieFragment extends Fragment {

    private GridLayout damier;
    private TextView txtTour;
    private TextView txtMode;
    private TextView txtPosition;
    private Button btnPrecedent;
    private Button btnSuivant;
    private RecyclerView listeDeplacements;
    private DeplacementListAdapter adapterDeplacement;

    private final SingletonDames singletonDames = SingletonDames.getInstance();
    private int positionSelectionnee = 0;
    private final List<Integer> deplacementsPossibles = new ArrayList<>();
    private Callbacks callbacks = null;

    interface Callbacks {
        String getNomBlanc();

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
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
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
    public void onResume() {
        super.onResume();
        adapterDeplacement = new DeplacementListAdapter();
        listeDeplacements.setAdapter(adapterDeplacement);
        afficher();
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
                int numero = Damier.getNumero(ligne, colonne);

                FrameLayout caseDamier = new FrameLayout(requireContext());
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.height = 0;
                params.columnSpec = GridLayout.spec(colonne, 1f);
                params.rowSpec = GridLayout.spec(ligne, 1f);
                caseDamier.setLayoutParams(params);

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
                piece.setText(R.string.symbole_dame);
                piece.setTextSize(17);
                piece.setGravity(Gravity.CENTER);
                piece.setTextColor(requireContext().getColor(pion.getCouleur() == Pion.Couleur.BLANC ? R.color.dame_blanche : R.color.dame_noire));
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
        String gagnant = singletonDames.getPartie().getGagnant().getNom();

        new AlertDialog.Builder(requireContext()).setTitle(R.string.titre_fin_partie)
                .setMessage(getString(R.string.msg_fin_partie, gagnant))
                .setCancelable(false)
                .setPositiveButton(R.string.btn_nouvelle_partie,
                        (dialog, which) -> requireActivity().finish())
                .show();
    }

}
