package erp.company;

import java.io.Serial;

public class ProductNotAvailableException extends Exception{

    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final int _companyId;
    private final int _productId;

    public ProductNotAvailableException(int companyId, int productId){
        _companyId = companyId;
        _productId = productId;
    }

    public int getCompanyId(){
        return _companyId;
    }

    public int getProductId(){
        return _productId;
    }
}