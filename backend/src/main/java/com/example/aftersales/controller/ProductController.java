package com.example.aftersales.controller;

import com.example.aftersales.common.Result;
import com.example.aftersales.entity.Product;
import com.example.aftersales.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public Result<List<Product>> getAllProducts() {
        List<Product> list = productService.getAllProducts();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<Product> getProduct(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(Result::success)
                .orElseGet(() -> Result.error("Product not found"));
    }

    @PostMapping
    public Result<Product> createProduct(@RequestBody Product product) {
        try {
            Product saved = productService.createProduct(product);
            return Result.success(saved);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        try {
            Product updated = productService.updateProduct(id, product);
            return Result.success(updated);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/deactivate")
    public Result<String> deactivateProduct(@PathVariable Long id) {
        try {
            productService.deactivateProduct(id);
            return Result.success("Product deactivated");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
