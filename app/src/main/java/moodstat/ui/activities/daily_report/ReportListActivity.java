package moodstat.ui.activities.daily_report;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.widget.ViewPager2;

import com.example.moodstat.R;

import java.time.LocalDate;

import moodstat.App;
import moodstat.ui.components.ReportPagerAdapter;
import moodstat.ui.viewmodels.AppViewModelFactory;
import moodstat.ui.viewmodels.ReportInputModel;
import moodstat.ui.viewmodels.ReportListViewModel;

public class ReportListActivity extends AppCompatActivity {

    private ReportListViewModel viewModel;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_daily_report);

        // initialise viewModel
        App app = (App) getApplication();
        AppViewModelFactory factory = new AppViewModelFactory(app.getRepo());
        viewModel = new ViewModelProvider(this, factory).get(ReportListViewModel.class);

        // initialise ViewPager
        viewPager = findViewById(R.id.viewPager);
        ReportPagerAdapter adapter = new ReportPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // async update of dailyReport list
        viewModel.getReports().observe(this, adapter::updateData);
    }
}