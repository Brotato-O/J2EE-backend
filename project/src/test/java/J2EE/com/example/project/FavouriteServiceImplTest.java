package J2EE.com.example.project;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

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
import J2EE.com.example.project.service.impl.FavouriteServiceImpl;

class FavouriteServiceImplTest {

    private ProductFavouriteRepository productFavouriteRepository;
    private ProductRepository productRepository;
    private KhachHangRepository khachHangRepository;
    private ProductMapper productMapper;
    private ImageUrlBuilder imageUrlBuilder;
    private FavouriteServiceImpl favouriteService;

    private KhachHang customer;
    private Product product;

    @BeforeEach
    void setUp() {
        productFavouriteRepository = mock(ProductFavouriteRepository.class);
        productRepository = mock(ProductRepository.class);
        khachHangRepository = mock(KhachHangRepository.class);
        productMapper = mock(ProductMapper.class);
        imageUrlBuilder = mock(ImageUrlBuilder.class);

        favouriteService = new FavouriteServiceImpl(
                productFavouriteRepository,
                productRepository,
                khachHangRepository,
                productMapper,
                imageUrlBuilder);

        customer = KhachHang.builder()
                .id(42)
                .name("Danhquan")
                .email("trung@gmail.com")
                .build();

        product = Product.builder()
                .id(48)
                .name("Masculine-cut Blazer")
                .image("products/7")
                .price(new BigDecimal("150.00"))
                .status(0)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("trung@gmail.com", null, List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getMyFavouritesReturnsMappedProductsWithoutDuplicates() {
        ProductFavourite fav1 = ProductFavourite.builder().id(2).user(customer).product(product).build();
        ProductFavourite favDuplicate = ProductFavourite.builder().id(1).user(customer).product(product).build();

        ProductResponse mapped = ProductResponse.builder()
                .id(48)
                .name("Masculine-cut Blazer")
                .build();

        when(khachHangRepository.findByEmail("trung@gmail.com")).thenReturn(Optional.of(customer));
        when(productFavouriteRepository.findAllByUserIdAndProductStatusOrderByIdDesc(42, 0))
                .thenReturn(List.of(fav1, favDuplicate));
        when(productMapper.toResponse(product)).thenReturn(mapped);
        when(imageUrlBuilder.build("products/7")).thenReturn("https://res.cloudinary.com/demo/image/upload/products/7");

        List<ProductResponse> result = favouriteService.getMyFavourites();

        assertEquals(1, result.size());
        assertEquals(48, result.get(0).getId());
        assertEquals("https://res.cloudinary.com/demo/image/upload/products/7", result.get(0).getImage());
    }

    @Test
    void addFavouriteSavesWhenNotYetFavourited() {
        ProductResponse mapped = ProductResponse.builder().id(48).name("Masculine-cut Blazer").build();

        when(khachHangRepository.findByEmail("trung@gmail.com")).thenReturn(Optional.of(customer));
        when(productRepository.findByIdAndStatus(48, 0)).thenReturn(Optional.of(product));
        when(productFavouriteRepository.existsByUserIdAndProductId(42, 48)).thenReturn(false);
        when(productMapper.toResponse(product)).thenReturn(mapped);
        when(imageUrlBuilder.build("products/7")).thenReturn("https://res.cloudinary.com/demo/image/upload/products/7");

        ProductResponse response = favouriteService.addFavourite(48);

        assertEquals(48, response.getId());
        verify(productFavouriteRepository).save(any(ProductFavourite.class));
    }

    @Test
    void addFavouriteIsIdempotentWhenAlreadyExists() {
        ProductResponse mapped = ProductResponse.builder().id(48).name("Masculine-cut Blazer").build();

        when(khachHangRepository.findByEmail("trung@gmail.com")).thenReturn(Optional.of(customer));
        when(productRepository.findByIdAndStatus(48, 0)).thenReturn(Optional.of(product));
        when(productFavouriteRepository.existsByUserIdAndProductId(42, 48)).thenReturn(true);
        when(productMapper.toResponse(product)).thenReturn(mapped);

        favouriteService.addFavourite(48);

        verify(productFavouriteRepository, never()).save(any());
    }

    @Test
    void addFavouriteThrowsWhenProductNotFound() {
        when(khachHangRepository.findByEmail("trung@gmail.com")).thenReturn(Optional.of(customer));
        when(productRepository.findByIdAndStatus(999, 0)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> favouriteService.addFavourite(999));
        assertEquals(ErrorCode.PRODUCT_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void removeFavouriteDeletesMatchingRecord() {
        when(khachHangRepository.findByEmail("trung@gmail.com")).thenReturn(Optional.of(customer));

        favouriteService.removeFavourite(48);

        verify(productFavouriteRepository).deleteByUserIdAndProductId(42, 48);
    }
}
