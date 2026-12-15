package unitTests.domain.models;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;
import moodstat.database.entities.ProductivityTextEntity;
import moodstat.database.entities.TextEntity;
import moodstat.database.relations.DailyReportWithText;
import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;
import moodstat.domain.model.EntityDomainMapper;

public class TestEntityDomainMapper {
    public static final double delta = 0.0001;

    LocalDate date = LocalDate.of(1995, 5, 23);

    List<DomainTextModel> moodTextsDomain;
    List<DomainTextModel> prodTextsDomain;
    DomainReportModel domain;

    List<MoodTextEntity> moodTextEntities;
    List<ProductivityTextEntity> prodTextEntities;
    DailyReportWithText entity;



    @Before
    public void setUp(){
        // Domain
        moodTextsDomain = List.of(
                new DomainTextModel(15, "MoodText 1"),
                new DomainTextModel(82, "MoodText 2"),
                new DomainTextModel(75, "MoodText 3")
        );

        prodTextsDomain = List.of(
                new DomainTextModel(33, "ProdText 1"),
                new DomainTextModel(28, "ProdText 2"),
                new DomainTextModel(126, "ProdText 3")
        );

        domain = new DomainReportModel(51, date, 75.5F, 25.5F, moodTextsDomain, prodTextsDomain);

        // Entities
        moodTextEntities = List.of(
                new MoodTextEntity(12, 13, "MoodText 1"),
                new MoodTextEntity(55, 13, "MoodText 2"),
                new MoodTextEntity(31, 13, "MoodText 3")
        );

        prodTextEntities = List.of(
                new ProductivityTextEntity(1, 13, "ProdText 1"),
                new ProductivityTextEntity(2, 13, "ProdText 2"),
                new ProductivityTextEntity(3, 13, "ProdText 3")
        );

        entity = new DailyReportWithText();
        entity.dailyReport = new DailyReportEntity(13, 66.6F, 84.6F, date);
        entity.moodTexts = moodTextEntities;
        entity.productivityTexts = prodTextEntities;

    }



    @Test
    public void testEntityToDomainModel(){
        DomainReportModel newDomain = EntityDomainMapper.entityToDomainModel(entity);

        assertEquals(entity.dailyReport.getId(), newDomain.getId());
        assertEquals(entity.dailyReport.getDate(), newDomain.getDate());
        assertEquals(entity.dailyReport.getMoodValue(), newDomain.getMoodValue(), delta);
        assertEquals(entity.dailyReport.getProductivityValue(), newDomain.getProdValue(), delta);

        List<DomainTextModel> moodTextModels = newDomain.getMoodTexts();
        System.out.println(moodTextModels);
        System.out.println(moodTextModels.size());
        for (int i = 0; i < moodTextModels.size(); i++) {
            assertTrue(
                    compareTextObjects(moodTextEntities.get(i), moodTextModels.get(i))
            );
        }

        List<DomainTextModel> prodTextModels = newDomain.getProdTexts();
        System.out.println(prodTextModels);
        for (int i = 0; i < prodTextModels.size(); i++) {
            assertTrue(
                    compareTextObjects(prodTextEntities.get(i), prodTextModels.get(i))
            );
        }
    }

    @Test
    public void testDomainModelToEntity(){
        DailyReportWithText newEntity = EntityDomainMapper.domainModelToEntity(domain);

        assertEquals(domain.getId(), newEntity.dailyReport.getId());
        assertEquals(domain.getDate(), newEntity.dailyReport.getDate());
        assertEquals(domain.getMoodValue(), newEntity.dailyReport.getMoodValue(), delta);
        assertEquals(domain.getProdValue(), newEntity.dailyReport.getProductivityValue(), delta);

        List<MoodTextEntity> moodTextEntityList = newEntity.moodTexts;
        for (int i = 0; i < moodTextEntityList.size(); i++) {
            assertTrue(
                    compareTextObjects(moodTextEntityList.get(i), moodTextsDomain.get(i))
            );
        }

        List<ProductivityTextEntity> prodTextEntityList = newEntity.productivityTexts;
        for (int i = 0; i < prodTextEntityList.size(); i++) {
            assertTrue(
                    compareTextObjects(prodTextEntityList.get(i), prodTextsDomain.get(i))
            );
        }
    }


    private boolean compareTextObjects(TextEntity textEntity, DomainTextModel textModel){
        if( !textEntity.getText().equals(textModel.getText())){
            return false;
        }

        return textEntity.getId() == textModel.getId();
    }
}
