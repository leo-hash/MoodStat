package moodstat.ui.viewmodels;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import moodstat.domain.repositories.DailyReportRepository;

public class AppViewModelFactory implements ViewModelProvider.Factory {
    private final DailyReportRepository repo;

    public AppViewModelFactory(DailyReportRepository repo){
        this.repo = repo;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {

        if (modelClass.isAssignableFrom(DailyReportViewModel.class)) {
            return (T) new DailyReportViewModel(repo);
        }

        if (modelClass.isAssignableFrom(ReportListViewModel.class)) {
            return (T) new ReportListViewModel(repo);
        }

        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
