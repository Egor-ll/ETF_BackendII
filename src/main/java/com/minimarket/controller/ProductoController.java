package com.minimarket.controller;

import com.minimarket.assembler.ProductoModelAssembler;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;


import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Operaciones relacionadas con la gestión de productos.")
public class ProductoController {

        private final ProductoService productoService;
        private final ProductoModelAssembler assembler;

        public ProductoController(ProductoService productoService,
                        ProductoModelAssembler assembler) {
                this.productoService = productoService;
                this.assembler = assembler;
        }

        @Operation(summary = "Listar productos", description = "Obtiene la lista completa de productos registrados.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
                        @ApiResponse(responseCode = "401", description = "No autorizado"),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado"),
                        @ApiResponse(responseCode = "500", description = "Error interno")
        })
        @GetMapping
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
        public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {

                List<EntityModel<Producto>> productos = new ArrayList<>();

                for (Producto producto : productoService.findAll()) {
                        productos.add(assembler.toModel(producto));
                }

                CollectionModel<EntityModel<Producto>> collectionModel = CollectionModel.of(
                                productos,
                                linkTo(methodOn(ProductoController.class)
                                                .listarProductos())
                                                .withSelfRel());

                return ResponseEntity.ok(collectionModel);
        }

        @Operation(summary = "Obtener producto por ID", description = "Obtiene un producto específico mediante su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto encontrado"),
                        @ApiResponse(responseCode = "400", description = "ID inválido"),
                        @ApiResponse(responseCode = "401", description = "No autorizado"),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno")
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
        public ResponseEntity<?> obtenerProductoPorId(

                        @Parameter(description = "Identificador único del producto", example = "1", required = true) @PathVariable Long id) {

                if (idInvalido(id)) {
                        return ResponseEntity.badRequest().body("El id del producto debe ser válido");
                }

                Producto producto = productoService.findById(id);

                return producto != null
                                ? ResponseEntity.ok(assembler.toModel(producto))
                                : ResponseEntity.notFound().build();
        }

        @Operation(summary = "Crear producto", description = "Crea un nuevo producto.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Producto creado correctamente"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos"),
                        @ApiResponse(responseCode = "401", description = "No autorizado"),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado"),
                        @ApiResponse(responseCode = "500", description = "Error interno")
        })
        @PostMapping
        @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
        public ResponseEntity<?> guardarProducto(
                        @Valid @RequestBody Producto producto) {

                sanitizarProducto(producto);

                Producto creado = productoService.save(producto);

                return ResponseEntity
                                .status(HttpStatus.CREATED)
                                .body(assembler.toModel(creado));
        }

        @Operation(summary = "Actualizar producto", description = "Actualiza la información de un producto existente.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Producto actualizado correctamente"),
                        @ApiResponse(responseCode = "400", description = "ID o datos inválidos"),
                        @ApiResponse(responseCode = "401", description = "No autorizado"),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno")
        })
        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('EMPLEADO', 'ADMINISTRADOR')")
        public ResponseEntity<?> actualizarProducto(

                        @Parameter(description = "Identificador único del producto", example = "1", required = true) @PathVariable Long id,

                        @Valid @RequestBody Producto producto) {

                if (idInvalido(id)) {
                        return ResponseEntity.badRequest().body("El id del producto debe ser válido");
                }

                Producto existente = productoService.findById(id);

                if (existente == null) {
                        return ResponseEntity.notFound().build();
                }

                producto.setId(id);
                sanitizarProducto(producto);

                Producto actualizado = productoService.save(producto);

                return ResponseEntity.ok(
                                assembler.toModel(actualizado));
        }

        @Operation(summary = "Eliminar producto", description = "Elimina un producto mediante su identificador.")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Producto eliminado correctamente"),
                        @ApiResponse(responseCode = "400", description = "ID inválido"),
                        @ApiResponse(responseCode = "401", description = "No autorizado"),
                        @ApiResponse(responseCode = "403", description = "Acceso denegado"),
                        @ApiResponse(responseCode = "404", description = "Producto no encontrado"),
                        @ApiResponse(responseCode = "500", description = "Error interno")
        })
        @DeleteMapping("/{id}")
        @PreAuthorize("hasRole('ADMINISTRADOR')")
        public ResponseEntity<?> eliminarProducto(

                        @Parameter(description = "Identificador único del producto", example = "1", required = true) @PathVariable Long id) {

                if (idInvalido(id)) {
                        return ResponseEntity.badRequest().body("El id del producto debe ser válido");
                }

                Producto producto = productoService.findById(id);

                if (producto == null) {
                        return ResponseEntity.notFound().build();
                }

                productoService.deleteById(id);

                return ResponseEntity.noContent().build();
        }

        private void sanitizarProducto(Producto producto) {
                if (producto.getNombre() != null) {
                        producto.setNombre(HtmlUtils.htmlEscape(producto.getNombre().trim()));
                }
        }

        private boolean idInvalido(Long id) {
                return id == null || id <= 0;
        }
}