package cstjean.mobile.dames;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Adapter de la liste des déplacements joués.
 *
 * @author Morgane Gamache, Ian LeBlanc
 */
public class DeplacementListAdapter extends RecyclerView.Adapter<DeplacementViewHolder> {
    /** Le singleton qui contient l'historique des déplacements. */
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
