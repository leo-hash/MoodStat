package moodstat.ui.viewmodels;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.Objects;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.repositories.DailyReportRepository;
import moodstat.ui.utils.DomainInputMapper;


/**
 * stores UI state and connects it to the repository (where the business logic is)
 * LiveData-object is used to store data and use the Observer pattern to watch for changes of the data.
 * Instead of a normal Observable it's aware of the Life Cycle of app components.
 */
public class DailyReportViewModel extends ViewModel {
    private static final String TAG = "DailyReportViewModel";
    private final DailyReportRepository repo;
    private DomainReportModel report;       // TODO: remove, input model should be the only relevant one

    private final MutableLiveData<ReportInputModel> inputModel;



    public DailyReportViewModel(DailyReportRepository repo){
        this.repo = repo;
        this.inputModel = new MutableLiveData<>();
        loadReport();
    }

    public void loadReport(){
        Log.d(TAG, "Try to load report");
        repo.getReport(LocalDate.now(), reportData ->{

            if (reportData == null) {
                report = new DomainReportModel(LocalDate.now());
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
            if( reportData == null ){
                Log.w(TAG, "reportData is null, created new Report");
                this.report = new DomainReportModel(LocalDate.now());
                return;
            }
            report = reportData;
            inputModel.postValue(DomainInputMapper.domainToInputModel(report));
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


    public MutableLiveData<ReportInputModel> getInputModel() {
        return inputModel;
    }

}
