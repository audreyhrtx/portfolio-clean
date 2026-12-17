package com.porfolio.portfolio.control;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.porfolio.portfolio.model.Paint;
import com.porfolio.portfolio.repository.PaintRepository;

@RestController
@RequestMapping("/paints")
public class PaintControl {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_QUERY_LENGTH = 100;
    private static final int MAX_SEARCH_RESULTS = 50;

    private final PaintRepository paintRepository;

    public PaintControl(PaintRepository paintRepository) {
        this.paintRepository = paintRepository;
    }

    // Même format qu'avant (liste JSON) ; ?page= et ?size= (max 100) permettent de paginer
    @GetMapping("")
    public ResponseEntity<List<Paint>> getAll(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by("idPaint"));
        return listOrNoContent(paintRepository.findAll(pageable).getContent());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Paint>> getAllbyCategory(@PathVariable String category) {
        return listOrNoContent(paintRepository.findByCategory(category).orElse(List.of()));
    }

    @GetMapping("/category")
    public ResponseEntity<List<String>> getCategory() {
        return listOrNoContent(paintRepository.findCategory());
    }

    @GetMapping("/{id}")
    public Paint getById(@PathVariable Long id) {
        return paintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Peinture introuvable"));
    }

    @GetMapping("/query/{query}")
    public ResponseEntity<List<Paint>> getByQuery(@PathVariable String query) {
        String trimmed = query.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_QUERY_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Recherche invalide");
        }
        // % et _ sont des jokers LIKE : on les traite comme du texte
        String escaped = trimmed.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return listOrNoContent(paintRepository.searchByQuery(escaped, PageRequest.of(0, MAX_SEARCH_RESULTS)));
    }

    @GetMapping("/mayLike")
    public ResponseEntity<List<Paint>> getMayLike() {
        return listOrNoContent(paintRepository.findRandomFour());
    }

    private static <T> ResponseEntity<List<T>> listOrNoContent(List<T> list) {
        return list.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(list);
    }

}
