package com.minimarket.assembler;

import com.minimarket.entity.Carrito;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class CarritoModelAssemblerTest {

    private final CarritoModelAssembler assembler = new CarritoModelAssembler();

    @Test
    void toModel_ok() {

        Carrito carrito = new Carrito();
        carrito.setId(1L);

        EntityModel<Carrito> model = assembler.toModel(carrito);

        assertNotNull(model);
        assertEquals(carrito, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("carritos"));
    }
}