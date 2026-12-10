package es.decroly.tienda_decroly.repositories;

import es.decroly.tienda_decroly.domain.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Page<Producto> findByNombreContainingIgnoreCase(String texto, Pageable pageable);

    Page<Producto> findByPrecioLessThanEqual(BigDecimal precioMaximo, Pageable pageable);

    Page<Producto> findByStockLessThan(int limite, Pageable pageable);   // sin OrderBy

    List<Producto> findByFamiliaId(Long familiaId);

    Page<Producto> findByFamiliaId(Long familiaId, Pageable pageable);

    Page<Producto> findByPrecioBetween(BigDecimal min, BigDecimal max,
                                       Pageable pageable);                // sustituye a la @Query

    @Query(value = "SELECT p FROM Producto p WHERE p.precio > "
            + "(SELECT AVG(p2.precio) FROM Producto p2)",
            countQuery = "SELECT COUNT(p) FROM Producto p WHERE p.precio > "
                    + "(SELECT AVG(p2.precio) FROM Producto p2)")
    Page<Producto> buscarMasCarosQueLaMedia(Pageable pageable);          // sin ORDER BY

    boolean existsByFamiliaId(Long id);
}

