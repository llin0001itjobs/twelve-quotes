package org.llin.twelvequotes.test.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.llin.demo.twelvequotes.Constants;
import org.llin.demo.twelvequotes.controller.CountryController;
import org.llin.demo.twelvequotes.model.AllQuotes;
import org.llin.demo.twelvequotes.model.SingleQuote;
import org.llin.demo.twelvequotes.service.QuoteService;
import org.llin.demo.twelvequotes.util.TestDataUtil;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
public class CountryControllerTest {

    private MockMvc mockMvc;
    private MockHttpSession mockSess;

    @Mock
    private QuoteService quoteService;

    @InjectMocks
    private CountryController countryController;

    @BeforeEach
    public void setup() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(countryController).build();
        mockSess = new MockHttpSession();

        // Pre-load the session with test data (used by ALL tests)
        AllQuotes<SingleQuote> allQuotes = getAllQuotes();
        mockSess.setAttribute(Constants.ALL_QUOTES, allQuotes);
    }

    @Test
    public void testGetAllQuotes() throws Exception {
        // ← ONLY this test calls the service
        when(quoteService.getAllQuotes()).thenReturn(getAllQuotes());

        mockMvc.perform(get("/country/list")
                .session(mockSess))
                .andExpect(status().isOk())
                .andExpect(view().name("country"));
    }

    @Test
    public void testHandleFormSubmissionForStockTypeRedirect() throws Exception {
        mockMvc.perform(post("/country/submit")
                .session(mockSess)
                .param("selectedCountry", "US")
                .param("submit", "stockType"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stockType/list"));
    }

    @Test
    public void testHandleFormSubmissionForListQuotesRedirect() throws Exception {
        mockMvc.perform(post("/country/submit")
                .session(mockSess)
                .param("selectedCountry", "US")
                .param("submit", "listQuotes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/quotes/list"));
    }

    private AllQuotes<SingleQuote> getAllQuotes() throws IOException {
        var mockQuotes = TestDataUtil.getMockQuotes();
        AllQuotes<SingleQuote> allQuotes = new AllQuotes<>(mockQuotes);
        allQuotes.populateForOnlySelectedCountry();
        return allQuotes;
    }
}