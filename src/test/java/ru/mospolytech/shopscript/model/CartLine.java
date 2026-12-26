package ru.mospolytech.shopscript.model;

import java.math.BigDecimal;

public record CartLine(String name, int quantity, BigDecimal unitPrice) {}
