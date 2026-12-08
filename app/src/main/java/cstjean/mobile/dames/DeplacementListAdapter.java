package cstjean.mobile.dames;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import cstjean.mobile.dames.jeu.Deplacement;

public class DeplacementListAdapter extends RecyclerView.Adapter<DeplacementViewHolder> {
    private final SingletonDames singletonDames = SingletonDames.getInstance();

    @NonNull
    @Override
    public DeplacementViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
        View view = layoutInflater.inflate(R.layout.item_deplacement, parent, false);
        return new DeplacementViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeplacementViewHolder holder, int position) {
        holder.bindDeplacement(singletonDames.getDeplacement(position), position,
                singletonDames.getNomBlanc(), singletonDames.getNomNoir(),
                singletonDames.getPositionActuelle());
    }

    @Override
    public int getItemCount() {
        return singletonDames.getNbDeplacements();
    }
}

class DeplacementViewHolder extends RecyclerView.ViewHolder {
    private final TextView txtNumero;
    private final TextView txtNom;
    private final TextView txtNotation;

    DeplacementViewHolder(@NonNull View itemView) {
        super(itemView);
        txtNumero = itemView.findViewById(R.id.txtNumeroCoup);
        txtNom = itemView.findViewById(R.id.txtNomJoueur);
        txtNotation = itemView.findViewById(R.id.txtNotation);
    }

    void bindDeplacement(Deplacement deplacement, int position, String nomBlanc, String nomNoir, int positionActuelle) {
        boolean joueurBlanc = position % 2 == 0;
        int idNom = joueurBlanc ? R.string.txt_joueur_blanc : R.string.txt_joueur_noir;

        txtNumero.setText(itemView.getContext().getString(R.string.txt_numero_coup, position / 2 + 1));
        txtNom.setText(itemView.getContext().getString(idNom, joueurBlanc ? nomBlanc : nomNoir));
        txtNotation.setText(deplacement.toString());

        int couleur;
        if (position == positionActuelle - 1) {
            couleur = R.color.history_selected;
        } else if (joueurBlanc) {
            couleur = R.color.history_even;
        } else {
            couleur = R.color.history_odd;
        }
        itemView.setBackgroundColor(itemView.getContext().getColor(couleur));
    }
}
