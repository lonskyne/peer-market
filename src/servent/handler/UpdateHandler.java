package servent.handler;

import java.util.ArrayList;
import java.util.List;

import app.AppConfig;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.UpdateMessage;
import servent.message.util.MessageUtil;

public class UpdateHandler implements MessageHandler {

	private Message clientMessage;
	
	public UpdateHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}

	@Override
	public void run() {
		if (clientMessage.getMessageType() != MessageType.UPDATE) {
			AppConfig.timestampedErrorPrint("Update handler got non-UPDATE message");
			return;
		}

		if (clientMessage.getSenderPort() == AppConfig.myServentInfo.getListenerPort()) {
			// UPDATE has completed the full ring and returned to us, message contains all ports that were visited
			String messageText = clientMessage.getMessageText();
			String[] ports = messageText.split(",");

			List<ServentInfo> allNodes = new ArrayList<>();
			for (String port : ports) {
				allNodes.add(new ServentInfo("localhost", Integer.parseInt(port.trim())));
			}
			AppConfig.chordState.addNodes(allNodes);
			printNeighbors();
			AppConfig.INITIALIZED = true;

		} else {
			ServentInfo newNodeInfo = new ServentInfo("localhost", clientMessage.getSenderPort());
			List<ServentInfo> newNodes = new ArrayList<>();
			newNodes.add(newNodeInfo);
			AppConfig.chordState.addNodes(newNodes);

			String newMessageText = clientMessage.getMessageText().isEmpty()
					? String.valueOf(AppConfig.myServentInfo.getListenerPort())
					: clientMessage.getMessageText() + "," + AppConfig.myServentInfo.getListenerPort();

			Message nextUpdate = new UpdateMessage(
					clientMessage.getSenderPort(),
					AppConfig.chordState.getNextNodePort(),
					newMessageText);
			MessageUtil.sendMessage(nextUpdate);

			if (!AppConfig.INITIALIZED) {
				printNeighbors();
				AppConfig.INITIALIZED = true;
			}
		}
	}

	private void printNeighbors() {
		ServentInfo[] table = AppConfig.chordState.getSuccessorTable();
		StringBuilder neighbors = new StringBuilder();
		int prev = -1;
		for (ServentInfo si : table) {
			if (si != null && si.getChordId() != prev) {
				if (!neighbors.isEmpty()) neighbors.append(",");
				neighbors.append(si.getChordId());
				prev = si.getChordId();
			}
		}
		AppConfig.timestampedStandardPrint("[SYS-NEIGHBORS] my_id:" + AppConfig.myServentInfo.getChordId() + " neighbors:" + neighbors);
	}

}
