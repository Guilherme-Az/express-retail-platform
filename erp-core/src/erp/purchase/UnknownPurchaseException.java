package erp.purchase;

import erp.exceptions.ErpKeyException;
import java.io.Serial;
import java.io.Serializable;

public class UnknownPurchaseException extends ErpKeyException{
    
    @Serial
    private static final long serialVersionUID = 202607021200L;

    public UnknownPurchaseException(int id){
        super(id);
    }
}