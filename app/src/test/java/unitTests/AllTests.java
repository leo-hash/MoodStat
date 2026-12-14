package unitTests;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTests.database.DatabaseTestSuite;
import unitTests.domain.DomainTestSuite;
import unitTests.ui.UiTestSuite;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        UiTestSuite.class,
        DomainTestSuite.class,
        DatabaseTestSuite.class
})
public class AllTests {
}
