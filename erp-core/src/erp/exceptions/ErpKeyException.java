package erp.exceptions;

import java.io.Serial;

public class ErpKeyException extends Exception{

    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final int _id;

    public ErpKeyException(int id){
        _id = id;
    }

    public int getId(){
        return _id;
    }
}