package br.com.viniciusacoelho.invoice_issuance_system.controller;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.ProductResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Category;
import br.com.viniciusacoelho.invoice_issuance_system.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponseDto> create(@Valid @RequestBody ProductRequestDto productRequestDto) {
        ProductResponseDto product = productService.create(productRequestDto);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(product.id())
                .toUri();
        return ResponseEntity.created(uri).body(product);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> read() {
        return ResponseEntity.ok(productService.read());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> update(@PathVariable("id") Long id, @Valid @RequestBody ProductUpdateRequestDto productUpdateRequestDto) {
        return ResponseEntity.ok(productService.update(id, productUpdateRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/filter/name={name}")
    public ResponseEntity<List<ProductResponseDto>> filterByName(@PathVariable("name") String name) {
        return ResponseEntity.ok(productService.findByName(name));
    }

    @GetMapping("/filter/category={category}")
    public ResponseEntity<List<ProductResponseDto>> filterByCategory(@PathVariable("category") Category category) {
        return ResponseEntity.ok(productService.filterByCategory(category));
    }

    @GetMapping("/filter/name={name}/priceAsc")
    public ResponseEntity<List<ProductResponseDto>> filterNameByPriceAsc(@PathVariable("name") String name) {
        return ResponseEntity.ok(productService.filterNameByPriceAsc(name));
    }

    @GetMapping("/filter/name={name}/priceDesc")
    public ResponseEntity<List<ProductResponseDto>> filterNameByPriceDesc(@PathVariable("name") String name) {
        return ResponseEntity.ok(productService.filterNameByPriceDesc(name));
    }

    @GetMapping("/filter/name={name}/stockAsc")
    public ResponseEntity<List<ProductResponseDto>> filterNameByStockAsc(@PathVariable("name") String name) {
        return ResponseEntity.ok(productService.filterNameByStockAsc(name));
    }

    @GetMapping("/filter/name={name}/stockDesc")
    public ResponseEntity<List<ProductResponseDto>> filterNameByStockDesc(@PathVariable("name") String name) {
        return ResponseEntity.ok(productService.filterNameByStockDesc(name));
    }

    @GetMapping("/filter/category={category}/priceAsc")
    public ResponseEntity<List<ProductResponseDto>> filterCategoryByPriceAsc(@PathVariable("category") String category) {
        return ResponseEntity.ok(productService.filterCategoryByPriceAsc(category));
    }

    @GetMapping("/filter/category={category}/priceDesc")
    public ResponseEntity<List<ProductResponseDto>> filterCategoryByPriceDesc(@PathVariable("category") String category) {
        return ResponseEntity.ok(productService.filterCategoryByPriceDesc(category));
    }

    @GetMapping("/filter/category={category}/stockAsc")
    public ResponseEntity<List<ProductResponseDto>> filterCategoryByStockAsc(@PathVariable("category") String category) {
        return ResponseEntity.ok(productService.filterCategoryByStockAsc(category));
    }

    @GetMapping("/filter/category={category}/stockDesc")
    public ResponseEntity<List<ProductResponseDto>> filterCategoryByStockDesc(@PathVariable("category") String category) {
        return ResponseEntity.ok(productService.filterCategoryByStockDesc(category));
    }

}