package com.porfolio.portfolio.control;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.porfolio.portfolio.dto.PaintRequest;
import com.porfolio.portfolio.model.Paint;
import com.porfolio.portfolio.model.PaintImage;
import com.porfolio.portfolio.model.PaintStatus;
import com.porfolio.portfolio.repository.PaintRepository;

import jakarta.validation.Valid;

// Réservé aux administrateurs (voir SecurityConfig)
@RestController
@RequestMapping("/api/admin/paints")
public class AdminPaintController {

    private final PaintRepository paintRepository;

    public AdminPaintController(PaintRepository paintRepository) {
        this.paintRepository = paintRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Paint create(@Valid @RequestBody PaintRequest request) {
        Paint paint = new Paint();
        paint.setDateCreation(LocalDate.now());
        apply(paint, request);
        return paintRepository.save(paint);
    }

    @PutMapping("/{id}")
    @Transactional
    public Paint update(@PathVariable Long id, @Valid @RequestBody PaintRequest request) {
        Paint paint = paintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Peinture introuvable"));
        apply(paint, request);
        return paintRepository.save(paint);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!paintRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Peinture introuvable");
        }
        paintRepository.deleteById(id);
    }

    private void apply(Paint paint, PaintRequest request) {
        paint.setName(request.name().trim());
        paint.setDescription(request.description());
        paint.setCategory(request.category().trim());
        paint.setPrice(request.price());
        paint.setStatus(request.status() == null ? PaintStatus.AVAILABLE : request.status());
        paint.setQuantity(request.quantity() == null ? 1 : request.quantity());
        paint.setDimensions(new ArrayList<>(request.dimensions() == null ? List.of() : request.dimensions()));

        // orphanRemoval supprime les anciennes images retirées de la liste
        List<PaintImage> images = paint.getImagesUrl();
        if (images == null) {
            images = new ArrayList<>();
            paint.setImagesUrl(images);
        }
        images.clear();
        if (request.imageUrls() != null) {
            for (String url : request.imageUrls()) {
                PaintImage image = new PaintImage();
                image.setUrl(url);
                image.setPaint(paint);
                images.add(image);
            }
        }
    }
}
