package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.ProductResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ProductMapper {

    public Product fromProductRequestDtoToEntity(ProductRequestDto productRequestDto) {
        return Product.builder()
                .name(productRequestDto.name())
                .description(productRequestDto.description())
                .price(productRequestDto.price())
                .stock(productRequestDto.stock())
                .category(productRequestDto.category())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public List<ProductResponseDto> fromProductToProductResponseDto(List<Product> products) {
        return products.stream()
                .map(this::fromProductToProductResponseDto)
                .toList();
    }

    private ProductResponseDto fromProductToProductResponseDto(Product product) {
        return ProductResponseDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory().getDescription())
                .createdAt(product.getCreatedAt())
                .createdAt(product.getCreatedAt())
                .build();
    }

    public Product fromProductUpdateRequestDtoToEntity(ProductUpdateRequestDto productUpdateRequestDto, Product product) {
        product.setName(productUpdateRequestDto.name());
        product.setDescription(productUpdateRequestDto.description());
        product.setPrice(productUpdateRequestDto.price());
        product.setStock(productUpdateRequestDto.stock());
        product.setCategory(productUpdateRequestDto.category());
        product.setUpdatedAt(LocalDateTime.now());
        return product;
    }

}
