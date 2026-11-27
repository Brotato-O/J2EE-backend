package J2EE.com.example.project.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import J2EE.com.example.project.entity.ProductFavourite;

@Repository
public interface ProductFavouriteRepository extends JpaRepository<ProductFavourite, Integer> {

    @EntityGraph(attributePaths = {
            "product",
            "product.brand",
            "product.category",
            "product.supplier",
            "product.variants",
            "product.variants.size",
            "product.variants.color"
    })
    List<ProductFavourite> findAllByUserIdAndProductStatusOrderByIdDesc(Integer userId, Integer productStatus);

    @Query("SELECT DISTINCT pf.product.id FROM ProductFavourite pf WHERE pf.user.id = :userId AND pf.product.status = :productStatus")
    List<Integer> findActiveProductIdsByUserId(
            @Param("userId") Integer userId,
            @Param("productStatus") Integer productStatus);

    boolean existsByUserIdAndProductId(Integer userId, Integer productId);

    void deleteByUserIdAndProductId(Integer userId, Integer productId);
}
