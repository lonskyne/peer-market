package cli.command;

import app.AppConfig;
import app.ServentInfo;
import servent.message.SearchMessage;
import servent.message.util.MessageUtil;

import java.util.HashSet;
import java.util.Set;

public class SearchCommand implements CLICommand {

    @Override
    public String commandName() {
        return "search";
    }

    @Override
    public void execute(String args) {
        int myPort = AppConfig.myServentInfo.getListenerPort();

        Set<Integer> visited = new HashSet<>();
        visited.add(myPort);

        ServentInfo successor = AppConfig.chordState.getSuccessorTable()[0];

        if (successor == null) {
            return;
        }

        MessageUtil.sendMessage(new SearchMessage(myPort, successor.getListenerPort(), args, visited, myPort));
    }
}
