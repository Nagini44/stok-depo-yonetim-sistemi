package com.stokdepo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer productId;

    @NotBlank(message = "Ürün adı zorunludur")
    @Column(name = "product_name", nullable = false, length = 150)
    private String productName;

    @NotBlank(message = "Barkod zorunludur")
    @Column(name = "barcode", nullable = false, unique = true, length = 64)
    private String barcode;

    @Column(name = "description", length = 500)
    private String description;

    @NotNull(message = "Birim fiyat zorunludur")
    @DecimalMin(value = "0.0", message = "Birim fiyat negatif olamaz")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
