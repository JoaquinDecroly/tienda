package es.decroly.tienda_decroly.services;

import es.decroly.tienda_decroly.domain.Producto;
import es.decroly.tienda_decroly.dto.PaginaDto;
import es.decroly.tienda_decroly.dto.ProductoDto;
import es.decroly.tienda_decroly.dto.ProductoPeticionDto;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * Operaciones del catalogo de productos de la tienda.
 */
public interface ProductoService {

    /**
     * Busca un producto por su identificador.
     *
     * @param id identificador del producto
     * @return el producto encontrado
     * @throws es.decroly.tienda_decroly.exceptions.RecursoNoEncontradoException si no existe
     */
    Producto buscarPorId(Long id);

    /**
     * Da de alta un producto nuevo. El id lo asigna la tienda.
     *
     * @param producto datos del producto; su id se ignora
     * @return el producto creado, con su id
     * @throws es.decroly.tienda_decroly.exceptions.PeticionIncorrectaException si el nombre
     *                                                                          esta vacio o el precio es negativo
     */
    Producto crear(ProductoPeticionDto producto);

    /**
     * Modifica el nombre, el precio y el stock de un producto.
     *
     * @param id    identificador del producto que se modifica
     * @param datos datos nuevos; su id se ignora
     * @return el producto modificado
     * @throws es.decroly.tienda_decroly.exceptions.PeticionIncorrectaException  si los datos no son validos
     * @throws es.decroly.tienda_decroly.exceptions.RecursoNoEncontradoException si no existe
     */
    Producto modificar(Long id, ProductoPeticionDto datos);

    /**
     * Borra un producto.
     *
     * @param id identificador del producto
     * @throws es.decroly.tienda_decroly.exceptions.RecursoNoEncontradoException si no existe
     */
    void borrar(Long id);

    PaginaDto<ProductoDto> listar(Pageable pageable);

    PaginaDto<Producto> buscar(String texto, BigDecimal precioMaximo, Pageable pageable);

    PaginaDto<Producto> listarConStockBajo(int limite, Pageable pageable);

    PaginaDto<Producto> listarMasCarosQueLaMedia(Pageable pageable);

    PaginaDto<Producto> buscarEntrePrecios(BigDecimal min, BigDecimal max, Pageable pageable);

    PaginaDto<Producto> listarPorFamilia(Long familiaId, Pageable pageable);

    int trasladar(Long origen, Long destino);
}
