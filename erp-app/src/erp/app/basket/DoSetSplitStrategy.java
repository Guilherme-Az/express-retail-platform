package erp.app.basket;

import erp.ErpManager;
import erp.basket.Basket;
import pt.tecnico.uilib.menus.CommandException;
import pt.tecnico.uilib.forms.Form;
import erp.basket.DeliveryMode;
import erp.basket.Unica;
import erp.basket.Prazo;

/** Chooses how the purchase will be split into orders. */
class DoSetSplitStrategy extends BasketCommand {

    DoSetSplitStrategy(ErpManager manager, Basket basket) {
        super(Label.SET_SPLIT_STRATEGY, manager, basket);
    }

    @Override
    protected final void execute() throws CommandException {
        Form form = new Form();
        form.addStringField("deliveryMode", Prompt.splitStrategy());
        
        DeliveryMode deliveryMode = null;
        while(deliveryMode == null){
            form.parse();
            switch(form.stringField("deliveryMode")){
                case "UNICA" -> deliveryMode = new Unica();
                case "PRAZO" -> deliveryMode = new Prazo();
                default -> {}
            }
        }

        _manager.getErp().setDeliveryMode(_receiver, deliveryMode);
    }
}