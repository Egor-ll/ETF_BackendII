package com.minimarket.assembler;

import com.minimarket.entity.Inventario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class InventarioModelAssemblerTest {

    private final InventarioModelAssembler assembler = new InventarioModelAssembler();

    @Test
    void toModel_ok() {

        Inventario inventario = new Inventario();
        inventario.setId(1L);

        EntityModel<Inventario> model = assembler.toModel(inventario);

        assertNotNull(model);
        assertEquals(inventario, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("inventario"));
    }
}