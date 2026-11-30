package moodstat.viewmodel;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;
import moodstat.database.entities.ProductivityTextEntity;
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
    private final MutableLiveData<Long> savedReportId = new MutableLiveData<>();

    private LocalDate currentDate;

    private MutableLiveData<InputModel> mood = new MutableLiveData<>(new InputModel());
    private MutableLiveData<InputModel> productivity = new MutableLiveData<>(new InputModel());
    private DailyReportWithText report;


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
                    savedReportId.postValue(id);
                    report.dailyReport.id = id;
                }
        );
        Log.d(TAG, "Saving Successful. Report: " + report);

    }


    private void getReportFromData(){
        if (report.dailyReport == null){
            report.dailyReport = new DailyReportEntity(
                    mood.getValue().getSliderValue(),
                    productivity.getValue().getSliderValue(),
                    currentDate
            );
        } else {
            report.dailyReport.moodValue = mood.getValue().getSliderValue();
            report.dailyReport.productivityValue = productivity.getValue().getSliderValue();
        }

        List<MoodTextEntity> moodTextEntities = new ArrayList<>();
        for (InputModel.InputText text : mood.getValue().getTexts()){
            moodTextEntities.add(
                    new MoodTextEntity(text.getDatabaseId(), text.getText())
            );
        }
        report.moodTexts = moodTextEntities;


        List<ProductivityTextEntity> prodTextEntities = new ArrayList<>();
        for (InputModel.InputText text : productivity.getValue().getTexts()){
            prodTextEntities.add(
                    new ProductivityTextEntity(text.getDatabaseId(), text.getText())
            );
        }
        report.productivityTexts = prodTextEntities;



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
                reportData.dailyReport.moodValue
        );

        prodModel.setDataFromTextEntity(
                reportData.productivityTexts,
                reportData.dailyReport.productivityValue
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
