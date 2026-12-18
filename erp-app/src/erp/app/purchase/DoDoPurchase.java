package erp.app.purchase;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.basket.Menu;
import erp.app.exceptions.UnknownClientKeyException;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.basket.Basket;
import erp.client.UnknownClientException;
import erp.company.UnknownCompanyException;
/**
 * Starts (or resumes) a purchase: it asks whose basket, at which company, and
 * opens the basket menu over it.
 *
 * <p>The purchase itself is not made here — it is the basket menu's
 * {@code Finalizar compra} that turns the basket into a purchase. Since the
 * basket belongs to the client, leaving the menu without checking out keeps
 * everything for the next visit.</p>
 */
class DoDoPurchase extends Command<ErpManager> {

    DoDoPurchase(ErpManager receiver) {
        super(Label.DO_PURCHASE, receiver);
        //FIXME maybe define fields
        addStringField("clientId", erp.app.client.Prompt.clientId());
        addIntegerField("companyId", erp.app.company.Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        String clientId = stringField("clientId");
        int companyId = integerField("companyId");

        try{
            Basket basket = _receiver.getErp().getBasket(companyId, clientId);
            new erp.app.basket.Menu(_receiver, basket).open();
        } catch (UnknownClientException e){
            throw new UnknownClientKeyException(e.getEmail());
        } catch (UnknownCompanyException e){
            throw new UnknownCompanyKeyException(e.getId());
        }
    }

}