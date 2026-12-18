package erp.company;

import java.io.Serial;

public class InsufficientInventoryException extends Exception{
    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final int _productId;
    
    public InsufficientInventoryException(int productId){
        _productId = productId;
    }

    public int getProductId(){
        return _productId;
    }
}