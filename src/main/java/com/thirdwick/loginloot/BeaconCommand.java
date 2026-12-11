package com.thirdwick.loginloot;

import java.util.Arrays;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;

public class BeaconCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "loginloot";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/loginloot [open|settings|cancel]";
    }

    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("beaconreward");
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0 || (args.length == 1 && "open".equalsIgnoreCase(args[0]))) {
            BeaconRewardsMod.rewardFlow.openPicker();
            return;
        }
        if (args.length != 1) {
            throw new WrongUsageException(getCommandUsage(sender));
        }
        if ("settings".equalsIgnoreCase(args[0])) {
            BeaconRewardsMod.config.openGui();
        } else if ("cancel".equalsIgnoreCase(args[0])) {
            BeaconRewardsMod.rewardFlow.cancelOffer();
        } else {
            throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }
}
