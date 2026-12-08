package moodstat.ui.activities.daily_report;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.moodstat.R;

import moodstat.App;
import moodstat.ui.viewmodel.DailyReportViewModel;
import moodstat.ui.viewmodel.DailyReportViewModelFactory;

public class DailyReportActivity extends AppCompatActivity {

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

        // initialise fragments
        int minInputs = 3;
        createFragment("mood", minInputs);
        createFragment("prod", minInputs);

    }

    private void createFragment(String inputType, int minInputs){
        int container;
        String sliderLabel;
        String listLabel;

        if ("mood".equals(inputType)){
            container = R.id.moodFragmentContainer;

            sliderLabel = "Wie geht es dir heute?";
            listLabel = "Liste mindestens " + minInputs +  " Dinge auf, die heute schön waren.";

        } else if ("prod".equals(inputType)) {
            container = R.id.successFragmentContainer;

            sliderLabel = "Wie erfolgreich warst du heute darin, deine Ziele umzusetzten?";
            listLabel = "Liste mindestens " + minInputs +  " Dinge auf, die du heute gut gemacht hast.";

        }else {
            throw new IllegalArgumentException("Unknown input type");
        }

        InputFragment fragment = InputFragment.newInstance(
                sliderLabel,
                listLabel,
                minInputs,
                inputType
        );

        getSupportFragmentManager()
                .beginTransaction()
                .replace(container, fragment)
                .commit();
    }

    @Override
    public void onPause() {
        super.onPause();
        viewModel.saveReport();
    }

}