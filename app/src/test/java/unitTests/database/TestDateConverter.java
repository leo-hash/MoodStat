package unitTests.database;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;

import moodstat.database.DateConverter;

public class TestDateConverter {

    private LocalDate date;

    @Before
    public void setUp(){
        date = LocalDate.now();
    }

    @Test
    public void testToLocalDate(){
        LocalDate parsedDate = DateConverter.toLocalDate(date.toString());
        assertEquals(date, parsedDate);
    }

    @Test
    public void testFromLocalDate(){
        String sDate = DateConverter.fromLocalDate(date);
        assertEquals(date.toString(), sDate);
    }

}
