package com.minimarket.assembler;

import com.minimarket.entity.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class ProductoModelAssemblerTest {

    private final ProductoModelAssembler assembler = new ProductoModelAssembler();

    @Test
    void toModel_ok() {

        Producto producto = new Producto();
        producto.setId(1L);

        EntityModel<Producto> model = assembler.toModel(producto);

        assertNotNull(model);
        assertEquals(producto, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("productos"));
    }
}