package br.com.viniciusacoelho.invoice_issuance_system.controller;

import br.com.viniciusacoelho.invoice_issuance_system.dto.request.InvoiceRequestDto;
import br.com.viniciusacoelho.invoice_issuance_system.dto.response.InvoiceResponseDto;
import br.com.viniciusacoelho.invoice_issuance_system.model.Invoice;
import br.com.viniciusacoelho.invoice_issuance_system.service.InvoiceService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/invoices")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<InvoiceResponseDto> create(@Valid @RequestBody InvoiceRequestDto invoiceRequestDto, @RequestHeader("Idempotency-Key") String idempotencyKey) {
        InvoiceResponseDto invoice = invoiceService.create(invoiceRequestDto, idempotencyKey);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(invoice.id())
                .toUri();
        return ResponseEntity.created(uri).body(invoice);
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponseDto>> read() {
        return ResponseEntity.ok(invoiceService.read());
    }

//    @PutMapping("/update/{id}")
//    public ResponseEntity<Invoice> update(@PathVariable("id") Long id, @Valid @RequestBody InvoiceUpdateDTO invoiceUpdateDTO) {
//        return ResponseEntity.ok(invoiceService.update(id, invoiceUpdateDTO));
//    }

    @PutMapping("/{id}/add")
    public ResponseEntity<Invoice> addProduct(@PathVariable("id") Long id, @Valid @RequestBody InvoiceRequestDto invoiceRequestDto) {
        return ResponseEntity.ok(invoiceService.addProduct(id, invoiceRequestDto));
    }

    @PutMapping("/{id}/remove")
    public ResponseEntity<Invoice> removeProduct(@PathVariable("id") Long id, @Valid @RequestBody InvoiceRequestDto invoiceRequestDto) {
        return ResponseEntity.ok(invoiceService.removeProduct(id, invoiceRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        invoiceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/issue")
    public ResponseEntity<InvoiceResponseDto> issue(@PathVariable("id") Long id) {
        return ResponseEntity.ok(invoiceService.issue(id));
    }

}
