package es.decroly.tienda_decroly.mappers;

import es.decroly.tienda_decroly.domain.Producto;
import es.decroly.tienda_decroly.dto.PaginaDto;
import es.decroly.tienda_decroly.dto.ProductoDto;
import es.decroly.tienda_decroly.dto.ProductoPeticionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Conversiones entre la entidad Producto y sus DTO.
 * <p>
 * Solo se declaran los metodos: MapStruct escribe la clase
 * ProductoMapperImpl al compilar (target/generated-sources/annotations).
 * componentModel = "spring" la convierte en un bean que se inyecta
 * por el constructor como cualquier servicio.
 * unmappedTargetPolicy = ERROR hace que el proyecto NO compile si
 * un atributo del destino se queda sin rellenar y no lo hemos ignorado.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ProductoMapper {

    // ---------- Entidad -> DTO respuesta de la API ----------

    /**
     * Los atributos con el mismo nombre se copian solos; los de la familia se indican.
     */
    @Mapping(target = "familiaId", source = "familia.id")
    @Mapping(target = "familiaNombre", source = "familia.nombre")
    ProductoDto aDto(Producto producto);

    List<ProductoDto> aDto(List<Producto> productos);

    /**
     * Recorre la lista y llama al metodo anterior con cada producto.
     */
    List<ProductoDto> aRespuesta(List<Producto> productos);

    default PaginaDto<ProductoDto> aPagina(Page<Producto> page) {
        return new PaginaDto<>(
                aDto(page.getContent()),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    // ---------- Peticion -> entidad ----------

    /**
     * Copia los datos de la peticion en un producto que ya existe
     * (uno nuevo al crear o el de la base de datos al modificar).
     * El id no se toca y la familia la pone el servicio, porque hay que
     * buscarla en la base de datos.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "familia", ignore = true)
    void copiarDatos(ProductoPeticionDto peticion, @MappingTarget Producto producto);

}
