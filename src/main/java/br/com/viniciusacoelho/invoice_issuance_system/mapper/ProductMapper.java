package br.com.viniciusacoelho.invoice_issuance_system.mapper;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductUpdateRequestDTO;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ProductMapper {

    public Product fromProductRequestDtoToEntity(ProductRequestDTO productRequestDTO) {
        return Product.builder()
                .name(productRequestDTO.name())
                .description(productRequestDTO.description())
                .price(productRequestDTO.price())
                .stock(productRequestDTO.stock())
                .category(productRequestDTO.category())
                .createdAt(LocalDateTime.now())
                .build();
    }

    public Product fromProductUpdateRequestDtoToEntity(ProductUpdateRequestDTO productUpdateRequestDTO, Product product) {
        product.setName(productUpdateRequestDTO.name());
        product.setDescription(productUpdateRequestDTO.description());
        product.setPrice(productUpdateRequestDTO.price());
        product.setStock(productUpdateRequestDTO.stock());
        product.setCategory(productUpdateRequestDTO.category());
        return product;
    }

}
