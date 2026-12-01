package moodstat.viewmodel;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;

import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;
import moodstat.database.entities.ProductivityTextEntity;
import moodstat.database.entities.TextEntity;
import moodstat.database.relations.DailyReportWithText;
import moodstat.repositories.DailyReportRepository;


/**
 * stores UI state and connects it to the repository (where the business logic is)
 * LiveData-object is used to store data and use the Observer pattern to watch for changes of the data.
 * Instead of a normal Observable it's aware of the Life Cycle of app components.
 */
public class DailyReportViewModel extends ViewModel {
    private static final String TAG = "ViewModel";
    private final DailyReportRepository repo;
    private DailyReportWithText report;
    private MutableLiveData<InputModel> mood = new MutableLiveData<>(new InputModel());
    private MutableLiveData<InputModel> productivity = new MutableLiveData<>(new InputModel());
    private LocalDate currentDate;



    public DailyReportViewModel(DailyReportRepository repo){
        this.repo = repo;
        this.currentDate = LocalDate.now();
        loadReport();
    }

    public void loadReport(){
        Log.d(TAG, "Try to load report");
        repo.getReport(currentDate, reportData ->{
            report = reportData;

            if (report != null) {
                getDataFromReport(reportData);

            } else {
               report = new DailyReportWithText();
               Log.d(TAG, "Report Empty, created new one");
            }
            Log.d(TAG, "Report: " + report);
        });
        Log.d(TAG, "Loading Successful");
    }

    public void loadReport(LocalDate date){
        repo.getReport(date, reportData ->{
            report = reportData;
            getDataFromReport(reportData);
        });
    }

    public void loadReport(long id){
        repo.getReport(id, reportData ->{
            report = reportData;
            getDataFromReport(reportData);
        });
    }

    public void saveReport(){
        Log.d(TAG, "Try to save report");
        Log.d(TAG, "Mood Input Data : " + mood.getValue());
        Log.d(TAG, "Productivity Input Data : " + productivity.getValue());

        getReportFromData();

        repo.saveReport(
                report.dailyReport,
                report.moodTexts,
                report.productivityTexts,
                id -> {
                    report.dailyReport.setId(id);
                }
        );
        Log.d(TAG, "Saving Successful. Report: " + report);

    }

    public void updateTexts(String inputType, InputModel.InputText text){
        // Objects.requireNonNull throws early NullPointerException for easy error detection
        // mood etc. shouldn't be null -> programming error
        if ("mood".equals(inputType)){
            Objects.requireNonNull(mood.getValue()).addText(text);

        } else if ("prod".equals(inputType)) {
            Objects.requireNonNull(productivity.getValue()).addText(text);

        }else {
            Log.w(TAG, "Unknown InputType");
        }
    }

    public void updateSlider(String inputType, float sliderValue){
        // Objects.requireNonNull throws early NullPointerException for easy error detection
        // mood etc. shouldn't be null -> programming error
        if ("mood".equals(inputType)){
            Objects.requireNonNull(mood.getValue()).setSliderValue(sliderValue);

        } else if ("prod".equals(inputType)) {
            Objects.requireNonNull(productivity.getValue()).setSliderValue(sliderValue);

        }else {
            Log.w(TAG, "Unknown InputType");
        }
    }


    private void getReportFromData(){
        if (report.dailyReport == null){
            report.dailyReport = new DailyReportEntity(
                    Objects.requireNonNull(mood.getValue()).getSliderValue(),
                    Objects.requireNonNull(productivity.getValue()).getSliderValue(),
                    currentDate
            );

        } else {
            report.dailyReport.setMoodValue(Objects.requireNonNull(mood.getValue()).getSliderValue());
            report.dailyReport.setProductivityValue(Objects.requireNonNull(productivity.getValue()).getSliderValue());
        }

        report.moodTexts = mapTexts(
                mood.getValue().getTexts(),
                MoodTextEntity::new
        );

        report.productivityTexts = mapTexts(
                productivity.getValue().getTexts(),
                ProductivityTextEntity::new
        );

    }

    /**
     * converts a list of inputTexts into a list of TextEntities for storing in report
     *
     * @param textList List of InputModel.InputText
     * @param factory Constructor of the specific subclass, so that the right type can be created
     * @return List of TextEntities
     * @param <T> TextEntity, so MoodTextEntity or ProductivityTextEntity
     */
    private <T extends TextEntity> List<T> mapTexts(List<InputModel.InputText> textList,
                                                    BiFunction<Long, String, T> factory){
        List<T> entities = new ArrayList<>();

        for (InputModel.InputText text : textList){
            entities.add( factory.apply(text.getDatabaseId(), text.getText()));
        }

        return entities;
    }


    private void getDataFromReport(DailyReportWithText reportData){
        InputModel moodModel = mood.getValue();
        InputModel prodModel = productivity.getValue();

        if(moodModel == null || prodModel == null){
            Log.w(TAG, "Null Pointer: Not able to load InputModel from MutableLiveData<>(new InputModel())");
            return;
        }

        moodModel.setDataFromTextEntity(
                reportData.moodTexts,
                reportData.dailyReport.getMoodValue()
        );

        prodModel.setDataFromTextEntity(
                reportData.productivityTexts,
                reportData.dailyReport.getProductivityValue()
        );

        mood.postValue(moodModel);
        productivity.postValue(prodModel);
    }


    //    ----- GETTER -----

    public LocalDate getCurrentDate() {
        return currentDate;
    }

    public MutableLiveData<InputModel> getMood() {
        return mood;
    }

    public MutableLiveData<InputModel> getProductivity() {
        return productivity;
    }

    //    ----- SETTER -----

    public void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }
}
