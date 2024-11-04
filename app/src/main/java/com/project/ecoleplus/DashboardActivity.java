package com.project.ecoleplus;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;
import com.project.ecoleplus.databinding.DashboardActivityBinding;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;
    DashboardActivityBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.dashboard_activity);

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
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Calendar()).commit();

        }else if(item.getItemId()==R.id.Log_out){
            getSupportFragmentManager().beginTransaction().replace(R.id.Framelayout,new Home()).commit();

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
