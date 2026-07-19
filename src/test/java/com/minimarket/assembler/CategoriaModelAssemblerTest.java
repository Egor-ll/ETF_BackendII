package com.minimarket.assembler;

import com.minimarket.entity.Categoria;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class CategoriaModelAssemblerTest {

    private final CategoriaModelAssembler assembler = new CategoriaModelAssembler();

    @Test
    void toModel_ok() {

        Categoria categoria = new Categoria();
        categoria.setId(1L);

        EntityModel<Categoria> model = assembler.toModel(categoria);

        assertNotNull(model);
        assertEquals(categoria, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("categorias"));
    }
}