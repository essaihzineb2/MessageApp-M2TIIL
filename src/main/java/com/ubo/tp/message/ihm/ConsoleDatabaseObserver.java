package main.java.com.ubo.tp.message.ihm;

import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Observateur simple de la base de données qui affiche tous les événements
 * dans la console.
 * 
 * Cette classe implémente IDatabaseObserver et affiche chaque changement
 * de la base de données pour permettre de comprendre le fonctionnement
 * de l'application.
 * 
 * @author Zineb
 */
public class ConsoleDatabaseObserver implements IDatabaseObserver {

	// ==================== MESSAGES ====================
	
	@Override
	public void notifyMessageAdded(Message addedMessage) {
		System.out.println("[DB EVENT] MESSAGE AJOUTÉ");
		System.out.println("Contenu   : " + addedMessage.getText());
		System.out.println("Auteur    : " + addedMessage.getSender().getName());
		System.out.println("UUID      : " + addedMessage.getUuid());
		System.out.println();
	}

	@Override
	public void notifyMessageDeleted(Message deletedMessage) {
		System.out.println("[DB EVENT] MESSAGE SUPPRIMÉ");
		System.out.println("Contenu   : " + deletedMessage.getText());
		System.out.println("UUID      : " + deletedMessage.getUuid());
		System.out.println();
	}

	@Override
	public void notifyMessageModified(Message modifiedMessage) {
		System.out.println("[DB EVENT] MESSAGE MODIFIÉ");
		System.out.println("Nouveau contenu : " + modifiedMessage.getText());
		System.out.println("UUID            : " + modifiedMessage.getUuid());
		System.out.println();
	}

	// ==================== UTILISATEURS ====================
	
	@Override
	public void notifyUserAdded(User addedUser) {
		System.out.println("[DB EVENT] UTILISATEUR AJOUTÉ");
		System.out.println("Login     : " + addedUser.getName());
		System.out.println("UUID      : " + addedUser.getUuid());
		System.out.println();
	}

	@Override
	public void notifyUserDeleted(User deletedUser) {
		System.out.println("[DB EVENT] UTILISATEUR SUPPRIMÉ");
		System.out.println("Login     : " + deletedUser.getName());
		System.out.println("UUID      : " + deletedUser.getUuid());
		System.out.println();
	}

	@Override
	public void notifyUserModified(User modifiedUser) {
		System.out.println("[DB EVENT] UTILISATEUR MODIFIÉ");
		System.out.println("Login     : " + modifiedUser.getName());
		System.out.println("UUID      : " + modifiedUser.getUuid());
		System.out.println();
	}

	// ==================== CANAUX ====================
	
	@Override
	public void notifyChannelAdded(Channel addedChannel) {
		System.out.println("[DB EVENT] CANAL AJOUTÉ");
		System.out.println("Nom       : " + addedChannel.getName());
		System.out.println("UUID      : " + addedChannel.getUuid());
		System.out.println();
	}
	
	@Override
	public void notifyChannelDeleted(Channel deletedChannel) {
		System.out.println("[DB EVENT] CANAL SUPPRIMÉ");
		System.out.println("Nom       : " + deletedChannel.getName());
		System.out.println("UUID      : " + deletedChannel.getUuid());
		System.out.println();
	}

	@Override
	public void notifyChannelModified(Channel modifiedChannel) {
		System.out.println("[DB EVENT] CANAL MODIFIÉ");
		System.out.println("Nom       : " + modifiedChannel.getName());
		System.out.println("UUID      : " + modifiedChannel.getUuid());
		System.out.println();
	}
}