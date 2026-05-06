package org.llin.demo.twelvequotes;

import org.llin.demo.twelvequotes.service.QuoteService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class QuoteInitializer {

    private static final Logger log = LoggerFactory.getLogger(QuoteInitializer.class);
    
    private final QuoteService quoteService;

    public QuoteInitializer(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        if (quoteService.getAllQuotes().getAll().isEmpty()) {
            log.info("No quotes in cache yet – triggering initial load");
            quoteService.refreshQuotes();
        }
    }
}