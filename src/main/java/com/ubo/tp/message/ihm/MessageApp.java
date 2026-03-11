package main.java.com.ubo.tp.message.ihm;

import java.io.File;
import javax.swing.JFileChooser;
import javax.swing.UIManager;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Classe principale de l'application.
 * VERSION COMPLÈTE avec gestion de la déconnexion
 *
 * @author S.Lucas
 * @author Zineb (TP IHM - Séances 1-4)
 */
public class MessageApp {
	/**
	 * Base de données.
	 */
	protected DataManager mDataManager;

	/**
	 * Session de l'application.
	 */
	protected Session mSession;

	/**
	 * Vue principale de l'application.
	 */
	protected MessageAppMainView mMainView;

	/**
	 * Constructeur.
	 */
	public MessageApp(DataManager dataManager) {
		this.mDataManager = dataManager;
		this.mSession = new Session();
	}

	/**
	 * Initialisation de l'application.
	 */
	public void init() {
		// Init du look and feel de l'application
		this.initLookAndFeel();

		// Initialisation de l'observateur de la base de données
		this.initDatabaseObserver();

		// Initialisation de l'IHM
		this.initGui();

		// Initialisation du répertoire d'échange
		this.initDirectory();
		
		this.createTestChannels();  

		// Afficher le login
		this.showLogin();
	}

	/**
	 * Initialisation du look and feel de l'application.
	 */
	protected void initLookAndFeel() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			System.out.println("✓ Look&Feel configuré : " + UIManager.getLookAndFeel().getName());
		} catch (Exception e) {
			System.err.println("✗ Erreur lors de la configuration du Look&Feel");
			e.printStackTrace();
		}
	}

	/**
	 * Initialisation de l'observateur de la base de données.
	 */
	protected void initDatabaseObserver() {
		System.out.println("\n╔═══════════════════════════════════════════════════════════");
		System.out.println("║ Initialisation de l'observateur de base de données");
		System.out.println("╚═══════════════════════════════════════════════════════════");
		
		ConsoleDatabaseObserver observer = new ConsoleDatabaseObserver();
		mDataManager.addObserver(observer);
		
		System.out.println("║ ✓ Observateur enregistré avec succès !");
		System.out.println("║ Tous les événements de la BD seront affichés dans la console.");
		System.out.println("╚═══════════════════════════════════════════════════════════");
		System.out.println();
	}

	/**
	 * Initialisation de l'interface graphique.
	 */
	protected void initGui() {
		System.out.println("Initialisation de l'interface graphique...");
		
		// Créer la vue principale
		this.mMainView = new MessageAppMainView(mDataManager, mSession);
		
		System.out.println("✓ Fenêtre principale créée\n");
	}

	/**
	 * Initialisation du répertoire d'échange.
	 */
	protected void initDirectory() {
		System.out.println("Initialisation du répertoire d'échange...");
		
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Choisir le répertoire d'échange de l'application");
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		chooser.setAcceptAllFileFilterUsed(false);
		chooser.setCurrentDirectory(new File(System.getProperty("user.home")));
		
		int result = chooser.showOpenDialog(mMainView);
		
		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedDirectory = chooser.getSelectedFile();
			
			if (isValidExchangeDirectory(selectedDirectory)) {
				initDirectory(selectedDirectory.getAbsolutePath());
				System.out.println("✓ Répertoire d'échange configuré : " + selectedDirectory.getAbsolutePath());
			} else {
				System.err.println("✗ Répertoire invalide : " + selectedDirectory.getAbsolutePath());
			}
		} else {
			System.out.println("✗ Aucun répertoire sélectionné");
		}
		System.out.println();
	}

	/**
	 * Indique si le fichier donné est valide pour servir de répertoire d'échange
	 */
	protected boolean isValidExchangeDirectory(File directory) {
		return directory != null 
				&& directory.exists() 
				&& directory.isDirectory() 
				&& directory.canRead()
				&& directory.canWrite();
	}

	/**
	 * Initialisation du répertoire d'échange.
	 */
	protected void initDirectory(String directoryPath) {
		mDataManager.setExchangeDirectory(directoryPath);
	}

	/**
	 * Affiche la fenêtre de login et attend la connexion d'un utilisateur.
	 */
	protected void showLogin() {
		System.out.println("╔═══════════════════════════════════════════════════════════");
		System.out.println("║ Affichage de la fenêtre de login");
		System.out.println("╚═══════════════════════════════════════════════════════════");
		System.out.println();
		
		// Créer et afficher le dialog de login
		LoginDialog loginDialog = new LoginDialog(mMainView, mDataManager, mSession);
		loginDialog.setVisible(true); // Bloquant (modale)
		
		// Une fois le dialog fermé, vérifier qu'un utilisateur est connecté
		User connectedUser = loginDialog.getConnectedUser();
		
		if (connectedUser != null) {
			System.out.println("╔═══════════════════════════════════════════════════════════");
			System.out.println("║ Utilisateur connecté avec succès !");
			System.out.println("║ Tag  : " + connectedUser.getUserTag());
			System.out.println("║ Nom  : " + connectedUser.getName());
			System.out.println("║ UUID : " + connectedUser.getUuid());
			System.out.println("╚═══════════════════════════════════════════════════════════");
			System.out.println();
		} else {
			System.err.println("✗ Aucun utilisateur connecté - Fermeture de l'application");
			System.exit(0);
		}
	}

	/**
	 * ✅ MODIFIÉ : Affiche la fenêtre principale avec gestion de la déconnexion
	 */
	public void show() {
		System.out.println("╔═══════════════════════════════════════════════════════════");
		System.out.println("║ Affichage de la fenêtre principale");
		System.out.println("╚═══════════════════════════════════════════════════════════");
		System.out.println();
		
		if (mMainView != null) {
			// ✅ NOUVEAU : Définir le listener de déconnexion
			mMainView.setDisconnectListener(new MessageAppMainView.DisconnectListener() {
				public void onDisconnect() {
					System.out.println("\n╔═══════════════════════════════════════════════════════════");
					System.out.println("║ Déconnexion demandée");
					System.out.println("╚═══════════════════════════════════════════════════════════\n");
					
					// Déconnecter la session
					mSession.disconnect();
					
					// Recréer la vue principale pour le prochain utilisateur
					mMainView = new MessageAppMainView(mDataManager, mSession);
					
					// Réafficher le login
					showLogin();
					
					// Réafficher la fenêtre principale pour le nouvel utilisateur
					show();
				}
			});
			
			mMainView.updateTitle();
			mMainView.refreshAfterLogin();
			mMainView.setVisible(true);
		} else {
			System.err.println("✗ Erreur : la vue principale n'a pas été initialisée !");
		}
	}

	/**
	 * Retourne la session de l'application.
	 */
	public Session getSession() {
		return mSession;
	}
	
	/**
	 * Crée des canaux de test si la base est vide
	 */
	protected void createTestChannels() {
		if (mDataManager.getChannels().isEmpty()) {
			System.out.println("╔═══════════════════════════════════════════════════════════");
			System.out.println("║ Création de canaux de test");
			System.out.println("╚═══════════════════════════════════════════════════════════");
			
			// Récupérer un utilisateur
			User systemUser = null;
			for (User user : mDataManager.getUsers()) {
				systemUser = user;
				break;
			}
			
			if (systemUser != null) {
				// Créer 3 canaux publics
				Channel general = new Channel(systemUser, "General");
				Channel random = new Channel(systemUser, "Random");
				Channel dev = new Channel(systemUser, "Dev");
				
				// Envoyer à la BD
				mDataManager.sendChannel(general);
				mDataManager.sendChannel(random);
				mDataManager.sendChannel(dev);
				
				System.out.println("✓ 3 canaux créés : General, Random, Dev");
			}
		}
	}
}