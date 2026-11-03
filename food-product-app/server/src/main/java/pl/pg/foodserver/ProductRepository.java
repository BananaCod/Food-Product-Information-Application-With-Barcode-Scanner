package pl.pg.foodserver;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring sam robi metody do bazy: findAll(), findById(), existsById(), save(), count()
public interface ProductRepository extends JpaRepository<Product, String> {
}
