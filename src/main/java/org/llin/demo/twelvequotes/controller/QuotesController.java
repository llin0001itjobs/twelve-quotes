package org.llin.demo.twelvequotes.controller;

import java.util.ArrayList;
import java.util.List;

import org.llin.demo.twelvequotes.Constants;
import org.llin.demo.twelvequotes.config.PropertyConfig;
import org.llin.demo.twelvequotes.controller.util.SearchRequest;
import org.llin.demo.twelvequotes.model.AllQuotes;
import org.llin.demo.twelvequotes.model.ChunkedList;
import org.llin.demo.twelvequotes.model.ChunkedSubList;
import org.llin.demo.twelvequotes.model.QuoteDetailRequest;
import org.llin.demo.twelvequotes.model.SingleQuote;
import org.llin.demo.twelvequotes.service.QuoteService;
import org.llin.demo.twelvequotes.util.ChunkerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/quotes")
public class QuotesController<T extends SingleQuote> extends Constants {
	
    private final QuoteService quoteService;  

    @Autowired
    public QuotesController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }
	
	@Autowired
	private PropertyConfig quotesConfig;

	@SuppressWarnings("unchecked")
	@GetMapping("/list")
	public ModelAndView getAllQuotes(HttpSession session) {

	    ModelAndView modelAndView = new ModelAndView("quotes");

	    AllQuotes<SingleQuote> all_quotes = (AllQuotes<SingleQuote>) session.getAttribute(ALL_QUOTES);

	    if (all_quotes == null) {
	        all_quotes = quoteService.getAllQuotes();           // fresh from DB cache
	        session.setAttribute(ALL_QUOTES, all_quotes);
	    }

	    ChunkerUtil.chunkList(all_quotes, quotesConfig.getQuotesPerPage(), quotesConfig.getTabsPerLine());

	    modelAndView.addObject(ALL_QUOTES, all_quotes);
	    modelAndView.addObject(SEARCH_REQUEST, new SearchRequest());

	    return modelAndView;
	}

	@SuppressWarnings("unchecked")
	@GetMapping("/{symbol}")
	public ModelAndView getSingleQuoteBySymbol(@PathVariable String symbol, HttpSession session) {

		QuoteDetailRequest sqdR = new QuoteDetailRequest();
		sqdR.setStockTicker(symbol);

		ModelAndView modelAndView = new ModelAndView("quoteRequest");

		AllQuotes<T> all_quotes = (AllQuotes<T>) session.getAttribute(ALL_QUOTES);
		all_quotes.setSelectedSymbol(symbol);

		modelAndView.addObject(ALL_QUOTES, all_quotes);
		modelAndView.addObject(QUOTE_REQUEST, sqdR);
		session.setAttribute(QUOTE_RESPONSE, null);
		return modelAndView;
	}

	@SuppressWarnings("unchecked")
	@PostMapping("/filter")
	public ModelAndView filterQuotes(@ModelAttribute(SEARCH_REQUEST) SearchRequest sReq, HttpSession session) {

	    ModelAndView modelAndView = new ModelAndView("quotes");

	    AllQuotes<SingleQuote> all_quotes = (AllQuotes<SingleQuote>) session.getAttribute(ALL_QUOTES);

	    if (all_quotes == null) {
	        all_quotes = quoteService.getAllQuotes();
	        session.setAttribute(ALL_QUOTES, all_quotes);
	    }

	    // Optional: let service do the country/type filter again (more robust)
	    all_quotes = quoteService.getFilteredQuotes(
	        all_quotes.getSelectedCountry(),
	        all_quotes.getSelectedType()
	    );

	    // your existing search logic stays exactly the same
	    ChunkedList<SingleQuote> chunkedList = all_quotes.getChunkedList();
	    List<SingleQuote> list = new ArrayList<>();

	    for (ChunkedSubList<SingleQuote> l : chunkedList.getList()) {
	        for (SingleQuote s : l.getList()) {
	            if (!sReq.getName().isBlank() && 
	                s.getName().toUpperCase().contains(sReq.getName().trim().toUpperCase())) {
	                list.add(s);
	            }
	            if (!sReq.getSymbol().isBlank() && 
	                s.getSymbol().toUpperCase().startsWith(sReq.getSymbol().trim().toUpperCase())) {
	                list.add(s);
	            }
	        }
	    }

	    if (!list.isEmpty()) {
	        all_quotes.setList(list);
	        ChunkerUtil.chunkList(all_quotes, quotesConfig.getQuotesPerPage(), quotesConfig.getTabsPerLine());
	    }
	    modelAndView.addObject(ALL_QUOTES, all_quotes);

	    return modelAndView;
	}

}
