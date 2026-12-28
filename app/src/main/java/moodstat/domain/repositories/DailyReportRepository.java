package moodstat.domain.repositories;

import android.util.Log;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

import moodstat.database.AppDatabase;
import moodstat.database.daos.DailyReportDAO;
import moodstat.database.daos.MoodTextDAO;
import moodstat.database.daos.ProductivityTextDAO;
import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;
import moodstat.database.entities.ProductivityTextEntity;
import moodstat.database.entities.TextEntity;
import moodstat.database.relations.DailyReportWithText;
import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.EntityDomainMapper;


/**
 * encapsulates the business logic for accessing the data binding objects of the database
 * via executer (in an own thread)
 */
public class DailyReportRepository {
    private static final String TAG = "Repository";

    private final AppDatabase database;

    private final DailyReportDAO dailyReportDAO;
    private final MoodTextDAO moodTextDAO;
    private final ProductivityTextDAO productivityTextDAO;

    private final ExecutorService executor;

    public DailyReportRepository(AppDatabase database){
        this.database = database;

        this.dailyReportDAO = database.DailyReportDAO();
        this.moodTextDAO = database.MoodTextDAO();
        this.productivityTextDAO = database.ProductivityTextDAO();

        this.executor = Executors.newSingleThreadExecutor();
    }

    public void saveReport(DomainReportModel domainModel,
                           Consumer<Long> callback){
        DailyReportWithText report = EntityDomainMapper.domainModelToEntity(domainModel);
        executor.execute(() -> {
            long id;

            if (report.dailyReport.getId() == 0) {
                id = insertReportWithTexts(report);
                Log.d(TAG, "New Report saved with ID: " + id);

            } else {
                id = updateReportWithTexts(report);
                Log.d(TAG, "Report updated with ID: " + id);
            }

            callback.accept(id);
        });
    }

    public void saveAllReports(List<DomainReportModel> domainModels, Consumer<List<Long>> callback){
        List<Long> ids = new ArrayList<>();

        for (DomainReportModel model: domainModels) {
            saveReport(model, ids::add);
        }

        callback.accept(ids);
    }


    // TODO: add paging, so you don't need to load all reports at once

    /*
     * maybe a bad idea to do so much in one transaction? (for loop) -> long blocking of db
     */
    public void getAllReports(Consumer<List<DomainReportModel>> callback){
        executor.execute(() -> {
            database.runInTransaction(()->{
                List<DailyReportEntity> reports = dailyReportDAO.getAllEntries();
                List<DomainReportModel> result = new ArrayList<>();

                for (DailyReportEntity report : reports) {
                    if(report == null){
                        continue;
                    }

                    DailyReportWithText reportWithText = new DailyReportWithText();
                    reportWithText.dailyReport = report;

                    reportWithText.moodTexts = moodTextDAO.getEntryByReportId(report.getId());
                    reportWithText.productivityTexts = productivityTextDAO.getEntryByReportId(report.getId());

                    result.add(EntityDomainMapper.entityToDomainModel(reportWithText));
                }

                callback.accept(result);
            });
        });
    }


    public void getReport(long id, Consumer<DomainReportModel> callback) {
        executor.execute(() -> {
            DailyReportWithText report = getReportWithText(
                    () -> dailyReportDAO.getEntryById(id)
            );

            DomainReportModel model = EntityDomainMapper.entityToDomainModel(report);
            callback.accept(model);
        });
    }

    public void getReport(LocalDate date, Consumer<DomainReportModel> callback) {
        executor.execute(() -> {
            DailyReportWithText report = getReportWithText(
                    () -> dailyReportDAO.getEntryByDate(date)
            );

            DomainReportModel model = EntityDomainMapper.entityToDomainModel(report);
            callback.accept(model);
        });
    }



    private DailyReportWithText getReportWithText(Supplier<DailyReportEntity> query){
        return database.runInTransaction(() -> {
            DailyReportEntity report = query.get();
            DailyReportWithText reportWithText = new DailyReportWithText();

            if ( report == null ){
                return null;
            }
            reportWithText.dailyReport = report;


            // TODO: if statement really necessary? or just:
            // reportWithText.moodTexts = moodTextDAO.getEntryByReportId(report.getId());

            List<MoodTextEntity> loadedMoodTexts = moodTextDAO.getEntryByReportId(report.getId());
            if (loadedMoodTexts != null){
                reportWithText.moodTexts = loadedMoodTexts;
            }

            List<ProductivityTextEntity> loadedProdText = productivityTextDAO.getEntryByReportId(report.getId());
            if (loadedProdText != null){
                reportWithText.productivityTexts = loadedProdText;
            }

            return reportWithText;
        });
    }


    private long insertReportWithTexts(DailyReportWithText report){
        return database.runInTransaction(() -> {
            long reportId = dailyReportDAO.insert(report.dailyReport);

            // set reportId and insert all moodTexts
            for (MoodTextEntity text : report.moodTexts){
                text.setDailyReportId(reportId);
            }
            moodTextDAO.insertAll(report.moodTexts);

            // set reportId and insert all productivityTexts
            for (ProductivityTextEntity text : report.productivityTexts) {
                text.setDailyReportId(reportId);
            }
            productivityTextDAO.insertAll(report.productivityTexts);

            return reportId;
        });

    }


    private long updateReportWithTexts(DailyReportWithText report){
        return database.runInTransaction(() -> {

            dailyReportDAO.update(report.dailyReport);

            // sync and update moodText
            List<List<MoodTextEntity>> moodLists = syncTextEntities(
                    report.dailyReport.getId(),
                    report.moodTexts,
                    moodTextDAO.getEntryByReportId(report.dailyReport.getId())
            );

            moodTextDAO.insertAll(moodLists.get(0));
            moodTextDAO.updateAll(moodLists.get(1));
            moodTextDAO.deleteAll(moodLists.get(2));

            // sync and update productivityText
            List<List<ProductivityTextEntity>> productivityList = syncTextEntities(
                    report.dailyReport.getId(),
                    report.productivityTexts,
                    productivityTextDAO.getEntryByReportId(report.dailyReport.getId())
            );

            productivityTextDAO.insertAll(productivityList.get(0));
            productivityTextDAO.updateAll(productivityList.get(1));
            productivityTextDAO.deleteAll(productivityList.get(2));

            return report.dailyReport.getId();
        });
    }

    /**
     *
     * @param reportId id of the current report
     * @param newTexts new texts of type TextEntity coming from the frontend -> insert/update?
     * @param oldTexts old database of type TextEntity entries -> update/delete?
     * @return List with 3 elements:
     * 1. List<TextEntity> toInsert,
     * 2. List<TextEntity> toUpdate,
     * 3. List<TextEntity> toDelete
     */
    private  <T extends TextEntity> List<List<T>> syncTextEntities(long reportId,
                                                   List<T> newTexts,
                                                   List<T> oldTexts){
        Map<Long, T> oldEntries = new HashMap<>();
        Set<Long> newEntryIds = new HashSet<>();

        List<T> toInsert = new ArrayList<>();
        List<T> toUpdate = new ArrayList<>();
        List<T> toDelete = new ArrayList<>();

        for ( T entity : oldTexts ){
            oldEntries.put(entity.getId(), entity);
        }

        for (T entity : newTexts){
            entity.setDailyReportId(reportId);

//            if (entity.getId() < 0) {
//                entity.setId(0);
//            }

            if (entity.getId() == 0){
                // new entities
                toInsert.add(entity);

            } else {
                if ( !oldEntries.containsKey(entity.getId()) ){
                    // ID != 0 AND Not in oldEntries -> no new entry(insert) and no old entry(update)
                    throw new IllegalArgumentException("Unknown TextEntity ID: " + entity.getId());
                }

                if ( !newEntryIds.add(entity.getId()) ){
                    throw new IllegalArgumentException("Two TextEntities with same ID: " + entity.getId());
                }

                toUpdate.add(entity);
            }
        }

        // find all old entities, which no longer exist in new list
        for (T entity : oldTexts){
            if (!newEntryIds.contains(entity.getId())){
                toDelete.add(entity);
            }
        }

        return Arrays.asList(toInsert, toUpdate, toDelete);
    }
}
