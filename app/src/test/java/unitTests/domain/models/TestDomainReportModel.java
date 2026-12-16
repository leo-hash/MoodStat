package unitTests.domain.models;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;

public class TestDomainReportModel {

    public static final double delta = 0.0001;

    List<DomainTextModel> moodTexts = new ArrayList<>();
    List<DomainTextModel> prodTexts = new ArrayList<>();
    DomainReportModel report;

    @Before
    public void setUp(){
        moodTexts.addAll(List.of(
                new DomainTextModel(1, "MoodTest 1"),
                new DomainTextModel(2, "MoodTest 2")
        ));

        prodTexts.addAll(List.of(
                new DomainTextModel(4, "ProdTest 1"),
                new DomainTextModel(10, "ProdTest 2")
        ));

        report = new DomainReportModel(
                5,
                LocalDate.now(),
                75.5F,
                25.5F,
                new ArrayList<>(List.of(
                        new DomainTextModel(1, "MoodTest 1"),
                        new DomainTextModel(2, "MoodTest 2")
                )),
                new ArrayList<>(List.of(
                        new DomainTextModel(4, "ProdTest 1"),
                        new DomainTextModel(10, "ProdTest 2")
                )));
    }

    @Test
    public void testConstructor(){
        LocalDate date = LocalDate.of(1995, 5, 23);

        assertEquals(5, report.getId());
        assertEquals(LocalDate.now(), report.getDate());
        assertEquals(75.5F, report.getMoodValue(), delta);
        assertEquals(25.5F, report.getProdValue(), delta);
        assertEquals(moodTexts, report.getMoodTexts());
        assertEquals(prodTexts, report.getProdTexts());

        // default values
        report = new DomainReportModel(date);
        assertEquals(0, report.getId());
        assertEquals(date, report.getDate());
        assertEquals(50.0F, report.getMoodValue(), delta);
        assertEquals(50.0F, report.getProdValue(), delta);
        assertTrue(report.getMoodTexts().isEmpty());
        assertTrue(report.getProdTexts().isEmpty());

        // constructor with no lists
        report = new DomainReportModel(13, date, 15.6F, 36.1F);
        assertEquals(13, report.getId());
        assertEquals(date, report.getDate());
        assertEquals(15.6F, report.getMoodValue(), delta);
        assertEquals(36.1F, report.getProdValue(), delta);
        assertTrue(report.getMoodTexts().isEmpty());
        assertTrue(report.getProdTexts().isEmpty());
    }


    @Test
    public void testAddTextItem(){
        DomainTextModel newMoodText = new DomainTextModel(5, "new Mood Text");
        report.addMoodTextItem(newMoodText);
        moodTexts.add(newMoodText);
        assertEquals(moodTexts, report.getMoodTexts());

        DomainTextModel newProdText = new DomainTextModel(7, "new Prod Text");
        report.addProdTextItem(newProdText);
        prodTexts.add(newProdText);
        assertEquals(prodTexts, report.getProdTexts());
    }


    @Test
    public void testToString(){
        String s = report.toString();

        assertTrue(s.contains("id=" + report.getId()));
        assertTrue(s.contains("date=" + report.getDate()));
        assertTrue(s.contains("moodValue=" + report.getMoodValue()));
        assertTrue(s.contains("prodValue=" + report.getProdValue()));
        assertTrue(s.contains("moodTexts=" + report.getMoodTexts()));
        assertTrue(s.contains("prodTexts=" + report.getProdTexts()));

    }


    @Test
    public void testGetterSetter(){
        report.setId(10);
        assertEquals(10, report.getId());

        report.setDate(LocalDate.of(1995, 5, 23));
        assertEquals(LocalDate.of(1995, 5, 23), report.getDate());


        moodTexts = List.of(
                new DomainTextModel(15, "Alt Mood Text 1"),
                new DomainTextModel(22, "Alt Mood Text 2")
        );
        report.setMoodTexts(moodTexts);
        assertEquals(moodTexts, report.getMoodTexts());

        prodTexts = List.of(
                new DomainTextModel(300, "Alt Prod Text 1"),
                new DomainTextModel(150, "Alt Prod Text 2")
        );
        report.setProdTexts(prodTexts);
        assertEquals(prodTexts, report.getProdTexts());

    }

    @Test
    public void testValueSetter(){
        report.setMoodValue(90.5F);
        assertEquals(90.5F, report.getMoodValue(), delta);

        report.setProdValue(10.5F);
        assertEquals(10.5F, report.getProdValue(), delta);

        assertThrows(IllegalArgumentException.class,
                () -> report.setMoodValue(100.1F)
        );

        assertThrows(IllegalArgumentException.class,
                () -> report.setMoodValue(-0.1F)
        );

        assertThrows(IllegalArgumentException.class,
                () -> report.setProdValue(100.1F)
        );

        assertThrows(IllegalArgumentException.class,
                () -> report.setProdValue(-0.1F)
        );
    }



}
