package erp.app.product;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.product.Product;
import java.util.Collection;

/** Searches the product registry by one of the criteria the core offers. */
class DoPerformSearch extends Command<ErpManager> {

    DoPerformSearch(ErpManager receiver) {
        super(Label.PERFORM_SEARCH, receiver);
        addOptionField("criterion", Prompt.searchCriterion(), "NOME", "CATEGORIA", "ORIGEM");
        addStringField("term", Prompt.searchTerm());
    }

    @Override
    protected final void execute() throws CommandException {
        String criterion = optionField("criterion");
        String term = stringField("term");
        
        Collection<Product> products = _receiver.getErp().performSearch(criterion, term);

        for (Product p: products){
            _display.popup(p);
        }
    }

}
