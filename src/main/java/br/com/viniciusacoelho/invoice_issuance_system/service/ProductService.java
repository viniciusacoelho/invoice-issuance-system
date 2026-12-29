package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.ProductUpdateRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.ProductResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.exception.BadRequestException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.ProductMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.Category;
import br.com.viniciusacoelho.invoice_issuance_system.repository.ProductRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductMapper productMapper;

    public ProductResponseDto create(ProductRequestDto productRequestDto) {
        Product product = productMapper.fromProductRequestDtoToEntity(productRequestDto);
        product.setCode(createCode());
        return productMapper.fromProductToProductResponseDto(productRepository.save(product));
    }

    public List<ProductResponseDto> read() {
        hasProducts();
        return productMapper.fromProductToProductResponseDto(productRepository.findAll());
    }

    public ProductResponseDto update(Long id, ProductUpdateRequestDto productUpdateRequestDto) {
        Product product = findById(id);
        Product productUpdated = productMapper.fromProductUpdateRequestDtoToEntity(productUpdateRequestDto, product);
        return productMapper.fromProductToProductResponseDto(productRepository.save(productUpdated));
    }

    public void delete(Long id) {
        hasProductById(id);
        productRepository.deleteById(id);
    }

    public List<ProductResponseDto> findByName(String name) {
        List<Product> products = productRepository.findByNameContaining(name);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterByCategory(Category category) {
        List<Product> products = productRepository.findByCategory(category);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterNameByPriceAsc(String name) {
        List<Product> products = productRepository.findByNameContainingOrderByPriceAsc(name);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterNameByPriceDesc(String name) {
        List<Product> products = productRepository.findByNameContainingOrderByPriceDesc(name);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterNameByStockAsc(String name) {
        List<Product> products = productRepository.findByNameContainingOrderByStockAsc(name);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterNameByStockDesc(String name) {
        List<Product> products = productRepository.findByNameContainingOrderByStockDesc(name);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterCategoryByPriceAsc(String category) {
        List<Product> products = productRepository.findByCategoryContainingOrderByPriceAsc(category);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterCategoryByPriceDesc(String category) {
        List<Product> products = productRepository.findByCategoryContainingOrderByPriceDesc(category);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterCategoryByStockAsc(String category) {
        List<Product> products = productRepository.findByCategoryContainingOrderByStockAsc(category);
        return getProductResponseDto(products);
    }

    public List<ProductResponseDto> filterCategoryByStockDesc(String category) {
        List<Product> products = productRepository.findByCategoryContainingOrderByStockDesc(category);
        return getProductResponseDto(products);
    }

    private List<ProductResponseDto> getProductResponseDto(List<Product> products) {
        hasProducts(products);
        return productMapper.fromProductToProductResponseDto(products);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Produto"));
    }

    public void addStock(Long id, Integer quantity) {
        Product product = findById(id);
        if (isStockValid(product.getStock(), quantity)) {
            product.setStock(product.getStock() + quantity);
            productRepository.save(product);
            return;
        }
        throw new BadRequestException("Estoque");
    }

    @Transactional
    public void removeStock(Long id, Integer quantity) {
        Product product = findByIdWithLock(id);
        if (isStockValid(product.getStock(), quantity)) {
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
            return;
        }
        throw new BadRequestException("Estoque");
    }

    public void hasProducts() {
        if (productRepository.count() == 0) {
            throw new NotFoundException("Produtos");
        }
    }

    private void hasProducts(List<Product> products) {
        if (products.isEmpty()) {
            throw new NotFoundException("Produto");
        }
    }

    private void hasProductById(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Produto");
        }
    }

    private Product findByIdWithLock(Long id) {
        return productRepository.findByIdWithLock(id)
                .orElseThrow(() -> new NotFoundException("Produto"));
    }

    private static boolean isStockValid(Integer stock, Integer quantity) {
        return quantity > 0 && quantity <= stock;
    }

    // TODO: Make it more clean
    private String createCode() {
        long id = productRepository.count() + 1;
        if (id < 10) {
            return "00000" + id;
        } else if (id < 100) {
            return "0000" + id;
        } else if (id < 1000) {
            return "000" + id;
        } else if (id < 10000) {
            return "00" + id;
        } else if (id < 100000) {
            return "0" + id;
        } else {
            return "" + id;
        }
    }

}
