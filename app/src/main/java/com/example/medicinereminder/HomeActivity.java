package com.example.medicinereminder;

import android.Manifest;
import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

/**
 * Main host activity containing DrawerLayout, Toolbar, TabLayout, ViewPager2, and FAB.
 */
public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final int PERMISSION_REQUEST_NOTIFICATIONS = 1001;

    private DrawerLayout drawerLayout;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private FloatingActionButton fabAddMedicine;
    private UserStore userStore;
    private DatabaseHelper databaseHelper;

    private TodayFragment todayFragment;
    private AllMedicinesFragment allMedicinesFragment;
    private HistoryFragment historyFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        userStore = new UserStore(this);
        databaseHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        fabAddMedicine = findViewById(R.id.fabAddMedicine);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.nav_home, R.string.nav_home);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        TextView tvHeaderSubtitle = headerView.findViewById(R.id.tvHeaderSubtitle);
        if (tvHeaderSubtitle != null) {
            String userDesc = userStore.getName() + " (" + userStore.getEmail() + ")";
            tvHeaderSubtitle.setText(userDesc);
        }

        todayFragment = new TodayFragment();
        allMedicinesFragment = new AllMedicinesFragment();
        historyFragment = new HistoryFragment();

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:
                        return todayFragment;
                    case 1:
                        return allMedicinesFragment;
                    case 2:
                        return historyFragment;
                    default:
                        return todayFragment;
                }
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        });

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText(R.string.tab_today);
                    break;
                case 1:
                    tab.setText(R.string.tab_all_medicines);
                    break;
                case 2:
                    tab.setText(R.string.tab_history);
                    break;
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 1) {
                    fabAddMedicine.show();
                } else {
                    fabAddMedicine.hide();
                }
            }
        });

        fabAddMedicine.setOnClickListener(v -> openAddMedicineScreen());

        int initialTab = getIntent().getIntExtra("EXTRA_TAB_INDEX", 0);
        viewPager.setCurrentItem(initialTab, false);
        if (initialTab == 1) {
            fabAddMedicine.show();
        } else {
            fabAddMedicine.hide();
        }

        checkNotificationPermissions();
        ReminderScheduler.rescheduleAll(this);
    }

    private void checkNotificationPermissions() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, PERMISSION_REQUEST_NOTIFICATIONS);
            }
        }

        if (Build.VERSION.SDK_INT >= 31) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                showExactAlarmPermissionDialog();
            }
        }
    }

    private void showExactAlarmPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exact Alarm Permission Required")
                .setMessage("To receive medicine reminders precisely on time, please allow exact alarms in system settings.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    if (Build.VERSION.SDK_INT >= 31) {
                        try {
                            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            intent.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                        } catch (Exception ignored) {
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openAddMedicineScreen() {
        Intent intent = new Intent(HomeActivity.this, AddEditMedicineActivity.class);
        startActivity(intent);
    }

    public void refreshHistoryTab() {
        if (historyFragment != null) {
            historyFragment.loadData();
        }
    }

    public void refreshAllTabs() {
        if (todayFragment != null) todayFragment.loadData();
        if (allMedicinesFragment != null) allMedicinesFragment.loadData();
        if (historyFragment != null) historyFragment.loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home_options, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        viewPager.setCurrentItem(1, true);
                        allMedicinesFragment.filterData(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        viewPager.setCurrentItem(1, true);
                        allMedicinesFragment.filterData(newText);
                        return true;
                    }
                });
            }
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            openAddMedicineScreen();
            return true;
        } else if (id == R.id.action_sort) {
            viewPager.setCurrentItem(1, true);
            allMedicinesFragment.sortData();
            return true;
        } else if (id == R.id.action_clear_history) {
            confirmClearHistory();
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            performLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_clear_history_title)
                .setMessage(R.string.dialog_clear_history_msg)
                .setPositiveButton(R.string.btn_confirm, (dialog, which) -> {
                    databaseHelper.clearHistory();
                    refreshHistoryTab();
                    Toast.makeText(this, R.string.msg_history_cleared, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void performLogout() {
        userStore.setLoggedIn(false);
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_dashboard) {
            Intent intent = new Intent(HomeActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        } else if (id == R.id.nav_today) {
            viewPager.setCurrentItem(0, true);
        } else if (id == R.id.nav_all_medicines) {
            viewPager.setCurrentItem(1, true);
        } else if (id == R.id.nav_history) {
            viewPager.setCurrentItem(2, true);
        } else if (id == R.id.nav_profile) {
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            performLogout();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
