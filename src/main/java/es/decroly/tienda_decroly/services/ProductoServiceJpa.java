package es.decroly.tienda_decroly.services;

import es.decroly.tienda_decroly.domain.Familia;
import es.decroly.tienda_decroly.domain.Producto;
import es.decroly.tienda_decroly.dto.PaginaDto;
import es.decroly.tienda_decroly.dto.ProductoDto;
import es.decroly.tienda_decroly.dto.ProductoPeticionDto;
import es.decroly.tienda_decroly.exceptions.PeticionIncorrectaException;
import es.decroly.tienda_decroly.exceptions.RecursoNoEncontradoException;
import es.decroly.tienda_decroly.mappers.ProductoMapper;
import es.decroly.tienda_decroly.repositories.FamiliaRepository;
import es.decroly.tienda_decroly.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@ConditionalOnProperty(name = "tienda.productos.origen", havingValue = "jpa")
@RequiredArgsConstructor
public class ProductoServiceJpa implements ProductoService {
    private final ProductoRepository productoRepository;
    private final FamiliaRepository familiaRepository;
    private final ProductoMapper productoMapper;

    @Override
    public PaginaDto<ProductoDto> listar(Pageable pageable) {
        Page<Producto> pagina = productoRepository.findAll(pageable);
        return productoMapper.aPagina(pagina);
    }


    @Override
    public Producto buscarPorId(Long id) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            throw new RecursoNoEncontradoException("No existe el producto con id " + id);
        }
        return producto;
    }

    @Override
    public Producto crear(ProductoPeticionDto productoDto) {
        Producto producto = new Producto();        // nuevo: id null
        copiarDatos(productoDto, producto);
        return productoRepository.save(producto);

    }

    @Override
    public Producto modificar(Long id, ProductoPeticionDto datos) {
        Producto producto = buscarPorId(id);       // 404 si no existe
        copiarDatos(datos, producto);
        return productoRepository.save(producto);
    }

    /*@Override
    public Producto crear(Producto producto) {
        validar(producto);
        producto.setId(null);
        return productoRepository.save(producto);
    }

    @Override
    public Producto modificar(Long id, Producto datos) {
        validar(datos);
        Producto producto = buscarPorId(id);

        producto.setNombre( datos.getNombre());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        return productoRepository.save(producto);
    }*/

    @Override
    public void borrar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe el producto con id " + id);
        }
        //Otra forma alternativa de buscar si el producto existe para eliminarlo
        /*Producto producto = buscarPorId(id);
        if (producto==null){
            throw new RecursoNoEncontradoException("No existe el producto con id " + id);
        }}*/

        productoRepository.deleteById(id);
    }

    @Override
    public PaginaDto<Producto> buscar(String texto, BigDecimal precioMaximo,
                                      Pageable pageable) {
        Page<Producto> resultado;
        if (texto != null && !texto.isBlank()) {
            resultado = productoRepository.findByNombreContainingIgnoreCase(texto, pageable);
        } else if (precioMaximo != null) {
            resultado = productoRepository.findByPrecioLessThanEqual(precioMaximo, pageable);
        } else {
            resultado = productoRepository.findAll(pageable);
        }
        return PaginaDto.desde(resultado);
    }

    @Override
    public PaginaDto<Producto> listarConStockBajo(int limite, Pageable pageable) {
        if (limite < 0) {
            throw new PeticionIncorrectaException("El limite no puede ser negativo");
        }
        return PaginaDto.desde(productoRepository.findByStockLessThan(limite, pageable));
    }

    @Override
    public PaginaDto<Producto> listarMasCarosQueLaMedia(Pageable pageable) {
        return PaginaDto.desde(productoRepository.buscarMasCarosQueLaMedia(pageable));
    }

    @Override
    public PaginaDto<Producto> buscarEntrePrecios(BigDecimal min, BigDecimal max,
                                                  Pageable pageable) {
        if (min.compareTo(max) > 0) {
            throw new PeticionIncorrectaException(
                    "El precio minimo no puede ser mayor que el maximo");
        }
        return PaginaDto.desde(productoRepository.findByPrecioBetween(min, max, pageable));
    }


    @Override
    public PaginaDto<Producto> listarPorFamilia(Long familiaId, Pageable pageable) {
        return PaginaDto.desde(productoRepository.findByFamiliaId(familiaId, pageable));
    }

    @Override
    @Transactional
    public int trasladar(Long origenId, Long destinoId) {
        Familia destino = familiaRepository.findById(destinoId).orElse(null);
        if (destino == null) {
            throw new PeticionIncorrectaException(
                    "No existe la familia " + destinoId);
        }
        List<Producto> productos =
                productoRepository.findByFamiliaId(origenId);
        int contador = 0;
        for (Producto producto : productos) {
            producto.setFamilia(destino);
            productoRepository.save(producto);
            contador++;
        }
        return contador;
    }


    private void copiarDatos(ProductoPeticionDto peticion, Producto producto) {
        Familia familia =
                familiaRepository.findById(peticion.familiaId()).orElse(null);
        if (familia == null) {
            throw new PeticionIncorrectaException(
                    "No existe la familia " + peticion.familiaId());
        }
        /*producto.setNombre(peticion.nombre());
        producto.setPrecio(peticion.precio());
        producto.setStock(peticion.stock());
        producto.setFamilia(familia);*/
        productoMapper.copiarDatos(peticion, producto);
        producto.setFamilia(familia);
    }


}
