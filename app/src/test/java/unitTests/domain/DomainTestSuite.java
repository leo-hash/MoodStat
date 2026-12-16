package unitTests.domain;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTests.domain.models.TestDomainTextModel;
import unitTests.domain.models.TestEntityDomainMapper;
import unitTests.domain.models.TestDomainReportModel;


@RunWith(Suite.class)
@Suite.SuiteClasses({
        TestDomainTextModel.class,
        TestEntityDomainMapper.class,
        TestDomainReportModel.class,
})
public class DomainTestSuite {
}
