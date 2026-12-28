package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.InvoiceItemMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;
import br.com.viniciusacoelho.invoice_issuance_system.repository.InvoiceItemRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public void save(List<InvoiceItem> invoiceItems) {
        invoiceItemRepository.saveAll(invoiceItems);
    }

    public void add(Long productId, Integer productQuantity, List<InvoiceItem> invoiceItems, InvoiceItem invoiceItem) {
        productService.removeStock(productId, productQuantity);
        invoiceItems.add(invoiceItem);
    }

    public void remove(Long productId, Integer productQuantity, List<InvoiceItem> invoiceItems, InvoiceItem invoiceItem) {
        productService.addStock(productId, productQuantity);
        invoiceItems.remove(invoiceItem);
        delete(productId);
    }

    private void delete(Long id) {
        invoiceItemRepository.deleteById(id);
    }

}
