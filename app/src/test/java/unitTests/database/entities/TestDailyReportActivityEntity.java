package unitTests.database.entities;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

import moodstat.database.entities.DailyReportEntity;


public class TestDailyReportActivityEntity {
    private final static float DELTA = 0.00001F;

    private final float moodValue = 10.F;
    private final float prodValue = 90.F;
    private LocalDate date;
    DailyReportEntity entity;


    @Before
    public void setUp(){
        date = LocalDate.now();
        entity = new DailyReportEntity(moodValue, prodValue, date);

    }


    @Test
    public void testConstructor(){
        assertEquals("MoodValue changed", moodValue, entity.getMoodValue(), DELTA);
        assertEquals("ProductivityValue changed", prodValue, entity.getProductivityValue(), DELTA);
        assertEquals("Date changed", date, entity.getDate());
        assertEquals("id should be 0", 0, entity.getId());
    }

    @Test
    public void testConstructorExceptions(){
        assertThrows(IllegalArgumentException.class, () -> {
           new DailyReportEntity(-0.1F, prodValue, date);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new DailyReportEntity(100.1F, prodValue, date);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new DailyReportEntity(moodValue, -0.1F, date);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new DailyReportEntity(moodValue, 100.1F, date);
        });

        // no exceptions
        new DailyReportEntity(100F, 100F, date);
        new DailyReportEntity(0F, 0F, date);
    }

    @Test
    public void testSetter(){
        entity.setMoodValue(0F);
        assertEquals(0F, entity.getMoodValue(), DELTA);

        entity.setMoodValue(100F);
        assertEquals(100F, entity.getMoodValue(), DELTA);

        entity.setProductivityValue(0F);
        assertEquals(0F, entity.getProductivityValue(), DELTA);

        entity.setProductivityValue(100F);
        assertEquals(100F, entity.getProductivityValue(), DELTA);
    }


    @Test
    public void testSetterExceptions(){
        assertThrows(IllegalArgumentException.class, () -> {
            entity.setMoodValue(-0.1F);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            entity.setMoodValue(100.1F);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            entity.setProductivityValue(-0.1F);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            entity.setProductivityValue(100.1F);
        });

    }

    @Test
    public void testToString(){
        String s = entity.toString();

        assertTrue(s.contains("id: " + entity.getId()));
        assertTrue(s.contains("moodValue: " + entity.getMoodValue()));
        assertTrue(s.contains("productivityValue: " + entity.getProductivityValue()));
        assertTrue(s.contains("date: " + entity.getDate()));
    }
}
