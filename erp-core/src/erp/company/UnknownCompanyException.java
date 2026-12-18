package erp.company;

import java.io.Serial;

import erp.exceptions.ErpKeyException;

public class UnknownCompanyException extends ErpKeyException{

    @Serial
    private static final long serialVersionUID = 202607021200L;

    public UnknownCompanyException(int key){
        super(key);
    }
}