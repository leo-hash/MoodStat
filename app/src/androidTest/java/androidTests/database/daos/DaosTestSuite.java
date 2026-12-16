package androidTests.database.daos;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        TestDailyReportDAO.class,
        TestMoodTextDAO.class,
        TestProductivityTextDAO.class
})
public class DaosTestSuite {

}
