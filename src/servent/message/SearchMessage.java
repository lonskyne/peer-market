package servent.message;

import java.util.Set;

public class SearchMessage extends BasicMessage {
    private final String queryName;
    private final Set<Integer> visitedNodes;
    private final int requesterPort;

    public SearchMessage(int senderPort, int receiverPort, String queryName, Set<Integer> visitedNodes, int requesterPort) {
        super(MessageType.SEARCH, senderPort, receiverPort);

        this.queryName = queryName;
        this.visitedNodes = visitedNodes;
        this.requesterPort = requesterPort;
    }

    public String getQueryName() {
        return queryName;
    }

    public Set<Integer> getVisitedNodes() {
        return visitedNodes;
    }

    public int getRequesterPort() {
        return requesterPort;
    }
}
