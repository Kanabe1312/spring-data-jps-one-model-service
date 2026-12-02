package app.products.service;

import app.products.dto.OrderLineRequest;
import app.products.dto.ProductCreateRequest;
import app.products.dto.ProductListResponse;
import app.products.dto.ProductPageResponse;
import app.products.dto.ProductResponse;
import app.products.exceptions.ProductAlreadyExistsException;
import app.products.exceptions.ProductNotFoundException;
import app.products.mappers.ProductMapper;
import app.products.model.Category;
import app.products.model.Product;
import app.products.repository.ProductRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository,ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public void replaceAll(List<ProductCreateRequest> requests) {
        productRepository.deleteAllInBatch();
        List<Product>products=requests.stream()
                .map(req->productMapper.toEntity(req)).toList();
        this.productRepository.saveAll(products);


    }

    @Override
    public long count() {
       return productRepository.count();
    }

    @Override
    public ProductListResponse findAll() {
  //  List<ProductResponse>products = productRepository.findAll().stream().map(req -> productMapper.toResponse(req)).toList();
    return new ProductListResponse(productMapper.toResponses(productRepository.findAll()));
    }

    @Override
    public Optional<ProductResponse> findById(UUID id) {
        return productRepository.findById(id).map(product -> productMapper.toResponse(product));
    }
    @Override
    public boolean existsById(UUID id) {
        return productRepository.existsById(id);
    }

    @Override
    public ProductResponse add(ProductCreateRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new ProductAlreadyExistsException("Sku already used: " + request.sku());
        }

        Product product = productMapper.toEntity(request);
        Product saved = productRepository.saveAndFlush(product);

        return productMapper.toResponse(saved);
    }

    @Override
    public ProductResponse getBySku(String sku) {
        Product product = requireBySku(sku);
        return productMapper.toResponse(product);
    }

    @Override
    public boolean existsBySku(String sku) {
        return productRepository.existsBySku(sku);
    }

    @Override
    public ProductListResponse findByCategory(Category category) {
        return productMapper.toListResponse(productRepository.findByCategory(category));
    }


    @Override
    public long countByCategory(Category category) {
        return productRepository.countByCategory(category);
    }


    @Override
    public ProductListResponse findByNameContainingIgnoreCase(String text) {
        return productMapper.toListResponse(productRepository.findByNameContainingIgnoreCase(text));
    }

    @Override
    public ProductListResponse findByPriceBetween(BigDecimal min, BigDecimal max) {
        return productMapper.toListResponse(productRepository.findByPriceBetween(min, max));
    }

    @Override
    public ProductListResponse findByStockLessThan(int stock) {
        return productMapper.toListResponse(productRepository.findByStockLessThan(stock));
    }

    @Override
    public ProductListResponse findByActiveTrue() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findByCategoryAndActiveTrue(Category category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findByCategoryIn(List<Category> categories) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findByAddedOnAfter(LocalDate date) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductResponse getMostExpensive(Category category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long countByActiveTrueAndStockLessThan(int stock) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findByAddedOnBetweenOrderByName(LocalDate from, LocalDate to) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Double averagePrice(Category category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findByCategoryOrderByPriceDesc(Category category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findTop3ByOrderByPriceDesc() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findAllSortedByName() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findAllSortedByStockDesc() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findInStockUpTo(BigDecimal maxPrice) {
        throw new UnsupportedOperationException();
    }

    @Override
    public BigDecimal stockValue() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductListResponse findBySkuPrefix(String prefix) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void changePrice(String sku, BigDecimal price) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int deactivateOutOfStock() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void deleteBySku(String sku) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long deleteInactive() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void sell(String sku, int quantity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void placeOrder(List<OrderLineRequest> lines) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductPageResponse findAllPage(int page, int size) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ProductPageResponse findActivePage(int page, int size) {
        throw new UnsupportedOperationException();
    }

    private Product requireBySku(String sku){
        return productRepository.findBySku(sku).orElseThrow(()->new ProductNotFoundException(sku));
    }


}
