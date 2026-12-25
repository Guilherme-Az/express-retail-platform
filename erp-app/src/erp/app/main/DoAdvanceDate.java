package erp.app.main;

import erp.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Advances the current date by a number of days, raising the delivery
 * notifications that the jump crosses. A non-positive number of days has no effect.
 */
class DoAdvanceDate extends Command<ErpManager> {

    DoAdvanceDate(ErpManager receiver) {
        super(Label.ADVANCE_DATE, receiver);
        addIntegerField("days", Prompt.daysToAdvance());
    }

    @Override
    protected final void execute() throws CommandException {
        int days = integerField("days");

        _receiver.advanceDate(days);
    }

}
