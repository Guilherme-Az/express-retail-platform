package erp.product;

import java.io.Serial;

import erp.exceptions.ErpKeyException;

public class UnknownProductException extends ErpKeyException{

    @Serial
    private static final long serialVersionUID = 202607021200L;

    public UnknownProductException(int key){
        super(key);
    }
}