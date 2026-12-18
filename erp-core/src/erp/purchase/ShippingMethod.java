package erp.purchase;

import java.io.Serializable;
import java.io.Serial;

public class ShippingMethod implements Serializable{
    @Serial
    private static final long serialVersionUID = 202608261200L;

    private final String _name;
    private final int _fee;
    private final int _time;

    public ShippingMethod(String name, int fee, int time) {
        _name = name;
        _fee = fee;
        _time = time;
    }

    public String getName(){
        return _name;
    }

    public int getFee(){
        return _fee;
    }

    public int getTime(){
        return _time;
    }
}