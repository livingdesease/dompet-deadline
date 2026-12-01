package com.github.livingdesease.dompetdeadline.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Menjaga skala sumbu grafik tetap bulat dan mudah dibaca. */
class CategoryBarChartTest {

    @Test
    void skalaSumbuMembulatKeAtas() {
        assertEquals(1, CategoryBarChart.skalaMaksimum(0));
        assertEquals(10, CategoryBarChart.skalaMaksimum(5));
        assertEquals(200, CategoryBarChart.skalaMaksimum(123));
        assertEquals(10_000, CategoryBarChart.skalaMaksimum(8_000));
        assertEquals(250_000, CategoryBarChart.skalaMaksimum(226_000));
        assertEquals(1_000_000, CategoryBarChart.skalaMaksimum(1_000_000));
    }
}
