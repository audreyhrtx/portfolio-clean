package com.porfolio.portfolio.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;

import com.porfolio.portfolio.model.Paint;

public interface PaintRepository extends CrudRepository<Paint, Long>, PagingAndSortingRepository<Paint, Long> {

    Optional<List<Paint>> findByCategory(String category);

    Optional<List<Paint>> findByStatus(String status);

    @Query("SELECT p FROM Paint p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\' OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) ESCAPE '\\'")
    List<Paint> searchByQuery(@Param("query") String query, Pageable pageable);

    @Query("SELECT DISTINCT p.category FROM Paint p WHERE p.category IS NOT NULL")
    List<String> findCategory();

    @Query(value = "SELECT * FROM paint ORDER BY random() LIMIT 4", nativeQuery = true)
    List<Paint> findRandomFour();

}