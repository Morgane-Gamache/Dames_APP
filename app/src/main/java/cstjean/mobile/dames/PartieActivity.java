package cstjean.mobile.dames;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PartieActivity extends AppCompatActivity implements PartieFragment.Callbacks {

    private static final String EXTRA_NOM_BLANC = "nomBlanc";
    private static final String EXTRA_NOM_NOIR = "nomNoir";

    private String nomBlanc;
    private String nomNoir;

    public static Intent newIntent(Context packageContext, String nomBlanc, String nomNoir) {
        Intent intent = new Intent(packageContext, PartieActivity.class);
        intent.putExtra(EXTRA_NOM_BLANC, nomBlanc);
        intent.putExtra(EXTRA_NOM_NOIR, nomNoir);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_partie);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        nomBlanc = getIntent().getStringExtra(EXTRA_NOM_BLANC);
        nomNoir = getIntent().getStringExtra(EXTRA_NOM_NOIR);
    }

    @Override
    public String getNomBlanc() {
        return nomBlanc;
    }

    @Override
    public String getNomNoir() {
        return nomNoir;
    }
}
