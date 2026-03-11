package main.java.com.ubo.tp.message.ihm;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.User;
import main.java.com.ubo.tp.message.ihm.components.*;

/**
 * Vue principale de l'application MessageApp.
 * VERSION COMPLÈTE avec déconnexion, profil, suppression compte
 * 
 * @author S.Lucas
 * @author Zineb (Séances 1, 2, 3, 4)
 */
public class MessageAppMainView extends JFrame {
    
    private DataManager mDataManager;
    private Session mSession;
    
    // Composants de l'interface
    private ChannelListPanel channelListPanel;
    private MessageListPanel messageListPanel;
    private MessageInputPanel messageInputPanel;
    private UserListPanel userListPanel;
    
    // ✅ NOUVEAU : Interface de callback pour la déconnexion (USR-005)
    public interface DisconnectListener {
        void onDisconnect();
    }
    
    private DisconnectListener disconnectListener;
    
    /**
     * Constructeur
     */
    public MessageAppMainView(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        
        // Configuration de base de la fenêtre
        this.setTitle("MessageApp - IHM M2-TIIL");
        this.setSize(1200, 700);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        
        // Ajouter le logo de l'application
        this.setIconImage(loadIcon("/main/resources/images/logo_20.png").getImage());
        
        // Créer l'interface principale
        this.createMainInterface();
        
        // NOTE : Le menu bar sera créé après le login via updateTitle()
    }
    
    /**
     * Charge une icône depuis les ressources
     */
    private ImageIcon loadIcon(String path) {
        try {
            java.net.URL imageURL = getClass().getResource(path);
            if (imageURL != null) {
                return new ImageIcon(imageURL);
            } else {
                System.err.println("Impossible de charger l'icône : " + path);
                return new ImageIcon();
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de l'icône : " + path);
            e.printStackTrace();
            return new ImageIcon();
        }
    }
    
    /**
     * ✅ NOUVEAU : Crée la barre de menu complète (USR-005, USR-009, USR-010)
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // ========== MENU FICHIER ==========
        JMenu fileMenu = new JMenu("Fichier");
        
        // ✅ Option Déconnexion (USR-005)
        JMenuItem logoutItem = new JMenuItem("Déconnexion");
        logoutItem.setAccelerator(KeyStroke.getKeyStroke("ctrl Q"));
        logoutItem.addActionListener(e -> handleDisconnect());
        
        // Option Quitter
        ImageIcon exitIcon = loadIcon("/main/resources/images/exitIcon_20.png");
        JMenuItem quitItem = new JMenuItem("Quitter", exitIcon);
        quitItem.setAccelerator(KeyStroke.getKeyStroke("alt F4"));
        quitItem.addActionListener(e -> {
            System.out.println("Fermeture de l'application...");
            System.exit(0);
        });
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(quitItem);
        
        // ========== MENU COMPTE ==========
        JMenu accountMenu = new JMenu("Compte");
        
        // ✅ Option Modifier le profil (USR-009)
        JMenuItem editProfileItem = new JMenuItem("Modifier mon profil...");
        editProfileItem.addActionListener(e -> handleEditProfile());
        
        // ✅ Option Supprimer le compte (USR-010)
        JMenuItem deleteAccountItem = new JMenuItem("Supprimer mon compte...");
        deleteAccountItem.addActionListener(e -> handleDeleteAccount());
        
        accountMenu.add(editProfileItem);
        accountMenu.addSeparator();
        accountMenu.add(deleteAccountItem);
        
        // ========== MENU ? ==========
        JMenu helpMenu = new JMenu("?");
        ImageIcon aboutIcon = loadIcon("/main/resources/images/editIcon_20.png");
        JMenuItem aboutItem = new JMenuItem("À propos", aboutIcon);
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        // ========== ASSEMBLAGE ==========
        menuBar.add(fileMenu);
        menuBar.add(accountMenu);
        menuBar.add(helpMenu);
        
        // Afficher utilisateur connecté à droite
        JLabel userLabel = new JLabel("Connecté : " + mSession.getConnectedUser().getName() + 
                                      " (@" + mSession.getConnectedUser().getUserTag() + ")  ");
        userLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        menuBar.add(Box.createHorizontalGlue());
        menuBar.add(userLabel);
        
        this.setJMenuBar(menuBar);
    }
    
    /**
     * ✅ NOUVEAU : Gérer la déconnexion (USR-005)
     */
    private void handleDisconnect() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment vous déconnecter ?",
            "Déconnexion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            System.out.println("✓ Déconnexion de " + mSession.getConnectedUser().getName());
            
            // Fermer la fenêtre
            this.dispose();
            
            // Notifier le contrôleur
            if (disconnectListener != null) {
                disconnectListener.onDisconnect();
            }
        }
    }
    
    /**
     * ✅ NOUVEAU : Modifier le profil (USR-009)
     */
    private void handleEditProfile() {
        EditProfileDialog dialog = new EditProfileDialog(
            this, 
            mDataManager, 
            mSession
        );
        dialog.setVisible(true);
        
        if (dialog.wasModified()) {
            // Rafraîchir l'affichage
            refreshAfterLogin();
            
            // Mettre à jour le menu avec le nouveau nom
            createMenuBar();
            updateTitle();
        }
    }
    
    /**
     * ✅ NOUVEAU : Supprimer le compte (USR-010)
     */
    private void handleDeleteAccount() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "⚠️ ATTENTION ⚠️\n\n" +
            "Cette action est IRRÉVERSIBLE !\n" +
            "Votre compte et tous vos messages seront définitivement supprimés.\n\n" +
            "Voulez-vous vraiment supprimer votre compte ?",
            "Supprimer le compte",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Double confirmation
            String input = JOptionPane.showInputDialog(
                this,
                "Pour confirmer, tapez votre nom d'utilisateur :\n" + 
                mSession.getConnectedUser().getName(),
                "Confirmation de suppression",
                JOptionPane.WARNING_MESSAGE
            );
            
            if (input != null && input.equals(mSession.getConnectedUser().getName())) {
                boolean success = mDataManager.deleteUserAccount(mSession.getConnectedUser());
                
                if (success) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Votre compte a été supprimé.",
                        "Compte supprimé",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                    
                    this.dispose();
                    
                    if (disconnectListener != null) {
                        disconnectListener.onDisconnect();
                    }
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Impossible de supprimer le compte.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }
    }
    
    /**
     * Affiche la boîte de dialogue "À propos"
     */
    private void showAboutDialog() {
        ImageIcon logoUBO = loadIcon("/main/resources/images/logo_50.png");
        String message = "MessageApp - IHM M2-TIIL\n" +
                        "Université de Bretagne Occidentale\n" +
                        "Département Informatique\n\n" +
                        "Étudiante : Zineb\n" +
                        "Année : 2025-2026";
        
        JOptionPane.showMessageDialog(
            this,
            message,
            "À propos",
            JOptionPane.INFORMATION_MESSAGE,
            logoUBO
        );
    }
    
    /**
     * Crée l'interface principale avec les 3 panels
     */
    private void createMainInterface() {
        // Layout principal
        this.setLayout(new BorderLayout());
        
        // ========== PANEL GAUCHE : CANAUX ==========
        channelListPanel = new ChannelListPanel(mDataManager, mSession);
        
        // ========== PANEL CENTRE : MESSAGES ==========
        JPanel centerPanel = new JPanel(new BorderLayout());
        
        // Liste des messages
        messageListPanel = new MessageListPanel(mDataManager, mSession);
        
        // Zone de saisie
        messageInputPanel = new MessageInputPanel(mDataManager, mSession);
        
        centerPanel.add(messageListPanel, BorderLayout.CENTER);
        centerPanel.add(messageInputPanel, BorderLayout.SOUTH);
        
        // ========== PANEL DROIT : UTILISATEURS ==========
        userListPanel = new UserListPanel(mDataManager, mSession);
        
        // ========== ASSEMBLAGE ==========
        this.add(channelListPanel, BorderLayout.WEST);
        this.add(centerPanel, BorderLayout.CENTER);
        this.add(userListPanel, BorderLayout.EAST);
        
        // ========== LISTENERS ==========
        setupListeners();
        
        System.out.println("✓ Interface principale créée avec succès");
    }
    
    /**
     * Configure tous les listeners
     */
    private void setupListeners() {
        // Listener canal sélectionné
        channelListPanel.setChannelSelectionListener(new ChannelListPanel.ChannelSelectionListener() {
            public void onChannelSelected(Channel channel) {
                messageListPanel.setChannel(channel);
                messageInputPanel.setCurrentChannel(channel);
                
                // Marquer comme lu
                if (channel != null && mSession.getConnectedUser() != null) {
                    mDataManager.markChannelAsRead(channel, mSession.getConnectedUser());
                    channelListPanel.refresh();
                    System.out.println("✓ Canal marqué comme lu : " + channel.getName());
                }
                
                System.out.println("Canal sélectionné : " + (channel != null ? channel.getName() : "aucun"));
            }
        });
        
        // ✅ NOUVEAU : Listener message envoyé
        messageInputPanel.setMessageSentListener(new MessageInputPanel.MessageSentListener() {
            public void onMessageSent() {
                messageListPanel.refresh();
                channelListPanel.refresh();
            }
        });
        
        // Listener double-clic utilisateur (DM)
        userListPanel.setUserActionListener(new UserListPanel.UserActionListener() {
            public void onOpenDirectMessage(User targetUser) {
                Channel dmChannel = mDataManager.openDirectMessage(
                    mSession.getConnectedUser(), 
                    targetUser
                );
                
                if (dmChannel != null) {
                    channelListPanel.selectChannel(dmChannel);
                    messageListPanel.setChannel(dmChannel);
                    messageInputPanel.setCurrentChannel(dmChannel);
                }
            }
        });
    }
    
    /**
     * ✅ NOUVEAU : Définir le listener de déconnexion
     */
    public void setDisconnectListener(DisconnectListener listener) {
        this.disconnectListener = listener;
    }
    
    /**
     * Met à jour le titre de la fenêtre avec le nom de l'utilisateur connecté
     * ET crée le menu bar maintenant qu'on a un utilisateur connecté
     */
    public void updateTitle() {
        if (mSession.getConnectedUser() != null) {
            String userName = mSession.getConnectedUser().getName();
            this.setTitle("MessageApp - Connecté : " + userName);
            
            // ✅ NOUVEAU : Créer le menu bar maintenant qu'on a un utilisateur
            this.createMenuBar();
        }
    }
    
    /**
     * Rafraîchit après le login
     */
    public void refreshAfterLogin() {
        if (channelListPanel != null) {
            channelListPanel.refresh();
        }
        if (userListPanel != null) {
            userListPanel.refresh();
        }
    }
}