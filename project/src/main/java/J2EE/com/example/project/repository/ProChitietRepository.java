package J2EE.com.example.project.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import J2EE.com.example.project.entity.ProChitiet;

@Repository
public interface ProChitietRepository extends JpaRepository<ProChitiet, Integer> {
    /**
     * Tìm variant theo product + color + size.
     * Dùng để cộng lại tồn kho khi hủy đơn hàng.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM ProChitiet p WHERE p.product.id = :productId AND p.color.id = :colorId AND p.size.id = :sizeId")
    Optional<ProChitiet> findByProductIdAndColorIdAndSizeId(
            @Param("productId") Integer productId,
            @Param("colorId") Integer colorId,
            @Param("sizeId") Integer sizeId);

    /**
     * Đồng bộ lại tổng tồn kho (products.pro_stock) bằng tổng tồn kho các biến thể (pro_chitiet.soluong).
     */
    @Modifying(flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = COALESCE((SELECT SUM(v.stockQuantity) FROM ProChitiet v WHERE v.product.id = :productId), 0) WHERE p.id = :productId")
    void syncProductStock(@Param("productId") Integer productId);
}
