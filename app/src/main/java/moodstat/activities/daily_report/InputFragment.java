package moodstat.activities.daily_report;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModelProvider;

import android.text.Editable;
import android.text.TextWatcher;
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

import moodstat.viewmodel.DailyReportViewModel;
import moodstat.viewmodel.InputModel;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InputFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InputFragment extends Fragment {

    // the fragment initialization parameters
    private static final String ARG_SLIDER_LABEL = "slider_label";
    private static final String ARG_LIST_LABEL = "list_label";
    private static final String ARG_N_TEXT_FIELDS = "nTextFields";
    private static final String ARG_MODE = "mode";

    // parameter objects
    private String mSliderLabel;
    private String mListLabel;
    private Integer mNTextField;

    // important ui elements
    LinearLayout inputContainer;
    private ArrayList<EditText> textInput = new ArrayList<>();
    private Slider slider;

    private DailyReportViewModel viewModel;
    private String inputType;


    public InputFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param sliderLabel displayed text over the slider
     * @param listLabel displayed text over the list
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

        setupLabels(view);
        setupInputFields(view);
        setupAddButton(view);
        setupSlider(view);

        return view;
    }


    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        slider = view.findViewById(R.id.slider);

        // set observer to listen for changes InputModel (ViewModel -> UI)
        if ("mood".equals(inputType)) {
            viewModel.getMood().observe(
                    getViewLifecycleOwner(),
                    this::updateUI
            );
        } else if ("prod".equals(inputType)) {
            viewModel.getProductivity().observe(
                    getViewLifecycleOwner(),
                    this::updateUI
            );
        }


    }

    @Override
    public void onPause(){
        super.onPause();
        viewModel.saveReport();
    }

    @Override
    public void onDestroyView(){
        super.onDestroyView();

        slider = null;
        textInput = null;
    }



    private void updateUI(InputModel model){
        slider.setValue(model.getSliderValue());

        List<InputModel.InputText> inputTexts = model.getTexts();

        if(!inputTexts.isEmpty()) {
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
    public void createNewTextField(int i, InputModel.InputText text){
        int number = i + 1;
        TextView numberText = new TextView(requireContext());
        numberText.setText(number + ".");

        // define layout params for text fields
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, 8, 0 ,8 );

        EditText newTextField = new EditText(requireContext());
        newTextField.setText(text.getText());
        newTextField.setLayoutParams(params);
        newTextField.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if("mood".equals(inputType)){
                    viewModel.getMood().getValue().addText(text);
                }else {
                    viewModel.getProductivity().getValue().addText(text);
                }

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        LinearLayout labeledTextField = new LinearLayout(requireContext());
        labeledTextField.addView(numberText);
        labeledTextField.addView(newTextField);

        inputContainer.addView(labeledTextField);
        textInput.add(newTextField);
    }

    public void setupLabels(View view){
        TextView sliderLabelView = view.findViewById(R.id.sliderLabel);
        sliderLabelView.setText(mSliderLabel);

        TextView listLabelView = view.findViewById(R.id.listLabel);
        listLabelView.setText(mListLabel);
    }

    public void setupInputFields(View view){
        for (int i = 0; i < mNTextField ; i++){
            createNewTextField(i, new InputModel.InputText(0, ""));
        }
    }

    public void setupSlider(View view){
        Slider slider = view.findViewById(R.id.slider);

        slider.addOnChangeListener((sliderView, value, fromUser) -> {
            if(fromUser){
                if ("mood".equals(inputType)) {
                    viewModel.getMood().getValue().setSliderValue(value);
                } else {
                    viewModel.getProductivity().getValue().setSliderValue(value);
                }
            }
        });
    }

    public void setupAddButton(View view){
        Button addButton = view.findViewById(R.id.addButton);

        addButton.setOnClickListener( v -> {
            createNewTextField(mNTextField, new InputModel.InputText(0, ""));
            mNTextField++;
        });
    }

    public ArrayList<String> getTextInputs() {
        ArrayList<String> results = new ArrayList<>();

        for (EditText field : textInput) {
            results.add(field.getText().toString());
        }

        return results;
    }

}