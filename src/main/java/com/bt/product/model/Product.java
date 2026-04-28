package com.bt.product.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm là bắt buộc.")
    @Size(min = 5, max = 150, message = "Tên sản phẩm phải từ 5 đến 150 ký tự.")
    @Column(nullable = false, length = 150)
    private String productName;

    @NotBlank(message = "Danh mục là bắt buộc.")
    @Pattern(
            regexp = "^(Điện tử|Thời trang|Gia dụng)$",
            message = "Danh mục chỉ nhận một trong: Điện tử, Thời trang, Gia dụng."
    )
    @Column(nullable = false, length = 30)
    private String category;

    @NotNull(message = "Giá là bắt buộc.")
    @DecimalMin(value = "0.01", message = "Giá phải lớn hơn 0.")
    @DecimalMax(value = "100000000", message = "Giá không được vượt quá 100.000.000 VNĐ.")
    @Column(nullable = false)
    private Double price;

    @NotNull(message = "Tồn kho là bắt buộc.")
    @Min(value = 0, message = "Tồn kho phải là số nguyên không âm.")
    @Column(nullable = false)
    private Integer stock;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự.")
    @Column(length = 500)
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
