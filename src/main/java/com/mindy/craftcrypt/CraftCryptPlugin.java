package com.mindy.craftcrypt;

import com.mindy.craftcrypt.crypto.CryptoUtils;
import com.mindy.craftcrypt.model.StoredMessage;
import com.mindy.craftcrypt.store.KeyStoreManager;
import com.mindy.craftcrypt.store.MessageStore;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.BaseComponent;

public class CraftCryptPlugin extends JavaPlugin {

    private KeyStoreManager keyStoreManager;
    private MessageStore messageStore;

    @Override
    public void onEnable() {
        Path dataFolder = getDataFolder().toPath();
        this.keyStoreManager = new KeyStoreManager(dataFolder);
        this.messageStore = new MessageStore(dataFolder);
        getLogger().info("CraftCrypt enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Player only command.");
            return true;
        }

        try {
            return switch (command.getName().toLowerCase()) {
                case "keygen" -> handleKeygen(player);
                case "pubkey" -> handlePubkey(player);
                case "encmsg" -> handleEncMsg(player, args);
                case "inbox" -> handleInbox(player);
                case "decmsg" -> handleDecMsg(player, args);
                default -> false;
            };
        } catch (Exception e) {
            getLogger().severe("Command error: " + e.getMessage());
            e.printStackTrace();
            player.sendMessage("Something went wrong.");
            return true;
        }
    }

    private boolean handleKeygen(Player player) throws Exception {
        UUID uuid = player.getUniqueId();

        if (keyStoreManager.hasKeyPair(uuid)) {
            player.sendMessage("You already have a keypair.");
            return true;
        }

        KeyPair keyPair = CryptoUtils.generateRSAKeyPair();
        keyStoreManager.saveKeyPair(uuid, keyPair);
        player.sendMessage("Keypair generated.");
        return true;
    }

    private boolean handlePubkey(Player player) throws Exception {
        UUID uuid = player.getUniqueId();

        if (!keyStoreManager.hasKeyPair(uuid)) {
            player.sendMessage("No keypair found. Run /keygen first.");
            return true;
        }

        player.sendMessage("Your public key:");
        player.sendMessage(keyStoreManager.getPublicKeyBase64(uuid));
        return true;
    }

    private boolean handleEncMsg(Player sender, String[] args) throws Exception {
        if (args.length < 2) {
            sender.sendMessage("Usage: /encmsg <player> <message>");
            return true;
        }

        Player recipient = getServer().getPlayerExact(args[0]);
        if (recipient == null) {
            sender.sendMessage("Recipient not online.");
            return true;
        }

        UUID senderId = sender.getUniqueId();
        UUID recipientId = recipient.getUniqueId();

        if (!keyStoreManager.hasKeyPair(senderId)) {
            sender.sendMessage("Run /keygen first.");
            return true;
        }

        if (!keyStoreManager.hasKeyPair(recipientId)) {
            sender.sendMessage("Recipient has no keypair yet.");
            return true;
        }

        String plaintext = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        PublicKey recipientPublicKey = keyStoreManager.loadPublicKey(recipientId);

        StoredMessage message = CryptoUtils.encryptMessage(
                sender.getName(),
                recipient.getName(),
                plaintext,
                recipientPublicKey
        );

        String messageId = messageStore.saveMessage(recipientId, message);

        getLogger().info(String.format(
                "Encrypted message metadata: sender=%s recipient=%s messageId=%s",
                sender.getName(), recipient.getName(), messageId
        ));

        sender.sendMessage("Encrypted message sent. Message ID: " + messageId);
        recipient.sendMessage("You received an encrypted message. Use /inbox");
        return true;
    }

    @SuppressWarnings("deprecation")
    private boolean handleInbox(Player player) {
        List<String> ids = messageStore.listMessageIds(player.getUniqueId());
    
        if (ids.isEmpty()) {
            player.sendMessage("Inbox is empty.");
            return true;
        }
    
        player.sendMessage("Inbox:");
    
        for (String id : ids) {
    
            @SuppressWarnings("deprecation")
            BaseComponent[] message = new ComponentBuilder("[Decrypt Message]")
                    .color(net.md_5.bungee.api.ChatColor.GREEN)
                    .event(new ClickEvent(
                            ClickEvent.Action.RUN_COMMAND,
                            "/decmsg " + id
                    ))
                    .event(new HoverEvent(
                            HoverEvent.Action.SHOW_TEXT,
                            new ComponentBuilder("Click to decrypt message").create()
                    ))
                    .create();
    
            player.spigot().sendMessage(message);
        }
    
        return true;
    }

    private boolean handleDecMsg(Player player, String[] args) throws Exception {
        if (args.length != 1) {
            player.sendMessage("Usage: /decmsg <id>");
            return true;
        }

        UUID playerId = player.getUniqueId();

        if (!keyStoreManager.hasKeyPair(playerId)) {
            player.sendMessage("Run /keygen first.");
            return true;
        }

        StoredMessage message = messageStore.loadMessage(playerId, args[0]);
        if (message == null) {
            player.sendMessage("Message not found.");
            return true;
        }

        String plaintext = CryptoUtils.decryptMessage(
                message,
                keyStoreManager.loadPrivateKey(playerId)
        );

        player.sendMessage("Decrypted message:");
        player.sendMessage(plaintext);
        return true;
    }
}