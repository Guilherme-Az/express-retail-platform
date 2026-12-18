package erp.product;

import java.io.Serial;

public class InvalidProductException extends Exception{
    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final String _name;

    public InvalidProductException(String name){
        _name = name;
    }

    public String getName(){
        return _name;
    }
}