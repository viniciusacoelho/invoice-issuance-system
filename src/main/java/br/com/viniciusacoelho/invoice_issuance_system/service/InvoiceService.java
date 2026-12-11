package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.InvoiceMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;
import br.com.viniciusacoelho.invoice_issuance_system.exception.InvoiceCannotBeIssuedException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.OperationAlreadyInProgressException;
import br.com.viniciusacoelho.invoice_issuance_system.model.IdempotencyKey;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;
import br.com.viniciusacoelho.invoice_issuance_system.model.Product;
import br.com.viniciusacoelho.invoice_issuance_system.repository.InvoiceRepository;
import br.com.viniciusacoelho.invoice_issuance_system.util.TimeUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private InvoiceMapper invoiceMapper;

    @Autowired
    private InvoiceItemService invoiceItemService;

    @Autowired
    private ProductService productService;

    @Autowired
    private IdempotencyKeyService idempotencyKeyService;

    @Transactional
    public Invoice create(InvoiceRequestDto invoiceRequestDto, String idempotencyKey) {
        Optional<IdempotencyKey> key = idempotencyKeyService.findById(idempotencyKey);
        if (key.isPresent()) {
            if (IdempotencyKeyService.isStatusProcessing(key.get().getStatus())) {
                throw new OperationAlreadyInProgressException();
            } else if (IdempotencyKeyService.isStatusCompleted(key.get().getStatus())) {
                return findById(key.get().getInvoiceId());
            }
        }
        IdempotencyKey keyReserved = idempotencyKeyService.reserve(idempotencyKey);
        Invoice invoice = invoiceMapper.fromInvoiceRequestDtoToEntity(invoiceRequestDto);
        invoice.setSequentialNumber(calculateSequentialNumber());
        invoice.setInvoiceItems(invoiceItemService.create(invoice.getSequentialNumber(), invoiceRequestDto));
        invoice.setTotalQuantity(sumTotalProductQuantity(invoice.getInvoiceItems()));
        invoice.setTotalPrice(sumTotalPrice(invoice.getTotalPrice(), invoice.getInvoiceItems()));
        Invoice newInvoice = invoiceRepository.save(invoice);
        idempotencyKeyService.update(keyReserved, invoice.getId());
        return newInvoice;
    }

    public List<InvoiceResponseDto> read() {
        hasInvoices();
        List<InvoiceResponseDto> invoices = new ArrayList<>();
        for (InvoiceResponseDto invoice : invoiceRepository.findAllInvoices()) {
            invoice.setInvoiceItemsResponseDto(invoiceItemService.findAllByInvoiceId(invoice.getId()));
            invoices.add(invoice);
        }
        return invoices;
    }

    public Invoice update(Invoice invoice) {
        return invoiceRepository.save(invoice);
    }

    public Invoice delete(Long id) {
        hasInvoice(id);
        invoiceRepository.deleteById(id);
        return null; //  TODO: Return another thing
    }

    public InvoiceResponseDto issue(Long id) {
//    public InvoiceResponseDTO issue(Long invoiceId, Long userId) {
        Invoice invoice = findById(id);
        validateStatus(invoice.getStatus(), "ser emitida");
        invoice.setStatus(InvoiceStatus.CLOSED);
        invoice.setIssuedAt(LocalDateTime.now());
        update(invoice);
        try {
            createTxt(id);
        } catch (IOException e) {
            throw new InvoiceCannotBeIssuedException("A nota fiscal não pode ser emitida.");
        }
        return readById(id);
    }

    public void createTxt(Long id) throws IOException {
        InvoiceResponseDto invoice = readById(id);
        File file = new File("issues\\invoice-" + invoice.getId() + ".txt");
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file.getPath()));
        bufferedWriter.write("-------------------------------------------------------------\n                         NOTA FISCAL\n-------------------------------------------------------------\n\n");
        bufferedWriter.write("ID:        " + invoice.getId().toString() + '\n');
        bufferedWriter.write("Status:    " + (isStatusOpen(invoice.getStatus()) ? "" : "Fechado\n"));
        bufferedWriter.write("Cliente:   " + invoice.getCustomerName() + '\n');
        bufferedWriter.write("Usuário:   " + invoice.getUserName() + '\n');
        bufferedWriter.write("Emitido:   " + TimeUtil.formatDateTime(invoice.getIssuedAt()) + '\n');
        bufferedWriter.write("Criado em: " + TimeUtil.formatDateTime(invoice.getCreatedAt()) + "\n\n");
        bufferedWriter.write("-------------------------------------------------------------\nProdutos:\n-------------------------------------------------------------\nID     Produto                      Qtd.          Preço unit.\n");
        for (int i = 0; i < invoice.getInvoiceItemsResponseDto().size(); i++) {
            bufferedWriter.write(invoice.getInvoiceItemsResponseDto().get(i).id().toString());
            bufferedWriter.write(" - " + invoice.getInvoiceItemsResponseDto().get(i).name());
            bufferedWriter.write("               " + invoice.getInvoiceItemsResponseDto().get(i).quantity() + 'x');
            bufferedWriter.write("   R$ " + invoice.getInvoiceItemsResponseDto().get(i).price().toString().replace('.', ',') + '\n');
        }
        bufferedWriter.write("\n-------------------------------------------------------------\n");
        bufferedWriter.write("Total de itens: " + invoice.getTotalQuantity() + 'x');
        bufferedWriter.write("\nValor total: R$ " + invoice.getTotalPrice().toString().replace('.', ','));
        bufferedWriter.write("\n-------------------------------------------------------------");
        bufferedWriter.close();
    }

    public Invoice addProduct(Long invoiceId, InvoiceRequestDto invoiceRequestDto) {
        Invoice invoice = findById(invoiceId);
        validateStatus(invoice.getStatus(), "adicionar produtos");
        List<InvoiceItem> invoiceItems = invoiceItemService.create(invoiceId, invoiceRequestDto);
        invoice.setTotalQuantity(sumTotalProductQuantity(invoiceItems));
        invoice.setTotalPrice(sumTotalPrice(invoice.getTotalPrice(), invoiceItems));
        invoice.getInvoiceItems().addAll(invoiceItems);
        return update(invoice);
    }

    public Invoice removeProduct(Long invoiceId, InvoiceRequestDto invoiceRequestDto) {
        Invoice invoice = findById(invoiceId);
        validateStatus(invoice.getStatus(), "remover produtos");
        for (int i = 0; i < invoice.getInvoiceItems().size(); i++) {
            Long productId = invoiceRequestDto.invoiceItemsRequestDto().get(i).productId();
            int productQuantity = invoiceRequestDto.invoiceItemsRequestDto().get(i).productQuantity();
            if (productId.equals(invoice.getInvoiceItems().get(i).getProductId())) {
                Product product = productService.findById(productId);
                invoice.setTotalQuantity(subtractTotalProductQuantity(invoice.getTotalQuantity(), productQuantity));
                invoice.setTotalPrice(subtractTotalPrice(invoice.getTotalPrice(), product.getPrice(), productQuantity));
                invoiceItemService.remove(productId, productQuantity, invoice.getInvoiceItems(), invoice.getInvoiceItems().get(i));
            }
        }
        return update(invoice);
    }

    private InvoiceResponseDto readById(Long id) {
        InvoiceResponseDto invoice = invoiceRepository.findInvoiceById(id);
        invoice.setInvoiceItemsResponseDto(invoiceItemService.findAllByInvoiceId(invoice.getId()));
        return invoice;
    }

    private Invoice findById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nota fiscal"));
    }

    private void hasInvoice(Long id) {
        if (!invoiceRepository.existsById(id)) {
            throw new NotFoundException("Nota fiscal");
        }
    }

    private void hasInvoices() {
        if (invoiceRepository.count() == 0) {
            throw new NotFoundException("Notas fiscais");
        }
    }

    private static int sumTotalProductQuantity(List<InvoiceItem> invoiceItems) {
        return invoiceItems.stream()
                .mapToInt(InvoiceItem::getProductQuantity)
                .sum();
    }

    private static int subtractTotalProductQuantity(int totalQuantity, int productQuantity) {
        return totalQuantity - productQuantity;
    }

    private BigDecimal sumTotalPrice(BigDecimal totalPrice, List<InvoiceItem> invoiceItems) {
        BigDecimal result = BigDecimal.ZERO;
        for (InvoiceItem invoiceItem : invoiceItems) {
            Product product = productService.findById(invoiceItem.getProductId());
            result = totalPrice
                    .add(product.getPrice())
                    .multiply(new BigDecimal(invoiceItem.getProductQuantity()));
        }
        return result;
    }

    private static BigDecimal subtractTotalPrice(BigDecimal totalPrice, BigDecimal productPrice, int productQuantity) {
        return totalPrice
                .subtract(productPrice)
                .multiply(new BigDecimal(productQuantity));
    }

    private long calculateSequentialNumber() {
        return invoiceRepository.count() + 1;
    }

    private static void validateStatus(InvoiceStatus status, String action) {
        if (isStatusClosed(status)) {
            throw new InvoiceCannotBeIssuedException("A nota fiscal deve estar em aberto para " + action + '.');
        }
    }

    private static boolean isStatusOpen(InvoiceStatus invoiceStatus) {
        return invoiceStatus == InvoiceStatus.OPEN;
    }

    private static boolean isStatusClosed(InvoiceStatus invoiceStatus) {
        return invoiceStatus == InvoiceStatus.CLOSED;
    }

}
