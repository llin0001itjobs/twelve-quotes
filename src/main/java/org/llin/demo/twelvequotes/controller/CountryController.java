package org.llin.demo.twelvequotes.controller;

import org.llin.demo.twelvequotes.Constants;
import org.llin.demo.twelvequotes.model.AllQuotes;
import org.llin.demo.twelvequotes.model.SingleQuote;
import org.llin.demo.twelvequotes.service.QuoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/country")
public class CountryController extends Constants {
	
	private final QuoteService quoteService;
	
    @Autowired
    public CountryController(QuoteService quoteService) { 
        this.quoteService = quoteService;
    }

	@GetMapping("/list")
	public ModelAndView getAllQuotes(HttpSession session) {
		ModelAndView modelAndView = new ModelAndView("country");
		AllQuotes<SingleQuote> all_quotes = quoteService.getAllQuotes();
		session.setAttribute(ALL_QUOTES, all_quotes);
		modelAndView.addObject(ALL_QUOTES, all_quotes);
		return modelAndView;
	}
	
	@PostMapping("/submit")
	public String handleFormSubmission(@RequestParam("selectedCountry") String selectedCountry,
												@RequestParam("submit") String submit,
												                   HttpSession session) {
		String redirect = "redirect:/";

		if (submit.equals("stockType")) {
			redirect = "redirect:/stockType/list";
		}
		
		if (submit.equals("listQuotes")) {
			redirect = "redirect:/quotes/list";
		}
		
		@SuppressWarnings("unchecked")
		AllQuotes<SingleQuote> all_quotes =(AllQuotes<SingleQuote>) session.getAttribute(ALL_QUOTES);

		all_quotes.setSelectedCountry(selectedCountry);
		all_quotes.setSelectedType("");
		all_quotes.populateForOnlySelectedCountry();
		all_quotes.populateTypeSet();
		all_quotes.populateForOnlySelectedType();
		
		session.setAttribute(ALL_QUOTES, all_quotes);

		return redirect; // Redirect to a success page
	}

}