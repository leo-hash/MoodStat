package androidTests.database.daos;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.AppDatabase;
import moodstat.database.daos.DailyReportDAO;
import moodstat.database.daos.MoodTextDAO;
import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.MoodTextEntity;



@RunWith(AndroidJUnit4.class)
public class TestMoodTextDAO {

    private AppDatabase db;
    private MoodTextDAO moodTextDAO;
    private List<MoodTextEntity> texts = new ArrayList<>();



    @Before
    public void setUp(){
        Context context = ApplicationProvider.getApplicationContext();

        db = Room.inMemoryDatabaseBuilder(
                context,
                AppDatabase.class
        ).allowMainThreadQueries().build();

        DailyReportDAO reportDAO = db.DailyReportDAO();
        reportDAO.insert(new DailyReportEntity(1, 5.0F, 5.0F, LocalDate.now()));
        reportDAO.insert(new DailyReportEntity(5, 5.0F, 5.0F, LocalDate.of(1995, 5, 23)));

        texts.add(new MoodTextEntity(1,1, "Text 1"));
        texts.add(new MoodTextEntity(2,1, "Text 2"));
        texts.add(new MoodTextEntity(3,5, "Text 3"));

        moodTextDAO = db.MoodTextDAO();
        moodTextDAO.insertAll(texts);

    }

    @After
    public void tearDown(){
        db.close();
    }

    @Test
    public void testGetAllEntries(){
        assertEquals(texts, moodTextDAO.getAllEntries());
    }

    @Test
    public void testGetEntryById(){
        assertEquals(texts.get(0), moodTextDAO.getEntryById(1));
        assertEquals(texts.get(1), moodTextDAO.getEntryById(2));
        assertEquals(texts.get(2), moodTextDAO.getEntryById(3));

        // entry with this id doesn't exist
        assertNull(moodTextDAO.getEntryById(5));
        assertNull(moodTextDAO.getEntryById(-1));
        assertNull(moodTextDAO.getEntryById(0));
    }

    @Test
    public void testGetEntryByReportId(){
        assertEquals(texts.subList(0, 2), moodTextDAO.getEntryByReportId(1));
        assertEquals(texts.subList(2, 3), moodTextDAO.getEntryByReportId(5));
    }

    @Test
    public void testInsert(){
        // add first text with id=5
        MoodTextEntity newEntry1 = new MoodTextEntity(5, 1, "New Mood Text 1");
        long id = moodTextDAO.insert(newEntry1);
        MoodTextEntity dbEntry1 = moodTextDAO.getEntryById(id);

        assertEquals(id, dbEntry1.getId());
        assertEquals(newEntry1.getDailyReportId(), dbEntry1.getDailyReportId());
        assertEquals(newEntry1.getText(), dbEntry1.getText());

        // add second text with id=0
        MoodTextEntity newEntry2 = new MoodTextEntity(0, 1, "New Mood Text 2");
        id = moodTextDAO.insert(newEntry2);
        MoodTextEntity dbEntry2 = moodTextDAO.getEntryById(id);

        assertEquals(id, dbEntry2.getId());
        assertEquals(newEntry2.getDailyReportId(), dbEntry2.getDailyReportId());
        assertEquals(newEntry2.getText(), dbEntry2.getText());

    }

    @Test
    public void testInsertExceptions(){
        // id already in use
        MoodTextEntity textEntity1 = new MoodTextEntity(2, 1, "new Text");
        assertThrows(SQLiteConstraintException.class,
                () -> moodTextDAO.insert(textEntity1)
        );

        // report doesn't exist
        MoodTextEntity textEntity2 = new MoodTextEntity(0, 2, "new Text");
        assertThrows(SQLiteConstraintException.class,
                () -> moodTextDAO.insert(textEntity2)
        );
    }


    @Test
    public void testUpdate(){
        texts.get(0).setText("Different Text");
        moodTextDAO.update(texts.get(0));
        assertEquals(texts, moodTextDAO.getAllEntries());

        texts.get(2).setText("Different Text 2");
        texts.get(2).setDailyReportId(5);
        moodTextDAO.update(texts.get(2));
        assertEquals(texts, moodTextDAO.getAllEntries());
    }

    @Test
    public void testUpdateAll(){
        texts.get(0).setText("Different Text");
        texts.get(0).setDailyReportId(5);

        texts.get(1).setText("Different Text2");
        texts.get(1).setDailyReportId(5);

        texts.get(2).setText("Different Text3");
        texts.get(2).setDailyReportId(1);

        moodTextDAO.updateAll(texts);
        assertEquals(texts, moodTextDAO.getAllEntries());
    }

    @Test
    public void testDelete(){
        moodTextDAO.delete(texts.get(0));
        texts.remove(0);
        assertEquals(texts, moodTextDAO.getAllEntries());

        moodTextDAO.delete(texts.get(1));
        texts.remove(1);
        assertEquals(texts, moodTextDAO.getAllEntries());
    }

    @Test
    public void testDeleteAll(){
        moodTextDAO.deleteAll(texts.subList(0, 2));
        assertEquals(texts.subList(2, 3), moodTextDAO.getAllEntries());

        moodTextDAO.deleteAll(texts);
        assertTrue( moodTextDAO.getAllEntries().isEmpty());
    }


}
