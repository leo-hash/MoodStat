package unitTests.database.entities;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import moodstat.database.entities.ProductivityTextEntity;

public class TestProductivityTextEntity {
    private final long dailyReportId = 1;
    private final String text = "test ProductivityText";
    private ProductivityTextEntity entity;

    @Before
    public void setUp(){
        entity = new ProductivityTextEntity(dailyReportId, text);
    }


    @Test
    public void testConstructor(){
        assertEquals(dailyReportId, entity.getDailyReportId());
        assertEquals(text, entity.getText());
        assertEquals(0, entity.getId());
    }

    @Test
    public void testSetter(){
        entity.setId(5);
        entity.setDailyReportId(10);
        entity.setText("ProductivityText123");

        assertEquals(5, entity.getId());
        assertEquals(10, entity.getDailyReportId());
        assertEquals("ProductivityText123", entity.getText());
    }

    @Test
    public void testToString(){
        String s = entity.toString();

        assertTrue(s.contains("id: " + entity.getId()));
        assertTrue(s.contains("dailyReportId: " + entity.getDailyReportId()));
        assertTrue(s.contains("text: " + entity.getText()));
    }

}
