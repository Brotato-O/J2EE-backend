package J2EE.com.example.project.service;

import java.util.List;

import J2EE.com.example.project.dto.response.ProductResponse;

public interface FavouriteService {

    List<ProductResponse> getMyFavourites();

    List<Integer> getMyFavouriteProductIds();

    boolean checkFavourite(Integer productId);

    ProductResponse addFavourite(Integer productId);

    void removeFavourite(Integer productId);
}
