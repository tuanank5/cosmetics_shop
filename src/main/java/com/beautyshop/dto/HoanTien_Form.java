package com.beautyshop.dto;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HoanTien_Form(@NotNull @Positive Long maLan, @NotNull UUID khoa) {}
