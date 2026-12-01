package moodstat.ui.activities.daily_report;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.moodstat.R;

import moodstat.App;
import moodstat.viewmodel.DailyReportViewModel;
import moodstat.viewmodel.DailyReportViewModelFactory;

public class DailyReport extends AppCompatActivity {

    DailyReportViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_daily_report);


        // initialise viewModel
        App app = (App) getApplication();
        DailyReportViewModelFactory factory = new DailyReportViewModelFactory(app.getRepo());
        viewModel = new ViewModelProvider(this, factory).get(DailyReportViewModel.class);

        // mood Fragment initialisation
        int minInputs = 3;
        InputFragment moodFragment = InputFragment.newInstance(
                "Wie geht es dir heute?",
                "Liste mindestens " + minInputs +  " Dinge auf, die heute schön waren.",
                minInputs,
                "mood"
        );

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.moodFragmentContainer, moodFragment)
                .commit();


        // success Fragment initialisation
        InputFragment successFragment = InputFragment.newInstance(
                "Wie erfolgreich warst du heute darin, deine Ziele umzusetzten?",
                "Liste mindestens " + minInputs +  " Dinge auf, die du heute gut gemacht hast.",
                minInputs,
                "prod"
        );

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.successFragmentContainer, successFragment)
                .commit();


    }
}