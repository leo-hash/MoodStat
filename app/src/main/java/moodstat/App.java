package moodstat;

import android.app.Application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.AppDatabase;
import moodstat.domain.model.DomainReportModel;
import moodstat.domain.repositories.DailyReportRepository;



/**
 * class is created once when the application is started
 * initializes database and provides global access to repositories
 */
public class App extends Application {
    private DailyReportRepository repo;

    @Override
    public void onCreate(){
        super.onCreate();

        AppDatabase db = AppDatabase.getInstance(this);
        repo = new DailyReportRepository(db);


        // TODO: remove, for testing purposes only
        repo.getAllReports(reports -> {
            if(reports == null){
                List<DomainReportModel> testReports = new ArrayList<>();
                testReports.add(new DomainReportModel(LocalDate.of(2026, 12, 12)));
                testReports.add(new DomainReportModel(LocalDate.of(2026, 12, 13)));
                repo.saveAllReports(testReports, ids -> {});
            }
        });
    }

    public DailyReportRepository getRepo() {
        return repo;
    }

}
