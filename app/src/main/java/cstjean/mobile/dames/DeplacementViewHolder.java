package cstjean.mobile.dames;

import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import cstjean.mobile.dames.jeu.Deplacement;

/**
 * ViewHolder d'une ligne de la liste des déplacements.
 *
 * @author Morgane Gamache, Ian LeBlanc
 */
public class DeplacementViewHolder extends RecyclerView.ViewHolder {
    /** Le numéro du coup. */
    private final TextView txtNumero;
    /** Le nom du joueur qui a joué. */
    private final TextView txtNom;
    /** Le déplacement en notation Manoury. */
    private final TextView txtNotation;

    /**
     * Crée le ViewHolder à partir de la vue d'une ligne.
     *
     * @param itemView La vue de la ligne.
     */
    DeplacementViewHolder(@NonNull View itemView) {
        super(itemView);
        txtNumero = itemView.findViewById(R.id.txtNumeroCoup);
        txtNom = itemView.findViewById(R.id.txtNomJoueur);
        txtNotation = itemView.findViewById(R.id.txtNotation);
    }

    /**
     * Affiche un déplacement dans la ligne.
     *
     * @param deplacement Le déplacement à afficher.
     * @param position L'index du déplacement dans l'historique.
     * @param nomBlanc Le nom du joueur blanc.
     * @param nomNoir Le nom du joueur noir.
     * @param positionActuelle La position consultée dans l'historique.
     */
    void bindDeplacement(Deplacement deplacement, int position, String nomBlanc, String nomNoir, int positionActuelle) {
        boolean joueurBlanc = position % 2 == 0;
        int idNom = joueurBlanc ? R.string.txt_joueur_blanc : R.string.txt_joueur_noir;

        txtNumero.setText(itemView.getContext().getString(R.string.txt_numero_coup, position / 2 + 1));
        txtNom.setText(itemView.getContext().getString(idNom, joueurBlanc ? nomBlanc : nomNoir));

        if (joueurBlanc) {
            txtNotation.setText(deplacement.toString());
        } else {
            txtNotation.setText(itemView.getContext().getString(R.string.txt_notation_noir, deplacement.toString()));
        }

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
