package unitTests.ui;


import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import unitTests.ui.utils.TestDomainInputMapper;
import unitTests.ui.viewmodel.TestReportInputModel;
import unitTests.ui.viewmodel.TestTextInputModel;

@RunWith(Suite.class)
@Suite.SuiteClasses({
        TestDomainInputMapper.class,
        TestReportInputModel.class,
        TestTextInputModel.class
})
public class UiTestSuite {
}
