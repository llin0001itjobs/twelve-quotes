package org.llin.demo.twelvequotes.repository;

import java.util.List;

import org.llin.demo.twelvequotes.model.SingleQuote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface QuoteRepository extends JpaRepository<SingleQuote, Long> {

    List<SingleQuote> findByCountry(String country);

    List<SingleQuote> findByCountryAndType(String country, String type);

    @Query("SELECT DISTINCT q.country FROM SingleQuote q ORDER BY q.country")
    List<String> findDistinctCountries();

    @Query("SELECT DISTINCT q.type FROM SingleQuote q WHERE q.country = :country ORDER BY q.type")
    List<String> findDistinctTypesByCountry(String country);

    long countByCountry(String country);

    /**
     * TRUNCATE in its own transaction so it always commits before the new INSERTs
     */
    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query(value = "TRUNCATE TABLE quotes", nativeQuery = true)
    void truncateAllQuotes();
}