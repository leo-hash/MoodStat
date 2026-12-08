package moodstat.ui.activities.daily_report;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;

import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.moodstat.R;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;

import moodstat.ui.viewmodel.DailyReportViewModel;
import moodstat.ui.viewmodel.ReportInputModel;
import moodstat.ui.viewmodel.TextInputModel;
import moodstat.ui.components.TextFieldFactory;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InputFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InputFragment extends Fragment {
    private static final String TAG = "InputFragment";

    // the fragment initialization parameters
    private static final String ARG_SLIDER_LABEL = "slider_label";
    private static final String ARG_LIST_LABEL = "list_label";
    private static final String ARG_N_TEXT_FIELDS = "nTextFields";
    private static final String ARG_MODE = "mode";

    // parameter objects
    private String mSliderLabel;
    private String mListLabel;
    private Integer mNTextField;
    private String inputType;

    // important ui elements
    LinearLayout inputContainer;
    private ArrayList<EditText> textInput = new ArrayList<>();
    private Slider slider;

    private DailyReportViewModel viewModel;
    private TextFieldFactory textFieldFactory;



    public InputFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param sliderLabel displayed text over the slider
     * @param listLabel   displayed text over the list
     * @param nTextFields number of text fields
     * @return A new instance of fragment InputFragment.
     */
    public static InputFragment newInstance(String sliderLabel,
                                            String listLabel,
                                            int nTextFields,
                                            String mode) {
        InputFragment fragment = new InputFragment();

        // retrieve arguments
        Bundle args = new Bundle();
        args.putString(ARG_SLIDER_LABEL, sliderLabel);
        args.putString(ARG_LIST_LABEL, listLabel);
        args.putInt(ARG_N_TEXT_FIELDS, nTextFields);
        args.putString(ARG_MODE, mode);
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mSliderLabel = getArguments().getString(ARG_SLIDER_LABEL);
            mListLabel = getArguments().getString(ARG_LIST_LABEL);
            mNTextField = getArguments().getInt(ARG_N_TEXT_FIELDS);
            inputType = getArguments().getString(ARG_MODE);
        }

        viewModel = new ViewModelProvider(requireActivity()).get(DailyReportViewModel.class);
    }


    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(
                R.layout.fragment_input,
                container,
                false
        );

        inputContainer = view.findViewById(R.id.inputContainer);
        textFieldFactory = new TextFieldFactory(
                requireContext(),
                text -> viewModel.updateTexts(inputType, text)
        );

        setupLabels(view);
        setupInputFields(view);
        setupAddButton(view);
        setupSlider(view);

        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        slider = view.findViewById(R.id.slider);

        MutableLiveData<ReportInputModel> model = viewModel.getInputModel();

        // set observer to listen for changes InputModel (ViewModel -> UI)
        if ("mood".equals(inputType)) {
            model.observe(
                    getViewLifecycleOwner(),
                    reportModel -> this.updateUI(reportModel.getMoodInput())
            );

        } else if ("prod".equals(inputType)) {
            model.observe(
                    getViewLifecycleOwner(),
                    reportModel -> this.updateUI(reportModel.getProdInput())
            );
        }
    }

//    @Override
//    public void onPause() {
//        super.onPause();
//        viewModel.saveReport();
//    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        slider = null;
        textInput = null;
    }


    private void updateUI(TextInputModel model) {
        slider.setValue(model.getSliderValue());

        List<TextInputModel.InputText> inputTexts = model.getTexts();

        if (!inputTexts.isEmpty()) {
            inputContainer.removeAllViews();
            for (int i = 0; i < inputTexts.size(); i++) {
                createNewTextField(i + 1, inputTexts.get(i));
            }
        }
    }

    /**
     *
     * @param i list index of new object
     */
    public void createNewTextField(int i, TextInputModel.InputText text) {
        Pair<LinearLayout, EditText > result = textFieldFactory.createTextFieldWithContainer(i, text);

        inputContainer.addView(result.first);
        textInput.add(result.second);
    }



    public void setupLabels(View view) {
        TextView sliderLabelView = view.findViewById(R.id.sliderLabel);
        sliderLabelView.setText(mSliderLabel);

        TextView listLabelView = view.findViewById(R.id.listLabel);
        listLabelView.setText(mListLabel);
    }

    public void setupInputFields(View view) {
        for (int i = 0; i < mNTextField; i++) {
            createNewTextField(i, new TextInputModel.InputText(0, ""));
        }
    }

    public void setupSlider(View view) {
        Slider slider = view.findViewById(R.id.slider);

        slider.addOnChangeListener((sliderView, value, fromUser) -> {
            if (fromUser) {
                viewModel.updateSlider(inputType, value);
            }
        });
    }

    public void setupAddButton(View view) {
        Button addButton = view.findViewById(R.id.addButton);

        addButton.setOnClickListener(v -> {
            createNewTextField(mNTextField, new TextInputModel.InputText(0, ""));
            mNTextField++;
        });
    }

}