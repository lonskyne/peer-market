package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import app.model.MarketItem;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.SearchMessage;
import servent.message.SearchResultMessage;
import servent.message.util.MessageUtil;

import java.util.Set;

public class SearchHandler implements MessageHandler {
    private final Message clientMessage;

    public SearchHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.SEARCH) {
            SearchMessage msg = (SearchMessage) clientMessage;

            String query = msg.getQueryName();
            Set<Integer> visited = msg.getVisitedNodes();
            int requester = msg.getRequesterPort();

            int myPort = AppConfig.myServentInfo.getListenerPort();

            if (visited.contains(myPort)) {
                return;
            }
            visited.add(myPort);

            for (MarketItem item : AppConfig.chordState.getOwnedItems().values()) {
                if (item.getName().equalsIgnoreCase(query)) {
                    MessageUtil.sendMessage(new SearchResultMessage(myPort, requester, item.toString()));
                }
            }

            ServentInfo successor = AppConfig.chordState.getSuccessorTable()[0];

            if (successor != null && !visited.contains(successor.getListenerPort())) {
                MessageUtil.sendMessage(new SearchMessage(myPort, successor.getListenerPort(), query, visited, requester));
            }
        } else {
            AppConfig.timestampedErrorPrint("Search handler got a message that is not SEARCH");
        }
    }
}
