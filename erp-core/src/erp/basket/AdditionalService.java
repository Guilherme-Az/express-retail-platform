package erp.basket;

public enum AdditionalService{
    EMBRULHO("Embrulho", 2, 1),
    CARTAO_OFERTA("Cartão de oferta", 1, 0);

    private final String _name;
    private int _cost;
    private int _additionalTime;

    AdditionalService(String name, int cost, int additionalTime){
        _name = name;
        _cost = cost;
        _additionalTime = additionalTime;
    }

    public String getName(){
        return _name;
    }

    public int getCost(){
        return _cost;
    }

    public void setCost(int cost){
        _cost = cost;
    }

    public int getAdditionalTime(){
        return _additionalTime;
    }

    public void setAdditionalTime(int additionalTime){
        _additionalTime = additionalTime;
    }
}