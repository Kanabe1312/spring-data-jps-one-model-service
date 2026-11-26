package app.products.exceptions;

public class InsufficientStockException extends RuntimeException{
  public InsufficientStockException(String message){
      super(message);
  }
}
