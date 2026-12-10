package es.decroly.tienda_decroly.dto;

import java.math.BigDecimal;

public record ProductoDto (Long id,
                           String nombre,
                           BigDecimal precio,
                           int stock,
                           Long familiaId,
                           String familiaNombre){
}
