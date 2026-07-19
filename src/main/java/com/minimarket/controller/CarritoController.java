package com.minimarket.controller;

import com.minimarket.assembler.CarritoModelAssembler;
import com.minimarket.dto.CarritoRequest;
import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito", description = "Operaciones relacionadas con el carrito de compra.")
public class CarritoController {

    private final CarritoService carritoService;
    private final CarritoModelAssembler assembler;

    public CarritoController(CarritoService carritoService,
            CarritoModelAssembler assembler) {
        this.carritoService = carritoService;
        this.assembler = assembler;
    }

    @Operation(summary = "Listar carritos", description = "Obtiene todos los carritos registrados con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<CollectionModel<EntityModel<Carrito>>> listarCarrito() {

        List<EntityModel<Carrito>> carritos = carritoService.findAll()
                .stream()
                .map(carrito -> assembler.toModel(carrito))
                .collect(Collectors.toList());

        CollectionModel<EntityModel<Carrito>> collectionModel = CollectionModel.of(
                carritos,
                linkTo(methodOn(CarritoController.class)
                        .listarCarrito())
                        .withSelfRel());

        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Obtener carrito por ID", description = "Obtiene un carrito mediante su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito encontrado"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMINISTRADOR')")
    public ResponseEntity<?> obtenerCarritoPorId(

            @Parameter(description = "Identificador único del carrito", example = "1", required = true) @PathVariable Long id) {

        if (idInvalido(id)) {
            return ResponseEntity.badRequest().body("El id del carrito debe ser válido");
        }

        Carrito carrito = carritoService.findById(id);

        return carrito != null
                ? ResponseEntity.ok(assembler.toModel(carrito))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Agregar producto al carrito", description = "Agrega un producto al carrito del usuario y devuelve el recurso creado con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto agregado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class), examples = @ExampleObject(name = "Carrito Creado", value = """
                    {
                      "id": 1,
                      "cantidad": 2,
                      "_links": {
                        "self": {
                          "href": "http://localhost:8080/api/carrito/1"
                        },
                        "todos": {
                          "href": "http://localhost:8080/api/carrito"
                        }
                      }
                    }
                    """))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PostMapping
    @PreAuthorize("hasRole('CLIENTE')")
    public ResponseEntity<?> agregarProductoAlCarrito(
            @org.springframework.web.bind.annotation.RequestBody CarritoRequest req) {

        if (req == null) {
            return ResponseEntity
                    .badRequest()
                    .body("El carrito no puede ser nulo");
        }

        try {

            Carrito creado = carritoService.agregarProducto(
                    req.getProductoId(),
                    req.getUsuarioId(),
                    req.getCantidad());

            EntityModel<Carrito> carritoModel = assembler.toModel(creado);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(carritoModel);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error interno al procesar la solicitud");
        }
    }

    @Operation(summary = "Actualizar carrito", description = "Actualiza la información de un carrito existente y devuelve el recurso actualizado con enlaces HATEOAS.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Carrito actualizado correctamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Carrito.class))),
            @ApiResponse(responseCode = "400", description = "ID o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENTE','EMPLEADO','ADMINISTRADOR')")
    public ResponseEntity<?> actualizarCarrito(

            @Parameter(description = "Identificador único del carrito", example = "1", required = true) @PathVariable Long id,

            @org.springframework.web.bind.annotation.RequestBody Carrito carrito) {

        if (idInvalido(id)) {
            return ResponseEntity
                    .badRequest()
                    .body("El id del carrito debe ser válido");
        }

        if (carrito == null) {
            return ResponseEntity
                    .badRequest()
                    .body("El carrito no puede ser nulo");
        }

        Carrito existente = carritoService.findById(id);

        if (existente == null) {
            return ResponseEntity.notFound().build();
        }

        carrito.setId(id);

        Carrito actualizado = carritoService.save(carrito);

        return ResponseEntity.ok(
                assembler.toModel(actualizado));
    }

    @Operation(summary = "Eliminar carrito", description = "Elimina un carrito mediante su identificador.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Carrito eliminado correctamente"),
            @ApiResponse(responseCode = "400", description = "ID inválido"),
            @ApiResponse(responseCode = "401", description = "No autorizado"),
            @ApiResponse(responseCode = "403", description = "Acceso denegado"),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLEADO','ADMINISTRADOR')")
    public ResponseEntity<?> eliminarProductoDelCarrito(

            @Parameter(description = "Identificador único del carrito", example = "1", required = true) @PathVariable Long id) {

        if (idInvalido(id)) {
            return ResponseEntity
                    .badRequest()
                    .body("El id del carrito debe ser válido");
        }

        Carrito carrito = carritoService.findById(id);

        if (carrito == null) {
            return ResponseEntity.notFound().build();
        }

        carritoService.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    private boolean idInvalido(Long id) {
        return id == null || id <= 0;
    }
}