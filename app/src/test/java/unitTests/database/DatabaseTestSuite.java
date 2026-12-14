package unitTests.database;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTests.database.entities.TestDailyReportActivityEntity;
import unitTests.database.entities.TestMoodTextEntity;
import unitTests.database.entities.TestProductivityTextEntity;
import unitTests.database.relations.TestDailyReportWithText;


@RunWith(Suite.class)
@Suite.SuiteClasses({
        TestDailyReportActivityEntity.class,
        TestMoodTextEntity.class,
        TestProductivityTextEntity.class,

        TestDailyReportWithText.class,
        TestDateConverter.class
})
public class DatabaseTestSuite {
}
