package org.llin.twelvequotes.test;

import org.junit.jupiter.api.Test;
import org.llin.demo.twelvequotes.config.PropertyConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest
@ContextConfiguration(classes = PropertyConfig.class)
public class ResourceTest {

	@Autowired
    private PropertyConfig quotesConfig;
	    
    @Test
    void yourTest() {
        System.out.println("Quotes Per Page: " + quotesConfig.getQuotesPerPage());
        System.out.println("Tabs Per Line: " + quotesConfig.getTabsPerLine());
        // Test code using quotesPerPage and tabsPerLine
    }
}
