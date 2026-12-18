package erp.app.client;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.client.UnknownClientException;
import erp.app.exceptions.UnknownClientKeyException;

/**
 * Shows the notifications a client has received since they were last shown,
 * in the order they were sent; showing them empties the client's inbox.
 */
class DoShowClientNotifications extends Command<ErpManager> {

    DoShowClientNotifications(ErpManager receiver) {
        super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
        addStringField("clientId", Prompt.clientId());
    }

    @Override
    protected final void execute() throws CommandException {
        try{
            String id = stringField("clientId");
            _display.popup(_receiver.getErp().getClientNotifications(id));
        } catch (UnknownClientException e){
            throw new UnknownClientKeyException(e.getEmail());
        }
    }

}
