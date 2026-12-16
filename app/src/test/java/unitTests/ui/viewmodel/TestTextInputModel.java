package unitTests.ui.viewmodel;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import moodstat.ui.viewmodel.TextInputModel;




public class TestTextInputModel {



    public static final double delta = 0.0001;

    public TextInputModel model;
    public TextInputModel.InputText text1;
    public TextInputModel.InputText text2;
    public TextInputModel.InputText text3;

    /*
    TODO: problem with global objects -> call by reference, comparing the same object
     */

    @Before
    public void setUp(){
        model = new TextInputModel(70.0F);
        text1 = new TextInputModel.InputText(5, "Test1");
        text2 = new TextInputModel.InputText(0, "Test2");
        text3 = new TextInputModel.InputText(0, "Test3");
    }

    @Test
    public void testInputText(){
        assertEquals("Test1", text1.getText());
        assertEquals(5, (long) text1.getDatabaseId());

        text1.setText("NewTest");
        text1.setDb_id(101);
        assertEquals("NewTest", text1.getText());
        assertEquals(101, (long) text1.getDatabaseId());

        String s = text2.toString();
        assertTrue(s.contains("id: " + text2.getDatabaseId()));
        assertTrue(s.contains("text: " + text2.getText()));
    }

    @Test
    public void testConstructor(){
        // test default values
        TextInputModel newModel = new TextInputModel();
        assertEquals(50.0F, newModel.getSliderValue(), delta);
        assertTrue( newModel.getTexts().isEmpty());

        assertEquals(70.0F, model.getSliderValue(), delta);

        // IllegalArgumentException for sliderValue
        assertThrows(IllegalArgumentException.class,
                () -> new TextInputModel(100.1F)
        );

        assertThrows(IllegalArgumentException.class,
                () -> new TextInputModel(-0.1F)
        );
    }


    @Test
    public void testSetterGetter(){
        ArrayList<TextInputModel.InputText> inputTexts = new ArrayList<>();
        inputTexts.add(text1);
        inputTexts.add(text2);

        model.setTexts(inputTexts);
        assertEquals(inputTexts, model.getTexts());

        model.setSliderValue(25.0F);
        assertEquals(25.0F, model.getSliderValue(), delta);

        // IllegalArgumentException for sliderValue
        assertThrows(IllegalArgumentException.class,
                () -> model.setSliderValue(100.1F)
        );

        assertThrows(IllegalArgumentException.class,
                () -> model.setSliderValue(-0.1F)
        );
    }

    @Test
    public void testToString(){
        model.addText(text2);
        model.addText(text3);

        String s = model.toString();

        assertTrue(s.contains("sliderValue: " + model.getSliderValue()));
        assertTrue(s.contains(text2.toString()));
        assertTrue(s.contains(text3.toString()));
    }



    @Test
    public void testAddText(){
        // test empty text
        model.addText(new TextInputModel.InputText(1, ""));
        assertTrue(model.getTexts().isEmpty());

        // test new text with db_id == 0 -> add
        model.addText(text2);
        model.addText(text3);

        assertEquals(2 , model.getTexts().size());
        assertEquals(text2, model.getTexts().get(0));
        assertEquals(text3, model.getTexts().get(1));
        // test new id for internal identification
        assertEquals(-1, (long) model.getTexts().get(0).getDatabaseId());
        assertEquals(-2, (long) model.getTexts().get(1).getDatabaseId());

        // test update text
        model.addText(new TextInputModel.InputText(-1, "different Text"));
        assertEquals("different Text", model.getTexts().get(0).getText());
        assertEquals(-1, (long) model.getTexts().get(0).getDatabaseId());

        // test unknown id
        assertThrows(IllegalArgumentException.class,
                () -> model.addText(new TextInputModel.InputText(5, "unknown Text"))
        );

    }






}
