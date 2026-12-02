package unitTests.viewmodel;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

import moodstat.ui.viewmodel.TextInputModel;

public class TestTextInputModel {

    public TextInputModel model;
    public TextInputModel.InputText text1;
    public TextInputModel.InputText text2;

    @Before
    public void setUp(){
        model = new TextInputModel();
        text1 = new TextInputModel.InputText(5, "Test1");
        text2 = new TextInputModel.InputText(0, "Test2");

        model.addText(text1);
        model.addText(text2);
    }

    @Test
    public void testInputText(){
        List<TextInputModel.InputText> textList = model.getTexts();

        assertEquals(text1, textList.get(0));
    }






}
