package servent.handler;

import java.util.Map;

import app.AppConfig;
import app.ServentInfo;
import app.model.MarketItem;
import servent.message.AskGetMessage;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.TellGetMessage;
import servent.message.util.MessageUtil;

public class AskGetHandler implements MessageHandler {

	private Message clientMessage;
	
	public AskGetHandler(Message clientMessage) {
		this.clientMessage = clientMessage;
	}
	
	@Override
	public void run() {
		if (clientMessage.getMessageType() == MessageType.ASK_GET) {
			try {
				int key = Integer.parseInt(clientMessage.getMessageText());
				AppConfig.timestampedStandardPrint("[DEBUG] ASK_GET key=" + key
						+ " myId=" + AppConfig.myServentInfo.getChordId()
						+ " predId=" + (AppConfig.chordState.getPredecessor() == null ? "null" : AppConfig.chordState.getPredecessor().getChordId())
						+ " isKeyMine=" + AppConfig.chordState.isKeyMine(key));
				if (AppConfig.chordState.isKeyMine(key)) {
					Map<Integer, Integer> valueMap = AppConfig.chordState.getValueMap();
					Integer value = valueMap.getOrDefault(key, -1);

					if (valueMap.containsKey(key)) {
						value = valueMap.get(key);
					}

					if (value == -1 && AppConfig.chordState.getOwnedItems().containsKey(key)) {
						value = AppConfig.myServentInfo.getListenerPort();
					}

					TellGetMessage tgm = new TellGetMessage(AppConfig.myServentInfo.getListenerPort(), clientMessage.getSenderPort(), key, value);
					MessageUtil.sendMessage(tgm);
				} else {
					ServentInfo nextNode = AppConfig.chordState.getNextNodeForKey(key);
					AskGetMessage agm = new AskGetMessage(clientMessage.getSenderPort(), nextNode.getListenerPort(), clientMessage.getMessageText());
					MessageUtil.sendMessage(agm);
				}
			} catch (NumberFormatException e) {
				AppConfig.timestampedErrorPrint("Got ask get with bad text: " + clientMessage.getMessageText());
			} catch (Exception e) {
				AppConfig.timestampedErrorPrint("AskGetHandler crashed: " + e.getMessage());
			}
			
		} else {
			AppConfig.timestampedErrorPrint("Ask get handler got a message that is not ASK_GET");
		}

	}

}