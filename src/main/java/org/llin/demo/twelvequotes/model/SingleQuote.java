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
		@UniqueConstraint(name = "idx_symbol_mic", columnNames = { "symbol", "mic_code" }) }, 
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
	 
	private String mic_code;
	private String country;
	private String type;

	private String figi_code;
	
	private String cfi_code;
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



}