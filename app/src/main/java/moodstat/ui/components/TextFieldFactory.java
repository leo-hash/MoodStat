package moodstat.ui.components;

import android.content.Context;
import android.util.Pair;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

import moodstat.ui.utils.DebouncedTextWatcher;
import moodstat.ui.viewmodels.TextInputModel;

public class TextFieldFactory {
    private final Context context;
    Consumer<TextInputModel.InputText> onTextChanged;

    public TextFieldFactory(Context context, Consumer<TextInputModel.InputText> onTextChanged){
        this.context = context;
        this.onTextChanged = onTextChanged;
    }


    public Pair<LinearLayout, EditText> createTextFieldWithContainer(int number,
                                                                     TextInputModel.InputText text){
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

    private EditText createEditText(TextInputModel.InputText text){
        EditText editText = new EditText(context);

        editText.setText(text.getText());
        editText.setLayoutParams(createEditTextParams());

        editText.addTextChangedListener(
                new DebouncedTextWatcher(1000, textChange -> {
                    text.setText(editText.getText().toString());
                    onTextChanged.accept(text);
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
