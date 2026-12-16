package androidTests.database.daos;


import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.database.AppDatabase;
import moodstat.database.daos.DailyReportDAO;
import moodstat.database.daos.ProductivityTextDAO;
import moodstat.database.entities.DailyReportEntity;
import moodstat.database.entities.ProductivityTextEntity;

@RunWith(AndroidJUnit4.class)
public class TestProductivityTextDAO {


    private AppDatabase db;
    private ProductivityTextDAO prodTextDAO;
    private List<ProductivityTextEntity> texts = new ArrayList<>();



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

        texts.add(new ProductivityTextEntity(1,1, "Text 1"));
        texts.add(new ProductivityTextEntity(2,1, "Text 2"));
        texts.add(new ProductivityTextEntity(3,5, "Text 3"));

        prodTextDAO = db.ProductivityTextDAO();
        prodTextDAO.insertAll(texts);

    }

    @After
    public void tearDown(){
        db.close();
    }

    @Test
    public void testGetAllEntries(){
        assertEquals(texts, prodTextDAO.getAllEntries());
    }

    @Test
    public void testGetEntryById(){
        assertEquals(texts.get(0), prodTextDAO.getEntryById(1));
        assertEquals(texts.get(1), prodTextDAO.getEntryById(2));
        assertEquals(texts.get(2), prodTextDAO.getEntryById(3));

        // entry with this id doesn't exist
        assertNull(prodTextDAO.getEntryById(5));
        assertNull(prodTextDAO.getEntryById(-1));
        assertNull(prodTextDAO.getEntryById(0));
    }

    @Test
    public void testGetEntryByReportId(){
        assertEquals(texts.subList(0, 2), prodTextDAO.getEntryByReportId(1));
        assertEquals(texts.subList(2, 3), prodTextDAO.getEntryByReportId(5));
    }

    @Test
    public void testInsert(){
        // add first text with id=5
        ProductivityTextEntity newEntry1 = new ProductivityTextEntity(5, 1, "New Mood Text 1");
        long id = prodTextDAO.insert(newEntry1);
        ProductivityTextEntity dbEntry1 = prodTextDAO.getEntryById(id);

        assertEquals(id, dbEntry1.getId());
        assertEquals(newEntry1.getDailyReportId(), dbEntry1.getDailyReportId());
        assertEquals(newEntry1.getText(), dbEntry1.getText());

        // add second text with id=0
        ProductivityTextEntity newEntry2 = new ProductivityTextEntity(0, 1, "New Mood Text 2");
        id = prodTextDAO.insert(newEntry2);
        ProductivityTextEntity dbEntry2 = prodTextDAO.getEntryById(id);

        assertEquals(id, dbEntry2.getId());
        assertEquals(newEntry2.getDailyReportId(), dbEntry2.getDailyReportId());
        assertEquals(newEntry2.getText(), dbEntry2.getText());

    }

    @Test
    public void testInsertExceptions(){
        // id already in use
        ProductivityTextEntity textEntity1 = new ProductivityTextEntity(2, 1, "new Text");
        assertThrows(SQLiteConstraintException.class,
                () -> prodTextDAO.insert(textEntity1)
        );

        // report doesn't exist
        ProductivityTextEntity textEntity2 = new ProductivityTextEntity(0, 2, "new Text");
        assertThrows(SQLiteConstraintException.class,
                () -> prodTextDAO.insert(textEntity2)
        );
    }


    @Test
    public void testUpdate(){
        texts.get(0).setText("Different Text");
        prodTextDAO.update(texts.get(0));
        assertEquals(texts, prodTextDAO.getAllEntries());

        texts.get(2).setText("Different Text 2");
        texts.get(2).setDailyReportId(5);
        prodTextDAO.update(texts.get(2));
        assertEquals(texts, prodTextDAO.getAllEntries());
    }

    @Test
    public void testUpdateAll(){
        texts.get(0).setText("Different Text");
        texts.get(0).setDailyReportId(5);

        texts.get(1).setText("Different Text2");
        texts.get(1).setDailyReportId(5);

        texts.get(2).setText("Different Text3");
        texts.get(2).setDailyReportId(1);

        prodTextDAO.updateAll(texts);
        assertEquals(texts, prodTextDAO.getAllEntries());
    }

    @Test
    public void testDelete(){
        prodTextDAO.delete(texts.get(0));
        texts.remove(0);
        assertEquals(texts, prodTextDAO.getAllEntries());

        prodTextDAO.delete(texts.get(1));
        texts.remove(1);
        assertEquals(texts, prodTextDAO.getAllEntries());
    }

    @Test
    public void testDeleteAll(){
        prodTextDAO.deleteAll(texts.subList(0, 2));
        assertEquals(texts.subList(2, 3), prodTextDAO.getAllEntries());

        prodTextDAO.deleteAll(texts);
        assertTrue( prodTextDAO.getAllEntries().isEmpty());
    }

}
