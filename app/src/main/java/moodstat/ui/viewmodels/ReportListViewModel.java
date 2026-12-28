package moodstat.ui.viewmodels;

import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.repositories.DailyReportRepository;
import moodstat.ui.utils.DomainInputMapper;

public class ReportListViewModel extends ViewModel {
    private static final String TAG = ReportInputModel.class.getName();

    private final DailyReportRepository repo;
    private MutableLiveData<List<ReportInputModel>> reports;

    public ReportListViewModel(DailyReportRepository repo){
        this.repo = repo;
        this.reports = new MutableLiveData<>();
        loadReportList();
    }

    public void loadReportList(){
        repo.getAllReports(reportModelList -> {

            if (reportModelList == null){
                // TODO: error handling for empty list
                Log.d(TAG, "reportModelList is null");
                reports = new MutableLiveData<>();
                return;
            }

            if (reportModelList.isEmpty()){
                Log.d(TAG, "reportModelList is empty, add new DailyReport");
                reportModelList.add(new DomainReportModel(LocalDate.now()));

                // TODO: remove, for test purpose only
                reportModelList.add(new DomainReportModel(LocalDate.of(2026, 12, 12)));
                reportModelList.add(new DomainReportModel(LocalDate.of(2026, 12, 13)));
            }

            // TODO: if no Report for today exists, add one

            reports.postValue(DomainInputMapper.domainToInputModel(reportModelList));
        });
    }

    public void saveReportList(){
        List<DomainReportModel> domainReports = DomainInputMapper.inputToDomainModel(Objects.requireNonNull(reports.getValue()));

        repo.saveAllReports(domainReports, ids -> {
            // retrieve list of ids if necessary
        });
    }

    public void addReport(ReportInputModel newReport){
        List<ReportInputModel> reportsData = reports.getValue();

        if(reportsData != null){
            reportsData.add(newReport);
            reports.setValue(reportsData);
        }
    }

    public void deleteReport(ReportInputModel report){
        List<ReportInputModel> reportsData = reports.getValue();

        if(reportsData != null){
            reportsData.remove(report);
            reports.setValue(reportsData);
        }
    }

    public MutableLiveData<List<ReportInputModel>> getReports() {
        return reports;
    }
}
