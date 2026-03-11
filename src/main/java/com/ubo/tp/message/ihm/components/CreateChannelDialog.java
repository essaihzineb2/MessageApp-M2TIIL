package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Dialogue pour créer un nouveau canal (public ou privé).
 * 
 * Implémente :
 * - SRS-MAP-CHN-003 : Créer un canal public
 * - SRS-MAP-CHN-004 : Créer un canal privé
 * 
 * @author Zineb
 */
public class CreateChannelDialog extends JDialog {
    
    private DataManager mDataManager;
    private Session mSession;
    
    // Composants
    private JTextField nameField;
    private JRadioButton publicRadio;
    private JRadioButton privateRadio;
    private JList<User> userList;
    private DefaultListModel<User> userListModel;
    private JButton createButton;
    private JButton cancelButton;
    
    private boolean channelCreated = false;
    
    /**
     * Constructeur
     * 
     * @param parent Fenêtre parente
     * @param dataManager Gestionnaire de données
     * @param session Session de l'application
     */
    public CreateChannelDialog(Frame parent, DataManager dataManager, Session session) {
        super(parent, "Créer un canal", true); // Modal
        
        this.mDataManager = dataManager;
        this.mSession = session;
        
        this.setSize(450, 500);
        this.setLocationRelativeTo(parent);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setResizable(false);
        
        createComponents();
        setupListeners();
    }
    
    /**
     * Crée les composants du dialogue
     */
    private void createComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // ========== NOM DU CANAL ==========
        JPanel namePanel = new JPanel(new BorderLayout(10, 5));
        namePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        JLabel nameLabel = new JLabel("Nom du canal :");
        nameField = new JTextField();
        nameField.setFont(nameField.getFont().deriveFont(13f));
        
        namePanel.add(nameLabel, BorderLayout.NORTH);
        namePanel.add(nameField, BorderLayout.CENTER);
        
        // ========== TYPE DE CANAL ==========
        JPanel typePanel = new JPanel();
        typePanel.setLayout(new BoxLayout(typePanel, BoxLayout.Y_AXIS));
        typePanel.setBorder(BorderFactory.createTitledBorder("Type de canal"));
        typePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        publicRadio = new JRadioButton("Public (accessible à tous)", true);
        privateRadio = new JRadioButton("Privé (sélectionner les membres)");
        
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(publicRadio);
        typeGroup.add(privateRadio);
        
        typePanel.add(publicRadio);
        typePanel.add(Box.createVerticalStrut(5));
        typePanel.add(privateRadio);
        
        // ========== SÉLECTION DES MEMBRES (pour canaux privés) ==========
        JPanel membersPanel = new JPanel(new BorderLayout(5, 5));
        membersPanel.setBorder(BorderFactory.createTitledBorder("Membres du canal privé"));
        
        JLabel membersLabel = new JLabel("Sélectionnez les utilisateurs :");
        membersLabel.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        // Liste des utilisateurs avec checkboxes
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        userList.setCellRenderer(new UserCheckboxRenderer());
        
        // Remplir la liste
        refreshUserList();
        
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setPreferredSize(new Dimension(400, 200));
        
        membersPanel.add(membersLabel, BorderLayout.NORTH);
        membersPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Désactiver par défaut (canal public sélectionné)
        membersPanel.setEnabled(false);
        userList.setEnabled(false);
        
        // ========== BOUTONS ==========
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        cancelButton = new JButton("Annuler");
        createButton = new JButton("Créer le canal");
        createButton.setFont(createButton.getFont().deriveFont(Font.BOLD));
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(createButton);
        
        // ========== ASSEMBLAGE ==========
        mainPanel.add(namePanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(typePanel);
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(membersPanel);
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(buttonPanel);
        
        this.add(mainPanel);
        
        // Stocker membersPanel pour l'activer/désactiver
        this.membersPanel = membersPanel;
    }
    
    private JPanel membersPanel; // Pour activer/désactiver
    
    /**
     * Configure les listeners
     */
    private void setupListeners() {
        // Radio buttons : activer/désactiver la sélection de membres
        publicRadio.addActionListener(e -> {
            userList.setEnabled(false);
            membersPanel.setEnabled(false);
        });
        
        privateRadio.addActionListener(e -> {
            userList.setEnabled(true);
            membersPanel.setEnabled(true);
        });
        
        // Bouton Créer
        createButton.addActionListener(e -> handleCreateChannel());
        
        // Bouton Annuler
        cancelButton.addActionListener(e -> dispose());
        
        // Enter sur le champ de nom = créer
        nameField.addActionListener(e -> handleCreateChannel());
    }
    
    /**
     * Remplit la liste des utilisateurs
     */
    private void refreshUserList() {
        userListModel.clear();
        
        for (User user : mDataManager.getUsers()) {
            // Ne pas afficher l'utilisateur "Unknown"
            if (!user.getName().equals("Unknown")) {
                userListModel.addElement(user);
            }
        }
    }
    
    /**
     * Gère la création du canal
     */
    private void handleCreateChannel() {
        String channelName = nameField.getText().trim();
        
        // Validation : nom non vide
        if (channelName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Le nom du canal ne peut pas être vide.",
                "Nom invalide",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // Validation : nom unique
        if (channelExists(channelName)) {
            JOptionPane.showMessageDialog(
                this,
                "Un canal avec ce nom existe déjà.",
                "Nom déjà utilisé",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        Channel newChannel;
        
        if (publicRadio.isSelected()) {
            // ========== CANAL PUBLIC ==========
            // SRS-MAP-CHN-003 : Créer un canal public
            newChannel = new Channel(mSession.getConnectedUser(), channelName);
            
            System.out.println("✓ Canal public créé : #" + channelName);
            
        } else {
            // ========== CANAL PRIVÉ ==========
            // SRS-MAP-CHN-004 : Créer un canal privé
            
            List<User> selectedUsers = userList.getSelectedValuesList();
            
            if (selectedUsers.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Veuillez sélectionner au moins un membre pour le canal privé.",
                    "Aucun membre sélectionné",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            
            // Ajouter le créateur automatiquement
            List<User> members = new ArrayList<>(selectedUsers);
            if (!members.contains(mSession.getConnectedUser())) {
                members.add(mSession.getConnectedUser());
            }
            
            newChannel = new Channel(
                mSession.getConnectedUser(),
                channelName,
                members
            );
            
            System.out.println("✓ Canal privé créé : 🔒 " + channelName + " avec " + members.size() + " membres");
        }
        
        // Envoyer le canal à la base de données
        mDataManager.sendChannel(newChannel);
        
        // Marquer comme créé et fermer
        channelCreated = true;
        dispose();
    }
    
    /**
     * Vérifie si un canal avec ce nom existe déjà
     */
    private boolean channelExists(String name) {
        for (Channel channel : mDataManager.getChannels()) {
            if (channel.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Retourne true si un canal a été créé
     */
    public boolean isChannelCreated() {
        return channelCreated;
    }
    
    // ==================== RENDERER POUR LA LISTE D'UTILISATEURS ====================
    
    /**
     * Renderer pour afficher les utilisateurs dans la liste
     */
    private class UserCheckboxRenderer extends JPanel implements ListCellRenderer<User> {
        
        private JLabel nameLabel;
        private JLabel tagLabel;
        
        public UserCheckboxRenderer() {
            this.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
            this.setOpaque(true);
            
            nameLabel = new JLabel();
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));
            
            tagLabel = new JLabel();
            tagLabel.setFont(tagLabel.getFont().deriveFont(Font.PLAIN, 10f));
            tagLabel.setForeground(Color.GRAY);
            
            this.add(nameLabel);
            this.add(tagLabel);
        }
        
        @Override
        public Component getListCellRendererComponent(
                JList<? extends User> list,
                User user,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {
            
            nameLabel.setText(user.getName());
            tagLabel.setText("@" + user.getUserTag());
            
            if (isSelected) {
                this.setBackground(new Color(220, 230, 255));
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
            } else {
                this.setBackground(Color.WHITE);
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN));
            }
            
            return this;
        }
    }
}