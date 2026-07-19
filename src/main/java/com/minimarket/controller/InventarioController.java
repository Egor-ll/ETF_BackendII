package com.minimarket.controller;

import com.minimarket.assembler.InventarioModelAssembler;
import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/inventario")
@Tag(name = "Inventario", description = "Operaciones relacionadas con los movimientos de inventario")
public class InventarioController {

    private final InventarioService inventarioService;
    private final InventarioModelAssembler assembler;

    public InventarioController(InventarioService inventarioService,
            InventarioModelAssembler assembler) {
        this.inventarioService = inventarioService;
        this.assembler = assembler;
    }

    @Operation(summary = "Listar movimientos de inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimientos obtenidos correctamente"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado")
    })

    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<CollectionModel<EntityModel<Inventario>>> listarMovimientosDeInventario() {
        List<EntityModel<Inventario>> inventarios = new ArrayList<>();
        for (Inventario inventario : inventarioService.findAll()) {
            inventarios.add(assembler.toModel(inventario));
        }

        CollectionModel<EntityModel<Inventario>> collectionModel = CollectionModel.of(
                inventarios,
                linkTo(methodOn(InventarioController.class)
                        .listarMovimientosDeInventario())
                        .withSelfRel());

        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Obtener movimiento de inventario por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> obtenerMovimientoPorId(@PathVariable Long id) {

        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del inventario debe ser válido");
        }

        Inventario inventario = inventarioService.findById(id);

        return inventario != null
                ? ResponseEntity.ok(assembler.toModel(inventario))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Registrar un movimiento de inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })

    @PostMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> registrarMovimiento(@RequestBody Inventario inventario) {

        if (inventario == null) {
            return ResponseEntity.badRequest().body("El inventario no puede ser nulo");
        }

        Inventario nuevoInventario = inventarioService.save(inventario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(nuevoInventario));
    }

    @Operation(summary = "Actualizar un movimiento de inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimiento actualizado"),
            @ApiResponse(responseCode = "400", description = "ID o datos inválidos"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> actualizarMovimiento(@PathVariable Long id,
            @RequestBody Inventario inventario) {

        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del inventario debe ser válido");
        }

        if (inventario == null) {
            return ResponseEntity.badRequest().body("El inventario no puede ser nulo");
        }

        Inventario existente = inventarioService.findById(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        inventario.setId(id);

        Inventario actualizado = inventarioService.save(inventario);

        return ResponseEntity.ok(assembler.toModel(actualizado));
    }

    @Operation(summary = "Eliminar un movimiento de inventario")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Movimiento eliminado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "404", description = "Movimiento no encontrado")
    })

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> eliminarMovimiento(@PathVariable Long id) {

        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del inventario debe ser válido");
        }

        Inventario inventario = inventarioService.findById(id);

        if (inventario == null) {
            return ResponseEntity.notFound().build();
        }

        inventarioService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private boolean idInvalido(Long id) {
        return id == null || id <= 0;
    }
}