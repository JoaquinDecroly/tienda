package es.decroly.tienda_decroly.controllers;

import es.decroly.tienda_decroly.domain.Producto;
import es.decroly.tienda_decroly.dto.*;
import es.decroly.tienda_decroly.mappers.ProductoMapper;
import es.decroly.tienda_decroly.services.PrecioDivisaService;
import es.decroly.tienda_decroly.services.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;

@Tag(name = "Productos", description = "Catalogo de productos")
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoRestController {

    private final ProductoService productoService;
    private final PrecioDivisaService precioDivisaService;
    private final ProductoMapper productoMapper;

    @Operation(summary = "Listar todos los productos")
    @ApiResponse(responseCode = "200", description = "Lista de productos")
    @GetMapping
    public PaginaDto<ProductoDto> listar(@SortDefault(sort = "nombre") Pageable pageable) {
        return productoService.listar(pageable);
    }


    @Operation(summary = "Consultar un producto por su id")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404",
            description = "No existe el producto",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public Producto buscarPorId(
            @Parameter(description = "Id del producto", example = "1")
            @PathVariable Long id) {
        return  productoService.buscarPorId(id);
    }

    /*Get generado para utilizr los mapper solo como prueba añadida*/
    @GetMapping("/mapper/{id}")
    public Producto buscar(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }


    //TODO Implementar crear de nuevo con especificacines del RF-447
    @Operation(summary = "Crear un producto",
            description = "El id lo asigna la tienda; si el cuerpo trae uno, se ignora")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400",
            description = "Nombre vacio o precio negativo",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody ProductoPeticionDto producto) {
        Producto creado = productoService.crear(producto);
        URI direccion = URI.create("/api/productos/" + creado.getId());
        return ResponseEntity.created(direccion).body(creado);
    }

    //FIXME Implementar crear de nuevo con especificacines del RF-448
    @Operation(summary = "Modificar un producto")
    @ApiResponse(responseCode = "200", description = "Producto modificado")
    @ApiResponse(responseCode = "400",
            description = "Nombre vacio o precio negativo",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404",
            description = "No existe el producto",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public Producto modificar(
            @Parameter(description = "Id del producto", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody ProductoPeticionDto datos) {
        return productoService.modificar(id, datos);
    }

    @Operation(summary = "Borrar un producto")
    @ApiResponse(responseCode = "204", description = "Producto borrado")
    @ApiResponse(responseCode = "404",
            description = "No existe el producto",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(
            @Parameter(description = "Id del producto", example = "1")
            @PathVariable Long id) {
        productoService.borrar(id);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Precio con IVA de un producto, en euros o en otra moneda")
    @ApiResponse(responseCode = "200", description = "Precio calculado")
    @ApiResponse(responseCode = "400",
            description = "Moneda no admitida",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404",
            description = "No existe el producto",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503",
            description = "El servicio de divisas no esta disponible",
            content = @Content(
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}/precio")
    public PrecioMonedaDto precio(
            @Parameter(description = "Id del producto", example = "1")
            @PathVariable Long id,
            @Parameter(description = "Codigo de la moneda", example = "USD")
            @RequestParam(defaultValue = "EUR") String moneda) {
        return precioDivisaService.calcular(id, moneda);
    }

    // GET /api/productos/buscar?texto=raton
    // GET /api/productos/buscar?precioMaximo=20
    @GetMapping("/buscar")
    public PaginaDto<Producto> buscar(@RequestParam(required = false) String texto,
                                      @RequestParam(required = false) BigDecimal precioMaximo,
                                      @SortDefault(sort = "nombre") Pageable pageable) {return productoService.buscar(texto, precioMaximo, pageable);
    }

    // GET /api/productos/stock-bajo?limite=10
    @GetMapping("/stock-bajo")
    public PaginaDto<Producto> stockBajo(@RequestParam(defaultValue = "5") int limite,
                                         @SortDefault(sort = "stock") Pageable pageable) {
        return productoService.listarConStockBajo(limite, pageable);
    }


    // GET /api/productos/mas-caros
    @GetMapping("/mas-caros")
    public PaginaDto<Producto> masCaros(
            @PageableDefault(sort = "precio", direction = Sort.Direction.DESC) Pageable pageable) {
        return productoService.listarMasCarosQueLaMedia(pageable);
    }

    // GET /api/productos/sentre-precios?min=10&max=50
    @GetMapping("/entre-precios")
    public PaginaDto<Producto> entrePrecios(@RequestParam BigDecimal min,
                                            @RequestParam BigDecimal max,
                                            @SortDefault(sort = "precio") Pageable pageable) {
        return productoService.buscarEntrePrecios(min, max, pageable);
    }

    // POST /api/productos/trasladar?origen=1&destino=2
    @PostMapping("/trasladar")
    public TrasladoDto trasladar(@RequestParam Long origen,
                                 @RequestParam Long destino) {
        // En el controlador, antes de llamar al servicio
        System.out.println("Servicio: " + productoService.getClass().getName());
        return new TrasladoDto(productoService.trasladar(origen, destino));
    }

    @GetMapping("/{id}/productos")
    public PaginaDto<Producto> productos(@PathVariable Long id,
                                         @SortDefault(sort = "nombre") Pageable pageable) {
        return productoService.listarPorFamilia(id, pageable);
    }

}
