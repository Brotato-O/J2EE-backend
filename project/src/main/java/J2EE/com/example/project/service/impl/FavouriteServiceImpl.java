package J2EE.com.example.project.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import J2EE.com.example.project.ImageUrlBuilder;
import J2EE.com.example.project.dto.response.ProductResponse;
import J2EE.com.example.project.entity.KhachHang;
import J2EE.com.example.project.entity.Product;
import J2EE.com.example.project.entity.ProductFavourite;
import J2EE.com.example.project.exception.AppException;
import J2EE.com.example.project.exception.ErrorCode;
import J2EE.com.example.project.mapper.ProductMapper;
import J2EE.com.example.project.repository.KhachHangRepository;
import J2EE.com.example.project.repository.ProductFavouriteRepository;
import J2EE.com.example.project.repository.ProductRepository;
import J2EE.com.example.project.service.FavouriteService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FavouriteServiceImpl implements FavouriteService {

    private static final int ACTIVE_STATUS = 0;

    private final ProductFavouriteRepository productFavouriteRepository;
    private final ProductRepository productRepository;
    private final KhachHangRepository khachHangRepository;
    private final ProductMapper productMapper;
    private final ImageUrlBuilder imageUrlBuilder;

    @Override
    public List<ProductResponse> getMyFavourites() {
        KhachHang customer = getCurrentCustomer();

        List<ProductFavourite> favourites = productFavouriteRepository
                .findAllByUserIdAndProductStatusOrderByIdDesc(customer.getId(), ACTIVE_STATUS);

        Set<Integer> seenProductIds = new LinkedHashSet<>();
        List<ProductResponse> responses = new ArrayList<>();

        for (ProductFavourite favourite : favourites) {
            Product product = favourite.getProduct();
            if (product != null && seenProductIds.add(product.getId())) {
                responses.add(toProductResponse(product));
            }
        }

        return responses;
    }

    @Override
    public List<Integer> getMyFavouriteProductIds() {
        KhachHang customer = getCurrentCustomer();
        return productFavouriteRepository.findActiveProductIdsByUserId(customer.getId(), ACTIVE_STATUS);
    }

    @Override
    public boolean checkFavourite(Integer productId) {
        KhachHang customer = getCurrentCustomer();
        return productFavouriteRepository.existsByUserIdAndProductId(customer.getId(), productId);
    }

    @Override
    @Transactional
    public ProductResponse addFavourite(Integer productId) {
        KhachHang customer = getCurrentCustomer();

        Product product = productRepository.findByIdAndStatus(productId, ACTIVE_STATUS)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

        if (!productFavouriteRepository.existsByUserIdAndProductId(customer.getId(), productId)) {
            productFavouriteRepository.save(
                    ProductFavourite.builder()
                            .user(customer)
                            .product(product)
                            .build());
        }

        return toProductResponse(product);
    }

    @Override
    @Transactional
    public void removeFavourite(Integer productId) {
        KhachHang customer = getCurrentCustomer();
        productFavouriteRepository.deleteByUserIdAndProductId(customer.getId(), productId);
    }

    private ProductResponse toProductResponse(Product product) {
        ProductResponse response = productMapper.toResponse(product);
        response.setImage(imageUrlBuilder.build(product.getImage()));
        return response;
    }

    private KhachHang getCurrentCustomer() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new AppException(ErrorCode.AUTHENTICATION_REQUIRED);
        }

        String email = authentication.getName();

        return khachHangRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOT_FOUND));
    }
}
