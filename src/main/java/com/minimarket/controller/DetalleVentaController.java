package com.minimarket.controller;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.minimarket.assembler.DetalleVentaModelAssembler;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;

import java.util.ArrayList;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-ventas")
@Tag(name = "Detalle de Ventas", description = "Operaciones relacionadas con la gestión del detalle de ventas.")
public class DetalleVentaController {

    private final DetalleVentaService detalleVentaService;
    private final DetalleVentaModelAssembler assembler;

    public DetalleVentaController(
            DetalleVentaService detalleVentaService,
            DetalleVentaModelAssembler assembler) {

        this.detalleVentaService = detalleVentaService;
        this.assembler = assembler;
    }

    @Operation(summary = "Listar detalle de ventas", description = "Obtiene todos los detalles de ventas registrados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<CollectionModel<EntityModel<DetalleVenta>>> listarDetalleVentas() {

        List<EntityModel<DetalleVenta>> detalles = new ArrayList<>();

        for (DetalleVenta detalle : detalleVentaService.findAll()) {
            detalles.add(assembler.toModel(detalle));
        }

        CollectionModel<EntityModel<DetalleVenta>> collectionModel = CollectionModel.of(
                detalles,
                linkTo(methodOn(DetalleVentaController.class)
                        .listarDetalleVentas())
                        .withSelfRel());

        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Obtener detalle de venta por ID", description = "Obtiene un detalle de venta mediante su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> obtenerDetalleVentaPorId(@PathVariable Long id) {
        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del detalle de venta debe ser válido");
        }

        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        return detalleVenta != null
                ? ResponseEntity.ok(assembler.toModel(detalleVenta))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crear detalle de venta", description = "Registra un nuevo detalle de venta.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Detalle de venta creado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> guardarDetalleVenta(@Valid @RequestBody DetalleVenta detalleVenta) {
        if (detalleVenta == null) {
            return ResponseEntity.badRequest().body("El detalle de venta no puede ser nulo");
        }

        DetalleVenta creado = detalleVentaService.save(detalleVenta);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(creado));
    }

    @Operation(summary = "Actualizar detalle de venta", description = "Actualiza un detalle de venta existente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Detalle de venta actualizado correctamente"),
            @ApiResponse(responseCode = "400", description = "ID o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> actualizarDetalleVenta(@PathVariable Long id,
            @Valid @RequestBody DetalleVenta detalleVenta) {
        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del detalle de venta debe ser válido");
        }

        if (detalleVenta == null) {
            return ResponseEntity.badRequest().body("El detalle de venta no puede ser nulo");
        }

        DetalleVenta existente = detalleVentaService.findById(id);
        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        detalleVenta.setId(id);
        DetalleVenta actualizado = detalleVentaService.save(detalleVenta);

        return ResponseEntity.ok(
                assembler.toModel(actualizado));
    }

    @Operation(summary = "Eliminar detalle de venta", description = "Elimina un detalle de venta mediante su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Detalle de venta eliminado correctamente"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Detalle de venta no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<?> eliminarDetalleVenta(@PathVariable Long id) {
        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del detalle de venta debe ser válido");
        }

        DetalleVenta detalleVenta = detalleVentaService.findById(id);
        if (detalleVenta == null) {
            return ResponseEntity.notFound().build();
        }

        detalleVentaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean idInvalido(Long id) {
        return id == null || id <= 0;
    }
}