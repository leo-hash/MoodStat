package moodstat.ui.viewmodel;

import android.util.Log;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

import moodstat.database.entities.TextEntity;

public class TextInputModel {

    private static final String TAG = "InputModel";

    private Float sliderValue = 50.0F;
    private List<InputText> texts = new ArrayList<>();
    private static long idCounter = -1;

    public TextInputModel(){

    }

    public TextInputModel(float sliderValue){
        this.setSliderValue(sliderValue);
    }

    public  <T extends TextEntity> void setDataFromTextEntity(List<T> entity, float sliderValue){
        this.sliderValue = sliderValue;

        if (entity != null ){
            List<InputText> textList = new ArrayList<>();
            for (T text : entity ){
                textList.add(new InputText(text.getId(), text.getText()));
            }
            texts = textList;
        }
    }


    /**
     * adds InputText to list
     * if id already in use, update text
     *
     * @param newText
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
                oldText = newText;
                return;
            }
        }

        // id != 0 but not in list
        Log.d(TAG, "Id != 0, but also not in list. Just add to list ...");
        texts.add(newText);
    }

    @NonNull
    @Override
    public String toString() {
        String string = "InputModel: {";

        string += "sliderValue: " + sliderValue + ", ";

        string += "texts: [";
        if (texts != null) {
            for (InputText text : texts) {
                string += text.toString() + ", ";
            }
        }
        string += "], } ";

        return string;
    }

    public List<InputText> getTexts() {
        return texts;
    }

    public float getSliderValue() {
        return sliderValue;
    }

    public void setSliderValue(float sliderValue) {
        this.sliderValue = sliderValue;
    }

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
