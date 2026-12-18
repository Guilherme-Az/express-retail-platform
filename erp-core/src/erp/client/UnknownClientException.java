package erp.client;

import java.io.Serial;

public class UnknownClientException extends Exception{
    @Serial
    private static final long serialVersionUID = 202607021200L;

    private final String _email;

    public UnknownClientException(String email){
        _email = email;
    }

    public String getEmail(){
        return _email;
    }
}