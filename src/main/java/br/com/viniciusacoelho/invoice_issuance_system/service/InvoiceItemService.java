package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.exception.BadRequestException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.InvoiceItemMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;
import br.com.viniciusacoelho.invoice_issuance_system.repository.InvoiceItemRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceItemService {

    @Autowired
    private InvoiceItemRepository invoiceItemRepository;

    @Autowired
    private InvoiceItemMapper invoiceItemMapper;

    @Autowired
    private ProductService productService;

    @Transactional
    public List<InvoiceItem> create(Invoice invoice, InvoiceRequestDto invoiceRequestDto) {
        List<InvoiceItem> invoiceItems = new ArrayList<>();
        for (int i = 0; i < invoiceRequestDto.invoiceItemsRequestDto().size(); i++) {
            Product product = productService.findById(invoiceRequestDto.invoiceItemsRequestDto().get(i).productId());
            InvoiceItem invoiceItem = invoiceItemMapper.fromInvoiceItemRequestDtoToEntity(invoiceRequestDto.invoiceItemsRequestDto().get(i), invoice, product);
            add(invoiceItem.getProduct().getId(), invoiceItem.getProductQuantity(), invoiceItems, invoiceItem);
        }
        return invoiceItems;
    }

    public void update(InvoiceItem invoiceItem) {
        invoiceItem.setUpdatedAt(LocalDateTime.now());
        invoiceItemRepository.save(invoiceItem);
    }

    private void delete(Long id) {
        invoiceItemRepository.deleteById(id);
    }

    public void save(List<InvoiceItem> invoiceItems) {
        invoiceItemRepository.saveAll(invoiceItems);
    }

    public InvoiceItem findById(Long id) {
        return invoiceItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Item"));
    }

    public void add(Long productId, Integer productQuantity, List<InvoiceItem> invoiceItems, InvoiceItem invoiceItem) {
        productService.removeStock(productId, productQuantity);
        invoiceItems.add(invoiceItem);
    }

    public void remove(List<InvoiceItem> invoiceItems, InvoiceItem invoiceItem, int quantity) {
        invoiceItem.setProductQuantity(subtractProductQuantity(invoiceItem.getProductQuantity(), quantity));
        update(invoiceItem);
        if (isProductQuantityZero(invoiceItem)) {
            invoiceItems.remove(invoiceItem);
            delete(invoiceItem.getId());
        }
    }

    public static int subtractProductQuantity(int productQuantity, int quantity) {
        return productQuantity - quantity;
    }

    private static boolean isProductQuantityZero(InvoiceItem invoiceItem) {
        return invoiceItem.getProductQuantity() == 0;
    }

    public static void validateProductQuantity(int totalProductQuantity, int removeQuantity) {
        if (totalProductQuantity >= removeQuantity) {
            throw new BadRequestException("Quantidade do item");
        }
    }

}
