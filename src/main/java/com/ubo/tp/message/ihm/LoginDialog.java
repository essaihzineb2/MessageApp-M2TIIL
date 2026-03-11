package main.java.com.ubo.tp.message.ihm;

import javax.swing.*;
import java.awt.*;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Fenêtre de dialogue modale pour le login.
 * 
 * Cette fenêtre contient le LoginPanel et se ferme automatiquement
 * quand l'utilisateur se connecte.
 * 
 * @author Zineb
 */
public class LoginDialog extends JDialog {
    
    private LoginPanel loginPanel;
    private User connectedUser = null;
    
    /**
     * Constructeur
     * 
     * @param parent Fenêtre parente
     * @param dataManager Gestionnaire de données
     * @param session Session de l'application
     */
    public LoginDialog(Frame parent, DataManager dataManager, Session session) {
        super(parent, "MessageApp - Connexion", true); // true = modale
        
        // Configuration de la fenêtre
        this.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE); // Empêche la fermeture sans login
        this.setSize(500, 400);
        this.setLocationRelativeTo(parent);
        this.setResizable(false);
        
        // Créer le panel de login
        loginPanel = new LoginPanel(dataManager, session);
        
        // Écouter les événements de connexion
        loginPanel.setLoginListener(user -> {
            connectedUser = user;
            dispose(); // Ferme la fenêtre
        });
        
        // Ajouter le panel à la fenêtre
        this.setLayout(new BorderLayout());
        this.add(loginPanel, BorderLayout.CENTER);
        
        System.out.println("LoginDialog créé et prêt");
    }
    
    /**
     * Retourne l'utilisateur connecté (null si pas encore connecté)
     * 
     * @return L'utilisateur connecté
     */
    public User getConnectedUser() {
        return connectedUser;
    }
}