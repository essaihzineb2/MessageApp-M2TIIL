package main.java.com.ubo.tp.message.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

// ✅ IMPORTS POUR LA PERSISTANCE
import java.io.*;
import java.util.Properties;

import main.java.com.ubo.tp.message.core.database.EntityManager;
import main.java.com.ubo.tp.message.core.database.IDatabase;
import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.core.directory.IWatchableDirectory;
import main.java.com.ubo.tp.message.core.directory.WatchableDirectory;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.IMessageRecipient;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

public class DataManager {

	protected final IDatabase mDatabase;
	protected final EntityManager mEntityManager;
	protected IWatchableDirectory mWatchableDirectory;

	// Stockage des dernières dates de lecture
	private Map<String, Map<String, Long>> lastReadTimestamps = new HashMap<>();
	
	// ✅ NOUVEAU : Chemin du fichier de persistance
	private String timestampsFilePath;

	public DataManager(IDatabase database, EntityManager entityManager) {
		mDatabase = database;
		mEntityManager = entityManager;
	}

	public void addObserver(IDatabaseObserver observer) {
		this.mDatabase.addObserver(observer);
	}

	protected void removeObserver(IDatabaseObserver observer) {
		this.mDatabase.removeObserver(observer);
	}

	public Set<User> getUsers() {
		return this.mDatabase.getUsers();
	}

	public Set<Message> getMessages() {
		return this.mDatabase.getMessages();
	}

	public Set<Channel> getChannels() {
		return this.mDatabase.getChannels();
	}

	public void sendMessage(Message message) {
		this.mEntityManager.writeMessageFile(message);
	}

	public void sendUser(User user) {
		this.mEntityManager.writeUserFile(user);
	}

	public void sendChannel(Channel channel) {
		this.mEntityManager.writeChannelFile(channel);
	}

	public Set<Message> getMessagesFrom(User user) {
		Set<Message> userMessages = new HashSet<>();
		for (Message message : this.getMessages()) {
			if (message.getSender().equals(user)) {
				userMessages.add(message);
			}
		}
		return userMessages;
	}

	public Set<Message> getMessagesFrom(User sender, IMessageRecipient recipient) {
		Set<Message> userMessages = new HashSet<>();
		for (Message message : this.getMessagesFrom(sender)) {
			if (message.getRecipient().equals(recipient.getUuid())) {
				userMessages.add(message);
			}
		}
		return userMessages;
	}

	public Set<Message> getMessagesTo(User user) {
		Set<Message> userMessages = new HashSet<>();
		for (Message message : this.getMessages()) {
			if (message.getSender().equals(user)) {
				userMessages.add(message);
			}
		}
		return userMessages;
	}

	public void setExchangeDirectory(String directoryPath) {
		mEntityManager.setExchangeDirectory(directoryPath);

		mWatchableDirectory = new WatchableDirectory(directoryPath);
		mWatchableDirectory.initWatching();
		mWatchableDirectory.addObserver(mEntityManager);
		
		// ✅ NOUVEAU : Initialiser le fichier de timestamps
		this.timestampsFilePath = directoryPath + File.separator + "read_timestamps.properties";
		loadTimestamps();
	}
	
	public boolean deleteChannel(Channel channel) {
	    boolean fileDeleted = this.mEntityManager.deleteChannelFile(channel);
	    boolean removed = this.mDatabase.getChannels().remove(channel);
	    
	    System.out.println("✓ Canal supprimé : " + channel.getName());
	    return fileDeleted && removed;
	}

	public boolean isDirectMessage(Channel channel) {
	    return channel.isPrivate() && channel.getUsers().size() == 2;
	}

	public Channel findDirectMessage(User user1, User user2) {
	    for (Channel channel : this.getChannels()) {
	        if (channel.isPrivate() && channel.getUsers().size() == 2) {
	            List<User> members = channel.getUsers();
	            if ((members.contains(user1) && members.contains(user2))) {
	                return channel;
	            }
	        }
	    }
	    return null;
	}

	public Channel createDirectMessage(User creator, User otherUser) {
	    String channelName = "@" + otherUser.getUserTag();
	    List<User> members = new ArrayList<>();
	    members.add(creator);
	    members.add(otherUser);
	    Channel dmChannel = new Channel(creator, channelName, members);
	    this.sendChannel(dmChannel);
	    System.out.println("✓ Message privé créé entre " + creator.getName() + " et " + otherUser.getName());
	    return dmChannel;
	}

	public Channel openDirectMessage(User currentUser, User targetUser) {
	    if (currentUser.equals(targetUser)) {
	        System.err.println("⚠ Impossible de créer un DM avec soi-même");
	        return null;
	    }
	    Channel existingDM = findDirectMessage(currentUser, targetUser);
	    if (existingDM != null) {
	        System.out.println("✓ DM existant trouvé avec " + targetUser.getName());
	        return existingDM;
	    }
	    return createDirectMessage(currentUser, targetUser);
	}

	public boolean isMemberOf(User user, Channel channel) {
	    if (channel.isPublic()) {
	        return true;
	    }
	    List<User> members = channel.getUsers();
	    return members.contains(user);
	}

	public Set<Channel> getAccessibleChannels(User user) {
	    Set<Channel> accessibleChannels = new HashSet<>();
	    for (Channel channel : this.getChannels()) {
	        if (isMemberOf(user, channel)) {
	            accessibleChannels.add(channel);
	        }
	    }
	    return accessibleChannels;
	}

	public boolean canSendMessage(User user, Channel channel) {
	    return isMemberOf(user, channel);
	}

	public boolean addUserToChannel(Channel channel, User user) {
	    if (channel.isPublic()) {
	        System.err.println("✗ Impossible d'ajouter un membre à un canal public");
	        return false;
	    }
	    List<User> members = new ArrayList<>(channel.getUsers());
	    if (members.contains(user)) {
	        System.err.println("✗ L'utilisateur est déjà membre du canal");
	        return false;
	    }
	    members.add(user);
	    Channel updatedChannel = new Channel(
	        channel.getUuid(),
	        channel.getCreator(),
	        channel.getName(),
	        members
	    );
	    this.deleteChannel(channel);
	    this.sendChannel(updatedChannel);
	    System.out.println("✓ Utilisateur ajouté au canal : " + user.getName() + " → " + channel.getName());
	    return true;
	}

	public boolean removeUserFromChannel(Channel channel, User user) {
	    if (channel.isPublic()) {
	        System.err.println("✗ Impossible de retirer un membre d'un canal public");
	        return false;
	    }
	    if (user.equals(channel.getCreator())) {
	        System.err.println("✗ Le créateur ne peut pas être retiré");
	        return false;
	    }
	    List<User> members = new ArrayList<>(channel.getUsers());
	    if (!members.contains(user)) {
	        System.err.println("✗ L'utilisateur n'est pas membre du canal");
	        return false;
	    }
	    if (members.size() <= 2) {
	        System.err.println("✗ Un canal privé doit avoir au moins 2 membres");
	        return false;
	    }
	    members.remove(user);
	    Channel updatedChannel = new Channel(
	        channel.getUuid(),
	        channel.getCreator(),
	        channel.getName(),
	        members
	    );
	    this.deleteChannel(channel);
	    this.sendChannel(updatedChannel);
	    System.out.println("✓ Utilisateur retiré du canal : " + user.getName() + " ← " + channel.getName());
	    return true;
	}

	public boolean leaveChannel(Channel channel, User user) {
	    if (channel.isPublic()) {
	        System.err.println("✗ Impossible de quitter un canal public");
	        return false;
	    }
	    if (user.equals(channel.getCreator())) {
	        System.err.println("✗ Le créateur ne peut pas quitter le canal (utilisez Supprimer)");
	        return false;
	    }
	    return removeUserFromChannel(channel, user);
	}

	// ========== MÉTHODES MESSAGES NON LUS AVEC PERSISTANCE ==========

	/**
	 * ✅ Marque tous les messages d'un canal comme lus (AVEC SAUVEGARDE)
	 */
	public void markChannelAsRead(Channel channel, User user) {
	    String userUuid = user.getUuid().toString();
	    String channelUuid = channel.getUuid().toString();
	    
	    if (!lastReadTimestamps.containsKey(userUuid)) {
	        lastReadTimestamps.put(userUuid, new HashMap<>());
	    }
	    
	    lastReadTimestamps.get(userUuid).put(channelUuid, System.currentTimeMillis());
	    
	    // ✅ SAUVEGARDER IMMÉDIATEMENT
	    saveTimestamps();
	    
	    System.out.println("✓ Canal marqué comme lu : " + channel.getName() + " par " + user.getName());
	}

	public long getLastReadTimestamp(Channel channel, User user) {
	    String userUuid = user.getUuid().toString();
	    String channelUuid = channel.getUuid().toString();
	    
	    if (!lastReadTimestamps.containsKey(userUuid)) {
	        return 0;
	    }
	    return lastReadTimestamps.get(userUuid).getOrDefault(channelUuid, 0L);
	}

	public int getUnreadMessageCount(Channel channel, User user) {
	    if (user == null || channel == null) {
	        return 0;
	    }
	    long lastRead = getLastReadTimestamp(channel, user);
	    int unreadCount = 0;
	    for (Message message : this.getMessages()) {
	        if (message.getRecipient().equals(channel.getUuid())) {
	            if (message.getEmissionDate() > lastRead) {
	                if (!message.getSender().equals(user)) {
	                    unreadCount++;
	                }
	            }
	        }
	    }
	    return unreadCount;
	}

	public boolean hasUnreadMessages(Channel channel, User user) {
	    return getUnreadMessageCount(channel, user) > 0;
	}

	public int getTotalUnreadCount(User user) {
	    if (user == null) {
	        return 0;
	    }
	    int total = 0;
	    for (Channel channel : getAccessibleChannels(user)) {
	        total += getUnreadMessageCount(channel, user);
	    }
	    return total;
	}

	public boolean isMentioned(Message message, User user) {
	    if (user == null || message == null) {
	        return false;
	    }
	    String text = message.getText().toLowerCase();
	    String userTag = "@" + user.getUserTag().toLowerCase();
	    return text.contains(userTag);
	}

	public int getUnreadMentionsCount(User user) {
	    if (user == null) {
	        return 0;
	    }
	    int mentionsCount = 0;
	    for (Channel channel : getAccessibleChannels(user)) {
	        long lastRead = getLastReadTimestamp(channel, user);
	        for (Message message : this.getMessages()) {
	            if (message.getRecipient().equals(channel.getUuid())) {
	                if (message.getEmissionDate() > lastRead) {
	                    if (!message.getSender().equals(user)) {
	                        if (isMentioned(message, user)) {
	                            mentionsCount++;
	                        }
	                    }
	                }
	            }
	        }
	    }
	    return mentionsCount;
	}

	public List<Channel> getChannelsWithUnreadMessages(User user) {
	    List<Channel> channelsWithUnread = new ArrayList<>();
	    if (user == null) {
	        return channelsWithUnread;
	    }
	    for (Channel channel : getAccessibleChannels(user)) {
	        if (hasUnreadMessages(channel, user)) {
	            channelsWithUnread.add(channel);
	        }
	    }
	    return channelsWithUnread;
	}
	
	// ========== PERSISTANCE DES TIMESTAMPS ==========
	
	/**
	 * ✅ Charge les timestamps depuis le fichier
	 */
	private void loadTimestamps() {
	    File timestampsFile = new File(timestampsFilePath);
	    
	    if (!timestampsFile.exists()) {
	        System.out.println("Aucun fichier de timestamps trouvé (normal au premier lancement)");
	        return;
	    }
	    
	    try (FileInputStream fis = new FileInputStream(timestampsFile)) {
	        Properties props = new Properties();
	        props.load(fis);
	        
	        for (String key : props.stringPropertyNames()) {
	            String[] parts = key.split("\\.");
	            if (parts.length == 2) {
	                String userUuid = parts[0];
	                String channelUuid = parts[1];
	                long timestamp = Long.parseLong(props.getProperty(key));
	                
	                if (!lastReadTimestamps.containsKey(userUuid)) {
	                    lastReadTimestamps.put(userUuid, new HashMap<>());
	                }
	                lastReadTimestamps.get(userUuid).put(channelUuid, timestamp);
	            }
	        }
	        
	        System.out.println("✓ Timestamps chargés : " + props.size() + " entrées");
	        
	    } catch (IOException e) {
	        System.err.println("✗ Erreur chargement timestamps : " + e.getMessage());
	    }
	}
	
	/**
	 * ✅ Sauvegarde les timestamps dans le fichier
	 */
	private void saveTimestamps() {
	    Properties props = new Properties();
	    
	    for (Map.Entry<String, Map<String, Long>> userEntry : lastReadTimestamps.entrySet()) {
	        String userUuid = userEntry.getKey();
	        for (Map.Entry<String, Long> channelEntry : userEntry.getValue().entrySet()) {
	            String channelUuid = channelEntry.getKey();
	            long timestamp = channelEntry.getValue();
	            String key = userUuid + "." + channelUuid;
	            props.setProperty(key, String.valueOf(timestamp));
	        }
	    }
	    
	    try (FileOutputStream fos = new FileOutputStream(timestampsFilePath)) {
	        props.store(fos, "Read timestamps - Last updated: " + new java.util.Date());
	        System.out.println("✓ Timestamps sauvegardés (" + props.size() + " entrées)");
	    } catch (IOException e) {
	        System.err.println("✗ Erreur sauvegarde timestamps : " + e.getMessage());
	    }
	}
	public boolean updateUserName(User user, String newName) {
	    if (user == null || newName == null || newName.trim().isEmpty()) {
	        return false;
	    }
	    
	    System.out.println(">>> Modification du nom de " + user.getName() + " → " + newName);
	    
	    try {
	        // Créer un nouveau User avec le même UUID mais le nouveau nom
	        User updatedUser = new User(
	            user.getUuid(),
	            user.getUserTag(),
	            user.getUserPassword(),
	            newName.trim()
	        );
	        
	        // ✅ CORRIGÉ : Accès via mDatabase
	        Set<User> users = mDatabase.getUsers();
	        boolean found = false;
	        
	        // Vérifier que l'utilisateur existe
	        for (User u : users) {
	            if (u.getUuid().equals(user.getUuid())) {
	                found = true;
	                break;
	            }
	        }
	        
	        if (!found) {
	            System.err.println("✗ Utilisateur introuvable dans la base");
	            return false;
	        }
	        
	        // Écrire le fichier utilisateur (écrase l'ancien automatiquement)
	        mEntityManager.writeUserFile(updatedUser);
	        
	        System.out.println("✓ Nom modifié avec succès : " + newName);
	        return true;
	        
	    } catch (Exception e) {
	        System.err.println("✗ Erreur lors de la modification du nom : " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}

	/**
	 * ✅ CORRIGÉ : Supprimer un message (MSG-006)
	 */
	public boolean deleteMessage(Message message) {
	    if (message == null) {
	        return false;
	    }
	    
	    System.out.println(">>> Suppression du message : " + message.getText());
	    
	    try {
	        // ✅ CORRIGÉ : Accès via mDatabase
	        Set<Message> messages = mDatabase.getMessages();
	        boolean found = messages.contains(message);
	        
	        if (!found) {
	            System.err.println("✗ Message introuvable dans la base");
	            return false;
	        }
	        
	        // Supprimer le fichier
	        mEntityManager.deleteMessageFile(message.getUuid());
	        
	        System.out.println("✓ Message supprimé avec succès");
	        return true;
	        
	    } catch (Exception e) {
	        System.err.println("✗ Erreur lors de la suppression du message : " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}

	/**
	 * ✅ CORRIGÉ : Supprimer le compte d'un utilisateur (USR-010)
	 */
	public boolean deleteUserAccount(User user) {
	    if (user == null) {
	        return false;
	    }
	    
	    System.out.println(">>> Suppression du compte : " + user.getName());
	    
	    try {
	        // ✅ CORRIGÉ : Accès via mDatabase
	        Set<Message> messages = mDatabase.getMessages();
	        Set<Channel> channels = mDatabase.getChannels();
	        Set<User> users = mDatabase.getUsers();
	        
	        // 1. Supprimer tous les messages de cet utilisateur
	        List<Message> messagesToDelete = new ArrayList<Message>();
	        for (Message message : messages) {
	            if (message.getSender().equals(user)) {
	                messagesToDelete.add(message);
	            }
	        }
	        
	        for (Message message : messagesToDelete) {
	            deleteMessage(message);
	        }
	        
	        System.out.println("✓ " + messagesToDelete.size() + " messages supprimés");
	        
	        // 2. Retirer l'utilisateur de tous les canaux
	        List<Channel> channelsToUpdate = new ArrayList<Channel>();
	        for (Channel channel : channels) {
	            if (channel.getUsers().contains(user)) {
	                channelsToUpdate.add(channel);
	            }
	        }
	        
	        for (Channel channel : channelsToUpdate) {
	            removeUserFromChannel(channel, user);
	        }
	        
	        System.out.println("✓ Retiré de " + channelsToUpdate.size() + " canaux");
	        
	        // 3. Supprimer les canaux créés par cet utilisateur (si vides)
	        List<Channel> channelsToDelete = new ArrayList<Channel>();
	        for (Channel channel : channels) {
	            if (channel.getCreator().equals(user) && channel.getUsers().isEmpty()) {
	                channelsToDelete.add(channel);
	            }
	        }
	        
	        for (Channel channel : channelsToDelete) {
	            deleteChannel(channel);
	        }
	        
	        System.out.println("✓ " + channelsToDelete.size() + " canaux supprimés");
	        
	        // 4. Vérifier que l'utilisateur existe
	        if (!users.contains(user)) {
	            System.err.println("✗ Utilisateur introuvable dans la base");
	            return false;
	        }
	        
	        // 5. Supprimer le fichier utilisateur
	        mEntityManager.deleteUserFile(user.getUuid());
	        
	        System.out.println("✓ Compte supprimé avec succès");
	        return true;
	        
	    } catch (Exception e) {
	        System.err.println("✗ Erreur lors de la suppression du compte : " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }
	}
}