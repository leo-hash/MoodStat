package androidTests.database.daos;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.AppDatabase;
import moodstat.database.daos.DailyReportDAO;
import moodstat.database.entities.DailyReportEntity;


@RunWith(AndroidJUnit4.class)
public class TestDailyReportDAO {

    private AppDatabase db;
    private DailyReportDAO reportDAO;
    private List<DailyReportEntity> reportList = new ArrayList<>();


    @Before
    public void setUp(){
        Context context = ApplicationProvider.getApplicationContext();

        db = Room.inMemoryDatabaseBuilder(
                context,
                AppDatabase.class
        ).allowMainThreadQueries().build();

        reportList.add(
                new DailyReportEntity(
                        1,
                        75.5F,
                        85.4F,
                        LocalDate.now()
                )
        );

        reportList.add(
                new DailyReportEntity(
                        2,
                        33.5F,
                        85.4F,
                        LocalDate.of(1995, 5, 23)
                )
        );

        reportDAO = db.DailyReportDAO();
        reportDAO.insert(reportList.get(0));
        reportDAO.insert(reportList.get(1));
    }

    @After
    public void tearDown(){
        db.close();
    }


    @Test
    public void testGetAllEntries(){
        assertEquals(reportList, reportDAO.getAllEntries());
    }

    @Test
    public void testGetEntryById(){
        assertEquals(reportList.get(0), reportDAO.getEntryById(1));
        assertEquals(reportList.get(1), reportDAO.getEntryById(2));
    }

    @Test
    public void testGetEntryByDate(){
        assertEquals(reportList.get(0), reportDAO.getEntryByDate(LocalDate.now()));
        assertEquals(reportList.get(1), reportDAO.getEntryByDate(LocalDate.of(1995, 5, 23)));
    }

    @Test
    public void testInsert(){
        DailyReportEntity newEntity = new DailyReportEntity(50F, 30.5F, LocalDate.of(2026, 12, 13));
        long id = reportDAO.insert(newEntity);
        newEntity.setId(id);
        assertEquals(newEntity, reportDAO.getEntryById(id));

        // unique constraint exception because of date
        assertThrows(SQLiteConstraintException.class,
                () -> reportDAO.insert(newEntity)
        );

        // unique constraint exception because of id
        newEntity.setId(1);
        newEntity.setDate(LocalDate.now());
        assertThrows(SQLiteConstraintException.class,
                () -> reportDAO.insert(newEntity)
        );
    }

    @Test
    public void testUpdate(){
        DailyReportEntity newReport1 = new DailyReportEntity(
                1,
                12.5F,
                13F,
                LocalDate.of(2012, 6, 12));
        reportDAO.update(newReport1);
        assertEquals(newReport1, reportDAO.getEntryById(1));

        DailyReportEntity newReport2 = new DailyReportEntity(
                2,
                45F,
                99.9F,
                LocalDate.now());
        reportDAO.update(newReport2);
        assertEquals(newReport2, reportDAO.getEntryById(2));
    }

    @Test
    public void testDelete(){
        reportDAO.delete(reportList.getFirst());
        reportList.removeFirst();
        assertEquals(reportList, reportDAO.getAllEntries());

        reportDAO.delete(reportList.getFirst());
        reportList.removeFirst();
        assertTrue(reportDAO.getAllEntries().isEmpty());
    }
}
