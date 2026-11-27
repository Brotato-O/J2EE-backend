package J2EE.com.example.project.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import J2EE.com.example.project.dto.response.ApiResponse;
import J2EE.com.example.project.dto.response.ProductResponse;
import J2EE.com.example.project.exception.SuccessCode;
import J2EE.com.example.project.service.FavouriteService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/favourites")
@RequiredArgsConstructor
public class FavouriteController {

    private final FavouriteService favouriteService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getMyFavourites() {
        return ResponseEntity.ok(
                ApiResponse.success(SuccessCode.LIST_RETRIEVED, favouriteService.getMyFavourites()));
    }

    @GetMapping("/ids")
    public ResponseEntity<ApiResponse<List<Integer>>> getMyFavouriteIds() {
        return ResponseEntity.ok(
                ApiResponse.success(SuccessCode.LIST_RETRIEVED, favouriteService.getMyFavouriteProductIds()));
    }

    @GetMapping("/check/{productId}")
    public ResponseEntity<ApiResponse<Boolean>> checkFavourite(@PathVariable Integer productId) {
        return ResponseEntity.ok(
                ApiResponse.success(SuccessCode.RESOURCE_RETRIEVED, favouriteService.checkFavourite(productId)));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> addFavourite(@PathVariable Integer productId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(SuccessCode.RESOURCE_CREATED, favouriteService.addFavourite(productId)));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> removeFavourite(@PathVariable Integer productId) {
        favouriteService.removeFavourite(productId);
        return ResponseEntity.ok(
                ApiResponse.success(SuccessCode.RESOURCE_DELETED, null));
    }
}
