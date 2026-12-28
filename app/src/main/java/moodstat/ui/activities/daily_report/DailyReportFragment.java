package moodstat.ui.activities.daily_report;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.moodstat.R;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import moodstat.App;
import moodstat.ui.viewmodels.DailyReportViewModel;
import moodstat.ui.viewmodels.AppViewModelFactory;

public class DailyReportFragment extends Fragment {

    DailyReportViewModel viewModel;
    long reportId;


    public DailyReportFragment(){
        // Required empty public constructor
    }

    public static DailyReportFragment newInstance(long reportId){
        DailyReportFragment fragment = new DailyReportFragment();

        Bundle args = new Bundle();
        args.putLong("reportId", reportId);
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // retrieve arguments
        if (getArguments() != null) {
            reportId = getArguments().getLong("reportId");
        }

        // initialise viewModel
        App app = (App) requireActivity().getApplication();
        AppViewModelFactory factory = new AppViewModelFactory(app.getRepo());
        viewModel = new ViewModelProvider(this, factory).get(DailyReportViewModel.class);
        viewModel.loadReport(reportId);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(
                R.layout.fragment_daily_report,
                container,
                false
        );
    }

    public void onViewCreated(View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState == null){
            // initialize fragments
            int minInputs = 3;
            createFragment("mood", minInputs);
            createFragment("prod", minInputs);

            // initialize dateText
            // TODO: change to date picker and read output
            viewModel.getInputModel().observe(
                    getViewLifecycleOwner(),
                    (reportInputModel -> {
                LocalDate date = reportInputModel.getDate();
                TextView dateText = view.findViewById(R.id.dateText);
                dateText.setText(date.toString());
            }));
        }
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

        getChildFragmentManager()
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
