package com.porfolio.portfolio.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "paint", indexes = { @Index(name = "idx_paint_category", columnList = "category"),
        @Index(name = "idx_paint_status", columnList = "status") })
public class Paint {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long idPaint;
    private String name;
    @Column(length = 8000)
    private String description;
    // EAGER + SUBSELECT : nécessaire avec open-in-view=false, et évite le MultipleBagFetchException
    @OneToMany(mappedBy = "paint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<PaintImage> imagesUrl;
    private String category;
    private LocalDate dateCreation;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;
    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "paint_dimensions", joinColumns = @JoinColumn(name = "id_paint"))
    @Column(name = "dimension")
    private List<String> dimensions;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaintStatus status = PaintStatus.AVAILABLE;

    @Column(nullable = false, columnDefinition = "integer default 1")
    private int quantity = 1;

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Long getIdPaint() {
        return idPaint;
    }

    public void setIdPaint(Long idPaint) {
        this.idPaint = idPaint;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<PaintImage> getImagesUrl() {
        return imagesUrl;
    }

    public void setImagesUrl(List<PaintImage> imagesUrl) {
        this.imagesUrl = imagesUrl;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public List<String> getDimensions() {
        return dimensions;
    }

    public void setDimensions(List<String> dimensions) {
        this.dimensions = dimensions;
    }

    public PaintStatus getStatus() {
        return status;
    }

    public void setStatus(PaintStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Paint [idPaint=" + idPaint + ", name=" + name + ", category=" + category + ", price=" + price
                + ", status=" + status + ", quantity=" + quantity + "]";
    }

}
