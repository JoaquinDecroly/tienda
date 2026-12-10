package es.decroly.tienda_decroly.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaDto<T>(List<T> contenido,
                           int pagina,
                           int tamano,
                           long totalElementos,
                           int totalPaginas) {

    public static <T> PaginaDto<T> desde(Page<T> page) {
        return new PaginaDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}