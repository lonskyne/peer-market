package cli.command;

import app.AppConfig;

public class BuyCommand implements CLICommand {
    @Override
    public String commandName() { return "buy"; }

    @Override
    public void execute(String args) {
        if (!AppConfig.INITIALIZED) {
            AppConfig.timestampedErrorPrint("Not yet initialized.");
            return;
        }

        String[] parts = args.trim().split(" ");

        int itemId   = Integer.parseInt(parts[0]);
        int quantity = Integer.parseInt(parts[1]);

        AppConfig.mutexManager.requestCS(itemId, quantity);
    }
}
