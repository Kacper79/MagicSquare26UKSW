package uksw.mobappl.magicnumber;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    private Button btnOpenMagicSquareHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this); //default code, not needed
        setContentView(R.layout.activity_home);

        btnOpenMagicSquareHome = findViewById(R.id.btnOpenMagicSquareHome);

        btnOpenMagicSquareHome.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MagicSquareHomeActivity.class);
            startActivity(intent);
        });
    }
}