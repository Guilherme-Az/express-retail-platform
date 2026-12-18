package erp.app.company;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.UnknownCompanyKeyException;
import erp.company.UnknownCompanyException;
/** Shows what a company supplies: units, price factor and selling price. */
class DoShowCompanyProducts extends Command<ErpManager> {

    DoShowCompanyProducts(ErpManager receiver) {
        super(Label.SHOW_COMPANY_PRODUCTS, receiver);
        addIntegerField("id", Prompt.companyId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            int id = integerField("id");
            _display.popup(_receiver.getErp().getCompanyProducts(id));
        } catch (UnknownCompanyException e){
            throw new UnknownCompanyKeyException (e.getId());
        }
    }

}
