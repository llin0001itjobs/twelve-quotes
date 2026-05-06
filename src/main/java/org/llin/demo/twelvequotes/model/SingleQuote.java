package org.llin.demo.twelvequotes.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "quotes", uniqueConstraints = {
		@UniqueConstraint(name = "idx_symbol_mic", columnNames = { "symbol", "micCode" }) }, 
			indexes = {
				@Index(name = "idx_country", columnList = "country"), 
				@Index(name = "idx_type", columnList = "type"),
				@Index(name = "idx_country_type", columnList = "country, type") })
@Getter
@Setter
@ToString
@NoArgsConstructor
public class SingleQuote {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id; // changed to Long (safer for large lists)

	private String symbol;
	private String name;
	private String currency;
	private String exchange;
	
	@Column(name = "mic_code") 
	private String micCode;
	private String country;
	private String type;
	
	@Column(name = "figi_code") 
	private String figiCode;
	
    @Column(name = "cfi_code") 
	private String cfiCode;
	private String isin;
	private String cusip;

	@Column(updatable = false)
	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	// UI pagination fields (kept for backward compatibility)
	private String firstSymbol;
	private String lastSymbol;
	private int groupIndex;
	private int quoteIndex;

	@PrePersist
	void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = createdAt;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getExchange() {
		return exchange;
	}

	public void setExchange(String exchange) {
		this.exchange = exchange;
	}

	public String getMicCode() {
		return micCode;
	}

	public void setMicCode(String micCode) {
		this.micCode = micCode;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getFigiCode() {
		return figiCode;
	}

	public void setFigiCode(String figiCode) {
		this.figiCode = figiCode;
	}

	public String getCfiCode() {
		return cfiCode;
	}

	public void setCfiCode(String cfiCode) {
		this.cfiCode = cfiCode;
	}

	public String getIsin() {
		return isin;
	}

	public void setIsin(String isin) {
		this.isin = isin;
	}

	public String getCusip() {
		return cusip;
	}

	public void setCusip(String cusip) {
		this.cusip = cusip;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

	public String getFirstSymbol() {
		return firstSymbol;
	}

	public void setFirstSymbol(String firstSymbol) {
		this.firstSymbol = firstSymbol;
	}

	public String getLastSymbol() {
		return lastSymbol;
	}

	public void setLastSymbol(String lastSymbol) {
		this.lastSymbol = lastSymbol;
	}

	public int getGroupIndex() {
		return groupIndex;
	}

	public void setGroupIndex(int groupIndex) {
		this.groupIndex = groupIndex;
	}

	public int getQuoteIndex() {
		return quoteIndex;
	}

	public void setQuoteIndex(int quoteIndex) {
		this.quoteIndex = quoteIndex;
	}

	@Override
	public String toString() {
		return "SingleQuote [id=" + id + ", symbol=" + symbol + ", name=" + name + ", currency=" + currency
				+ ", exchange=" + exchange + ", micCode=" + micCode + ", country=" + country + ", type=" + type
				+ ", figiCode=" + figiCode + ", cfiCode=" + cfiCode + ", isin=" + isin + ", cusip=" + cusip
				+ ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + ", firstSymbol=" + firstSymbol
				+ ", lastSymbol=" + lastSymbol + ", groupIndex=" + groupIndex + ", quoteIndex=" + quoteIndex + "]";
	}

}