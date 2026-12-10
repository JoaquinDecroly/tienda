package es.decroly.tienda_decroly.services;

import es.decroly.tienda_decroly.domain.Familia;
import es.decroly.tienda_decroly.dto.PaginaDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface FamiliaService {

    PaginaDto<Familia> listar(Pageable pageable);

    Familia buscarPorId(Long id);

    Familia crear(Familia familia);

    Familia modificar(Long id, Familia datos);

    void borrar(Long id);

    int trasladar(Long origenId, Long destinoId);
}
