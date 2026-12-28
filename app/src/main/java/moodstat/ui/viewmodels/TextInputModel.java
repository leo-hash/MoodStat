package moodstat.ui.viewmodels;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

public class TextInputModel {
    private static final String TAG = "InputModel";

    private static final double delta = 0.0001;
    private Float sliderValue = 50.0F;
    private List<InputText> texts = new ArrayList<>();
    private long idCounter = -1;

    public TextInputModel(){

    }

    public TextInputModel(float sliderValue){
        if (sliderValue > 100.0 + delta){
            throw new IllegalArgumentException("sliderValue greater than 100.0");
        }
        if (sliderValue < 0.0 - delta){
            throw new IllegalArgumentException("sliderValue smaller than 0.0");
        }
        this.setSliderValue(sliderValue);
    }


    /**
     * adds InputText to list
     * if id already in use, update text
     *
     * @param newText new InputText object
     */
    public void addText(InputText newText){
        Log.d(TAG, "newText: " + newText);
        if( newText.text.isEmpty() ){
            Log.d(TAG, "Abort: Text empty. ");
            return;
        }

        // add text
        if( newText.db_id == 0){
            Log.d(TAG, "New Text, add to list ");
            texts.add(newText);
            // give new db_id < 0 to identify newly created entries and avoid duplication bug
            newText.db_id = idCounter;
            idCounter--;
            return;
        }

        // Update Text
        for (InputText oldText: texts) {
            if( newText.db_id == oldText.db_id ){
                Log.d(TAG, "Old Text, update ");
                oldText.text = newText.text;
                return;
            }
        }

        // id != 0 but not in list
        throw new IllegalArgumentException("newText has unknown id: " + newText.db_id);
    }

    @NonNull
    @Override
    public String toString() {
        StringBuilder string = new StringBuilder("InputModel: {");

        string.append("sliderValue: ").append(sliderValue).append(", ");

        string.append("texts: [");
        if (texts != null) {
            for (InputText text : texts) {
                string.append(text.toString()).append(", ");
            }
        }
        string.append("], } ");

        return string.toString();
    }

    public List<InputText> getTexts() {
        return texts;
    }

    public float getSliderValue() {
        return sliderValue;
    }

    public void setSliderValue(float sliderValue) {
        if (sliderValue > 100.0 + delta){
            throw new IllegalArgumentException("sliderValue greater than 100.0");
        }
        if (sliderValue < 0.0 - delta){
            throw new IllegalArgumentException("sliderValue smaller than 0.0");
        }
        this.sliderValue = sliderValue;
    }

    // setter is used in Mapper and maybe in other initializations, therefore
    // it should assume valid id's, no need for the same logic as in addText()
    public void setTexts(List<InputText> texts) {
        this.texts = texts;
    }

    public static class InputText{
        private long db_id = 0;
        private String text = "";


        public InputText(long id, String text ){
            this.db_id = id;
            this.text = text;
        }

        public Long getDatabaseId(){
            return db_id;
        }

        public String getText(){
            return text;
        }

        public void setDb_id(long db_id) {
            this.db_id = db_id;
        }

        public void setText(String text) {
            this.text = text;
        }

        @NonNull
        @Override
        public String toString() {
            return "InputText { id: " + db_id + " ,text: "  + text + " }";
        }
    }
}
