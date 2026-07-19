package com.minimarket.assembler;

import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.hateoas.EntityModel;

import static org.junit.jupiter.api.Assertions.*;

class UsuarioModelAssemblerTest {

    private final UsuarioModelAssembler assembler = new UsuarioModelAssembler();

    @Test
    void toModel_ok() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        EntityModel<Usuario> model = assembler.toModel(usuario);

        assertNotNull(model);
        assertEquals(usuario, model.getContent());
        assertEquals(2, model.getLinks().toList().size());

        assertTrue(model.hasLink("self"));
        assertTrue(model.hasLink("usuarios"));
    }
}