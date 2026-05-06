package org.llin.demo.twelvequotes.service;

import java.util.List;

import org.llin.demo.twelvequotes.model.AllQuotes;
import org.llin.demo.twelvequotes.model.SingleQuote;
import org.llin.demo.twelvequotes.model.StocksResponse;
import org.llin.demo.twelvequotes.repository.QuoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Service
public class QuoteService {

    private static final Logger log = LoggerFactory.getLogger(QuoteService.class);

    private final QuoteRepository quoteRepository;
    private final RestTemplate restTemplate;   // or WebClient if you prefer
    private final ObjectMapper objectMapper;

    @Value("${api.twelve-quotes.url}")
    private String baseUrl;

    @Value("${api.twelve-quotes.country}")
    private String defaultCountry;

    @Value("${api.twelve-quotes.type}")
    private String defaultType;
    
    @Value("${api.twelve-quotes.fetch-all-countries}")
    private boolean fetchAllCountries;
    
    // In-memory cache (your existing AllQuotes model)
    private volatile AllQuotes<SingleQuote> cachedQuotes;

    public QuoteService(QuoteRepository quoteRepository,
                        RestTemplate restTemplate,
                        ObjectMapper objectMapper) {
        this.quoteRepository = quoteRepository;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(cron = "0 0 3 * * ?")
    @PostConstruct
    @Transactional
    public void refreshQuotes() {
        log.info("Starting daily stock list refresh...");

        String url = baseUrl + "?type=" + defaultType;
        if (!fetchAllCountries) {
            url += "&country=" + defaultCountry;
        }

        try {
            String json = restTemplate.getForObject(url, String.class);
            StocksResponse response = objectMapper.readValue(json, StocksResponse.class);
            List<SingleQuote> freshList = response.getData();

            if (freshList == null || freshList.isEmpty()) {
                log.warn("No data received from Twelve Data");
                return;
            }

            log.info("Received {} symbols from Twelve Data (fetchAllCountries = {})", 
                     freshList.size(), fetchAllCountries);

            quoteRepository.truncateAllQuotes();

            // Save new data
            quoteRepository.saveAll(freshList);

            // Rebuild in-memory cache
            rebuildCache(freshList);

            log.info("✅ Stock list refreshed successfully ({} symbols)", freshList.size());

        } catch (Exception e) {
            log.error("Failed to refresh stock list", e);
        }
    }

    /**
     * Rebuilds the exact same AllQuotes object you already use for UI
     */
    private void rebuildCache(List<SingleQuote> allQuotes) {
        AllQuotes<SingleQuote> all = new AllQuotes<>(allQuotes);
        all.populateCountrySet();           // your existing method
        // If you want default US + Common Stock pre-filtered:
        all.setSelectedCountry(defaultCountry);
        all.populateForOnlySelectedCountry();
        all.populateTypeSet();
        all.populateForOnlySelectedType();

        this.cachedQuotes = all;
    }

    /**
     * Called by controllers – returns your existing AllQuotes model
     */
    public AllQuotes<SingleQuote> getAllQuotes() {
        if (cachedQuotes == null) {
            log.info("Cache miss – loading from DB");
            List<SingleQuote> allFromDb = quoteRepository.findAll();
            rebuildCache(allFromDb);
        }
        return cachedQuotes;
    }

    // Optional: filtered on-demand (faster than rebuilding whole object)
    public AllQuotes<SingleQuote> getFilteredQuotes(String country, String type) {
        List<SingleQuote> list = (type == null || type.trim().isEmpty())
                ? quoteRepository.findByCountry(country)
                : quoteRepository.findByCountryAndType(country, type);

        AllQuotes<SingleQuote> result = new AllQuotes<>(list);
        result.setSelectedCountry(country);
        result.setSelectedType(type);
        result.populateCountrySet();
        result.populateTypeSet();
        return result;
    }
}