package pe.edu.isil.product_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.isil.product_service.entity.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

}