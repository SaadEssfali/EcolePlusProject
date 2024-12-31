package com.project.ecoleplus;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.project.ecoleplus.databinding.DashboardActivityBinding;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{

    private static final String TAG = "";
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;
    DashboardActivityBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.dashboard_activity);


// Pass the data to the fragment


        // Pass the data to the fragment








        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this,drawerLayout , toolbar, R.string.Open,R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        if(savedInstanceState == null){
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Home()).commit();
            navigationView.setCheckedItem(R.id.Home);
        }








    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if(item.getItemId()==R.id.Home) {
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Home()).commit();

        }else if(item.getItemId()==R.id.Account) {
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Account()).commit();

        }else if(item.getItemId()==R.id.Ressources){
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Ressource()).commit();

        }else if(item.getItemId()==R.id.Calendar){
            Intent intent = getIntent();
            String name = intent.getStringExtra("name");
            String email = intent.getStringExtra("email");
            String role = intent.getStringExtra("role");
            String userID=intent.getStringExtra("userID");

            Bundle bundle = new Bundle();
            bundle.putString("name", name);
            bundle.putString("email", email);
            bundle.putString("role", role);
            bundle.putString("userID",userID);

            Calendar calendarFragment = new Calendar();
            calendarFragment.setArguments(bundle);


            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,calendarFragment).commit();

        }else if(item.getItemId()==R.id.Log_out){
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); 
            startActivity(intent);
            finish();

        } else if (item.getItemId() == R.id.Absences) {
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Absence()).commit();



        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;

    }

    @Override
    public void onBackPressed() {
        if(drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawer(GravityCompat.START);
        }else {
            super.onBackPressed();
        }
    }
}
