package cstjean.mobile.dames;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Fragment d'accueil : saisie des noms des deux joueurs.
 */
public class AccueilFragment extends Fragment {
    /** La zone de saisie du nom du joueur blanc. */
    private TextInputLayout layoutNomBlanc;
    /** La zone de saisie du nom du joueur noir. */
    private TextInputLayout layoutNomNoir;
    /** Le champ du nom du joueur blanc. */
    private TextInputEditText nomBlanc;
    /** Le champ du nom du joueur noir. */
    private TextInputEditText nomNoir;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_accueil, container, false);
        layoutNomBlanc = view.findViewById(R.id.layoutNomBlanc);
        layoutNomNoir = view.findViewById(R.id.layoutNomNoir);
        nomBlanc = view.findViewById(R.id.nomBlanc);
        nomNoir = view.findViewById(R.id.nomNoir);
        Button btnCommencer = view.findViewById(R.id.btnCommencer);

        btnCommencer.setOnClickListener(v -> commencerPartie());
        return view;
    }

    private void commencerPartie() {
        layoutNomBlanc.setError(null);
        layoutNomNoir.setError(null);

        String blanc = nomBlanc.getText() == null ? "" : nomBlanc.getText().toString().trim();
        String noir = nomNoir.getText() == null ? "" : nomNoir.getText().toString().trim();

        boolean valide = true;
        if (blanc.isEmpty()) {
            layoutNomBlanc.setError(getString(R.string.erreur_nom_blanc));
            valide = false;
        }
        if (noir.isEmpty()) {
            layoutNomNoir.setError(getString(R.string.erreur_nom_noir));
            valide = false;
        }
        if (!valide) {
            return;
        }

        SingletonDames.getInstance().nouvellePartie(blanc, noir);
        startActivity(PartieActivity.newIntent(getActivity(), blanc, noir));
    }
}
