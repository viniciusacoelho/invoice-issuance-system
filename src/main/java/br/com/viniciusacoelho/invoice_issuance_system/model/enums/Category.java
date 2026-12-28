package br.com.viniciusacoelho.invoice_issuance_system.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Category {

    ELECTRONICS("Eletrônicos"),

    COMPUTING("Informática"),

    CLOTHING("Vestuário"),

    FOOD("Alimentos"),

    BEVERAGES("Bebidas"),

    HEALTH_AND_BEAUTY("Higiene e Beleza"),

    CLEANING("Limpeza"),

    STATIONERY("Papelaria"),

    FURNITURE("Móveis"),

    ACCESSORIES("Acessórios");

    private final String description;

}
