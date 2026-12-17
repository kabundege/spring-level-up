package com.codewithmosh.store.controllers;

import com.codewithmosh.store.dtos.ProductDto;
import com.codewithmosh.store.dtos.ProductRequestDto;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.mappers.ProductMapper;
import com.codewithmosh.store.repositories.CategoryRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/products")
public class ProductController {
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private ProductRepository productRepository;

    @GetMapping
    public Iterable<ProductDto> getAllProducts(
            @RequestParam(required = false,defaultValue = "", name = "categoryId") Byte category_id
    ) {
        List<Product> products;

        if(category_id != null) {
            products =  productRepository.findByCategoryId(category_id);
        } else {
            products = productRepository.findAllWithCategory();
        }

        return products.stream()
                .map(productMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        var product =  productRepository.findById(id).orElse(null);

        if(product == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(
            @RequestBody ProductRequestDto data,
            UriComponentsBuilder uriBuilder
    ){
        // 1. check if category exists
        var category = categoryRepository.findById(Byte.valueOf(data.getCategoryId())).orElse(null);
        if(category == null) {
            return ResponseEntity.notFound().build();
        }
        // 2. save item
        var product = productMapper.ReqToProduct(data);
        productRepository.save(product);
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(uri).body(productMapper.toDto(product));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable(name="id") Long id,
            @RequestBody ProductRequestDto data
    ){
        // 1. check if category || product exists
        var product = productRepository.findById(id).orElse(null);
        var category = categoryRepository.findById(Byte.valueOf(data.getCategoryId())).orElse(null);
        if(category == null || product == null) {
            return ResponseEntity.notFound().build();
        }
        // 2. update item
        productMapper.updateProduct(data, product);
        product.setCategory(category);
        productRepository.save(product);
        return ResponseEntity.ok(productMapper.toDto(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable(name="id") Long id
    ){
        // 1. check if product exists
        var product = productRepository.findById(id).orElse(null);
        if(product == null) {
            return ResponseEntity.notFound().build();
        }
        productRepository.delete(product);
        return ResponseEntity.ok().build();
    }


}
