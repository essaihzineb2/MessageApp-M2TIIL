package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Panel affichant la liste des utilisateurs avec recherche.
 * 
 * VERSION PHASE 2 - Avec double-clic pour ouvrir un message privé
 * 
 * @author Zineb
 */
public class UserListPanel extends JPanel implements IDatabaseObserver {
    
    private DataManager mDataManager;
    private Session mSession;
    
    private DefaultListModel<User> listModel;
    private JList<User> userList;
    private JTextField searchField;
    
    private List<User> allUsers;
    
    // Listener pour notifier l'ouverture d'un DM
    private UserActionListener userActionListener;
    
    public UserListPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        this.allUsers = new ArrayList<>();
        
        this.setLayout(new BorderLayout(5, 5));
        this.setBorder(new EmptyBorder(10, 10, 10, 10));
        this.setBackground(Color.WHITE);
        this.setPreferredSize(new Dimension(250, 0));
        
        createComponents();
        setupListeners();
        
        mDataManager.addObserver(this);
        refreshUsers();
    }
    
    private void createComponents() {
        // Titre
        JLabel titleLabel = new JLabel("UTILISATEURS");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        // Champ de recherche
        searchField = new JTextField();
        searchField.setToolTipText("Rechercher un utilisateur...");
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("🔍"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        // Liste
        listModel = new DefaultListModel<>();
        userList = new JList<>(listModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setCellRenderer(new UserListRenderer());
        userList.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        // Info double-clic
        JLabel infoLabel = new JLabel("<html><i>Double-clic pour envoyer un message privé</i></html>");
        infoLabel.setFont(infoLabel.getFont().deriveFont(Font.PLAIN, 10f));
        infoLabel.setForeground(Color.GRAY);
        infoLabel.setBorder(new EmptyBorder(5, 0, 0, 0));
        
        // Panel du haut
        JPanel topPanel = new JPanel(new BorderLayout(0, 5));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        
        // Ajout
        this.add(topPanel, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
        this.add(infoLabel, BorderLayout.SOUTH);
    }
    
    private void setupListeners() {
        // Recherche en temps réel
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterUsers();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                filterUsers();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                filterUsers();
            }
        });
        
        // ✨ NOUVEAU : Double-clic pour ouvrir un message privé
        userList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) { // Double-clic
                    int index = userList.locationToIndex(e.getPoint());
                    if (index >= 0) {
                        User selectedUser = listModel.getElementAt(index);
                        handleUserDoubleClick(selectedUser);
                    }
                }
            }
        });
    }
    
    /**
     * Gère le double-clic sur un utilisateur
     * SRS-MAP-MSG-007 : Envoyer un message privé
     */
    private void handleUserDoubleClick(User user) {
        // Vérifier qu'on ne clique pas sur soi-même
        if (user.equals(mSession.getConnectedUser())) {
            JOptionPane.showMessageDialog(
                this,
                "Vous ne pouvez pas vous envoyer un message à vous-même.",
                "Action impossible",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        System.out.println("💬 Ouverture d'un message privé avec " + user.getName());
        
        // Notifier le listener (qui ouvrira le DM dans ChannelListPanel)
        if (userActionListener != null) {
            userActionListener.onOpenDirectMessage(user);
        }
    }
    
    private void refreshUsers() {
        allUsers.clear();
        
        for (User user : mDataManager.getUsers()) {
            if (!user.getName().equals("Unknown")) {
                allUsers.add(user);
            }
        }
        
        allUsers.sort((u1, u2) -> u1.getName().compareToIgnoreCase(u2.getName()));
        filterUsers();
        
        System.out.println("UserListPanel : " + allUsers.size() + " utilisateurs chargés");
    }
    
    private void filterUsers() {
        String searchText = searchField.getText().trim().toLowerCase();
        
        listModel.clear();
        
        for (User user : allUsers) {
            if (searchText.isEmpty() 
                || user.getName().toLowerCase().contains(searchText)
                || user.getUserTag().toLowerCase().contains(searchText)) {
                listModel.addElement(user);
            }
        }
    }
    
    /**
     * Définit le listener pour les actions utilisateur
     */
    public void setUserActionListener(UserActionListener listener) {
        this.userActionListener = listener;
    }
    
    // ==================== INTERFACE LISTENER ====================
    
    /**
     * Interface pour écouter les actions sur les utilisateurs
     */
    public interface UserActionListener {
        /**
         * Appelé quand on veut ouvrir un message privé avec un utilisateur
         */
        void onOpenDirectMessage(User user);
    }
    
    // ==================== RENDERER ====================
    
    private class UserListRenderer extends JPanel implements ListCellRenderer<User> {
        
        private JLabel statusLabel;
        private JLabel nameLabel;
        private JLabel tagLabel;
        
        public UserListRenderer() {
            this.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
            this.setOpaque(true);
            
            statusLabel = new JLabel();
            statusLabel.setFont(statusLabel.getFont().deriveFont(12f));
            
            nameLabel = new JLabel();
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));
            
            tagLabel = new JLabel();
            tagLabel.setFont(tagLabel.getFont().deriveFont(Font.PLAIN, 10f));
            tagLabel.setForeground(Color.GRAY);
            
            this.add(statusLabel);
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
            
            if (user.isOnline()) {
                statusLabel.setText("🟢");
            } else {
                statusLabel.setText("⚪");
            }
            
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
    public void refresh() {
        // Vider le modèle
        listModel.clear();
        
        // Recharger tous les utilisateurs
        for (User user : mDataManager.getUsers()) {
            if (!user.getName().equals("Unknown")) {
                listModel.addElement(user);
            }
        }
        
        System.out.println("UserListPanel : " + listModel.getSize() + " utilisateurs chargés");
    }
    // ==================== OBSERVER ====================
    
    @Override
    public void notifyUserAdded(User addedUser) {
        refreshUsers();
    }
    
    @Override
    public void notifyUserDeleted(User deletedUser) {
        refreshUsers();
    }
    
    
    @Override
    public void notifyUserModified(User modifiedUser) {
        refreshUsers();
    }
    
    @Override
    public void notifyChannelAdded(Channel addedChannel) {}
    
    @Override
    public void notifyChannelDeleted(Channel deletedChannel) {}
    
    @Override
    public void notifyChannelModified(Channel modifiedChannel) {}
    
    @Override
    public void notifyMessageAdded(Message addedMessage) {}
    
    @Override
    public void notifyMessageDeleted(Message deletedMessage) {}
    
    @Override
    public void notifyMessageModified(Message modifiedMessage) {}
}