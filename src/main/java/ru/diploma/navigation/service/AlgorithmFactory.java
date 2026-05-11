package ru.diploma.navigation.service;

import ru.diploma.navigation.algorithm.RoutingAlgorithm;

import java.util.Objects;
import java.util.function.Supplier;

public record AlgorithmFactory(String displayName, Supplier<RoutingAlgorithm> supplier) {
    public AlgorithmFactory {
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(supplier, "supplier");
    }
}
