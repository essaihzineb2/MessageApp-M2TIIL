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

public class ManageChannelMembersDialog extends JDialog {
    
    private DataManager mDataManager;
    private Session mSession;
    private Channel mChannel;
    
    private DefaultListModel<User> currentMembersModel;
    private JList<User> currentMembersList;
    
    private DefaultListModel<User> availableUsersModel;
    private JList<User> availableUsersList;
    
    private JButton addButton;
    private JButton removeButton;
    private JButton closeButton;
    
    private boolean hasChanges = false;
    
    public ManageChannelMembersDialog(Frame parent, DataManager dataManager, 
                                     Session session, Channel channel) {
        super(parent, "Gérer les membres - " + channel.getName(), true);
        
        this.mDataManager = dataManager;
        this.mSession = session;
        this.mChannel = channel;
        
        this.setSize(700, 500);
        this.setLocationRelativeTo(parent);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        createComponents();
        setupListeners();
        loadMembers();
    }
    
    private void createComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        
        JPanel currentPanel = new JPanel(new BorderLayout(5, 5));
        currentPanel.setBorder(BorderFactory.createTitledBorder("Membres actuels"));
        
        currentMembersModel = new DefaultListModel<>();
        currentMembersList = new JList<>(currentMembersModel);
        currentMembersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        currentMembersList.setCellRenderer(new UserListRenderer());
        
        JScrollPane currentScroll = new JScrollPane(currentMembersList);
        currentPanel.add(currentScroll, BorderLayout.CENTER);
        
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setBorder(new EmptyBorder(50, 10, 50, 10));
        
        addButton = new JButton("← Ajouter");
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.setMaximumSize(new Dimension(150, 30));
        
        removeButton = new JButton("Retirer →");
        removeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        removeButton.setMaximumSize(new Dimension(150, 30));
        
        buttonsPanel.add(Box.createVerticalGlue());
        buttonsPanel.add(addButton);
        buttonsPanel.add(Box.createVerticalStrut(20));
        buttonsPanel.add(removeButton);
        buttonsPanel.add(Box.createVerticalGlue());
        
        JPanel availablePanel = new JPanel(new BorderLayout(5, 5));
        availablePanel.setBorder(BorderFactory.createTitledBorder("Utilisateurs disponibles"));
        
        availableUsersModel = new DefaultListModel<>();
        availableUsersList = new JList<>(availableUsersModel);
        availableUsersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        availableUsersList.setCellRenderer(new UserListRenderer());
        
        JScrollPane availableScroll = new JScrollPane(availableUsersList);
        availablePanel.add(availableScroll, BorderLayout.CENTER);
        
        centerPanel.add(currentPanel, BorderLayout.WEST);
        centerPanel.add(buttonsPanel, BorderLayout.CENTER);
        centerPanel.add(availablePanel, BorderLayout.EAST);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        closeButton = new JButton("Fermer");
        bottomPanel.add(closeButton);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        this.add(mainPanel);
    }
    
    private void setupListeners() {
        addButton.addActionListener(e -> handleAddMember());
        removeButton.addActionListener(e -> handleRemoveMember());
        closeButton.addActionListener(e -> dispose());
        
        availableUsersList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) handleAddMember();
            }
        });
        
        currentMembersList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) handleRemoveMember();
            }
        });
    }
    
    private void loadMembers() {
        reloadChannel();
        
        currentMembersModel.clear();
        availableUsersModel.clear();
        
        List<User> currentMembers = mChannel.getUsers();
        List<User> allUsers = new ArrayList<>(mDataManager.getUsers());
        
        for (User user : currentMembers) {
            if (!user.getName().equals("Unknown")) {
                currentMembersModel.addElement(user);
            }
        }
        
        for (User user : allUsers) {
            if (!user.getName().equals("Unknown") && !currentMembers.contains(user)) {
                availableUsersModel.addElement(user);
            }
        }
        
        currentMembersList.revalidate();
        currentMembersList.repaint();
        availableUsersList.revalidate();
        availableUsersList.repaint();
    }
    
    /**
     * ✅ Recharge le canal avec vérification
     */
    private void reloadChannel() {
        for (Channel ch : mDataManager.getChannels()) {
            if (ch.getUuid().equals(mChannel.getUuid())) {
                mChannel = ch;
                return;
            }
        }
    }
    
    /**
     * ✅ NOUVEAU : Attendre que le canal soit vraiment mis à jour
     */
    private void waitForChannelUpdate(int expectedMemberCount) {
        // Essayer pendant max 2 secondes
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            reloadChannel();
            
            if (mChannel.getUsers().size() == expectedMemberCount) {
                System.out.println("✓ Canal mis à jour avec " + expectedMemberCount + " membres");
                return;
            }
            
            System.out.println("Attente mise à jour... (" + mChannel.getUsers().size() + "/" + expectedMemberCount + ")");
        }
        
        System.err.println("⚠ Timeout : canal pas encore à jour");
    }
    
    private void handleAddMember() {
        User selectedUser = availableUsersList.getSelectedValue();
        
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this,
                "Veuillez sélectionner un utilisateur à ajouter.",
                "Aucune sélection",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        int currentMemberCount = mChannel.getUsers().size();
        int expectedMemberCount = currentMemberCount + 1;
        
        boolean success = mDataManager.addUserToChannel(mChannel, selectedUser);
        
        if (success) {
            // ✅ Attendre que le canal soit vraiment mis à jour
            waitForChannelUpdate(expectedMemberCount);
            
            // Rafraîchir l'affichage
            loadMembers();
            hasChanges = true;
            
            JOptionPane.showMessageDialog(this,
                selectedUser.getName() + " a été ajouté au canal.",
                "Membre ajouté",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                "Impossible d'ajouter cet utilisateur.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleRemoveMember() {
        User selectedUser = currentMembersList.getSelectedValue();
        
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this,
                "Veuillez sélectionner un membre à retirer.",
                "Aucune sélection",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (selectedUser.equals(mChannel.getCreator())) {
            JOptionPane.showMessageDialog(this,
                "Le créateur du canal ne peut pas être retiré.",
                "Action impossible",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (mChannel.getUsers().size() <= 2) {
            JOptionPane.showMessageDialog(this,
                "Un canal privé doit avoir au moins 2 membres.",
                "Action impossible",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Retirer " + selectedUser.getName() + " du canal ?",
            "Confirmer",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int currentMemberCount = mChannel.getUsers().size();
            int expectedMemberCount = currentMemberCount - 1;
            
            boolean success = mDataManager.removeUserFromChannel(mChannel, selectedUser);
            
            if (success) {
                // ✅ Attendre que le canal soit vraiment mis à jour
                waitForChannelUpdate(expectedMemberCount);
                
                // Rafraîchir l'affichage
                loadMembers();
                hasChanges = true;
                
                JOptionPane.showMessageDialog(this,
                    selectedUser.getName() + " a été retiré du canal.",
                    "Membre retiré",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Impossible de retirer cet utilisateur.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public boolean hasChanges() {
        return hasChanges;
    }
    
    private class UserListRenderer extends JPanel implements ListCellRenderer<User> {
        private JLabel nameLabel;
        private JLabel tagLabel;
        
        public UserListRenderer() {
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
        
        public Component getListCellRendererComponent(
                JList<? extends User> list, User user,
                int index, boolean isSelected, boolean cellHasFocus) {
            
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