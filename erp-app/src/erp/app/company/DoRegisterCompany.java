    package erp.app.company;

    import erp.ErpManager;
    import pt.tecnico.uilib.menus.Command;
    import pt.tecnico.uilib.menus.CommandException;
    import erp.app.exceptions.CompanyRegistrationFailedException;
    import erp.company.InvalidCompanyNameException;
    import erp.app.exceptions.CompanyRegistrationFailedException;

    /**
     * Registers a company; its identifier is assigned automatically.
     */
    class DoRegisterCompany extends Command<ErpManager> {

        DoRegisterCompany(ErpManager receiver) {
            super(Label.REGISTER_COMPANY, receiver);
            addStringField("name", Prompt.companyName());
        }

        @Override
        protected final void execute() throws CommandException {
            try{
                String name = stringField("name");
                int id = _receiver.getErp().registerCompany(name);
                _display.popup(Message.registrationSuccessful(id));
            } catch (InvalidCompanyNameException e){
                throw new CompanyRegistrationFailedException(e.getName());
            }
        }

    }
