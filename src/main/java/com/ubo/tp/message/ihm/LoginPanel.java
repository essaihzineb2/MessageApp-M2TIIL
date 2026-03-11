package main.java.com.ubo.tp.message.ihm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Panel de login permettant de créer un compte et de se connecter.
 * 
 * Implémente les spécifications :
 * - SRS-MAP-USR-001 : Créer un compte utilisateur (nom, tag)
 * - SRS-MAP-USR-002 : Tag et nom obligatoires
 * - SRS-MAP-USR-003 : Tag unique
 * - SRS-MAP-USR-004 : Connexion sur un compte existant
 * 
 * @author Zineb
 */
public class LoginPanel extends JPanel {
    
    // ==================== ATTRIBUTS ====================
    
    private DataManager mDataManager;
    private Session mSession;
    
    // Composants pour la création de compte
    private JTextField nameField;
    private JTextField tagField;
    private JButton createButton;
    
    // Composants pour la connexion
    private JComboBox<String> userComboBox;
    private JButton loginButton;
    
    // Listener pour notifier quand un utilisateur se connecte
    private LoginListener mLoginListener;
    
    // ==================== CONSTRUCTEUR ====================
    
    /**
     * Constructeur du panel de login
     * 
     * @param dataManager Gestionnaire de données
     * @param session Session de l'application
     */
    public LoginPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        
        // Configuration du panel principal
        this.setLayout(new GridBagLayout());
        this.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Initialisation
        initComponents();
        layoutComponents();
        setupListeners();
    }
    
    // ==================== INITIALISATION ====================
    
    /**
     * Initialise tous les composants graphiques
     */
    private void initComponents() {
        // Champs pour la création de compte
        nameField = new JTextField(20);
        tagField = new JTextField(20);
        createButton = new JButton("Créer le compte");
        
        // Composants pour la connexion
        userComboBox = new JComboBox<>();
        loginButton = new JButton("Se connecter");
        
        // Remplir la combo box avec les utilisateurs existants
        refreshUserList();
    }
    
    /**
     * Organise les composants avec GridBagLayout
     */
    private void layoutComponents() {
        // ========== SECTION CRÉATION DE COMPTE ==========
        
        // Panel pour la section création
        JPanel createPanel = new JPanel(new GridBagLayout());
        createPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "Créer un compte",
            TitledBorder.LEFT,
            TitledBorder.TOP
        ));
        
        // Label "Nom d'utilisateur :"
        JLabel nameLabel = new JLabel("Nom d'utilisateur :");
        createPanel.add(nameLabel, new GridBagConstraints(
            0, 0,                           // Position (col 0, ligne 0)
            1, 1,                           // Taille (1 cellule)
            0.0, 0.0,                       // Pas de redimensionnement
            GridBagConstraints.WEST,        // Aligné à gauche
            GridBagConstraints.NONE,        // Pas de remplissage
            new Insets(10, 10, 5, 10),      // Marges
            0, 0                            // Padding interne
        ));
        
        // Champ de saisie du nom
        createPanel.add(nameField, new GridBagConstraints(
            1, 0,                           // Position (col 1, ligne 0)
            1, 1,
            1.0, 0.0,                       // weightx=1 : prend l'espace horizontal
            GridBagConstraints.WEST,
            GridBagConstraints.HORIZONTAL,  // Remplit horizontalement
            new Insets(10, 10, 5, 10),
            0, 0
        ));
        
        // Label "Tag (login) :"
        JLabel tagLabel = new JLabel("Tag (login) :");
        createPanel.add(tagLabel, new GridBagConstraints(
            0, 1,                           // Position (col 0, ligne 1)
            1, 1,
            0.0, 0.0,
            GridBagConstraints.WEST,
            GridBagConstraints.NONE,
            new Insets(5, 10, 10, 10),
            0, 0
        ));
        
        // Champ de saisie du tag
        createPanel.add(tagField, new GridBagConstraints(
            1, 1,                           // Position (col 1, ligne 1)
            1, 1,
            1.0, 0.0,
            GridBagConstraints.WEST,
            GridBagConstraints.HORIZONTAL,
            new Insets(5, 10, 10, 10),
            0, 0
        ));
        
        // Bouton "Créer le compte"
        createPanel.add(createButton, new GridBagConstraints(
            0, 2,                           // Position (col 0, ligne 2)
            2, 1,                           // Largeur : 2 colonnes
            0.0, 0.0,
            GridBagConstraints.CENTER,      // Centré
            GridBagConstraints.NONE,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // ========== SECTION CONNEXION ==========
        
        // Panel pour la section connexion
        JPanel loginPanel = new JPanel(new GridBagLayout());
        loginPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "Se connecter",
            TitledBorder.LEFT,
            TitledBorder.TOP
        ));
        
        // Label "Utilisateur :"
        JLabel userLabel = new JLabel("Utilisateur :");
        loginPanel.add(userLabel, new GridBagConstraints(
            0, 0,
            1, 1,
            0.0, 0.0,
            GridBagConstraints.WEST,
            GridBagConstraints.NONE,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // ComboBox des utilisateurs
        loginPanel.add(userComboBox, new GridBagConstraints(
            1, 0,
            1, 1,
            1.0, 0.0,
            GridBagConstraints.WEST,
            GridBagConstraints.HORIZONTAL,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // Bouton "Se connecter"
        loginPanel.add(loginButton, new GridBagConstraints(
            0, 1,
            2, 1,                           // Largeur : 2 colonnes
            0.0, 0.0,
            GridBagConstraints.CENTER,
            GridBagConstraints.NONE,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // ========== AJOUT DES DEUX SECTIONS AU PANEL PRINCIPAL ==========
        
        // Section création de compte (en haut)
        this.add(createPanel, new GridBagConstraints(
            0, 0,
            1, 1,
            1.0, 0.0,
            GridBagConstraints.CENTER,
            GridBagConstraints.HORIZONTAL,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // Section connexion (en bas)
        this.add(loginPanel, new GridBagConstraints(
            0, 1,
            1, 1,
            1.0, 0.0,
            GridBagConstraints.CENTER,
            GridBagConstraints.HORIZONTAL,
            new Insets(10, 10, 10, 10),
            0, 0
        ));
        
        // Panel vide pour pousser le contenu vers le haut
        JPanel spacer = new JPanel();
        this.add(spacer, new GridBagConstraints(
            0, 2,
            1, 1,
            1.0, 1.0,                       // weighty=1 : prend tout l'espace vertical
            GridBagConstraints.CENTER,
            GridBagConstraints.BOTH,
            new Insets(0, 0, 0, 0),
            0, 0
        ));
    }
    
    /**
     * Configure les listeners des boutons
     */
    private void setupListeners() {
        createButton.addActionListener(e -> handleCreateAccount());
        loginButton.addActionListener(e -> handleLogin());
    }
    
    // ==================== GESTION DES ÉVÉNEMENTS ====================
    
    /**
     * Gère la création d'un nouveau compte
     * Implémente SRS-MAP-USR-001, 002, 003
     */
    private void handleCreateAccount() {
        // Récupérer les valeurs saisies
        String name = nameField.getText().trim();
        String tag = tagField.getText().trim();
        
        // SRS-MAP-USR-002 : Validation - nom et tag obligatoires
        if (name.isEmpty() || tag.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Le nom d'utilisateur et le tag sont obligatoires.",
                "Erreur de saisie",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // SRS-MAP-USR-003 : Validation - tag unique
        if (tagExists(tag)) {
            JOptionPane.showMessageDialog(
                this,
                "Ce tag est déjà utilisé. Veuillez en choisir un autre.",
                "Tag déjà existant",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // Créer le nouvel utilisateur
        // Note: Le mot de passe est vide pour le moment (pas demandé dans cette séance)
        User newUser = new User(tag, "", name);
        
        // Envoyer l'utilisateur (l'ajouter à la base de données)
        mDataManager.sendUser(newUser);
        
        // Message de confirmation
        JOptionPane.showMessageDialog(
            this,
            "Compte créé avec succès !\nNom : " + name + "\nTag : " + tag,
            "Compte créé",
            JOptionPane.INFORMATION_MESSAGE
        );
        
        // Vider les champs
        nameField.setText("");
        tagField.setText("");
        
        // Rafraîchir la liste des utilisateurs dans la combo box
        refreshUserList();
        
        System.out.println("✓ Nouveau compte créé : " + tag + " (" + name + ")");
    }
    
    /**
     * Gère la connexion à un compte existant
     * Implémente SRS-MAP-USR-004
     */
    private void handleLogin() {
        // Récupérer le tag sélectionné
    	String selectedItem = (String) userComboBox.getSelectedItem();
    	String selectedTag = selectedItem.contains(" - ") 
    	    ? selectedItem.split(" - ")[0].trim() 
    	    : selectedItem;
        // Vérifier qu'un utilisateur est sélectionné
        if (selectedTag == null || selectedTag.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Veuillez sélectionner un utilisateur.",
                "Aucun utilisateur sélectionné",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        
        // Rechercher l'utilisateur correspondant
        User userToLogin = findUserByTag(selectedTag);
        
        if (userToLogin == null) {
            JOptionPane.showMessageDialog(
                this,
                "Utilisateur introuvable.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // Connecter l'utilisateur via la Session
        mSession.connect(userToLogin);
        userToLogin.setOnline(true);
        
        System.out.println("✓ Utilisateur connecté : " + userToLogin.getUserTag() + " (" + userToLogin.getName() + ")");
        
        // Notifier le listener (pour fermer la fenêtre de login et afficher l'interface principale)
        if (mLoginListener != null) {
            mLoginListener.onLoginSuccess(userToLogin);
        }
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    /**
     * Vérifie si un tag existe déjà dans la base de données
     * 
     * @param tag Tag à vérifier
     * @return true si le tag existe, false sinon
     */
    private boolean tagExists(String tag) {
        for (User user : mDataManager.getUsers()) {
            if (user.getUserTag().equalsIgnoreCase(tag)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Recherche un utilisateur par son tag
     * 
     * @param tag Tag de l'utilisateur
     * @return L'utilisateur trouvé, ou null
     */
    private User findUserByTag(String tag) {
        for (User user : mDataManager.getUsers()) {
            if (user.getUserTag().equals(tag)) {
                return user;
            }
        }
        return null;
    }
    
    /**
     * Rafraîchit la liste des utilisateurs dans la ComboBox
     */
    private void refreshUserList() {
        // Vider la combo box
        userComboBox.removeAllItems();
        
        // Ajouter tous les utilisateurs
        for (User user : mDataManager.getUsers()) {
            // Ne pas afficher l'utilisateur "Unknown" (utilisateur système)
            if (!user.getName().equals("Unknown")) {
                userComboBox.addItem(user.getUserTag() + " - " + user.getName());
            }
        }
        
        // Ajouter une option vide au début
        if (userComboBox.getItemCount() > 0) {
            userComboBox.insertItemAt("-- Sélectionner un utilisateur --", 0);
            userComboBox.setSelectedIndex(0);
        } else {
            userComboBox.addItem("-- Aucun utilisateur enregistré --");
        }
    }
    
    /**
     * Définit le listener qui sera notifié lors d'une connexion réussie
     * 
     * @param listener Le listener
     */
    public void setLoginListener(LoginListener listener) {
        this.mLoginListener = listener;
    }
    
    // ==================== INTERFACE LISTENER ====================
    
    /**
     * Interface pour écouter les événements de connexion
     */
    public interface LoginListener {
        /**
         * Appelé quand un utilisateur se connecte avec succès
         * 
         * @param user L'utilisateur connecté
         */
        void onLoginSuccess(User user);
    }
}