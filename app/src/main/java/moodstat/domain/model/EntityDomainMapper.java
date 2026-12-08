package moodstat.domain.model;

import android.util.Log;

import java.time.LocalDate;

import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;
import moodstat.database.entities.ProductivityTextEntity;
import moodstat.database.entities.TextEntity;
import moodstat.database.relations.DailyReportWithText;

public class EntityDomainMapper {
    private final static String TAG = "EntityDomainMapper";

    public static DomainReportModel entityToDomainModel(DailyReportWithText entity){
        if( entity == null || entity.dailyReport == null){
            Log.w(TAG, "entity or entity.dailyReport == null");
            return null;
        }

        DomainReportModel model = new DomainReportModel(
                entity.dailyReport.getId(),
                entity.dailyReport.getDate(),
                entity.dailyReport.getMoodValue(),
                entity.dailyReport.getProductivityValue()
        );


        for (TextEntity textEntity : entity.moodTexts) {
            model.addMoodTextItem(
                    new DomainTextModel(
                            textEntity.getId(),
                            textEntity.getText()));
        }

        for (TextEntity textEntity : entity.productivityTexts) {
            model.addProdTextItem(
                    new DomainTextModel(
                            textEntity.getId(),
                            textEntity.getText()));
        }

        return model;
    }


    public static DailyReportWithText DomainModelToEntity(DomainReportModel model){
        DailyReportWithText entity = new DailyReportWithText();

        entity.dailyReport = new DailyReportEntity(
                model.getId(),
                model.getMoodValue(),
                model.getProdValue(),
                model.getDate()
        );

        for (DomainTextModel textModel : model.getMoodTexts() ) {
            entity.moodTexts.add(
                    new MoodTextEntity(
                            textModel.getId(),
                            model.getId(),
                            textModel.getText()
                    ));
        }

        for (DomainTextModel textModel : model.getProdTexts() ) {
            entity.productivityTexts.add(
                    new ProductivityTextEntity(
                            textModel.getId(),
                            model.getId(),
                            textModel.getText()
                    ));
        }

        return entity;
    }

}
