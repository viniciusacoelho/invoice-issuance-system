package br.com.viniciusacoelho.invoice_issuance_system.service;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.request.RemoveInvoiceItemRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.mapper.InvoiceMapper;
import br.com.viniciusacoelho.invoice_issuance_system.model.Customer;
import br.com.viniciusacoelho.invoice_issuance_system.model.IdempotencyKey;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.model.InvoiceItem;
import br.com.viniciusacoelho.invoice_issuance_system.model.User;
import br.com.viniciusacoelho.invoice_issuance_system.model.enums.InvoiceStatus;
import br.com.viniciusacoelho.invoice_issuance_system.exception.InvoiceCannotBeIssuedException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.NotFoundException;
import br.com.viniciusacoelho.invoice_issuance_system.exception.OperationAlreadyInProgressException;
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
    private CustomerService customerService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private IdempotencyKeyService idempotencyKeyService;

    @Transactional
    public InvoiceResponseDto create(InvoiceRequestDto invoiceRequestDto, String idempotencyKey) {
        Optional<IdempotencyKey> key = idempotencyKeyService.findById(idempotencyKey);
        if (key.isPresent()) {
            if (IdempotencyKeyService.isStatusProcessing(key.get().getStatus())) {
                throw new OperationAlreadyInProgressException();
            } else if (IdempotencyKeyService.isStatusCompleted(key.get().getStatus())) {
                return invoiceMapper.fromInvoiceToInvoiceResponseDto(key.get().getInvoice());
            }
        }
        IdempotencyKey keyReserved = idempotencyKeyService.reserve(idempotencyKey);
        Customer customer = customerService.findById(invoiceRequestDto.customerId());
        User user = userService.findById(invoiceRequestDto.userId());
        Invoice invoice = invoiceMapper.fromInvoiceRequestDtoToEntity(invoiceRequestDto, customer, user);
        List<InvoiceItem> invoiceItems = invoiceItemService.create(invoice, invoiceRequestDto);
        invoice.setSequentialNumber(calculateSequentialNumber());
        invoice.setInvoiceItems(invoiceItems);
        invoice.setTotalQuantity(sumTotalProductQuantity(invoiceItems));
        invoice.setTotalPrice(sumTotalPrice(invoice.getTotalPrice(), invoiceItems));
        Invoice newInvoice = invoiceRepository.save(invoice);
        idempotencyKeyService.update(keyReserved, invoice);
        invoiceItemService.save(invoiceItems);
        return invoiceMapper.fromInvoiceToInvoiceResponseDto(newInvoice);
    }

    public List<InvoiceResponseDto> read() {
        hasInvoices();
        return invoiceMapper.fromInvoiceToInvoiceResponseDto(invoiceRepository.findAll());
    }

    public Invoice update(Invoice invoice) {
        invoice.setUpdatedAt(LocalDateTime.now());
        return invoiceRepository.save(invoice);
    }

    public void delete(Long id) {
        hasInvoice(id);
        invoiceRepository.deleteById(id);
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
        String LINE = "-".repeat(61);
        File file = new File("issues\\invoice-" + invoice.id() + ".txt");
        BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(file.getPath()));
        bufferedWriter.write(LINE + "\n                         NOTA FISCAL\n" + LINE + "\n\n");
        bufferedWriter.write("ID:        " + invoice.id().toString() + '\n');
        bufferedWriter.write("Status:    " + (isStatusOpen(invoice.status()) ? "" : "Fechado\n"));
        bufferedWriter.write("Cliente:   " + invoice.customerName() + '\n');
        bufferedWriter.write("Usuário:   " + invoice.userName() + '\n');
        bufferedWriter.write("Emitido:   " + TimeUtil.formatDateTime(invoice.issuedAt()) + '\n');
        bufferedWriter.write("Criado em: " + TimeUtil.formatDateTime(invoice.createdAt()) + "\n\n");
        bufferedWriter.write(LINE + "\nProdutos:\n" + LINE + "\nID     Produto                      Qtd.          Preço unit.\n");
        for (int i = 0; i < invoice.invoiceItems().size(); i++) {
            bufferedWriter.write(invoice.invoiceItems().get(i).id().toString());
            bufferedWriter.write(" - " + invoice.invoiceItems().get(i).name());
            bufferedWriter.write("               " + invoice.invoiceItems().get(i).quantity() + 'x');
            bufferedWriter.write("   R$ " + invoice.invoiceItems().get(i).price().toString().replace('.', ',') + '\n');
        }
        bufferedWriter.write("\n" + LINE + "\n");
        bufferedWriter.write("Total de itens: " + invoice.totalQuantity() + 'x');
        bufferedWriter.write("\nValor total: R$ " + invoice.totalPrice().toString().replace('.', ','));
        bufferedWriter.write("\n" + LINE);
        bufferedWriter.close();
    }

    public InvoiceResponseDto addProduct(Long invoiceId, InvoiceRequestDto invoiceRequestDto) {
        Invoice invoice = findById(invoiceId);
        validateStatus(invoice.getStatus(), "adicionar produtos");
        List<InvoiceItem> invoiceItems = invoiceItemService.create(invoice, invoiceRequestDto);
        invoice.setTotalQuantity(invoice.getTotalQuantity() + sumTotalProductQuantity(invoiceItems));
        invoice.setTotalPrice(sumTotalPrice(invoice.getTotalPrice(), invoiceItems));
        invoice.getInvoiceItems().addAll(invoiceItems);
        return invoiceMapper.fromInvoiceToInvoiceResponseDto(update(invoice));
    }

    public InvoiceResponseDto removeProduct(Long invoiceId, List<RemoveInvoiceItemRequestDto> removeInvoiceItemRequestDto) {
        Invoice invoice = findById(invoiceId);
        validateStatus(invoice.getStatus(), "remover produtos");
        for (RemoveInvoiceItemRequestDto invoiceItemRequestDto : removeInvoiceItemRequestDto) {
            InvoiceItem invoiceItem = invoiceItemService.findById(invoiceItemRequestDto.invoiceItemId());
            InvoiceItemService.validateProductQuantity(invoiceItem.getProductQuantity(), invoiceItem.getProductQuantity());
            invoice.setTotalQuantity(subtractTotalProductQuantity(invoice.getTotalQuantity(), invoiceItemRequestDto.productQuantity()));
            invoice.setTotalPrice(subtractTotalPrice(invoice.getTotalPrice(), invoiceItem.getProduct().getPrice(), invoiceItemRequestDto.productQuantity()));
            invoiceItemService.remove(invoice.getInvoiceItems(), invoiceItem, invoiceItemRequestDto.productQuantity());
            productService.addStock(invoiceItem.getProduct().getId(), invoiceItem.getProductQuantity());
        }
        return invoiceMapper.fromInvoiceToInvoiceResponseDto(update(invoice));
    }

    private InvoiceResponseDto readById(Long id) {
        return invoiceMapper.fromInvoiceToInvoiceResponseDto(findById(id));
    }

    public Invoice findById(Long id) {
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
            result = totalPrice
                    .add(invoiceItem.getProduct().getPrice())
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
