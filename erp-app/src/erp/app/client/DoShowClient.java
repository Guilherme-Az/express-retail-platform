package erp.app.client;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exceptions.UnknownClientKeyException;
import erp.client.UnknownClientException;

/**
 * Shows one client, given its identifier (an e-mail address).
 */
class DoShowClient extends Command<ErpManager> {

    DoShowClient(ErpManager receiver) {
        super(Label.SHOW_CLIENT, receiver);
        addStringField("email", Prompt.clientId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            String email = stringField("email");
            _display.popup(_receiver.getErp().getClient(email));
        } catch (UnknownClientException e){
            throw new UnknownClientKeyException(e.getEmail());
        }
    }

}
