package unitTests.domain.models;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import moodstat.domain.model.DomainTextModel;

public class TestDomainTextModel {

    DomainTextModel textModel;

    @Before
    public void setUp(){
        textModel = new DomainTextModel(1, "Test");
    }

    @Test
    public void testConstructor(){
        DomainTextModel textModel1 = new DomainTextModel("new Text");
        assertEquals("new Text", textModel1.getText());
        assertEquals(0, textModel1.getId());

        DomainTextModel textModel2 = new DomainTextModel(5, "new Text 2");
        assertEquals("new Text 2", textModel2.getText());
        assertEquals(5, textModel2.getId());

    }

    @Test
    public void testGetterSetter(){
        textModel.setText("Test 2");
        assertEquals("Test 2", textModel.getText());

        textModel.setId(7);
        assertEquals(7, textModel.getId());

    }

    @Test
    public void testToString(){
        String s = textModel.toString();

        assertTrue(s.contains("id=" + 1));
        assertTrue(s.contains("text='Test'"));
    }

}
