package com.minimarket.assembler;

import com.minimarket.entity.DetalleVenta;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class DetalleVentaModelAssemblerTest {

    private final DetalleVentaModelAssembler assembler = new DetalleVentaModelAssembler();

    @Test
    void toModel_ok() {

        DetalleVenta detalle = new DetalleVenta();
        detalle.setId(1L);

        EntityModel<DetalleVenta> model = assembler.toModel(detalle);

        assertNotNull(model);
        assertEquals(detalle, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("detalle-ventas"));
    }
}