package moodstat.ui.components;

import android.content.Context;
import android.util.Pair;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import moodstat.ui.utils.DebouncedTextWatcher;
import moodstat.viewmodel.DailyReportViewModel;
import moodstat.viewmodel.InputModel;

public class TextFieldFactory {
    private final Context context;
    private final DailyReportViewModel viewModel;
    private final String inputType;

    public TextFieldFactory(Context context, DailyReportViewModel viewModel, String inputType){
        this.context = context;
        this.viewModel = viewModel;
        this.inputType = inputType;
    }


    public Pair<LinearLayout, EditText> createTextFieldWithContainer(int number,
                                                                     InputModel.InputText text){
        TextView numberText = createNumberedText(number+1);
        EditText editText = createEditText(text);
        LinearLayout labeledTextField = createLabeledTextField(numberText, editText);

        return new Pair<>(labeledTextField, editText);
    }

    private TextView createNumberedText(int number){
        TextView numberText = new TextView(context);
        numberText.setText(number + ".");
        return numberText;
    }

    private LinearLayout.LayoutParams createEditTextParams(){
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
        params.setMargins(0, 8, 0, 8);

        return params;
    }

    private EditText createEditText(InputModel.InputText text){
        EditText editText = new EditText(context);

        editText.setText(text.getText());
        editText.setLayoutParams(createEditTextParams());

        editText.addTextChangedListener(
                new DebouncedTextWatcher(1000, textChange -> {
                    text.setText(editText.getText().toString());
                    viewModel.updateTexts(inputType, text);
                })
        );

        return editText;
    }

    private LinearLayout createLabeledTextField(TextView numberedText, EditText editText){
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.HORIZONTAL);

        container.addView(numberedText);
        container.addView(editText);
        return container;
    }


}
