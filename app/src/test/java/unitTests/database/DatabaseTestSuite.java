package unitTests.database;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTests.database.entities.TestReportListActivityEntity;
import unitTests.database.entities.TestMoodTextEntity;
import unitTests.database.entities.TestProductivityTextEntity;
import unitTests.database.relations.TestDailyReportWithText;


@RunWith(Suite.class)
@Suite.SuiteClasses({
        TestReportListActivityEntity.class,
        TestMoodTextEntity.class,
        TestProductivityTextEntity.class,

        TestDailyReportWithText.class,
        TestDateConverter.class
})
public class DatabaseTestSuite {
}
