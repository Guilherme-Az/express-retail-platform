package erp.client;

import java.io.Serial;

public class InvalidClientRegistrationException extends Exception{
    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final String _name;
    private final String _email;

    public InvalidClientRegistrationException(String name, String email){
        _name = name;
        _email = email;
    }

    public String getName(){
        return _name;
    }

    public String getEmail(){
        return _email;
    }
}