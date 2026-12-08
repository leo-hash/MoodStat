package moodstat.ui.viewmodel;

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
import moodstat.domain.model.DomainReportModel;
import moodstat.domain.repositories.DailyReportRepository;
import moodstat.ui.utils.DomainInputMapper;


/**
 * stores UI state and connects it to the repository (where the business logic is)
 * LiveData-object is used to store data and use the Observer pattern to watch for changes of the data.
 * Instead of a normal Observable it's aware of the Life Cycle of app components.
 */
public class DailyReportViewModel extends ViewModel {
    private static final String TAG = "ViewModel";
    private final DailyReportRepository repo;
    private DomainReportModel report;

    private MutableLiveData<ReportInputModel> inputModel;
    private LocalDate currentDate;



    public DailyReportViewModel(DailyReportRepository repo){
        this.repo = repo;
        this.currentDate = LocalDate.now();
        this.inputModel = new MutableLiveData<>();
        loadReport();
    }

    public void loadReport(){
        Log.d(TAG, "Try to load report");
        repo.getReport(currentDate, reportData ->{

            if (reportData == null) {
                report = new DomainReportModel(currentDate);
                Log.d(TAG, "Report Empty, created new one");

            } else {
                report = reportData;
            }

            inputModel.postValue(DomainInputMapper.domainToInputModel(report));
            Log.d(TAG, "Report: " + report);
        });
        Log.d(TAG, "Loading Successful");
    }

    public void loadReport(LocalDate date){
        repo.getReport(date, reportData ->{
            report = reportData;
            inputModel.setValue(DomainInputMapper.domainToInputModel(report));
        });
    }

    public void loadReport(long id){
        repo.getReport(id, reportData ->{
            report = reportData;
            inputModel.setValue(DomainInputMapper.domainToInputModel(report));
        });
    }

    public void saveReport(){
        Log.d(TAG, "Try to save report");
        Log.d(TAG, "inputModel : " + inputModel.getValue());

        report = DomainInputMapper.inputToDomainModel(inputModel.getValue());

        repo.saveReport(
                report,
                id -> {
                    report.setId(id);
                    // set inputModel from report to update new id (given by database)
                    inputModel.postValue(DomainInputMapper.domainToInputModel(report));
                }
        );

        Log.d(TAG, "Saving Successful. Report: " + report);

    }

    public void updateTexts(String inputType, TextInputModel.InputText text){
        // Objects.requireNonNull throws early NullPointerException for easy error detection
        // mood etc. shouldn't be null -> programming error
        if ("mood".equals(inputType)){
            Objects.requireNonNull(inputModel.getValue()).moodInput.addText(text);

        } else if ("prod".equals(inputType)) {
            Objects.requireNonNull(inputModel.getValue()).prodInput.addText(text);

        }else {
            Log.w(TAG, "Unknown InputType");
        }
    }

    public void updateSlider(String inputType, float sliderValue){
        // Objects.requireNonNull throws early NullPointerException for easy error detection
        // mood etc. shouldn't be null -> programming error
        if ("mood".equals(inputType)){
            Objects.requireNonNull(inputModel.getValue()).moodInput.setSliderValue(sliderValue);

        } else if ("prod".equals(inputType)) {
            Objects.requireNonNull(inputModel.getValue()).prodInput.setSliderValue(sliderValue);

        }else {
            Log.w(TAG, "Unknown InputType");
        }
    }




    //    ----- GETTER -----

    public LocalDate getCurrentDate() {
        return currentDate;
    }

    public MutableLiveData<ReportInputModel> getInputModel() {
        return inputModel;
    }


    //    ----- SETTER -----

    public void setCurrentDate(LocalDate currentDate) {
        this.currentDate = currentDate;
    }
}
