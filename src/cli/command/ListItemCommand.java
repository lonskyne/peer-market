package cli.command;

import app.AppConfig;
import app.ChordState;
import app.ServentInfo;
import app.model.MarketItem;
import servent.message.Message;
import servent.message.NotifyMessage;
import servent.message.ReplicateMessage;
import servent.message.util.MessageUtil;

public class ListItemCommand implements CLICommand {

    @Override
    public String commandName() {
        return "list_item";
    }

    @Override
    public void execute(String args) {
        try {
            ParsedItem parsed = parseArgs(args);

            int ownerId = AppConfig.myServentInfo.getChordId();

            MarketItem item = new MarketItem(parsed.id, parsed.name, parsed.qty, ownerId);

            AppConfig.chordState.getOwnedItems().put(parsed.id, item);

            int dhtKey = ChordState.chordHash(parsed.id);
            AppConfig.chordState.putValue(dhtKey, AppConfig.myServentInfo.getListenerPort());

            AppConfig.timestampedStandardPrint("[MARKET-LIST] id=" + parsed.id + " name=" + parsed.name + " qty=" + parsed.qty + " owner=" + ownerId);

            // Replicate to successor
            ServentInfo successor = AppConfig.chordState.getSuccessorTable()[0];

            if (successor != null) {
                MessageUtil.sendMessage(new ReplicateMessage(AppConfig.myServentInfo.getListenerPort(), successor.getListenerPort(), item.toString()));
            }

            for (ServentInfo subscriber : AppConfig.chordState.getSubscribers()) {
                Message notify = new NotifyMessage(AppConfig.myServentInfo.getListenerPort(), subscriber.getListenerPort(), String.valueOf(item.getItemId()));
                MessageUtil.sendMessage(notify);
            }

        } catch (NumberFormatException e) {
            System.out.println("Item id and quantity must be integers.");
        }
    }

    private ParsedItem parseArgs(String args) {
        String trimmed = args.trim();

        String[] tokens = trimmed.split("\\s+");

        int itemId = Integer.parseInt(tokens[0]);
        int quantity = Integer.parseInt(tokens[tokens.length - 1]);

        // name = everything between first and last token
        StringBuilder nameBuilder = new StringBuilder();
        for (int i = 1; i < tokens.length - 1; i++) {
            nameBuilder.append(tokens[i]);
            if (i < tokens.length - 2) {
                nameBuilder.append(" ");
            }
        }

        String name = nameBuilder.toString();

        return new ParsedItem(itemId, name, quantity);
    }

    private static class ParsedItem {
        int id;
        String name;
        int qty;

        ParsedItem(int id, String name, int qty) {
            this.id = id;
            this.name = name;
            this.qty = qty;
        }
    }
}
