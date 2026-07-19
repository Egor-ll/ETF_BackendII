package com.minimarket.assembler;

import com.minimarket.entity.Venta;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class VentaModelAssemblerTest {

    private final VentaModelAssembler assembler = new VentaModelAssembler();

    @Test
    void toModel_ok() {

        Venta venta = new Venta();
        venta.setId(1L);

        EntityModel<Venta> model = assembler.toModel(venta);

        assertNotNull(model);
        assertEquals(venta, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("ventas"));
    }
}