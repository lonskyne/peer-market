package cli.command;

import app.AppConfig;
import servent.message.Message;
import servent.message.SubscribeMessage;
import servent.message.util.MessageUtil;

public class SubscribeCommand implements CLICommand {
    @Override
    public String commandName() {
        return "subscribe";
    }

    @Override
    public void execute(String args) {
        try {
            int targetPort = Integer.parseInt(args.split(":")[1]);

            Message msg = new SubscribeMessage(AppConfig.myServentInfo.getListenerPort(), targetPort);
            MessageUtil.sendMessage(msg);
        } catch (NumberFormatException ex) {
            AppConfig.timestampedErrorPrint("Subscribe command argument not passed correctly");
        }
    }
}
