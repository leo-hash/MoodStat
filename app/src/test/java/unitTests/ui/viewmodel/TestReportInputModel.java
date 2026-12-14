package unitTests.ui.viewmodel;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.ui.viewmodel.ReportInputModel;
import moodstat.ui.viewmodel.TextInputModel;


public class TestReportInputModel {

    public ReportInputModel report;
    public TextInputModel moodInput = new TextInputModel(75.0F);
    public TextInputModel prodInput = new TextInputModel(25.0F);
    public List<TextInputModel.InputText> moodTexts = new ArrayList<>();
    public List<TextInputModel.InputText> prodTexts = new ArrayList<>();


    @Before
    public void setUp(){
        moodTexts.add(new TextInputModel.InputText(0, "moodText 1"));
        moodTexts.add(new TextInputModel.InputText(0, "moodText 2"));
        moodTexts.add(new TextInputModel.InputText(0, "moodText 3"));

        prodTexts.add(new TextInputModel.InputText(0, "prodText 1"));
        prodTexts.add(new TextInputModel.InputText(0, "prodText 2"));
        prodTexts.add(new TextInputModel.InputText(0, "prodText 3"));

        moodInput.setTexts(moodTexts);
        prodInput.setTexts(prodTexts);

        report = new ReportInputModel(5, LocalDate.now(), moodInput, prodInput);
    }

    @Test
    public void testConstructor(){
        assertEquals(5, report.getId());
        assertEquals(LocalDate.now(), report.getDate());
        assertEquals(moodInput, report.getMoodInput());
        assertEquals(prodInput, report.getProdInput());

        LocalDate date = LocalDate.of(1995, 5, 23);
        report = new ReportInputModel(1, date);
        assertEquals(1, report.getId());
        assertEquals(date, report.getDate());
        assertNull(report.getMoodInput());
        assertNull(report.getProdInput());
    }

    @Test
    public void testToString(){
        String s = report.toString();

        assertTrue(s.contains("id=5"));
        assertTrue(s.contains("date=" + LocalDate.now() ));
        assertTrue(s.contains("moodInput=" + moodInput ));
        assertTrue(s.contains("prodInput=" + prodInput ));
    }

    @Test
    public void testGetterSetter(){
        LocalDate date = LocalDate.of(1995, 5, 23);
        report.setDate(date);
        assertEquals(date, report.getDate());

        report.setId(15);
        assertEquals(15, report.getId());

        TextInputModel moodInput = new TextInputModel(33.3F);
        report.setMoodInput(moodInput);
        assertEquals(moodInput, report.getMoodInput());

        TextInputModel prodInput = new TextInputModel(66.6F);
        report.setProdInput(prodInput);
        assertEquals(prodInput, report.getProdInput());
    }
}
