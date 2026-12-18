package erp.company;

import java.io.Serial;

public class InvalidCompanyNameException extends Exception{
    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final String _name;

    public InvalidCompanyNameException(String name){
        _name = name;
    }

    public String getName(){
        return _name;
    }
}