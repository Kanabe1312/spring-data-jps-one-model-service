package app.products.service;

import app.products.dto.OrderLineRequest;
import app.products.dto.ProductCreateRequest;
import app.products.dto.ProductListResponse;
import app.products.dto.ProductPageResponse;
import app.products.dto.ProductResponse;
import app.products.exceptions.InsufficientStockException;
import app.products.exceptions.ProductAlreadyExistsException;
import app.products.exceptions.ProductNotFoundException;
import app.products.mappers.ProductMapper;
import app.products.model.Category;
import app.products.model.Product;
import app.products.repository.ProductRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Service

@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository,ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional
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
        return productMapper.toListResponse(productRepository.findByActiveTrue());
    }

    @Override
    public ProductListResponse findByCategoryAndActiveTrue(Category category) {
        return productMapper.toListResponse(productRepository.findByCategoryAndActiveTrue(category));
    }

    @Override
    public ProductListResponse findByCategoryIn(List<Category> categories) {
        return productMapper.toListResponse(productRepository.findByCategoryIn(categories));
    }

    @Override
    public ProductListResponse findByAddedOnAfter(LocalDate date) {
        return productMapper.toListResponse(productRepository.findByAddedOnAfter(date));
    }

    @Override
    public ProductResponse getMostExpensive(Category category) {
        Product product = productRepository.findFirstByCategoryOrderByPriceDesc(category)
                .orElseThrow(()-> new ProductNotFoundException("product not found: " + category));

        return productMapper.toResponse(product);
    }

    @Override
    public long countByActiveTrueAndStockLessThan(int stock) {
    return productRepository.countByActiveTrueAndStockLessThan(stock);
    }

    @Override
    public ProductListResponse findByAddedOnBetweenOrderByName(LocalDate from, LocalDate to) {
       return productMapper.toListResponse(
               productRepository.findByAddedOnBetweenOrderByName(from, to));
    }

    @Override
    public Double averagePrice(Category category) {
      return productRepository.averagePrice(category);

    }

    @Override
    public ProductListResponse findByCategoryOrderByPriceDesc(Category category) {
       return productMapper.toListResponse(productRepository.findByCategoryOrderByPriceDesc(category));
    }

    @Override
    public ProductListResponse findTop3ByOrderByPriceDesc() {
        return productMapper.toListResponse(productRepository.findTop3ByOrderByPriceDesc());
    }

    @Override
    public ProductListResponse findAllSortedByName() {
    Sort sort = Sort.by("name");

    return productMapper.toListResponse(productRepository.findAll(sort));
    }

    @Override
    public ProductListResponse findAllSortedByStockDesc() {
       Sort sort = Sort.by(Sort.Direction.DESC,"stock");
       return productMapper.toListResponse(productRepository.findAll(sort));
    }

    @Override
    public ProductListResponse findInStockUpTo(BigDecimal maxPrice) {
        return productMapper.toListResponse(productRepository.findInStockUpTo(maxPrice));
    }

    @Override
    public BigDecimal stockValue() {
        return productRepository.stockValue();
    }

    @Override
    public ProductListResponse findBySkuPrefix(String prefix) {
        return productMapper.toListResponse(productRepository.findBySkuPrefix(prefix));

    }

    @Transactional
    @Override
    public void changePrice(String sku, BigDecimal price) {
        Product product = requireBySku(sku);
        product.setPrice(price);
    }

    @Transactional
    @Override
    public int deactivateOutOfStock() {
       return productRepository.deactivateOutOfStock();
    }

    @Transactional
    @Override
    public void deleteBySku(String sku) {
        Product product = requireBySku(sku);
        productRepository.delete(product);
    }

    @Transactional
    @Override
    public long deleteInactive() {
        return productRepository.deleteByActiveFalse();
    }

    @Transactional
    @Override
    public void sell(String sku,int quantity){
        Product product = requireBySku(sku);

        if(product.getStock() < quantity){
            throw new InsufficientStockException("Not enough stock for " + sku
                    + ": requested " + quantity + " available " + product.getStock());
        }
        product.setStock(product.getStock() - quantity);
    }

    @Override
    public void placeOrder(List<OrderLineRequest> lines) {
        for (OrderLineRequest line : lines){
        sell(line.sku(), line.quantity());
        }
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
