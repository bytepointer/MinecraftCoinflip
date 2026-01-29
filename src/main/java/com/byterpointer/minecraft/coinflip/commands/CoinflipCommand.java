package com.byterpointer.minecraft.coinflip.commands;

import com.byterpointer.minecraft.coinflip.structures.CacheData;
import com.byterpointer.minecraft.coinflip.utils.CacheManager;
//import com.byterpointer.minecraft.coinflip.utils.Verify;
import com.byterpointer.minecraft.coinflip.utils.DataMethods;
import com.byterpointer.minecraft.coinflip.utils.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.UUID;

import net.milkbowl.vault.economy.Economy;

public class CoinflipCommand implements CommandExecutor {

    DataMethods dataMethods = new DataMethods();
    EconomyManager economyManager = new EconomyManager();
    CacheManager cacheManager = new CacheManager();

    private static Economy econ;

    Economy economy = economyManager.getEconomy();

    public boolean onCommand(CommandSender sender, Command cmd, String name, String[] args) {

       // Player player = (Player) sender;

        String coinflipType = args.length >= 1 ? args[0] : "nothing";

        switch(coinflipType) {

            case "accept":

                Player authorPlayer = (Player) sender;

                UUID coinflipUUID = cacheManager.getUser(authorPlayer.getUniqueId());

                if(coinflipUUID == null) {
                    sender.sendMessage("Aposta expirada ou não recebida!");
                    return true;
                }

                CacheData coinflipData = cacheManager.getCoinflip(coinflipUUID);

                if(coinflipData == null) {
                    sender.sendMessage("Aposta expirada ou não recebida!");
                    return true;
                }

                double betAmount = coinflipData.amount;
                UUID[] participants = coinflipData.users;

                //pelo fato de ser debug e so ter eu kkkkkkkkkkk o autor e´t ipo literal eu entao
                // UUID userUUID = participants[0];

                UUID userUUID = Arrays.stream(participants).filter(value -> !value.equals(authorPlayer.getUniqueId())).findFirst().orElse(null);

                Player userPlayer = Bukkit.getPlayer(userUUID);

                if(userPlayer == null) {
                    authorPlayer.sendMessage("O player saiu do servidor.");
                    return true;
                }

                if(economy.getBalance(authorPlayer.getName()) < betAmount) {
                    authorPlayer.sendMessage("Você não tem dinheiro o suficiente para realizar a aposta.");
                    return true;
                }

                if(economy.getBalance(userPlayer.getName()) < betAmount) {
                    authorPlayer.sendMessage("O usuário não tem dinheiro o suficiente para realizar a aposta.");
                    return true;
                }

                int winnerIndex = (int)(Math.random() * 2);
                int loserIndex = 1-winnerIndex;

                String coinSide = winnerIndex == 0 ? "Coroa" : "Cara";

                UUID winnerUUID = participants[winnerIndex];
                UUID loserUUID = participants[loserIndex];

                Player winnerPlayer = Bukkit.getPlayer(winnerUUID);
                Player loserPlayer = Bukkit.getPlayer(loserUUID);

                String winnerName = winnerPlayer.getName();
                String loserName = loserPlayer.getName();

                //cache removing
                cacheManager.removeCoinflip(coinflipUUID);
                cacheManager.removeUser(participants[0]);
                cacheManager.removeUser(participants[1]);

                economy.depositPlayer(winnerPlayer, betAmount);
                economy.withdrawPlayer(loserPlayer, betAmount);

                //messages
                String winnerMessage = "Você venceu a aposta e ganhou " + betAmount + " Reais financiados por " + loserName;
                String loserMessage = "Você infelizmente perdeu a aposta";

                String userMessage = coinSide == "Cara" ? winnerMessage : loserMessage;
                String authorMessage = coinSide == "Coroa" ?  winnerMessage : loserMessage;

                String coinSideMessage = "A moeda deu " + coinSide + "\n";

                userPlayer.sendMessage(coinSideMessage + userMessage);
                authorPlayer.sendMessage(coinSideMessage + authorMessage);

                return true;

            case "bet":
                if (args.length < 2) {
                    sender.sendMessage("Digite o nome do usuário que você deseja realizar a aposta.");
                    return true;
                }

                if (args.length < 3 || dataMethods.isNaN(args[2])) {
                    sender.sendMessage("Você não deu uma quantidade de dinheiro válida!");
                    return true;
                }

                String authorName = sender.getName();
                String targetName = args[1];

                Player author = (Player) sender;
                Player target = Bukkit.getPlayer(targetName);

                double amount = Integer.parseInt(args[2]);

                if(amount < 1) {
                    sender.sendMessage("Você não pode apostar menos de 1");
                    return true;
                }

                if (target == null) {
                    sender.sendMessage("O usuário não existe ou está offline!");
                    return true;
                }

                if (economy.getBalance(authorName) < amount) {
                    sender.sendMessage("Você não possui dinheiro o suficiente para concluir a aposta!");
                    return true;
                }

                if (economy.getBalance(targetName) < amount) {
                    sender.sendMessage("O usuário não possui dinheiro o suficiente para realizar a aposta!!");
                    return true;
                }


                //UUIDS
                UUID uid = author.getUniqueId();
                UUID tid = target.getUniqueId();
                UUID cid = UUID.randomUUID();

                //CACHE STRUCTURE
                CacheData CacheStructure = new CacheData();
                CacheStructure.users[0] = author.getUniqueId();
                CacheStructure.users[1] = target.getUniqueId();
                CacheStructure.amount = amount;

                cacheManager.setCoinflip(cid, CacheStructure);

                cacheManager.setUser(tid, cid);

                sender.sendMessage("Solicitação de aposta enviada! \nA solicitação de aposta expirará em 1 minuto.");
                target.sendMessage("Uma aposta foi recebida, use /coinflip accept para aceitar. \nA solicitação de aposta expirará em 1 minuto.");
                return true;

            default:
                sender.sendMessage("Digite /coinflip bet <user> para apostar com usuário ou /coinflip accept para aceitar uma solicitação de coinflip.");
                return true;
        }
    }
}
