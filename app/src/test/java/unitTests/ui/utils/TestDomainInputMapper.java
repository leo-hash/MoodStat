package unitTests.ui.utils;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.List;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;
import moodstat.ui.utils.DomainInputMapper;
import moodstat.ui.viewmodels.ReportInputModel;
import moodstat.ui.viewmodels.TextInputModel;

public class TestDomainInputMapper {

    public static final double delta = 0.0001;
    DomainReportModel domain;
    ReportInputModel input;


    @Before
    public void setUp(){
        domain = new DomainReportModel(LocalDate.now(), 75.5F, 44.9F);

        domain.addMoodTextItem(new DomainTextModel("MoodText 1"));
        domain.addMoodTextItem(new DomainTextModel(5, "MoodText 2"));

        domain.addProdTextItem(new DomainTextModel("ProdText 1"));
        domain.addProdTextItem(new DomainTextModel(2, "ProdText 2"));


        TextInputModel moodTexts = new TextInputModel(75.5F);
        moodTexts.addText(new TextInputModel.InputText(0, "MoodText 1"));
        moodTexts.addText(new TextInputModel.InputText(0, "MoodText 2"));

        TextInputModel prodTexts = new TextInputModel(25.5F);
        prodTexts.addText(new TextInputModel.InputText(0, "ProdText 1"));
        prodTexts.addText(new TextInputModel.InputText(0, "ProdText 2"));

        input = new ReportInputModel(5, LocalDate.now(), moodTexts, prodTexts);
    }



    @Test
    public void testDomainToInputModel(){
        ReportInputModel mappedInput = DomainInputMapper.domainToInputModel(domain);

        assertEquals(domain.getDate(), mappedInput.getDate());
        assertEquals(domain.getId(), mappedInput.getId());
        assertEquals(domain.getMoodValue(), mappedInput.getMoodInput().getSliderValue(), delta);
        assertEquals(domain.getProdValue(), mappedInput.getProdInput().getSliderValue(), delta);


        List<DomainTextModel> domainTexts = domain.getMoodTexts();
        List<TextInputModel.InputText> inputTexts = mappedInput.getMoodInput().getTexts();
        for (int i = 0; i < domainTexts.size(); i++) {
           assertTrue(compareTextObjects(domainTexts.get(i), inputTexts.get(i)));
        }

        domainTexts = domain.getProdTexts();
        inputTexts = mappedInput.getProdInput().getTexts();
        for (int i = 0; i < domainTexts.size(); i++) {
            assertTrue(compareTextObjects(domainTexts.get(i), inputTexts.get(i)));
        }
    }


    @Test
    public void testInputToDomainModel(){
        DomainReportModel mappedDomain = DomainInputMapper.inputToDomainModel(input);

        assertEquals(input.getId(), mappedDomain.getId());
        assertEquals(input.getDate(), mappedDomain.getDate());
        assertEquals(input.getMoodInput().getSliderValue(), mappedDomain.getMoodValue(), delta);
        assertEquals(input.getProdInput().getSliderValue(), mappedDomain.getProdValue(), delta);

        List<DomainTextModel> domainTexts = mappedDomain.getMoodTexts();
        List<TextInputModel.InputText> inputTexts = input.getMoodInput().getTexts();
        for (int i = 0; i < domainTexts.size(); i++) {
            assertTrue(compareTextObjects(domainTexts.get(i), inputTexts.get(i)));
        }

        domainTexts = mappedDomain.getProdTexts();
        inputTexts = input.getProdInput().getTexts();
        for (int i = 0; i < domainTexts.size(); i++) {
            assertTrue(compareTextObjects(domainTexts.get(i), inputTexts.get(i)));
        }
    }


    private boolean compareTextObjects(DomainTextModel domainText, TextInputModel.InputText inputText){
        if( domainText.getId() != inputText.getDatabaseId() ){ return false; }

        return domainText.getText().equals(inputText.getText());
    }


}
