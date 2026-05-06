package org.llin.demo.twelvequotes.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class StocksResponse {
	
    @JsonProperty("data")
    private List<SingleQuote> data;

	public List<SingleQuote> getData() {
		return data;
	}

	public void setData(List<SingleQuote> data) {
		this.data = data;
	}
    
}