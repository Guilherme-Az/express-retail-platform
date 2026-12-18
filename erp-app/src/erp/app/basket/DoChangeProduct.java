package erp.app.basket;

import erp.ErpManager;
import erp.basket.Basket;
import pt.tecnico.uilib.menus.CommandException;
import erp.product.Product;
import erp.product.UnknownProductException;
import erp.company.ProductNotAvailableException;
import erp.app.exceptions.UnknownProductKeyException;
import erp.app.exceptions.ProductNotSuppliedException;  
/**
 * Changes the units of a product in the basket: a positive amount adds, a
 * negative one subtracts, and emptying a line removes the product altogether.
 * One command therefore covers the whole editing of a basket's contents.
 */
class DoChangeProduct extends BasketCommand {

    DoChangeProduct(ErpManager manager, Basket basket) {
        super(Label.CHANGE_PRODUCT, manager, basket);
        addIntegerField("productId", Prompt.productToChange());
        addIntegerField("amount", Prompt.amountToChange());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int productId = integerField("productId");
            int amount = integerField("amount");

            Product product = _manager.getErp().getProduct(productId);

            switch(_receiver.addProduct(product, amount)){
                case CHANGED -> _display.popup(Message.productChanged(productId, _receiver.getAmount(product)));
                case REMOVED -> _display.popup(Message.productRemoved(productId));
                case NOT_IN_BASKET -> _display.popup(Message.productNotInBasket(productId));
                case NOT_ENOUGH_INVENTORY -> _display.popup(Message.notEnoughInventory(productId));
            }
        } catch (UnknownProductException e){
            throw new UnknownProductKeyException(e.getId());
        } catch (ProductNotAvailableException e){
            throw new ProductNotSuppliedException(e.getCompanyId(), e.getProductId());
        }
    }
}
