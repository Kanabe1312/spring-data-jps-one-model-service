package app.products.mappers;

import app.products.dto.ProductCreateRequest;
import app.products.dto.ProductResponse;
import app.products.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductCreateRequest request);

    List<ProductResponse> toResponses(List<Product> products);
}
